package br.com.portfolio.helpdesk;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TicketRepository extends JpaRepository<Ticket,Long> {
 List<Ticket> findByPriority(Ticket.Priority priority);
 List<Ticket> findByStatus(Ticket.Status status);
 List<Ticket> findByStatusAndPriority(Ticket.Status status,Ticket.Priority priority);
}