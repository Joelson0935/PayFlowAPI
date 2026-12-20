package br.com.payflowapi.erro;

import static java.util.stream.Collectors.toMap;

import br.com.payflowapi.pagamento.ChaveIdempotenciaReutilizadaException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TratadorDeErros {

	@ExceptionHandler
	public ProblemDetail tratarDadosInvalidos(MethodArgumentNotValidException excecao) {
		ProblemDetail problema = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
		problema.setTitle("Dados inválidos");
		problema.setProperty("erros", agruparMensagensPorCampo(excecao));
		return problema;
	}

	@ExceptionHandler
	public ProblemDetail tratarCabecalhoAusente(MissingRequestHeaderException excecao) {
		ProblemDetail problema = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
		problema.setTitle("Cabeçalho obrigatório ausente");
		problema.setDetail("Informe o cabeçalho " + excecao.getHeaderName());
		return problema;
	}

	@ExceptionHandler
	public ProblemDetail tratarChaveReutilizada(ChaveIdempotenciaReutilizadaException excecao) {
		ProblemDetail problema = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_CONTENT);
		problema.setTitle("Chave de idempotência reutilizada");
		problema.setDetail(excecao.getMessage());
		return problema;
	}

	private Map<String, String> agruparMensagensPorCampo(MethodArgumentNotValidException excecao) {
		return excecao.getFieldErrors().stream()
				.collect(toMap(
						FieldError::getField,
						FieldError::getDefaultMessage,
						(primeira, segunda) -> primeira + "; " + segunda));
	}

}
