package br.com.payflowapi.pagamento;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

	private final PagamentoService pagamentoService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PagamentoResponse criar(@Valid @RequestBody NovoPagamentoRequest request) {
		return PagamentoResponse.de(pagamentoService.criar(request));
	}

}
