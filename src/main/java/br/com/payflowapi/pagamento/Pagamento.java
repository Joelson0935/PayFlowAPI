package br.com.payflowapi.pagamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pagamento {

	@Id
	private UUID id;

	private UUID chaveIdempotencia;

	private UUID contaId;

	@Column(precision = 19, scale = 2)
	private BigDecimal valor;

	private Instant criadoEm;

	public Pagamento(UUID chaveIdempotencia, UUID contaId, BigDecimal valor) {
		this.id = UUID.randomUUID();
		this.chaveIdempotencia = chaveIdempotencia;
		this.contaId = contaId;
		this.valor = valor.setScale(2, RoundingMode.UNNECESSARY);
		this.criadoEm = Instant.now().truncatedTo(ChronoUnit.MICROS);
	}

	public boolean temOsMesmosDadosDe(Pagamento outro) {
		return contaId.equals(outro.contaId) && valor.compareTo(outro.valor) == 0;
	}

}
