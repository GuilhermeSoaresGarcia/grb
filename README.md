# Game Review Backend (`grb`)

API RESTful desenvolvida em **Java 25** e **Spring Boot 4.2.0** para gerenciamento e publicação de análises (reviews) de jogos, plataformas originais, ambientes de execução (hardware original, emuladores, recompilações/ports), usuários/autores e imagens.

O projeto foi arquitetado para rodar integralmente em **infraestrutura gratuita (Free Tier)** com arquitetura desacoplada entre banco de dados, autenticação, backend e frontend.

---

## 🛠️ Planejamento, Ferramentas e Stack Tecnológica

O desenvolvimento foi conduzido de forma iterativa com auxílio de ferramentas de IA sob supervisão humana, utilizando regras de arquitetura definidas em `AGENTS.md` e acompanhamento de marcos em `PROGRESS.md`.

### Desenvolvimento & Qualidade
* **Linguagem & Framework:** Java 25 (Eclipse Temurin gerenciado via **SDKMAN!**) e **Spring Boot 4.2.0** (inicializado via **Spring Initializr**).
* **Assistência por IA:** **VS Code** integrado com a extensão agêntica **Cline** conectada à API gratuita do **Google AI Studio (Gemini)** para geração de código, refatorações e testes automatizados.
* **Testes & Documentação:**
  * **JUnit 5 + MockMvc + H2 (`@SpringBootTest`):** Suíte de testes de integração automatizados (`ApiIntegrationTest`) executada de forma isolada em banco H2 em memória.
  * **SpringDoc OpenAPI (Swagger UI):** Documentação interativa gerada automaticamente em ambiente de desenvolvimento.
  * **Bruno:** Cliente API open-source baseado em arquivos de texto (`.bru`), versionado junto ao repositório.

### Infraestrutura & Produção (Free Tier)
* **Banco de Dados & Autenticação:** **Supabase** (PostgreSQL via *Transaction Pooler* + **Supabase Auth** com validação de tokens JWT assinados em `ES256`).
* **Hospedagem & Containerização:** **Docker** (build *multi-stage* otimizado para baixo consumo de memória com `-Xmx350m -XX:+UseSerialGC`) implantado no **Render** (`https://onrender.com`).
* **Disponibilidade:** **Cron-job.org** configurado para realizar requisições periódicas em `/actuator/health`, evitando *cold starts* no Render e a pausa por inatividade no plano gratuito do Supabase.

---

## 📂 Organização do Projeto

O projeto segue uma arquitetura em camadas dentro do pacote base `com.gamesreview.grb`:

```text
grb/
├── bruno/                      # Coleção de requisições da API importada via OpenAPI
├── scripts/
│   └── dev-seed.sql            # Script SQL de massa de dados inicial para o ambiente dev
├── src/
│   ├── main/
│   │   ├── java/com/gamesreview/grb/
│   │   │   ├── config/         # Segurança (OAuth2 Resource Server, CORS, JWT Dev) e OpenAPI
│   │   │   ├── controller/     # Endpoints REST (/api, /api/games, /api/reviews, /api/users, etc.)
│   │   │   ├── dto/            # Java Records para entrada (Request) e saída (Response)
│   │   │   ├── entity/         # Entidades JPA e relacionamentos
│   │   │   ├── exception/      # Tratamento global de erros (@RestControllerAdvice)
│   │   │   ├── repository/     # Interfaces Spring Data JPA
│   │   │   └── service/        # Regras de negócio, expiração de aprovações e geração de slugs
│   │   └── resources/
│   │       ├── application.properties       # Configurações globais, janela de aprovação e perfil padrão
│   │       ├── application-dev.properties   # Perfil local (PostgreSQL via Docker + Swagger ativo)
│   │       └── application-prod.properties  # Perfil produção (Supabase + variáveis de ambiente)
│   └── test/                   # Testes automatizados de integração (H2 em memória)
├── AGENTS.md                   # Diretrizes e padrões do projeto para agentes de IA
├── Dockerfile                  # Build multi-stage com Java 25 para deploy em nuvem
├── PROGRESS.md                 # Histórico e checklist de evolução do projeto
└── pom.xml                     # Dependências Maven
```

