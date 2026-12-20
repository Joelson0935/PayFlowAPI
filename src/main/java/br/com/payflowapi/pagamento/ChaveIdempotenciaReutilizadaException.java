package br.com.payflowapi.pagamento;

public class ChaveIdempotenciaReutilizadaException extends RuntimeException {

	public ChaveIdempotenciaReutilizadaException() {
		super("A Idempotency-Key informada já foi usada com dados diferentes");
	}

}
