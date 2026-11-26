package br.com.portfolio.helpdesk;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ClientRepository extends JpaRepository<Client,Long> { boolean existsByEmail(String email); }