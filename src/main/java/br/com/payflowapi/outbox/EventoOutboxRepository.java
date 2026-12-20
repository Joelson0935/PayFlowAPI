package br.com.payflowapi.outbox;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EventoOutboxRepository extends JpaRepository<EventoOutbox, Long> {

	@Query(nativeQuery = true, value = """
			SELECT * FROM evento_outbox
			WHERE publicado_em IS NULL
			ORDER BY id
			LIMIT 100
			FOR UPDATE
			""")
	List<EventoOutbox> buscarPendentesComTrava();

}
