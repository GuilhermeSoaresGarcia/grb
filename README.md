# Game Review Backend (`grb`)

API RESTful desenvolvida em **Java 25** e **Spring Boot 4.2.0** para gerenciamento e publicação de análises (reviews) de jogos, plataformas originais, ambientes de execução (hardware original, emuladores, recompilações/ports) e imagens.

O projeto foi arquitetado para rodar integralmente em **infraestrutura gratuita (Free Tier)** com arquitetura desacoplada entre banco de dados, autenticação, backend e frontend.

---

## 🛠️ Planejamento, Ferramentas e Stack Tecnológica

O desenvolvimento foi conduzido de forma iterativa com auxílio de ferramentas de IA sob supervisão humana, utilizando regras de arquitetura definidas em `AGENTS.md` e acompanhamento de marcos em `PROGRESS.md`.

### Desenvolvimento & Qualidade
* **Linguagem & Framework:** Java 25 (Eclipse Temurin gerenciado via **SDKMAN!**) e **Spring Boot 4.2.0** (inicializado via **Spring Initializr**).
* **Assistência por IA:** **VS Code** integrado com a extensão agêntica **Cline** conectada à API gratuita do **Google AI Studio (Gemini)** para geração de código, refatorações e testes automatizados.
* **Testes & Documentação:**
  * **JUnit 5 + MockMvc (`@SpringBootTest`):** Suíte de testes de integração automatizados (`ApiIntegrationTest`).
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
├── src/
│   ├── main/
│   │   ├── java/com/gamesreview/grb/
│   │   │   ├── config/         # Segurança (OAuth2 Resource Server, CORS, JWT Dev) e OpenAPI
│   │   │   ├── controller/     # Endpoints REST (/api/games, /api/reviews, etc.)
│   │   │   ├── dto/            # Java Records para entrada (Request) e saída (Response)
│   │   │   ├── entity/         # Entidades JPA e relacionamentos
│   │   │   ├── exception/      # Tratamento global de erros (@RestControllerAdvice)
│   │   │   ├── repository/     # Interfaces Spring Data JPA
│   │   │   └── service/        # Regras de negócio e geração automática de slugs
│   │   └── resources/
│   │       ├── application.properties       # Configurações globais e perfil ativo padrão
│   │       ├── application-dev.properties   # Perfil local (H2 em memória + Swagger ativo)
│   │       └── application-prod.properties  # Perfil produção (Supabase + variáveis de ambiente)
│   └── test/                   # Testes automatizados de integração
├── AGENTS.md                   # Diretrizes e padrões do projeto para agentes de IA
├── Dockerfile                  # Build multi-stage com Java 25 para deploy em nuvem
├── PROGRESS.md                 # Histórico e checklist de evolução do projeto
└── pom.xml                     # Dependências Maven
```

### Modelo de Domínio
* **`Game`:** Jogo cadastrado, vinculado a uma **`Publisher`** (`@ManyToOne`), múltiplos **`Genre`** (`@ManyToMany`) e múltiplas **`Platform`** originais (`@ManyToMany`).
* **`Review`:** Análise vinculada a um **`Game`** (`@ManyToOne`), com nota (`1` a `10`), status de publicação (`published`) e vínculo opcional com um **`PlayEnvironment`** (`playedIn`) — ideal para registrar se o jogo foi zerado no hardware original, emulador ou projeto de recompilação (com suporte a link externo).
* **`ReviewImage`:** Armazenamento de imagens em Base64 (`review_images`) servidas como bytes binários com cabeçalho `Content-Type` adequado.

---

## ⚙️ Configuração e Execução

### Pré-requisitos
* **Java 25 JDK** instalado (recomendado via SDKMAN: `sdk install java 25.0.2-tem`).
* Maven Wrapper incluído no repositório (`./mvnw`).

### 1. Ambiente de Desenvolvimento (`dev`)
Por padrão, a aplicação inicia no perfil `dev` utilizando banco **H2 em memória** (`create-drop`), **Swagger UI habilitado**, **semeador automático de dados de desenvolvimento** (`DevDataSeeder` configurável via `app.seed.enabled=true`) e um decodificador JWT local para facilitar testes offline.

```bash
# Executar a aplicação localmente
./mvnw spring-boot:run

# Executar a suíte de testes automatizados
./mvnw test
```

* **API Base URL:** `http://localhost:8080`
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`
* **Console H2:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:grbdb`, Usuário: `sa`, Senha: *em branco*)
* **Autenticação em `dev`:** Utilize o cabeçalho `Authorization: Bearer dev-admin` para testar rotas administrativas (`POST`, `PUT`, `DELETE`).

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
* **Rotas Públicas (sem autenticação):** Todas as requisições `GET` (exceto `/api/reviews/admin/all`) e `/actuator/health`.
* **Rotas Administrativas (`Authorization: Bearer <TOKEN>`):** Todas as requisições `POST`, `PUT`, `DELETE` e `GET /api/reviews/admin/all`. O token JWT deve pertencer ao usuário cujo e-mail corresponda à variável `ADMIN_EMAIL`.

### Principais Rotas

| Recurso | Método | Endpoint | Acesso | Descrição |
| :--- | :--- | :--- | :--- | :--- |
| **API Root** | `GET` | `/api` ou `/api/` | Público | Discovery root com metadados e mapa de endpoints públicos |

| **Health** | `GET` | `/actuator/health` | Público | Verifica status da API e conexão com o banco |
| **Games** | `GET` | `/api/games` | Público | Lista todos os jogos |
| **Games** | `GET` | `/api/games/{id}` ou `/api/games/slug/{slug}` | Público | Busca jogo por ID ou slug |
| **Games** | `POST` / `PUT` / `DELETE` | `/api/games` \| `/api/games/{id}` | Admin | Cria, atualiza ou remove um jogo |
| **Reviews** | `GET` | `/api/reviews` | Público | Lista apenas análises publicadas (`published=true`) |
| **Reviews** | `GET` | `/api/reviews/{id}` | Público | Busca uma análise publicada por ID |
| **Reviews** | `GET` | `/api/reviews/game/{gameId}` | Público | Lista análises publicadas de um jogo específico |
| **Reviews** | `GET` | `/api/reviews/admin/all` | Admin | Lista todas as análises (incluindo rascunhos) |
| **Reviews** | `POST` / `PUT` / `DELETE` | `/api/reviews` \| `/api/reviews/{id}` | Admin | Cria, atualiza ou remove uma análise |
| **Lookups** | `GET` / `POST` / `PUT` / `DELETE` | `/api/publishers`, `/api/genres`, `/api/platforms`, `/api/play-environments` | GET Público / Escrita Admin | Gerencia entidades auxiliares (suportam `/{id}` e `/slug/{slug}`) |
| **Imagens** | `GET` | `/api/images/{id}` | Público | Renderiza a imagem diretamente com seu `Content-Type` |
| **Imagens** | `POST` / `DELETE` | `/api/images` \| `/api/images/{id}` | Admin | Faz upload (Base64) ou remove uma imagem |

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
