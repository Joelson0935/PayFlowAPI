package br.com.payflowapi.pagamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Pagamento {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	private UUID contaId;

	@Column(precision = 19, scale = 2)
	private BigDecimal valor;

	private Instant criadoEm;

	public Pagamento(UUID contaId, BigDecimal valor) {
		this.contaId = contaId;
		this.valor = valor.setScale(2, RoundingMode.UNNECESSARY);
		this.criadoEm = Instant.now();
	}

}
