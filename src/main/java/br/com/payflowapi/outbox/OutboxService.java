package br.com.payflowapi.outbox;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class OutboxService {

	private final EventoOutboxRepository eventoOutboxRepository;

	private final JsonMapper jsonMapper;

	@Transactional(propagation = Propagation.MANDATORY)
	public void registrar(String topico, UUID chave, Object evento) {
		String payload = jsonMapper.writeValueAsString(evento);
		eventoOutboxRepository.save(new EventoOutbox(topico, chave.toString(), payload));
	}

}
