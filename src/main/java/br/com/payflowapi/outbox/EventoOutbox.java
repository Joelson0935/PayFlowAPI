package br.com.payflowapi.outbox;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventoOutbox {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String topico;

	private String chave;

	private String payload;

	private Instant criadoEm;

	private Instant publicadoEm;

	public EventoOutbox(String topico, String chave, String payload) {
		this.topico = topico;
		this.chave = chave;
		this.payload = payload;
		this.criadoEm = Instant.now();
	}

	public void marcarComoPublicado() {
		this.publicadoEm = Instant.now();
	}

}
