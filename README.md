# AI Expense Tracker

A Spring Boot REST API for tracking expenses. You can add an expense as normal JSON, or as one sentence
("Spent 450 on Swiggy dinner yesterday") that the AI layer turns into a validated, structured expense.
It also writes a short monthly summary of your spending.

**Stack:** Java 17, Spring Boot 3, Spring Data JPA/Hibernate, H2 (default) or MySQL, Jakarta Bean Validation,
springdoc Swagger UI, JUnit 5 and Mockito, Docker, GitHub Actions.

## How it works

```
Client -> ExpenseController -> ExpenseService -> AiAssistant (interface) -> ExpenseRepository -> DB
                                                   |-- RuleBasedAssistant   (default, no API key)
                                                   `-- AnthropicAssistant   (LLM, needs a key)
```

- **Adapter pattern:** the service only knows the `AiAssistant` interface. Providers are swapped with one
  property, `ai.provider` (`rules` or `anthropic`), so adding another provider needs no change to the service.
- **The model is never trusted.** `AnthropicAssistant` extracts the JSON from the reply, then validates it:
  amount range, a real date that is not in the future, an allowed category (unknown becomes `OTHER`). Invalid output
  is retried once, then the API returns HTTP 502 instead of saving bad data.
- **Resilience:** the HTTP client retries on timeouts, HTTP 429 and 5xx with increasing backoff. If the model is down,
  the monthly summary falls back to a template summary instead of failing.
- **Prompt-injection stance:** the prompt tells the model the user's text is data, and the output is validated anyway.
- **Errors:** a global handler returns RFC 7807 problem responses (400 validation, 404 not found, 502 AI failure).

## Run it

Needs Java 17 and Maven.

```bash
mvn spring-boot:run
```

Swagger UI: http://localhost:8080/swagger-ui.html

### With an LLM

```bash
export ANTHROPIC_API_KEY=your-key
export AI_PROVIDER=anthropic
# optional: export ANTHROPIC_MODEL=<model name>
mvn spring-boot:run
```

### With MySQL

```bash
export DB_USER=root DB_PASSWORD=yourpassword
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

### With Docker

```bash
docker build -t ai-expense-tracker .
docker run -p 8080:8080 ai-expense-tracker
```

## Try it

```bash
# natural language
curl -X POST localhost:8080/api/expenses/natural-language -H "Content-Type: application/json" \
  -d '{"text":"Spent 450 on Swiggy dinner yesterday"}'

# normal JSON
curl -X POST localhost:8080/api/expenses -H "Content-Type: application/json" \
  -d '{"description":"Metro card","amount":500,"category":"TRANSPORT","expenseDate":"2026-12-10"}'

# list (default: last 30 days) and monthly insights
curl "localhost:8080/api/expenses?from=2026-12-01&to=2026-12-31"
curl "localhost:8080/api/insights?month=2026-12"
```

| Method | Path | What it does |
|---|---|---|
| POST | `/api/expenses` | Create an expense |
| POST | `/api/expenses/natural-language` | Create from one sentence (AI) |
| GET | `/api/expenses?from=&to=` | List by date range |
| GET / PUT / DELETE | `/api/expenses/{id}` | Read, update, delete |
| GET | `/api/insights?month=yyyy-MM` | Totals per category and a summary (AI) |

## Tests

```bash
mvn verify
```

Unit tests cover the rule-based parser, validation of model output, the service layer (Mockito) and request
validation (MockMvc). One end-to-end test runs the full app against in-memory H2. None of them need an API key or
network access. GitHub Actions runs `mvn verify` on every push.

## Ideas to extend it

- Per-user accounts with JWT and role-based access.
- Monthly budgets with a warning when a category goes over.
- Receipt photos read by a vision model, with the same validation step.
- Caching insight summaries with Redis.
