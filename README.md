# Hotel API

RESTful API for hotel management built with Spring Boot.

## Stack

- Java 21
- Maven
- Spring Boot (Web, Validation, Data JPA)
- Liquibase
- H2
- Swagger/OpenAPI

## Run

```bash
mvn spring-boot:run
```

Application starts on port `8092`.

## Main endpoints

- `GET /property-view/hotels`
- `GET /property-view/hotels/{id}`
- `GET /property-view/search?city=minsk`
- `POST /property-view/hotels`
- `POST /property-view/hotels/{id}/amenities`
- `GET /property-view/histogram/{param}`

Swagger UI: `http://localhost:8092/swagger-ui.html`