### Modelo de Domínio & Controle de Acesso
* **`AppUser`:** Usuários cadastrados com papel (`ADMIN` ou `REVIEWER`), status de aprovação (`PENDING`, `APPROVED` ou `REJECTED` com expiração automática após `72h` sem resposta), bio e avatar em Base64 (`256x256px`).
* **`Game`:** Jogo cadastrado, vinculado a uma **`Publisher`** (`@ManyToOne`), múltiplos **`Genre`** (`@ManyToMany`) e múltiplas **`Platform`** originais (`@ManyToMany`).
* **`Review`:** Análise vinculada a um **`Game`** (`@ManyToOne`) e ao **`AppUser`** autor (`@ManyToOne`), com nota de `1` a `10` (equivalente a `0.5` a `5.0` estrelas no frontend), status de publicação (`published`) e vínculo opcional com um **`PlayEnvironment`** (`playedIn`) — ideal para registrar hardware original, emulador ou projeto de recompilação (com suporte a link externo).
* **`ReviewImage`:** Armazenamento de imagens em Base64 (`review_images`) servidas como bytes binários com cabeçalho `Content-Type` adequado.

---

## ⚙️ Configuração e Execução

### Pré-requisitos
* **Java 25 JDK** instalado (recomendado via SDKMAN: `sdk install java 25.0.2-tem`).
* **Docker** instalado (para o banco PostgreSQL local de desenvolvimento).
* Maven Wrapper incluído no repositório (`./mvnw`).

### 1. Ambiente de Desenvolvimento (`dev`)
Por padrão, a aplicação inicia no perfil `dev` utilizando **PostgreSQL local via Docker** (`grb_dev` em `localhost:5432` com `ddl-auto=update`), **Swagger UI habilitado** e carregamento manual de dados via script SQL (`scripts/dev-seed.sql`). Para testes automatizados (`./mvnw test`), utiliza-se H2 em memória de forma isolada.

#### Subir o Banco PostgreSQL Local (Docker)
```bash
docker run -d \
  --name grb-postgres \
  -e POSTGRES_DB=grb_dev \
  -e POSTGRES_USER=grb_user \
  -e POSTGRES_PASSWORD=grb_pass \
  -p 5432:5432 \
  -v grb_pgdata:/var/lib/postgresql/data \
  postgres:17-alpine
```

#### Executar a Aplicação e Popular Dados Iniciais
```bash
# 1. Executar a aplicação localmente (cria as tabelas automaticamente na primeira execução)
./mvnw spring-boot:run

# 2. (Opcional) Popular usuários, jogos e análises de exemplo no banco local
docker exec -i grb-postgres psql -U grb_user -d grb_dev < scripts/dev-seed.sql

# 3. Executar a suíte de testes automatizados (H2 em memória)
./mvnw test
```

* **API Base URL:** `http://localhost:8080`
* **API Root (Discovery):** `http://localhost:8080/api`
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`
* **Autenticação em `dev`:** Utilize o cabeçalho `Authorization: Bearer dev-admin` para testar rotas autenticadas como administrador.

---

### 2. Ambiente de Produção (`prod` — Supabase & Render)
Em produção, o Swagger é desabilitado por segurança e o Spring Boot conecta-se ao **Supabase PostgreSQL** e valida tokens JWT reais emitidos pelo **Supabase Auth**.

Crie um arquivo `.env` na raiz do projeto (ignorado pelo Git) com as seguintes variáveis:

```env
SPRING_PROFILES_ACTIVE=prod
DB_URL=jdbc:postgresql://<HOST-POOLER-SUPABASE>:6543/postgres?prepareThreshold=0
DB_USERNAME=postgres.<PROJECT-REF>
DB_PASSWORD=<SENHA-DO-BANCO>
SUPABASE_JWKS_URI=https://<PROJECT-REF>.supabase.co/auth/v1/.well-known/jwks.json
ADMIN_EMAIL=<EMAIL-DO-ADMINISTRADOR-NO-SUPABASE>
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

> **Nota:** Utilize sempre a conexão **Transaction Pooler (porta `6543`)** do Supabase com `?prepareThreshold=0` para garantir compatibilidade com redes IPv4 e evitar erros de *prepared statements* no Hibernate.

