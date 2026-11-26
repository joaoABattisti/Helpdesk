package br.com.portfolio.helpdesk;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@Transactional
public class ApiController {
  private final ClientRepository clients;
  private final TicketRepository tickets;

  public ApiController(ClientRepository clients, TicketRepository tickets) {
    this.clients = clients;
    this.tickets = tickets;
  }

  public record ClientInput(
      @NotBlank @Size(max = 120) String name, @NotBlank @Email @Size(max = 180) String email) {}

  public record TicketInput(
      @NotBlank @Size(max = 140) String title,
      @NotBlank @Size(max = 4000) String description,
      @NotNull Ticket.Priority priority,
      @NotNull Long clientId) {}

  public record StatusInput(@NotNull Ticket.Status status) {}

  private Map<String, Object> clientJson(Client c) {
    return Map.of("id", c.getId(), "name", c.getName(), "email", c.getEmail());
  }

  private Map<String, Object> ticketJson(Ticket t) {
    Map<String, Object> m = new LinkedHashMap<>();
    m.put("id", t.getId());
    m.put("title", t.getTitle());
    m.put("description", t.getDescription());
    m.put("status", t.getStatus());
    m.put("priority", t.getPriority());
    m.put("clientId", t.getClient().getId());
    m.put("clientName", t.getClient().getName());
    m.put("createdAt", t.getCreatedAt());
    return m;
  }

  private Client client(Long id) {
    return clients
        .findById(id)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado."));
  }

  private Ticket ticket(Long id) {
    return tickets
        .findById(id)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chamado não encontrado."));
  }

  @PostMapping("/clients")
  public ResponseEntity<?> createClient(@Valid @RequestBody ClientInput request) {
    if (clients.existsByEmailIgnoreCase(request.email()))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
    return ResponseEntity.status(201)
        .body(clientJson(clients.save(new Client(request.name(), request.email()))));
  }

  @GetMapping("/clients")
  public List<?> clients() {
    return clients.findAll().stream().map(this::clientJson).toList();
  }

  @GetMapping("/clients/{id}")
  public Map<String, Object> getClient(@PathVariable Long id) {
    return clientJson(client(id));
  }

  @PutMapping("/clients/{id}")
  public Map<String, Object> updateClient(
      @PathVariable Long id, @Valid @RequestBody ClientInput request) {
    Client existingClient = client(id);
    if (clients.existsByEmailIgnoreCaseAndIdNot(request.email(), id))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
    existingClient.update(request.name(), request.email());
    return clientJson(existingClient);
  }

  @DeleteMapping("/clients/{id}")
  public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
    Client existingClient = client(id);
    if (tickets.existsByClientId(id))
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "O cliente possui chamados e não pode ser excluído.");
    clients.delete(existingClient);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/tickets")
  public ResponseEntity<?> createTicket(@Valid @RequestBody TicketInput request) {
    Ticket t =
        tickets.save(
            new Ticket(
                request.title(),
                request.description(),
                request.priority(),
                client(request.clientId())));
    return ResponseEntity.status(201).body(ticketJson(t));
  }

  @GetMapping("/tickets")
  public List<?> listTickets(
      @RequestParam(required = false) Ticket.Status status,
      @RequestParam(required = false) Ticket.Priority priority) {
    List<Ticket> result =
        status != null && priority != null
            ? tickets.findByStatusAndPriority(status, priority)
            : status != null
                ? tickets.findByStatus(status)
                : priority != null ? tickets.findByPriority(priority) : tickets.findAll();
    return result.stream().map(this::ticketJson).toList();
  }

  @GetMapping("/tickets/{id}")
  public Map<String, Object> getTicket(@PathVariable Long id) {
    return ticketJson(ticket(id));
  }

  @PutMapping("/tickets/{id}")
  public Map<String, Object> updateTicket(
      @PathVariable Long id, @Valid @RequestBody TicketInput request) {
    Ticket t = ticket(id);
    t.update(
        request.title(), request.description(), request.priority(), client(request.clientId()));
    return ticketJson(t);
  }

  @PatchMapping("/tickets/{id}/status")
  public Map<String, Object> status(
      @PathVariable Long id, @Valid @RequestBody StatusInput request) {
    Ticket t = ticket(id);
    t.setStatus(request.status());
    return ticketJson(t);
  }

  @DeleteMapping("/tickets/{id}")
  public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
    tickets.delete(ticket(id));
    return ResponseEntity.noContent().build();
  }
}
