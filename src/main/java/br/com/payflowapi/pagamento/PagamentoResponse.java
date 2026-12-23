package br.com.payflowapi.pagamento;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PagamentoResponse(
		@Schema(description = "Identificador do pagamento", example = "2191b336-3d47-40f8-8ccb-b362249e3889")
		UUID id,

		@Schema(description = "Conta que fez o pagamento", example = "7b1e5a52-6c1b-4a7e-9f53-0d2f6a1c8e11")
		UUID contaId,

		@Schema(description = "Valor do pagamento em reais", example = "10.50")
		BigDecimal valor,

		@Schema(description = "Data e hora em UTC", example = "2026-12-20T13:45:12.600921Z")
		Instant criadoEm) {

	public static PagamentoResponse de(Pagamento pagamento) {
		return new PagamentoResponse(
				pagamento.getId(),
				pagamento.getContaId(),
				pagamento.getValor(),
				pagamento.getCriadoEm());
	}

}
