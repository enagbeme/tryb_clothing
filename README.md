# TRYB Clothing

Spring Boot 3 application for an African streetwear brand, featuring product browsing, checkout, address management, and order history. Uses Thymeleaf for views, Spring Data JPA for persistence, and supports MySQL or H2 (dev) profiles.

## Features
- Home and Shop pages with Thymeleaf templates
- Product listing and detail views
- Address management for users
- Guest and registered checkout flow
- Order listing and confirmation pages
- Spring Security-configurable endpoints (placeholder config)

## Tech Stack
- Java 17, Spring Boot 3.5
- Spring Web, Thymeleaf, Spring Data JPA, Validation
- MySQL (default), H2 in-memory (dev)

## Run Locally
### Using Maven Wrapper
```bash
./mvnw.cmd spring-boot:run
```
The app runs on `http://localhost:8085`.

### Profiles
- `dev` profile uses H2 in-memory DB (enabled by default).
- To use MySQL, set the profile to `default` via env:
```bash
set SPRING_PROFILES_ACTIVE=default
./mvnw.cmd spring-boot:run
```

## Database Configuration
### H2 (Dev)
- Configured in `src/main/resources/application-dev.properties`
- H2 Console: `http://localhost:8085/h2-console`

### MySQL (Default)
Define environment variables before running:
```bash
set DB_USERNAME=<your_mysql_username>
set DB_PASSWORD=<your_mysql_password>
```
Properties are in `src/main/resources/application.properties` and resolve env variables:
- `spring.datasource.username=${DB_USERNAME:root}`
- `spring.datasource.password=${DB_PASSWORD:}`

## Useful Endpoints
- `/` or `/home` – Home page (`src/main/java/com/enagbem/tryb_clothing/controller/HomeController.java`)
- `/shop` – Shop page with product grid
- `/products` – Product list and management
- `/orders` – User orders
- `/addresses` – Address management
- `/h2-console` – H2 console (dev profile)

## Build
```bash
./mvnw.cmd clean package
```
Produces a JAR in `target/`.

## Notes
- Avoid committing secrets; use environment variables for credentials.
- Default port is `8085` (configurable in `application.properties`).
