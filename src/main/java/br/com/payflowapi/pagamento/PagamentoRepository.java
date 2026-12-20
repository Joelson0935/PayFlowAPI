package br.com.payflowapi.pagamento;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PagamentoRepository extends JpaRepository<Pagamento, UUID> {

	Optional<Pagamento> findByChaveIdempotencia(UUID chaveIdempotencia);

	@Modifying
	@Query(nativeQuery = true, value = """
			INSERT INTO pagamento (id, chave_idempotencia, conta_id, valor, criado_em)
			VALUES (
			    :#{#pagamento.id},
			    :#{#pagamento.chaveIdempotencia},
			    :#{#pagamento.contaId},
			    :#{#pagamento.valor},
			    :#{#pagamento.criadoEm}
			)
			ON CONFLICT (chave_idempotencia) DO NOTHING
			""")
	int inserirSeChaveForNova(@Param("pagamento") Pagamento pagamento);

}
