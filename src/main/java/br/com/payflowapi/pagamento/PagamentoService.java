package br.com.payflowapi.pagamento;

import br.com.payflowapi.outbox.OutboxService;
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
	public Pagamento criar(NovoPagamentoRequest request) {
		Pagamento pagamento = pagamentoRepository.save(new Pagamento(request.contaId(), request.valor()));
		outboxService.registrar(
				TOPICO_PAGAMENTO_REALIZADO,
				pagamento.getContaId(),
				PagamentoRealizado.de(pagamento));
		return pagamento;
	}

}
