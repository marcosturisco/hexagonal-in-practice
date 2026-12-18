# Hexagonal in Practice

![CI](https://github.com/marcosturisco/hexagonal-in-practice/actions/workflows/ci.yml/badge.svg)

A small zoo API built with **Hexagonal Architecture (Ports and Adapters)** and **Domain-Driven Design**, using Java 17 and Spring Boot 3.

It is the companion project of the LinkedIn series **"Hexagonal in Practice"**: every post explains one idea with real code from this repository.

## The idea in one picture

```mermaid
flowchart LR
    subgraph Inbound adapters
        REST[REST API]
        GQL[GraphQL]
        BDD[Cucumber tests]
    end
    subgraph Application
        IN((Inbound ports<br/>use cases))
        SVC[AnimalService]
        OUT((Outbound ports))
        subgraph Domain
            ANIMAL[Animal]
        end
    end
    subgraph Outbound adapters
        DB[(JPA: H2 / MySQL)]
        AI[Species classifier:<br/>local or OpenAI]
        REP[Jasper report:<br/>PDF / Excel]
    end
    REST --> IN
    GQL --> IN
    BDD --> IN
    IN --> SVC
    SVC --> ANIMAL
    SVC --> OUT
    OUT --> DB
    OUT --> AI
    OUT --> REP
```

- **Domain** (`domain`): the `Animal` and its rules. No Spring, no JPA, no HTTP.
- **Application** (`application`): the use cases (inbound ports), what the application needs from the outside world (outbound ports) and `AnimalService`, which implements the use cases.
- **Adapters** (`adapter`): REST and GraphQL on the way in; database, species classifier and reports on the way out. Adapters depend on ports, never on each other.
- **Config** (`config`): the only place that plugs adapters into ports.

```
src/main/java/com/turisco/learning
├── domain
│   ├── model           Animal, AnimalStatus
│   └── exception       InvalidAnimalException, AnimalNotFoundException
├── application
│   ├── port/in         RegisterAnimalUseCase, FindAnimalsUseCase, ...
│   ├── port/out        AnimalRepositoryPort, SpeciesClassifierPort, AnimalReportPort
│   ├── model           PageResult, ReportFormat
│   └── service         AnimalService
├── adapter
│   ├── in/rest         AnimalController, request/response models, error handling
│   ├── in/graphql      AnimalGraphQLController
│   ├── out/persistence JPA entity and repository adapter
│   ├── out/classifier  LocalSpeciesClassifier, OpenAiSpeciesClassifier
│   └── out/report      JasperReports adapter
└── config              ApplicationConfig, SecurityConfig, OpenApiConfig
```

## Run it in 2 minutes

You only need **Java 17 or newer** and **Maven**. No database, Docker or API key is required: the app uses an in-memory H2 database and a local species classifier.

```bash
git clone https://github.com/marcosturisco/hexagonal-in-practice.git
cd hexagonal-in-practice
mvn spring-boot:run
```

In IntelliJ IDEA, open the folder and run the `App` class.

When you see `Started App`, the API is ready at `http://localhost:8080`.

| What | Where |
| --- | --- |
| Swagger UI (try the endpoints) | http://localhost:8080/swagger-ui.html |
| GraphiQL (try GraphQL) | http://localhost:8080/graphiql |
| Health check | http://localhost:8080/actuator/health |

### Demo users (local only)

| User | Password | Can do |
| --- | --- | --- |
| `user` | `user` | read animals |
| `admin` | `admin` | everything |

In Swagger UI, click **Authorize** and type one of them. Change them with the `APP_USER`, `APP_USER_PASSWORD`, `APP_ADMIN` and `APP_ADMIN_PASSWORD` environment variables.

## Try it with curl

```bash
# Register an animal (admin)
curl -u admin:admin -X POST http://localhost:8080/zoo \
  -H "Content-Type: application/json" \
  -d '{"name": "Lion", "species": "Panthera leo", "age": 10}'

# Let the classifier fill the species
curl -u admin:admin -X POST http://localhost:8080/zoo \
  -H "Content-Type: application/json" \
  -d '{"name": "Tiger", "age": 4, "classifySpecies": true}'

# List animals, page by page (user)
curl -u user:user "http://localhost:8080/zoo?page=0&size=10"

# Get, activate and remove one animal
curl -u user:user http://localhost:8080/zoo/1
curl -u admin:admin -X PATCH http://localhost:8080/zoo/1/activate
curl -u admin:admin -X DELETE http://localhost:8080/zoo/1

# Download the report (PDF or EXCEL)
curl -u admin:admin "http://localhost:8080/zoo/report?format=PDF" -o animals.pdf
```

### Endpoints

| Method | Path | Role | Description |
| --- | --- | --- | --- |
| GET | `/zoo/all` | USER | All animals |
| GET | `/zoo?page=&size=` | USER | Animals page by page, with HATEOAS links |
| GET | `/zoo/{id}` | USER | One animal (404 if it does not exist) |
| POST | `/zoo` | ADMIN | Register an animal |
| PATCH | `/zoo/{id}/activate` | ADMIN | Activate an animal |
| PATCH | `/zoo/{id}/deactivate` | ADMIN | Deactivate an animal |
| DELETE | `/zoo/{id}` | ADMIN | Remove an animal |
| GET | `/zoo/report?format=PDF\|EXCEL` | ADMIN | Download a report |

### GraphQL example

```graphql
mutation {
  createAnimal(name: "Zebra", age: 3, classifySpecies: true) { id name species status }
}

query {
  animals { id name species age status }
}
```

## Domain rules

- Name and species are required.
- Age cannot be negative (a newborn, age 0, is valid).
- Every new animal starts as `INACTIVE`.

The same rules are checked by the domain and covered by tests, so the REST API, GraphQL and the database always agree.

## Tests

```bash
mvn test
```

- `AnimalTest`: domain rules, plain JUnit, no Spring.
- `AnimalServiceTest`: use cases with an in-memory repository plugged into the same port the database uses.
- `AnimalControllerTest`: the REST API end to end, with security and error handling.
- `CucumberSuiteTest`: behavior scenarios in `src/test/resources/features/zoo.feature`.

## Optional: classify species with OpenAI

Set your key before starting the app. Without it, the local classifier is used.

```bash
export OPENAI_API_KEY=sk-...        # Windows: set OPENAI_API_KEY=sk-...
mvn spring-boot:run
```

## Optional: run with Docker and MySQL

```bash
cp .env.example .env    # then edit the passwords in .env
docker compose up --build
```

## License

MIT. Use it, change it and share it.

---

Made by [Marcos Turisco](https://www.linkedin.com/in/marcosturisco), Solutions Architect.
