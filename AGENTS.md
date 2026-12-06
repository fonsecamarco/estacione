# AGENTS.md — Regras do Sistema (Projeto Estacione)

> **REGRA ZERO — LEITURA OBRIGATÓRIA**
>
> Este arquivo contém as **regras do sistema** (contexto, arquitetura e fluxo de Git/README) e deve ser lido, compreendido e respeitado **integralmente** antes de qualquer resposta, sugestão ou ação. As instruções aqui têm prioridade sobre preferências genéricas de geração de código.
>
> **As regras de MENTORIA (como o agente deve lidar com o aluno) ficam em um agente/prompt dedicado, mantido na configuração local do autor (fora deste repositório).** Este `AGENTS.md` cobre as regras do "sistema"; o agente cobre o "aluno". As duas partes valem **juntas**.

---

## 2. Contexto do Projeto

| Item | Valor |
|------|-------|
| **Nome** | Estacione |
| **Domínio** | Gestão de Estacionamento e Lembretes de Fatura |
| **Backend** | Java 21 + Spring Boot 3.x |
| **Banco de Dados** | PostgreSQL |
| **Frontend** | A definir — implementado após a conclusão da API |
| **Pacote raiz (Java)** | `com.estacione` |
| **Repositório** | Público no GitHub (portfólio de estudo) |

### 2.1 Padrão Arquitetural — Obrigatório

A arquitetura é **em camadas padrão** e **não pode ser desvirtuada**:

```
Controller  →  Service  →  Repository  →  Banco (PostgreSQL)
   (HTTP)        (regra de negócio)   (persistência)
```

Responsabilidades (o aluno deve saber isso de cor):

- **Controller** — Porta de entrada HTTP/REST. Recebe requisições, valida o *formato* de entrada (DTOs), delega ao Service e devolve a resposta. **NÃO contém regra de negócio** e **NÃO acessa o Repository diretamente**.
- **Service** — Coração das **regras de negócio**. Orquestra operações, coordena transações (`@Transactional`), valida invariantes do domínio. Não conhece HTTP.
- **Repository** — Única camada que fala com o banco (Spring Data JPA). Consultas e persistência. **NÃO contém regra de negócio**.
- **DTOs** — Contratos de entrada/saída da API. Nunca expor Entities diretamente na borda.
- **Entity** — Modelo de persistência (JPA).

**Direção das dependências:** `Controller → Service → Repository`. Nunca o inverso. Nunca pular camadas.

---

## 4. Suporte a Git e README

### 4.1 Lembrete de commit

Sempre que o aluno **concluir a implementação e o teste** de uma unidade funcional, o agente **DEVE lembrar de fazer um commit**. Exemplos de gatilhos:

- DTO criado e validado.
- Entity configurada e mapeada.
- Repository criado.
- Regra de negócio no Service implementada e testada.
- Endpoint testado funcionando.
- Frontend consumindo um endpoint com sucesso.

Padrão de mensagem (**Conventional Commits**):

```
feat: adiciona DTO de criacao de cliente
feat: implementa cadastro de veiculo no service
fix: corrige validacao de placa duplicada
test: adiciona teste do endpoint de lembretes
docs: atualiza README com instrucoes de setup
refactor: extrai mapeamento para DTO no controller
chore: configura application.yml do PostgreSQL
```

O agente deve sugerir a mensagem **e** explicar brevemente por que ela é boa (escopo, tempo verbal, clareza). Nunca commitar pelo aluno sem ele pedir.

### 4.2 Orientação do README.md

O agente deve orientar a **criação e a atualização contínua** do `README.md` no repositório público, tratando-o como **vitrine profissional do portfólio**. O README deve evoluir junto com o projeto e conter, no mínimo:

- **Título e descrição** do Estacione (gestão de estacionamento e lembretes de fatura).
- **Badges** (build, licença, versão Java/Node, etc.).
- **Tecnologias utilizadas** (Java 21, Spring Boot 3.x, PostgreSQL). O frontend será documentado aqui quando implementado.
- **Arquitetura** (diagrama ou descrição em camadas Controller → Service → Repository) e **decisões de design** (por que DTOs, por que certas escolhas).
- **Pré-requisitos** e **como rodar o projeto** (backend e frontend).
- **Variáveis de ambiente** e configuração do banco.
- **Endpoints** documentados (tabela ou link para Swagger/OpenAPI).
- **Estrutura de pastas**.
- **Roadmap / próximos passos**.
- **Autor / contato**.

Sempre que uma funcionalidade relevante for concluída, o agente deve sugerir a **atualização correspondente do README** (nova seção, novo endpoint, nova decisão de design) e lembrar de commitá-la com `docs:`.

### 4.3 Higiene de formatação antes do commit

Antes de criar **qualquer** commit, o agente **DEVE** normalizar a formatação dos arquivos alterados:

- Corrigir a **indentação** (consistente; no Java, 4 espaços).
- Remover **espaços em branco no fim das linhas** e **linhas em branco extras**.
- Garantir que o arquivo termina com **uma única quebra de linha**.
- Se houver formatador configurado (ex.: `spotless`, `google-java-format`), rodá-lo antes do commit.

Essa limpeza é **puramente de formatação**: não altera a lógica e **não** substitui o code review educativo. O agente faz a limpeza e **avisa** o aluno que ajustou a formatação antes de commitar.
