package br.com.payflowapi.pagamento;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PagamentoService {

	private final PagamentoRepository pagamentoRepository;

	@Transactional
	public Pagamento criar(NovoPagamentoRequest request) {
		return pagamentoRepository.save(new Pagamento(request.contaId(), request.valor()));
	}

}
