package br.com.payflowapi.pagamento;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record NovoPagamentoRequest(
		@NotNull(message = "é obrigatório")
		UUID contaId,

		@NotNull(message = "é obrigatório")
		@Positive(message = "deve ser maior que zero")
		@Digits(integer = 17, fraction = 2, message = "deve ter no máximo 17 dígitos inteiros e 2 casas decimais")
		BigDecimal valor) {

}
