package br.com.payflowapi.pagamento;

import br.com.payflowapi.outbox.OutboxService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PagamentoService {

	private static final String TOPICO_PAGAMENTO_REALIZADO = "pagamento-realizado";

	private final PagamentoRepository pagamentoRepository;

	private final OutboxService outboxService;

	@Transactional
	public ResultadoPagamento criar(UUID chaveIdempotencia, NovoPagamentoRequest request) {
		Pagamento novo = new Pagamento(chaveIdempotencia, request.contaId(), request.valor());
		boolean chaveJaUsada = pagamentoRepository.inserirSeChaveForNova(novo) == 0;
		if (chaveJaUsada) {
			return new ResultadoPagamento(buscarOriginal(novo), false);
		}
		registrarEvento(novo);
		return new ResultadoPagamento(novo, true);
	}

	private Pagamento buscarOriginal(Pagamento repetido) {
		Pagamento original = pagamentoRepository
				.findByChaveIdempotencia(repetido.getChaveIdempotencia())
				.orElseThrow();
		if (!original.temOsMesmosDadosDe(repetido)) {
			throw new ChaveIdempotenciaReutilizadaException();
		}
		return original;
	}

	private void registrarEvento(Pagamento pagamento) {
		outboxService.registrar(
				TOPICO_PAGAMENTO_REALIZADO,
				pagamento.getContaId(),
				PagamentoRealizado.de(pagamento));
	}

}
