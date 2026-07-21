# Task Management API

A sample REST API built with **Java** and **Spring Boot**, created as a work sample
demonstrating backend/API development skills: RESTful service design, CRUD operations
against a relational database, input validation, centralized error handling, and
JUnit/Mockito unit and integration testing.

## Why this project

This mirrors the kind of work described in my professional experience:
- Building REST API services in Java with Spring Boot and the Spring Application
  Framework
- Implementing CRUD operations against a relational database (Postgres/Oracle in
  production; H2 in-memory here for easy local demo)
- Writing JUnit tests aimed at high code coverage
- Using DevOps tooling (Jenkins pipeline and SonarQube stage included as a sample
  `Jenkinsfile`) and Postman for API testing (`postman_collection.json` included)

## Tech stack

- Java 17
- Spring Boot 3.3 (Web, Data JPA, Validation)
- H2 (in-memory, default) / PostgreSQL (production-style option, pre-wired)
- JUnit 5 + Mockito + Spring's MockMvc
- Maven
- JaCoCo for coverage reporting

## Project structure

```
src/main/java/com/josefino/taskapi
├── TaskApiApplication.java
├── controller/TaskController.java      # REST endpoints
├── service/TaskService.java            # Business logic interface
├── service/TaskServiceImpl.java
├── repository/TaskRepository.java      # Spring Data JPA repository
├── model/Task.java, TaskStatus.java    # JPA entity + enum
├── dto/TaskRequest.java, TaskResponse.java
└── exception/                          # Custom exception + global handler

src/test/java/com/josefino/taskapi
├── service/TaskServiceImplTest.java    # Unit tests (Mockito)
└── controller/TaskControllerTest.java  # Slice tests (MockMvc)
```

## Running it

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. An H2 console is available at
`http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:taskdb`, user: `sa`,
no password) for inspecting data during a demo.

To point it at PostgreSQL instead, edit `src/main/resources/application.properties`
as documented inline.

## Running the tests

```bash
mvn test
```

This runs both the service-layer unit tests (Mockito) and the controller slice
tests (MockMvc), then generates a JaCoCo coverage report at
`target/site/jacoco/index.html`.

## API endpoints

| Method | Endpoint                              | Description                     |
|--------|----------------------------------------|----------------------------------|
| POST   | `/api/v1/tasks`                       | Create a task                   |
| GET    | `/api/v1/tasks`                       | List all tasks                  |
| GET    | `/api/v1/tasks?status=TODO`           | List tasks filtered by status   |
| GET    | `/api/v1/tasks/{id}`                  | Get a single task                |
| PUT    | `/api/v1/tasks/{id}`                  | Update a task                    |
| DELETE | `/api/v1/tasks/{id}`                  | Delete a task                    |

### Sample create request

```json
POST /api/v1/tasks
{
  "title": "Write report",
  "description": "Quarterly report",
  "status": "TODO",
  "dueDate": "2026-08-01",
  "priority": 2
}
```

Validation errors (e.g. blank title, past due date, priority outside 1-5) return
`400 Bad Request` with a field-level error map. Requests for a task that doesn't
exist return `404 Not Found`.

A ready-to-import Postman collection (`postman_collection.json`) is included for
manual API testing, and a sample `Jenkinsfile` shows how this would fit into a
CI pipeline with a SonarQube quality gate.

## Possible extensions

- Add pagination/sorting to `GET /api/v1/tasks`
- Add Spring Security (JWT) for authenticated access
- Containerize with Docker and add a `docker-compose.yml` for Postgres
