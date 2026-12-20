package br.com.payflowapi.pagamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import br.com.payflowapi.ConfiguracaoTestcontainers;
import br.com.payflowapi.outbox.EventoOutbox;
import br.com.payflowapi.outbox.EventoOutboxRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import tools.jackson.databind.json.JsonMapper;

@Import(ConfiguracaoTestcontainers.class)
@SpringBootTest
class PagamentoServiceTest {

	private static final UUID CONTA_ID = UUID.randomUUID();

	@Autowired
	private PagamentoService pagamentoService;

	@Autowired
	private PagamentoRepository pagamentoRepository;

	@MockitoSpyBean
	private EventoOutboxRepository eventoOutboxRepository;

	@Autowired
	private JsonMapper jsonMapper;

	@BeforeEach
	void limparTabelas() {
		pagamentoRepository.deleteAll();
		eventoOutboxRepository.deleteAll();
	}

	@Test
	void deveRegistrarEventoPendenteJuntoComPagamento() {
		Pagamento pagamento = pagamentoService.criar(novoPagamento());

		assertThat(eventoOutboxRepository.findAll())
				.singleElement()
				.satisfies(evento -> {
					assertThat(evento.getTopico()).isEqualTo("pagamento-realizado");
					assertThat(evento.getChave()).isEqualTo(CONTA_ID.toString());
					assertThat(evento.getPublicadoEm()).isNull();
					assertThat(lerPayload(evento)).satisfies(payload -> {
						assertThat(payload.eventId()).isNotNull();
						assertThat(payload.pagamentoId()).isEqualTo(pagamento.getId());
						assertThat(payload.contaId()).isEqualTo(CONTA_ID);
						assertThat(payload.valor()).isEqualByComparingTo("10.50");
						assertThat(payload.ocorridoEm()).isEqualTo(pagamento.getCriadoEm());
					});
				});
	}

	@Test
	void naoDeveSalvarPagamentoQuandoOutboxFalhar() {
		doThrow(new IllegalStateException("falha na outbox")).when(eventoOutboxRepository).save(any());

		assertThatThrownBy(() -> pagamentoService.criar(novoPagamento()))
				.hasMessage("falha na outbox");

		assertThat(pagamentoRepository.count()).isZero();
		assertThat(eventoOutboxRepository.count()).isZero();
	}

	private NovoPagamentoRequest novoPagamento() {
		return new NovoPagamentoRequest(CONTA_ID, new BigDecimal("10.50"));
	}

	private PagamentoRealizado lerPayload(EventoOutbox evento) {
		return jsonMapper.readValue(evento.getPayload(), PagamentoRealizado.class);
	}

}
