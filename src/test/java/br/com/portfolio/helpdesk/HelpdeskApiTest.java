package br.com.portfolio.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:helpdesk-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
      "spring.datasource.driver-class-name=org.h2.Driver",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "spring.jpa.hibernate.ddl-auto=create-drop"
    })
@AutoConfigureMockMvc
class HelpdeskApiTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private TicketRepository ticketRepository;

  @Autowired private ClientRepository clientRepository;

  @BeforeEach
  void clearDatabase() {
    ticketRepository.deleteAll();
    clientRepository.deleteAll();
  }

  @Test
  void clientCanBeCreatedReadUpdatedAndDeleted() throws Exception {
    String client =
        """
                {"name":"Ana Souza","email":"ana@example.com"}
                """;

    mockMvc
        .perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content(client))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Ana Souza"))
        .andExpect(jsonPath("$.email").value("ana@example.com"));

    long clientId = clientRepository.findAll().get(0).getId();

    mockMvc
        .perform(get("/api/clients/{id}", clientId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(clientId));

    mockMvc
        .perform(
            put("/api/clients/{id}", clientId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Ana Lima\",\"email\":\"ana@example.com\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Ana Lima"));

    mockMvc
        .perform(get("/api/clients"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("Ana Lima"));

    mockMvc
        .perform(
            post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ticketJson("Chamado vinculado", "ALTA", clientId)))
        .andExpect(status().isCreated());
    mockMvc.perform(delete("/api/clients/{id}", clientId)).andExpect(status().isConflict());
    ticketRepository.deleteAll();

    mockMvc.perform(delete("/api/clients/{id}", clientId)).andExpect(status().isNoContent());
    mockMvc.perform(get("/api/clients/{id}", clientId)).andExpect(status().isNotFound());
  }

  @Test
  void ticketCanBeCreatedFilteredUpdatedAndDeleted() throws Exception {
    mockMvc
        .perform(
            post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Ana Souza\",\"email\":\"ana@example.com\"}"))
        .andExpect(status().isCreated());
    long clientId = clientRepository.findAll().get(0).getId();

    mockMvc
        .perform(
            post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ticketJson("Acesso bloqueado", "ALTA", clientId)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("ABERTO"))
        .andExpect(jsonPath("$.priority").value("ALTA"));
    long ticketId = ticketRepository.findAll().get(0).getId();

    mockMvc
        .perform(
            post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ticketJson("Computador lento", "BAIXA", clientId)))
        .andExpect(status().isCreated());

    mockMvc
        .perform(get("/api/tickets?priority=ALTA&status=ABERTO"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)))
        .andExpect(jsonPath("$[0].title").value("Acesso bloqueado"));

    mockMvc
        .perform(
            patch("/api/tickets/{id}/status", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"EM_ANDAMENTO\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"));
    mockMvc
        .perform(get("/api/tickets?status=EM_ANDAMENTO"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)));
    mockMvc
        .perform(get("/api/tickets/{id}", ticketId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"));

    mockMvc
        .perform(
            put("/api/tickets/{id}", ticketId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(ticketJson("Acesso liberado", "URGENTE", clientId)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Acesso liberado"));

    mockMvc
        .perform(get("/api/tickets?priority=URGENTE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].title").value("Acesso liberado"));

    mockMvc.perform(delete("/api/tickets/{id}", ticketId)).andExpect(status().isNoContent());
    mockMvc.perform(get("/api/tickets/{id}", ticketId)).andExpect(status().isNotFound());
  }

  @Test
  void invalidInputDuplicateEmailAndMissingReferencesAreRejected() throws Exception {
    mockMvc
        .perform(
            post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"invalido\"}"))
        .andExpect(status().isBadRequest());

    String client = "{\"name\":\"Ana Souza\",\"email\":\"ana@example.com\"}";
    mockMvc
        .perform(
            post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Ana Souza\",\"email\":\"ANA@EXAMPLE.COM\"}"))
        .andExpect(status().isCreated());
    mockMvc
        .perform(post("/api/clients").contentType(MediaType.APPLICATION_JSON).content(client))
        .andExpect(status().isConflict());

    mockMvc
        .perform(
            post("/api/tickets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(ticketJson("Acesso bloqueado", "ALTA", 9999)))
        .andExpect(status().isNotFound());
    mockMvc.perform(get("/api/tickets/9999")).andExpect(status().isNotFound());
  }

  private String ticketJson(String title, String priority, long clientId) {
    return """
                {"title":"%s","description":"Chamado de teste","priority":"%s","clientId":%d}
                """
        .formatted(title, priority, clientId);
  }
}
