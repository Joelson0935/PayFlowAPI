package br.com.payflowapi.pagamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.payflowapi.ConfiguracaoTestcontainers;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@Import(ConfiguracaoTestcontainers.class)
@DataJpaTest
class PagamentoRepositoryTest {

	private static final UUID CONTA_ID = UUID.randomUUID();

	@Autowired
	private PagamentoRepository pagamentoRepository;

	@Test
	void deveSalvarERecuperarPagamento() {
		Pagamento pagamento = novoPagamento("10.50");

		assertThat(pagamentoRepository.inserirSeChaveForNova(pagamento)).isOne();

		Pagamento recuperado = pagamentoRepository.findById(pagamento.getId()).orElseThrow();
		assertThat(recuperado.getContaId()).isEqualTo(CONTA_ID);
		assertThat(recuperado.getValor()).isEqualByComparingTo("10.50");
		assertThat(recuperado.getCriadoEm()).isEqualTo(pagamento.getCriadoEm());
	}

	@ParameterizedTest
	@ValueSource(strings = { "0.00", "-10.50" })
	void deveRecusarValorQueNaoSejaPositivo(String valor) {
		Pagamento pagamento = novoPagamento(valor);

		assertThatThrownBy(() -> pagamentoRepository.inserirSeChaveForNova(pagamento))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void deveRecusarFracaoDeCentavo() {
		assertThatThrownBy(() -> novoPagamento("10.999"))
				.isInstanceOf(ArithmeticException.class);
	}

	private Pagamento novoPagamento(String valor) {
		return new Pagamento(UUID.randomUUID(), CONTA_ID, new BigDecimal(valor));
	}

}
