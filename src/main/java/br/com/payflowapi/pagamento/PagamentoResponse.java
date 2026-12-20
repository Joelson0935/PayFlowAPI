package br.com.payflowapi.pagamento;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PagamentoResponse(UUID id, UUID contaId, BigDecimal valor, Instant criadoEm) {

	public static PagamentoResponse de(Pagamento pagamento) {
		return new PagamentoResponse(
				pagamento.getId(),
				pagamento.getContaId(),
				pagamento.getValor(),
				pagamento.getCriadoEm());
	}

}
