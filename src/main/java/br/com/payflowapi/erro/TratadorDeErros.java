package br.com.payflowapi.erro;

import static java.util.stream.Collectors.toMap;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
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

	private Map<String, String> agruparMensagensPorCampo(MethodArgumentNotValidException excecao) {
		return excecao.getFieldErrors().stream()
				.collect(toMap(
						FieldError::getField,
						FieldError::getDefaultMessage,
						(primeira, segunda) -> primeira + "; " + segunda));
	}

}
