package br.com.portfolio.helpdesk;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "tickets")
public class Ticket {
  public enum Status {
    ABERTO,
    EM_ANDAMENTO,
    FECHADO
  }

  public enum Priority {
    BAIXA,
    MEDIA,
    ALTA,
    URGENTE
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 140)
  private String title;

  @Column(nullable = false, length = 4000)
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Status status = Status.ABERTO;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Priority priority;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "client_id")
  private Client client;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @PrePersist
  void created() {
    createdAt = Instant.now();
  }

  protected Ticket() {}

  public Ticket(String title, String description, Priority priority, Client client) {
    this.title = title;
    this.description = description;
    this.priority = priority;
    this.client = client;
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public Status getStatus() {
    return status;
  }

  public Priority getPriority() {
    return priority;
  }

  public Client getClient() {
    return client;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void update(String title, String description, Priority priority, Client client) {
    this.title = title;
    this.description = description;
    this.priority = priority;
    this.client = client;
  }

  public void setStatus(Status status) {
    this.status = status;
  }
}
