package br.com.payflowapi.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoOutboxRepository extends JpaRepository<EventoOutbox, Long> {

}
