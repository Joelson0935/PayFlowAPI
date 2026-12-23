package br.com.payflowapi.pagamento;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record NovoPagamentoRequest(
		@Schema(description = "Conta que paga e recebe o cashback", example = "7b1e5a52-6c1b-4a7e-9f53-0d2f6a1c8e11")
		@NotNull(message = "é obrigatório")
		UUID contaId,

		@Schema(description = "Valor do pagamento em reais", example = "10.50")
		@NotNull(message = "é obrigatório")
		@Positive(message = "deve ser maior que zero")
		@Digits(integer = 17, fraction = 2, message = "deve ter no máximo 17 dígitos inteiros e 2 casas decimais")
		BigDecimal valor) {

}
