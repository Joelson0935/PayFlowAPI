package br.com.payflowapi.documentacao;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracaoSwagger {

	private static final String DESCRICAO = """
			**Serviço de pagamentos do PayFlow.** Registra o pagamento e avisa o resto do sistema por um evento no Kafka.

			O PayFlow tem dois serviços:

			1. **PayFlowAPI (este, porta 8080):** recebe o pagamento e publica o evento `pagamento-realizado`.
			2. **CashBackAPI (porta 8081):** consome o evento e credita 2% de cashback na carteira da conta.

			Para testar, crie um pagamento aqui e consulte a carteira da mesma `contaId` no Swagger da CashBackAPI.
			""";

	@Bean
	public OpenAPI documentacaoDaApi() {
		return new OpenAPI().info(new Info()
				.title("PayFlowAPI - Pagamentos")
				.version("1.0")
				.description(DESCRICAO));
	}

}