Para rodar localmente apontando para o ambiente `prod`:

```bash
set -a && source .env && set +a
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

---

## 🔌 Como Utilizar os Endpoints

### Regras de Acesso
* **Rotas Públicas (sem autenticação):** `GET /api`, `/actuator/health`, `GET /api/users/{id}/avatar` e todas as rotas `GET` de leitura pública (exceto `/api/reviews/admin/all` e `/api/users`).
* **Usuário Autenticado (`Authorization: Bearer <TOKEN>`):** `POST /api/users/register`, `GET /api/users/me` e `PUT /api/users/me`.
* **Revisor Aprovado (`ROLE_REVIEWER` com `status = APPROVED`):** Pode criar, editar e excluir análises (`/api/reviews`) e imagens (`/api/images`), além de listar rascunhos em `GET /api/reviews/admin/all`.
* **Administrador (`ROLE_ADMIN` com `status = APPROVED`):** Acesso irrestrito a todos os recursos, incluindo metadados (`/api/publishers`, `/api/genres`, `/api/platforms`, `/api/play-environments`), jogos (`/api/games`) e aprovação/rejeição de revisores (`/api/users/**`).

### Principais Rotas

| Recurso | Método | Endpoint | Acesso | Descrição |
| :--- | :--- | :--- | :--- | :--- |
| **API Root** | `GET` | `/api` ou `/api/` | Público | Discovery root com metadados e mapa de endpoints públicos |
| **Health** | `GET` | `/actuator/health` | Público | Verifica status da API e conexão com o banco |
| **Usuários** | `POST` | `/api/users/register` | Autenticado | Registra perfil do usuário (`ADMIN` se e-mail bater com `ADMIN_EMAIL`, senão `REVIEWER` `PENDING`) |
| **Usuários** | `GET` / `PUT` | `/api/users/me` | Autenticado | Consulta ou atualiza username, bio e avatar do usuário logado |
| **Usuários** | `GET` | `/api/users/{id}/avatar` | Público | Renderiza o avatar (`256x256`) do usuário diretamente |
| **Usuários** | `GET` / `PATCH` | `/api/users` \| `/api/users/{id}/approve` \| `/reject` | Admin | Lista solicitações e aprova ou rejeita revisores pendentes |
| **Games** | `GET` | `/api/games` | Público | Lista todos os jogos |
| **Games** | `GET` | `/api/games/{id}` ou `/api/games/slug/{slug}` | Público | Busca jogo por ID ou slug |
| **Games** | `POST` / `PUT` / `DELETE` | `/api/games` \| `/api/games/{id}` | Admin | Cria, atualiza ou remove um jogo |
| **Reviews** | `GET` | `/api/reviews` | Público | Lista apenas análises publicadas (`published=true`) |
| **Reviews** | `GET` | `/api/reviews/{id}` | Público | Busca uma análise publicada por ID |
| **Reviews** | `GET` | `/api/reviews/game/{gameId}` | Público | Lista análises publicadas de um jogo específico |
| **Reviews** | `GET` | `/api/reviews/admin/all` | Reviewer / Admin | Lista todas as análises (incluindo rascunhos) |
| **Reviews** | `POST` / `PUT` / `DELETE` | `/api/reviews` \| `/api/reviews/{id}` | Reviewer / Admin | Cria, atualiza ou remove uma análise |
| **Lookups** | `GET` / `POST` / `PUT` / `DELETE` | `/api/publishers`, `/api/genres`, `/api/platforms`, `/api/play-environments` | GET Público / Escrita Admin | Gerencia entidades auxiliares (suportam `/{id}` e `/slug/{slug}`) |
| **Imagens** | `GET` | `/api/images/{id}` | Público | Renderiza a imagem diretamente com seu `Content-Type` |
| **Imagens** | `POST` / `DELETE` | `/api/images` \| `/api/images/{id}` | Reviewer / Admin | Faz upload (Base64) ou remove uma imagem |

### Exemplo de Requisição (`POST /api/games`)

```json
{
  "title": "The Legend of Zelda: Ocarina of Time",
  "releaseYear": 1998,
  "publisherId": 1,
  "genreIds":,
  "originalPlatformIds":,
  "coverImageUrl": "https://exemplo.com"
}
```
