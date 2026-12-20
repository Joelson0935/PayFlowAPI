package br.com.payflowapi.pagamento;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PagamentoRealizado(
		UUID eventId,
		UUID pagamentoId,
		UUID contaId,
		BigDecimal valor,
		Instant ocorridoEm) {

	public static PagamentoRealizado de(Pagamento pagamento) {
		return new PagamentoRealizado(
				UUID.randomUUID(),
				pagamento.getId(),
				pagamento.getContaId(),
				pagamento.getValor(),
				pagamento.getCriadoEm());
	}

}
