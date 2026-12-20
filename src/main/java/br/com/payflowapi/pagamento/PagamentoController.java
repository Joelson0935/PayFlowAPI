package br.com.payflowapi.pagamento;

import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

	private final PagamentoService pagamentoService;

	@PostMapping
	public ResponseEntity<PagamentoResponse> criar(
			@RequestHeader("Idempotency-Key") UUID chaveIdempotencia,
			@Valid @RequestBody NovoPagamentoRequest request) {
		ResultadoPagamento resultado = pagamentoService.criar(chaveIdempotencia, request);
		HttpStatus status = resultado.criadoAgora() ? HttpStatus.CREATED : HttpStatus.OK;
		return ResponseEntity.status(status).body(PagamentoResponse.de(resultado.pagamento()));
	}

}
