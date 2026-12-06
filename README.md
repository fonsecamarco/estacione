# Estacione

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)

Sistema de **gestão de estacionamento e lembretes de fatura**. O objetivo é
controlar clientes, seus veículos e o histórico de permanência, disparando
lembretes de cobrança/fatura de forma organizada.

> **Projeto de estudo e portfólio.** Este repositório é construído de forma
> incremental e didática: cada camada e cada decisão de arquitetura é pensada,
> implementada e testada com foco em aprendizado — e documentada aqui para
> servir de vitrine técnica. O frontend será adicionado apenas após a
> conclusão da API.

---

## Sumário

- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Modelo de dados](#modelo-de-dados)
- [Estrutura de pastas](#estrutura-de-pastas)
- [Pré-requisitos](#pré-requisitos)
- [Como rodar](#como-rodar)
- [Configuração do banco](#configuração-do-banco)
- [Endpoints](#endpoints)
- [Testes](#testes)
- [Roadmap](#roadmap)
- [Autor](#autor)

---

## Tecnologias

| Camada | Tecnologia |
|--------|------------|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.4.1 |
| Persistência | Spring Data JPA / Hibernate |
| Banco de dados | PostgreSQL |
| Validação | Bean Validation (`spring-boot-starter-validation`) |
| Documentação da API | springdoc-openapi (Swagger UI) |
| Redução de boilerplate | Lombok |
| Build | Maven (wrapper incluído) |
| Testes | JUnit 5, Mockito, AssertJ, MockMvc, H2 (`spring-boot-starter-test`) |
| Frontend | A definir (implementado após a conclusão da API) |

---

## Arquitetura

O projeto segue a arquitetura **em camadas** clássica, com dependências
apontando sempre em uma única direção:

```
Controller  →  Service  →  Repository  →  PostgreSQL
   (HTTP)      (regras)     (persistência)
```

| Camada | Responsabilidade |
|--------|------------------|
| **Controller** | Porta de entrada HTTP/REST. Valida o *formato* dos dados (DTOs), delega ao Service e devolve a resposta. Não contém regra de negócio. |
| **Service** | Coração das regras de negócio. Orquestra operações, controla transações e valida invariantes do domínio. Não conhece HTTP. |
| **Repository** | Única camada que acessa o banco (Spring Data JPA). Consultas e persistência, sem regra de negócio. |
| **DTOs** | Contratos de entrada/saída da API. Expõem apenas o necessário, evitando vazar as *entities* na borda. |
| **Model / Entity** | Modelo de persistência mapeado com JPA. |

**Decisões de design:**

- **DTOs em vez de Entities na borda:** separa o contrato público da API do
  modelo de persistência, permitindo evoluir um sem quebrar o outro.
- **Sem acesso direto ao Repository no Controller:** mantém as regras de
  negócio centralizadas e testáveis no Service.
- **Configuração por variáveis de ambiente:** credenciais do banco não são
  fixadas no repositório.

---

## Modelo de dados

Relacionamentos (em evolução):

```
Cliente (1) ────< (N) Veiculo
Veiculo (1) ────< (N) Permanencia
```

- Um **Cliente** pode ter vários **Veículos** (`@OneToMany`).
- Cada **Veículo** pertence a um único **Cliente** (`@ManyToOne`); o lado dono da FK é o `Veiculo` (`@JoinColumn(name = "cliente_id")`).
- Uma **Permanência** registra a estadia de um **Veículo** (`@ManyToOne`, FK `veiculo_id`); o `Cliente` é alcançado via `Veiculo`.
- A permanência está **aberta** enquanto `saida` é nula; no check-out, `saida` e `valor` são preenchidos.

---

## Estrutura de pastas

```
Estacione/
├── backend/
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   ├── src/main/
│   │   ├── java/com/estacione/
│   │   │   ├── EstacioneApplication.java
│   │   │   ├── controller/      # endpoints REST
│   │   │   ├── dto/             # contratos de entrada/saída
│   │   │   ├── exception/       # tratamento de erros
│   │   │   ├── model/           # entities JPA
│   │   │   ├── repository/      # acesso a dados
│   │   │   └── service/         # regras de negócio
│   │   └── resources/
│   │       └── application.yml
│   └── src/test/java/com/estacione/
│       ├── controller/          # testes de web slice (@WebMvcTest)
│       └── service/             # testes unitários (@MockitoExtension)
└── README.md
```

> Os fluxos de cadastro de `Cliente` e de `Veiculo` estão completos
> (controller, service, repository, DTOs e exceções). A camada de Service e os
> controllers possuem testes automatizados — veja [Testes](#testes).

---

## Pré-requisitos

- [JDK 21](https://adoptium.net/)
- [PostgreSQL](https://www.postgresql.org/) em execução (local ou container)
- Maven **não** é obrigatório — o projeto inclui o *wrapper* (`mvnw` / `mvnw.cmd`)

---

## Como rodar

```bash
# 1) Clone o repositório
git clone https://github.com/fonsecamarco/estacione.git
cd estacione/backend

# 2) Crie o banco no PostgreSQL
#    psql -c "CREATE DATABASE estacione;"

# 3) Suba a aplicação (Linux/macOS)
./mvnw spring-boot:run

#    Windows (PowerShell)
.\mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`.

---

## Configuração do banco

A configuração fica em `backend/src/main/resources/application.yml` e lê
credenciais de variáveis de ambiente (com valores padrão para desenvolvimento):

| Variável | Padrão | Descrição |
|----------|--------|-----------|
| `DB_USER` | `postgres` | Usuário do PostgreSQL |
| `DB_PASSWORD` | `postgres` | Senha do PostgreSQL |

A URL padrão é `jdbc:postgresql://localhost:5432/estacione`.

Subir o banco rapidamente com Docker (já cria o banco `estacione` com
usuário/senha `postgres`/`postgres`, batendo com os padrões):

```bash
docker run --name estacione-pg -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=estacione -p 5432:5432 -d postgres:16
```

> Em desenvolvimento usamos `ddl-auto: update`. Em produção, o correto é
> migrar para migrações versionadas (Flyway/Liquibase).

---

## Testes

Testes automatizados com **JUnit 5**, **Mockito**, **AssertJ** e **MockMvc**
(incluídos no `spring-boot-starter-test`). A suíte é organizada por camada,
respeitando a arquitetura do projeto:

| Tipo | O que cobre | Como isola |
|------|-------------|------------|
| Unitário (`@ExtendWith(MockitoExtension.class)`) | Regras de negócio de `ClienteService` e `VeiculoService` | `Repository` mockado |
| Web slice (`@WebMvcTest`) | Contrato HTTP dos controllers, validação de DTOs e mapeamento de erros no `GlobalExceptionHandler` | `Service` mockado + `MockMvc` |
| Integração (`@DataJpaTest`) | Queries dos repositories (`existsBy*`), persistência e o relacionamento `Cliente`↔`Veiculo` | Banco H2 em memória |

Os cenários cobrem cadastro, busca, listagem, atualização e exclusão, além das
regras de unicidade (e-mail/placa), recurso inexistente (`404`), conflito
(`409`) e dados inválidos (`400`).

```bash
cd backend

# roda toda a suíte
./mvnw test          # Windows: .\mvnw.cmd test

# roda uma classe específica
./mvnw test -Dtest=ClienteServiceTest   # Windows: .\mvnw.cmd test -Dtest=ClienteServiceTest
```

---

## Endpoints

### `POST /clientes` — cadastra um cliente

Cria um cliente. O e-mail é único: tentar cadastrar um e-mail já existente
retorna `409 Conflict`.

**Corpo da requisição:**

| Campo | Tipo | Obrigatório | Validação |
|-------|------|-------------|-----------|
| `nome` | string | sim | não vazio |
| `email` | string | sim | formato de e-mail válido |
| `telefone` | string | sim | não vazio |

```json
{
  "nome": "Marco",
  "email": "marco@teste.com",
  "telefone": "11999999999"
}
```

**Respostas:**

| Status | Situação | Corpo |
|--------|----------|-------|
| `201 Created` | cliente criado | `{"id": 1, "nome": "...", "email": "...", "telefone": "..."}` |
| `400 Bad Request` | dados inválidos (formato) | `{"mensagem": "email: ...; nome: ...; telefone: ...; "}` |
| `409 Conflict` | e-mail já cadastrado | `{"mensagem": "E-mail já cadastrado"}` |

> Erros (`400` e `409`) usam o mesmo formato de corpo: `{"mensagem": "<detalhes>"}`.
> Stack traces nunca são expostos na resposta.

### `GET /clientes` — lista clientes

Retorna todos os clientes cadastrados.

**Resposta:** `200 OK`

```json
[
  {"id": 1, "nome": "Marco", "email": "marco@teste.com", "telefone": "11999999999"}
]
```

### `GET /clientes/{id}` — busca cliente por id

| Status | Situação | Corpo |
|--------|----------|-------|
| `200 OK` | encontrado | `{"id": 1, "nome": "...", "email": "...", "telefone": "..."}` |
| `404 Not Found` | id inexistente | `{"mensagem": "Cliente não encontrado"}` |

### `PUT /clientes/{id}` — atualiza cliente

Mesmo corpo do `POST`. O e-mail continua único, mas é permitido manter o
próprio e-mail ou trocar por um que esteja livre.

| Status | Situação | Corpo |
|--------|----------|-------|
| `200 OK` | atualizado | cliente atualizado |
| `400 Bad Request` | dados inválidos | `{"mensagem": "..."}` |
| `404 Not Found` | id inexistente | `{"mensagem": "Cliente não encontrado"}` |
| `409 Conflict` | e-mail de outro cliente | `{"mensagem": "E-mail já cadastrado"}` |

### `DELETE /clientes/{id}` — remove cliente

Bloqueia a exclusão se o cliente ainda possuir veículos (preserva histórico/faturas).

| Status | Situação | Corpo |
|--------|----------|-------|
| `204 No Content` | removido | (vazio) |
| `404 Not Found` | id inexistente | `{"mensagem": "Cliente não encontrado"}` |
| `409 Conflict` | cliente possui veículos | `{"mensagem": "Impossível deletar cliente com veículo cadastrado"}` |

### `POST /veiculos` — cadastra um veículo

Cria um veículo vinculado a um cliente existente. A placa é única: tentar
cadastrar uma placa já existente retorna `409 Conflict`. Um `clienteId`
inexistente retorna `404 Not Found`.

**Corpo da requisição:**

| Campo | Tipo | Obrigatório | Validação |
|-------|------|-------------|-----------|
| `placa` | string | sim | não vazio e única |
| `modelo` | string | sim | não vazio |
| `cor` | string | sim | não vazio |
| `ano` | inteiro | não | — |
| `clienteId` | inteiro | sim | deve existir |

```json
{
  "placa": "ABC1D23",
  "modelo": "Gol",
  "cor": "Prata",
  "ano": 2020,
  "clienteId": 1
}
```

**Respostas:**

| Status | Situação | Corpo |
|--------|----------|-------|
| `201 Created` | veículo criado | `{"id": 1, "placa": "ABC1D23", "modelo": "Gol", "cor": "Prata", "ano": 2020, "clienteId": 1}` |
| `400 Bad Request` | dados inválidos (formato) | `{"mensagem": "placa: ...; modelo: ...; "}` |
| `404 Not Found` | cliente inexistente | `{"mensagem": "Cliente não encontrado"}` |
| `409 Conflict` | placa já cadastrada | `{"mensagem": "Placa já cadastrada"}` |

### `GET /veiculos` — lista veículos

Retorna todos os veículos cadastrados.

**Resposta:** `200 OK`

```json
[
  {"id": 1, "placa": "ABC1D23", "modelo": "Gol", "cor": "Prata", "ano": 2020, "clienteId": 1}
]
```

### `GET /veiculos/{id}` — busca veículo por id

| Status | Situação | Corpo |
|--------|----------|-------|
| `200 OK` | encontrado | veículo |
| `404 Not Found` | id inexistente | `{"mensagem": "Veículo não encontrado"}` |

### `PUT /veiculos/{id}` — atualiza veículo

Mesmo corpo do `POST`. A placa continua única e o `clienteId` deve existir;
é permitido trocar o dono do veículo.

| Status | Situação | Corpo |
|--------|----------|-------|
| `200 OK` | atualizado | veículo atualizado |
| `400 Bad Request` | dados inválidos | `{"mensagem": "..."}` |
| `404 Not Found` | veículo ou cliente inexistente | `{"mensagem": "..."}` |
| `409 Conflict` | placa de outro veículo | `{"mensagem": "Placa já cadastrada"}` |

### `DELETE /veiculos/{id}` — remove veículo

| Status | Situação | Corpo |
|--------|----------|-------|
| `204 No Content` | removido | (vazio) |
| `404 Not Found` | id inexistente | `{"mensagem": "Veículo não encontrado"}` |

### `POST /permanencias` — check-in (abre uma permanência)

Registra a entrada de um veículo. O **servidor** define a `entrada`
(`LocalDateTime.now()`); o cliente só informa o veículo. Um veículo não pode ter
duas permanências abertas.

**Corpo da requisição:**

| Campo | Tipo | Obrigatório | Validação |
|-------|------|-------------|-----------|
| `veiculoId` | inteiro | sim | deve existir |

```json
{ "veiculoId": 1 }
```

**Respostas:**

| Status | Situação | Corpo |
|--------|----------|-------|
| `201 Created` | permanência aberta | `{"id": 1, "veiculoId": 1, "entrada": "...", "saida": null, "valor": null}` |
| `400 Bad Request` | dados inválidos | `{"mensagem": "veiculoId: ..."}` |
| `404 Not Found` | veículo inexistente | `{"mensagem": "Veículo não encontrado"}` |
| `409 Conflict` | veículo já com permanência aberta | `{"mensagem": "Veículo já possui permanência aberta"}` |

### `POST /permanencias/{id}/checkout` — check-out (fecha a permanência)

Fecha a permanência e calcula o `valor` por **hora iniciada** (tarifa fixa,
arredondando para cima). Não possui corpo de requisição.

**Respostas:**

| Status | Situação | Corpo |
|--------|----------|-------|
| `200 OK` | permanência fechada | `{"id": 1, "veiculoId": 1, "entrada": "...", "saida": "...", "valor": 30.00}` |
| `404 Not Found` | permanência inexistente | `{"mensagem": "Permanência não encontrada"}` |
| `409 Conflict` | permanência já finalizada | `{"mensagem": "Permanência já finalizada"}` |

Documentação interativa (Swagger UI): `http://localhost:8080/swagger-ui.html`

---

## Roadmap

- [x] Estrutura do projeto Spring Boot e configuração do PostgreSQL
- [x] Entidades `Cliente` e `Veiculo` com relacionamento `1:N`
- [x] DTOs de `Cliente` (request/response/erro) e validações
- [x] DTOs de `Veiculo`
- [x] `ClienteRepository`
- [x] `VeiculoRepository`
- [x] Regra de negócio de cadastro de `Cliente` no Service (e-mail único)
- [x] Regras de negócio de `Veiculo` (ex.: placa única)
- [x] Endpoint `POST /clientes` (cadastro de cliente)
- [x] Endpoint `POST /veiculos` (cadastro de veículo)
- [x] CRUD completo de `Cliente` e `Veiculo` (criar, listar, buscar, atualizar e excluir)
- [x] Tratamento global de exceções (e-mail/placa duplicados → 409, cliente inexistente → 404)
- [x] Entidade `Permanencia` + relacionamento com `Veiculo`
- [x] `PermanenciaRepository` (consulta "existe permanência aberta por veículo")
- [x] DTOs de `Permanencia` (check-in/response)
- [x] Check-in e check-out no `PermanenciaService` (valor por hora iniciada)
- [x] Endpoints `POST /permanencias` e `POST /permanencias/{id}/checkout`
- [x] Tratamento global de exceções de `Permanencia` (404/409)
- [x] Testes unitários de Service (`ClienteService`, `VeiculoService`, `PermanenciaService`) com Mockito
- [x] Testes de Controller (`@WebMvcTest` + MockMvc) de `Cliente`, `Veiculo` e `Permanencia`
- [x] Testes de integração de persistência (`@DataJpaTest` com H2 em memória)
- [ ] Regras de cobrança: diária e plano mensal de `Permanencia`
- [ ] Testes ponta a ponta com PostgreSQL real (Testcontainers)
- [ ] Documentação dos endpoints no Swagger
- [ ] Definição e implementação do frontend

---

## Autor

Desenvolvido por **Marco Fonseca** como projeto de estudo e portfólio.

- GitHub: [@fonsecamarco](https://github.com/fonsecamarco)

---

## Licença

Licença a definir.
