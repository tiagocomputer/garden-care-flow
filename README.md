# 🌱 Garden Care Flow

Sistema para cuidar de hortas passo a passo: preparo do solo, cadastro e
acompanhamento de plantas, regas, lembretes e registro de pragas — com **app
híbrido (Android/iOS)** e **versão web**, sobre uma **API REST** única.

## Arquitetura

```
                 ┌──────────────────┐
   Web (Next.js) │                  │  Mobile (Expo / React Native)
        ┌────────┤  @garden/types   ├────────┐
        │        │  @garden/api-... │        │
        ▼        └──────────────────┘        ▼
   ┌─────────────────────────────────────────────┐
   │            API REST — Spring Boot            │
   │  Auth JWT · domínio · jobs de lembrete · FCM │
   └───────────────────────┬─────────────────────┘
                           ▼
                    PostgreSQL (Flyway)
```

### Stack e por quê

| Camada | Escolha | Motivo |
| --- | --- | --- |
| **Mobile** | React Native + **Expo (Expo Router)** | Um só código para Android/iOS **e** web; push (FCM/APNs) abstraído; compartilha tipos/validação com o resto via TypeScript. |
| **Web** | **Next.js 14** (App Router) | SSR/SEO para páginas públicas (catálogo, dicas) e reuso de lógica TS. |
| **Backend** | **Spring Boot 3 + Java 21** | Domínio do solicitante; Spring Security + JWT; ecossistema maduro. REST em vez de GraphQL — domínio simples. |
| **Banco** | **PostgreSQL** | Relacionamentos fortes (User → Garden → Plant → Logs). Campos flexíveis em colunas de texto/`jsonb`. |
| **Migrations** | **Flyway** | Versionamento de schema + seed de espécies. |
| **Lembretes** | `@Scheduled` + abstração de push | Job varre lembretes vencidos e dispara (FCM). Evolui para fila com atraso (Redisson) em escala. |
| **Monorepo** | **pnpm + Turborepo** | Compartilha `@garden/types` e `@garden/api-client` entre web e mobile. |

## Estrutura do repositório

```
garden-care-flow/
├─ apps/
│  ├─ api/      → API Spring Boot (Java 21, Maven)
│  ├─ web/      → App web (Next.js 14)
│  └─ mobile/   → App híbrido (Expo / React Native)
├─ packages/
│  ├─ types/        → Tipos TS compartilhados (espelham os DTOs)
│  └─ api-client/   → Cliente HTTP tipado (web + mobile)
├─ docker-compose.yml → PostgreSQL local
└─ .env.example
```

## Como rodar

Pré-requisitos: **JDK 21**, **Maven**, **Node 20+**, **pnpm**, **Docker**.

### 1. Banco de dados
```bash
docker compose up -d        # sobe o PostgreSQL em localhost:5432
```

### 2. API (porta 8080)
```bash
cd apps/api
mvn spring-boot:run         # roda as migrations Flyway (schema + seed de espécies)
# Swagger UI: http://localhost:8080/swagger-ui.html
mvn test                    # testes unitários + integração (H2)
```

### 3. Dependências JS
```bash
pnpm install                # na raiz do monorepo
```

### 4. Web (porta 3000)
```bash
cd apps/web
NEXT_PUBLIC_API_URL=http://localhost:8080 pnpm dev
```

### 5. Mobile (Expo)
```bash
cd apps/mobile
EXPO_PUBLIC_API_URL=http://localhost:8080 pnpm start
# Emulador Android: use http://10.0.2.2:8080 como API
```

## Domínio

- **User** — conta, timezone, idioma.
- **Garden** — horta do usuário (vaso, canteiro, estufa).
- **PlantSpecies** — catálogo (solo ideal, pH, regas/semana, tempos de germinação/colheita, dicas).
- **PlantInstance** — planta concreta; datas previstas de germinação/colheita/transplante **calculadas** a partir da espécie e da data de plantio.
- **WateringSchedule / WateringLog** — agenda e registros de rega (idempotentes via `clientId`).
- **Reminder** — lembretes (rega, adubação, transplante, colheita, inspeção); recorrência simples; despacho por job.
- **Note / PestIssue** — anotações e ocorrências de pragas.
- **DeviceToken** — token de push por dispositivo (FCM/Expo).

## Endpoints principais (prefixo `/v1`)

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/auth/register`, `/auth/login`, `/auth/refresh` | Autenticação JWT |
| `GET/POST/PATCH` | `/gardens` | Hortas |
| `GET` | `/plant-species`, `/plant-species/{id}` | Catálogo |
| `GET` | `/plant-species/{id}/soil-preparation` | Preparo de solo |
| `GET/POST/PATCH` | `/plants`, `/plants/{id}` | Plantas do usuário |
| `GET/POST` | `/plants/{id}/waterings` | Regas |
| `GET/POST` | `/plants/{id}/notes`, `/plants/{id}/pest-issues` | Cuidados |
| `GET` / `POST` | `/reminders`, `/reminders/{id}/complete` | Lembretes |
| `POST` | `/notifications/device-tokens` | Registro de push |

## Decisões e boas práticas já incorporadas

- **Datas calculadas** no cadastro da planta (germinação/colheita/transplante).
- **Rega idempotente** (`clientId`) — retries offline não duplicam registros.
- **Autorização por dono** — toda query é escopada pelo usuário autenticado.
- **UTC no banco** + timezone do usuário aplicado na borda.
- **Tipos compartilhados** entre os dois front-ends (uma fonte de verdade).

## Roadmap (próximos passos sugeridos)

- Integração real com **FCM** (firebase-admin) no `PushNotificationSender`.
- **Clima**: suspender lembrete de rega quando houver previsão de chuva.
- **Fotos** de pragas/anotações via **S3 + URL pré-assinada** (entidade `Photo` polimórfica).
- **Sync offline** com outbox no app.
- Reconhecimento de planta/praga por foto (Plant.id ou similar).
- Gamificação (streaks de rega) e fluxo de LGPD (exportar/excluir conta).
