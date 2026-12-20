package br.com.payflowapi.pagamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import br.com.payflowapi.ConfiguracaoTestcontainers;
import br.com.payflowapi.outbox.EventoOutbox;
import br.com.payflowapi.outbox.EventoOutboxRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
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
		Pagamento pagamento = pagamentoService.criar(UUID.randomUUID(), novoPagamento()).pagamento();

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

		assertThatThrownBy(() -> pagamentoService.criar(UUID.randomUUID(), novoPagamento()))
				.hasMessage("falha na outbox");

		assertThat(pagamentoRepository.count()).isZero();
		assertThat(eventoOutboxRepository.count()).isZero();
	}

	@Test
	void deveCriarUmUnicoPagamentoComRequisicoesSimultaneas() throws Exception {
		UUID chaveIdempotencia = UUID.randomUUID();

		List<ResultadoPagamento> resultados = executarAoMesmoTempo(
				10, () -> pagamentoService.criar(chaveIdempotencia, novoPagamento()));

		assertThat(resultados).filteredOn(ResultadoPagamento::criadoAgora).hasSize(1);
		assertThat(resultados).extracting(resultado -> resultado.pagamento().getId()).containsOnly(
				pagamentoRepository.findByChaveIdempotencia(chaveIdempotencia).orElseThrow().getId());
		assertThat(pagamentoRepository.count()).isOne();
		assertThat(eventoOutboxRepository.count()).isOne();
	}

	private <T> List<T> executarAoMesmoTempo(int quantidade, Callable<T> tarefa) throws Exception {
		CyclicBarrier largada = new CyclicBarrier(quantidade);
		try (ExecutorService executor = Executors.newFixedThreadPool(quantidade)) {
			List<Future<T>> execucoes = executor.invokeAll(Collections.nCopies(quantidade, () -> {
				largada.await();
				return tarefa.call();
			}));
			List<T> resultados = new ArrayList<>();
			for (Future<T> execucao : execucoes) {
				resultados.add(execucao.get());
			}
			return resultados;
		}
	}

	private NovoPagamentoRequest novoPagamento() {
		return new NovoPagamentoRequest(CONTA_ID, new BigDecimal("10.50"));
	}

	private PagamentoRealizado lerPayload(EventoOutbox evento) {
		return jsonMapper.readValue(evento.getPayload(), PagamentoRealizado.class);
	}

}
