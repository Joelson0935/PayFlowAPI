package br.com.payflowapi.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelay {

	private final EventoOutboxRepository eventoOutboxRepository;

	private final KafkaTemplate<String, String> kafkaTemplate;

	@Scheduled(
			initialDelayString = "${payflow.outbox.intervalo}",
			fixedDelayString = "${payflow.outbox.intervalo}")
	@Transactional
	public void publicarPendentes() {
		for (EventoOutbox evento : eventoOutboxRepository.buscarPendentesComTrava()) {
			if (!foiPublicado(evento)) {
				return;
			}
			evento.marcarComoPublicado();
			eventoOutboxRepository.save(evento);
		}
	}

	private boolean foiPublicado(EventoOutbox evento) {
		try {
			kafkaTemplate.send(evento.getTopico(), evento.getChave(), evento.getPayload()).join();
			return true;
		} catch (RuntimeException excecao) {
			log.warn("Evento {} não publicado, nova tentativa no próximo ciclo", evento.getId(), excecao);
			return false;
		}
	}

}
