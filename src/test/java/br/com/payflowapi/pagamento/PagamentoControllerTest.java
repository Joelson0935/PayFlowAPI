package br.com.payflowapi.pagamento;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.payflowapi.ConfiguracaoTestcontainers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@Import(ConfiguracaoTestcontainers.class)
@SpringBootTest
@AutoConfigureMockMvc
class PagamentoControllerTest {

	private static final String CONTA_ID = "7b1e5a52-6c1b-4a7e-9f53-0d2f6a1c8e11";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PagamentoRepository pagamentoRepository;

	@BeforeEach
	void limparPagamentos() {
		pagamentoRepository.deleteAll();
	}

	@Test
	void deveCriarPagamento() throws Exception {
		enviar("""
				{ "contaId": "%s", "valor": 10.50 }
				""".formatted(CONTA_ID))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.contaId").value(CONTA_ID))
				.andExpect(jsonPath("$.valor").value(10.50))
				.andExpect(jsonPath("$.criadoEm").isNotEmpty());

		assertThat(pagamentoRepository.findAll())
				.singleElement()
				.satisfies(pagamento -> {
					assertThat(pagamento.getContaId()).hasToString(CONTA_ID);
					assertThat(pagamento.getValor()).isEqualByComparingTo("10.50");
				});
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', textBlock = """
			null   | é obrigatório
			0      | deve ser maior que zero
			-10.50 | deve ser maior que zero
			10.999 | deve ter no máximo 17 dígitos inteiros e 2 casas decimais
			""")
	void deveRecusarValorInvalido(String valor, String mensagem) throws Exception {
		enviar("""
				{ "contaId": "%s", "valor": %s }
				""".formatted(CONTA_ID, valor))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Dados inválidos"))
				.andExpect(jsonPath("$.erros.valor").value(mensagem));

		assertThat(pagamentoRepository.count()).isZero();
	}

	@Test
	void deveRecusarContaAusente() throws Exception {
		enviar("""
				{ "valor": 10.50 }
				""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.erros.contaId").value("é obrigatório"));

		assertThat(pagamentoRepository.count()).isZero();
	}

	private ResultActions enviar(String corpo) throws Exception {
		return mockMvc.perform(post("/pagamentos")
				.contentType(MediaType.APPLICATION_JSON)
				.content(corpo));
	}

}
