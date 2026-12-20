package br.com.payflowapi.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;

import br.com.payflowapi.ConfiguracaoTestcontainers;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

@Import(ConfiguracaoTestcontainers.class)
@SpringBootTest
class OutboxRelayTest {

	private static final String TOPICO = "pagamento-realizado";

	private final String chave = UUID.randomUUID().toString();

	@Autowired
	private OutboxRelay outboxRelay;

	@Autowired
	private EventoOutboxRepository eventoOutboxRepository;

	@Autowired
	private ConsumerFactory<String, String> consumerFactory;

	@MockitoSpyBean
	private KafkaTemplate<?, ?> kafkaTemplateEspionado;

	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;

	@BeforeEach
	void limparOutbox() {
		eventoOutboxRepository.deleteAll();
	}

	@Test
	void devePublicarEventoEMarcarComoPublicado() {
		salvarEventos("{\"valor\":10.50}");

		outboxRelay.publicarPendentes();

		assertThat(lerPayloadsDoTopico()).containsExactly("{\"valor\":10.50}");
		assertThat(payloadsPendentes()).isEmpty();
	}

	@Test
	void naoDevePublicarDeNovoEventoJaPublicado() {
		salvarEventos("unico");

		outboxRelay.publicarPendentes();
		outboxRelay.publicarPendentes();

		assertThat(lerPayloadsDoTopico()).containsExactly("unico");
	}

	@Test
	void devePararNaFalhaERetomarNaOrdemNoCicloSeguinte() {
		salvarEventos("primeiro", "segundo", "terceiro");
		doReturn(CompletableFuture.failedFuture(new IllegalStateException("Kafka fora do ar")))
				.doCallRealMethod()
				.when(kafkaTemplate).send(TOPICO, chave, "segundo");

		outboxRelay.publicarPendentes();
		assertThat(payloadsPendentes()).containsExactly("segundo", "terceiro");

		outboxRelay.publicarPendentes();
		assertThat(payloadsPendentes()).isEmpty();
		assertThat(lerPayloadsDoTopico()).containsExactly("primeiro", "segundo", "terceiro");
	}

	@Test
	void naoDeveDuplicarEventosComRelaysSimultaneos() {
		String[] payloads = IntStream.range(0, 50).mapToObj(String::valueOf).toArray(String[]::new);
		salvarEventos(payloads);

		CompletableFuture.allOf(
				CompletableFuture.runAsync(outboxRelay::publicarPendentes),
				CompletableFuture.runAsync(outboxRelay::publicarPendentes)).join();

		assertThat(lerPayloadsDoTopico()).containsExactly(payloads);
	}

	private void salvarEventos(String... payloads) {
		for (String payload : payloads) {
			eventoOutboxRepository.save(new EventoOutbox(TOPICO, chave, payload));
		}
	}

	private List<String> payloadsPendentes() {
		return eventoOutboxRepository.findAll().stream()
				.filter(evento -> evento.getPublicadoEm() == null)
				.map(EventoOutbox::getPayload)
				.toList();
	}

	private List<String> lerPayloadsDoTopico() {
		Properties desdeOInicio = new Properties();
		desdeOInicio.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
		String grupo = UUID.randomUUID().toString();
		List<String> payloads = new ArrayList<>();
		try (Consumer<String, String> consumer = consumerFactory.createConsumer(grupo, null, null, desdeOInicio)) {
			var particoes = consumer.partitionsFor(TOPICO).stream()
					.map(info -> new TopicPartition(info.topic(), info.partition()))
					.toList();
			consumer.assign(particoes);
			var fim = consumer.endOffsets(particoes);
			while (particoes.stream().anyMatch(particao -> consumer.position(particao) < fim.get(particao))) {
				for (ConsumerRecord<String, String> registro : consumer.poll(Duration.ofMillis(200))) {
					if (chave.equals(registro.key())) {
						payloads.add(registro.value());
					}
				}
			}
		}
		return payloads;
	}

}
