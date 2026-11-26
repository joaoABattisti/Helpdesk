package br.com.portfolio.helpdesk;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
  boolean existsByClientId(Long clientId);

  List<Ticket> findByPriority(Ticket.Priority priority);

  List<Ticket> findByStatus(Ticket.Status status);

  List<Ticket> findByStatusAndPriority(Ticket.Status status, Ticket.Priority priority);
}
