# Helpdesk API

API REST para cadastrar clientes e registrar chamados de suporte.
Os chamados possuem prioridade e status ABERTO, EM_ANDAMENTO ou FECHADO.
Oferece operações CRUD e filtros por prioridade e status.

## Tecnologias

Java 17, Spring Boot 3.5.16, Spring Web, Spring Data JPA/Hibernate, PostgreSQL 17, Maven e Docker Compose.

## Requisitos

JDK 17+, Maven 3.6.3+ e Docker Desktop com Docker Compose.

## Como rodar

No terminal, nesta pasta:

~~~bash
docker compose up -d
mvn spring-boot:run
~~~

A API inicia em http://localhost:8080. Para parar o banco: docker compose down.

## Testes

Execute a suíte automatizada com:

~~~bash
mvn test
~~~

Os testes usam um banco H2 temporário e validam cadastro, consulta, atualização e remoção de clientes e chamados, filtros por prioridade/status, mudança de status, dados inválidos, e-mails duplicados e referências inexistentes. Um cliente que ainda possui chamados não pode ser removido.

## Exemplo de requisição

Crie o cliente:

~~~http
POST http://localhost:8080/api/clients
Content-Type: application/json

{"name":"Ana Souza","email":"ana@example.com"}
~~~

Depois use o id retornado para abrir o chamado:

~~~http
POST http://localhost:8080/api/tickets
Content-Type: application/json

{"title":"Acesso bloqueado","description":"Não consigo entrar no sistema.","priority":"ALTA","clientId":1}
~~~

A resposta inclui o id, o status ABERTO, a prioridade, os dados do cliente e a data de criação. Filtre por prioridade com GET /api/tickets?priority=ALTA ou combine com status=ABERTO. Status pode ser atualizado em PATCH /api/tickets/{id}/status, com corpo {"status":"EM_ANDAMENTO"}.

## Captura do Postman/Insomnia

Depois de executar a API, salve uma captura real da requisição e resposta em docs/images/postman-chamados.png e insira a imagem aqui:

<!-- ![Chamado criado no Postman](docs/images/postman-chamados.png) -->
