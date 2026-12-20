package br.com.payflowapi.pagamento;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration(proxyBeanMethods = false)
public class ConfiguracaoTopicos {

	@Bean
	NewTopic topicoPagamentoRealizado() {
		return TopicBuilder.name(PagamentoService.TOPICO_PAGAMENTO_REALIZADO)
				.partitions(3)
				.replicas(1)
				.build();
	}

}
