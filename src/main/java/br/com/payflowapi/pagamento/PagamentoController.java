package br.com.payflowapi.pagamento;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Pagamentos", description = "Registro de pagamentos com idempotência")
@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

	private final PagamentoService pagamentoService;

	@Operation(
			summary = "Cria um pagamento",
			description = "Salva o pagamento e o evento na mesma transação. O evento vai para o Kafka e gera o cashback na CashBackAPI.")
	@ApiResponse(responseCode = "201", description = "Pagamento criado")
	@ApiResponse(responseCode = "200", description = "Requisição repetida: devolve o pagamento original")
	@ApiResponse(
			responseCode = "400",
			description = "Dados inválidos ou cabeçalho Idempotency-Key ausente",
			content = @Content(
					mediaType = "application/problem+json",
					schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(
			responseCode = "422",
			description = "Chave já usada com dados diferentes",
			content = @Content(
					mediaType = "application/problem+json",
					schema = @Schema(implementation = ProblemDetail.class)))
	@PostMapping
	public ResponseEntity<PagamentoResponse> criar(
			@Parameter(
					description = "Identifica a requisição. Repetir a mesma chave não cria outro pagamento; para um pagamento novo, use outro UUID.",
					example = "5f0c1c52-1111-4a7e-9f53-0d2f6a1c8e22")
			@RequestHeader("Idempotency-Key") UUID chaveIdempotencia,
			@Valid @RequestBody NovoPagamentoRequest request) {
		ResultadoPagamento resultado = pagamentoService.criar(chaveIdempotencia, request);
		HttpStatus status = resultado.criadoAgora() ? HttpStatus.CREATED : HttpStatus.OK;
		return ResponseEntity.status(status).body(PagamentoResponse.de(resultado.pagamento()));
	}

}
