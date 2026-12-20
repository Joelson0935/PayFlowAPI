package br.com.payflowapi.pagamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.payflowapi.ConfiguracaoTestcontainers;
import jakarta.persistence.EntityManager;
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

	@Autowired
	private EntityManager entityManager;

	@Test
	void deveSalvarERecuperarPagamento() {
		Pagamento salvo = pagamentoRepository.saveAndFlush(new Pagamento(CONTA_ID, new BigDecimal("10.50")));
		entityManager.clear();

		Pagamento recuperado = pagamentoRepository.findById(salvo.getId()).orElseThrow();

		assertThat(recuperado.getContaId()).isEqualTo(CONTA_ID);
		assertThat(recuperado.getValor()).isEqualByComparingTo("10.50");
		assertThat(recuperado.getCriadoEm()).isNotNull();
	}

	@ParameterizedTest
	@ValueSource(strings = { "0.00", "-10.50" })
	void deveRecusarValorQueNaoSejaPositivo(String valor) {
		Pagamento pagamento = new Pagamento(CONTA_ID, new BigDecimal(valor));

		assertThatThrownBy(() -> pagamentoRepository.saveAndFlush(pagamento))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void deveRecusarFracaoDeCentavo() {
		BigDecimal valorComFracaoDeCentavo = new BigDecimal("10.999");

		assertThatThrownBy(() -> new Pagamento(CONTA_ID, valorComFracaoDeCentavo))
				.isInstanceOf(ArithmeticException.class);
	}

}
