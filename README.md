# Library Loans API

Small Spring Boot REST API for demonstrating unit tests with JUnit 5 and API contract checks with Postman.

## Stack

- Java 25
- Spring Boot 4
- Spring MVC
- Spring Data JPA
- Hibernate ORM
- SQLite
- JUnit 5, Mockito, AssertJ

## Run

```bash
mvn spring-boot:run
```

The API runs at `http://localhost:8080`.

On startup, Spring runs the SQLite setup script at `src/main/resources/schema.sql`.
The default database file is `library.db`.

## Endpoints

```text
POST /api/books
GET  /api/books
GET  /api/books/{id}

POST /api/loans
GET  /api/loans/{id}
PUT  /api/loans/{id}
```

## Example Requests

Create a book:

```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "isbn": "9780132350884"
}
```

Create a loan:

```json
{
  "bookId": 1,
  "borrowerName": "Ana Mora",
  "loanDays": 14
}
```

Return a loan:

```text
PUT /api/loans/1
```

## Unit Tests

```bash
mvn test
```

The focused unit tests are:

- `BookServiceTest`
- `LoanServiceTest`
- `LateFeeCalculatorTest`
