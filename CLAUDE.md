# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Spring PetClinic is a canonical Spring Boot sample application demonstrating Spring MVC, Spring Data JPA, Thymeleaf templates, and various Spring ecosystem features. It models a pet clinic management system with owners, pets, vets, and visits.

Java 17 or later is required. The application runs on Java 17+.

## Build System

This project supports both Maven and Gradle. Most developers use Maven.

**Maven commands:**
```bash
# Run application (default H2 database)
./mvnw spring-boot:run

# Run with MySQL profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql

# Run with PostgreSQL profile
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres

# Run tests
./mvnw test

# Build (includes format validation, checkstyle, and tests)
./mvnw clean package

# Build container image
./mvnw spring-boot:build-image

# Compile CSS from SCSS (required after Bootstrap or SCSS changes)
./mvnw package -P css

# Format code
./mvnw spring-javaformat:apply

# Validate code format
./mvnw spring-javaformat:validate
```

**Gradle commands:**
```bash
# Run application
./gradlew bootRun

# Run tests
./gradlew test

# Build
./gradlew build

# Format code
./gradlew format

# Check code format
./gradlew checkFormat
```

## Testing

### Running Tests

The test suite includes unit tests, integration tests, and database-specific integration tests:

```bash
# Run all tests with Maven
./mvnw test

# Run all tests with Gradle
./gradlew test

# Run a specific test class
./mvnw test -Dtest=OwnerControllerTests

# Run a specific test method
./mvnw test -Dtest=OwnerControllerTests#testProcessFindFormSuccess
```

### Test Applications for Development

For fast feedback during development, use the test application main classes:

- `PetClinicIntegrationTests.main()` - Runs with H2 database and Spring Boot DevTools
- `MysqlTestApplication.main()` - Runs with MySQL via Testcontainers
- `PostgresIntegrationTests.main()` - Runs with PostgreSQL via Docker Compose

These can be run directly from your IDE as standard Java applications and provide the same environment as the integration tests.

## Architecture

### Package Structure

The codebase follows a feature-based package structure (package-by-feature, not package-by-layer):

```
org.springframework.samples.petclinic/
├── model/          # Base entity classes (BaseEntity, NamedEntity, Person)
├── owner/          # Owner domain (Owner, Pet, Visit, PetType + Controllers + Repositories)
├── vet/            # Vet domain (Vet, Specialty + Controllers + Repositories)
└── system/         # System-wide configuration (CacheConfiguration)
```

Each feature package contains the complete vertical slice: entities, repositories, controllers, validators, and formatters for that domain.

### Key Architectural Patterns

**Spring Data JPA Repositories:** Repositories extend `Repository<T, ID>` (not `JpaRepository`) with explicit query methods declared. Example: `OwnerRepository.findByLastNameStartingWith()`.

**Controller Design:** Controllers use Spring MVC with Thymeleaf views. They follow the pattern:
- Package-private visibility (no `public` modifier on controller classes)
- Constructor injection for dependencies
- `@InitBinder` for security (disallowing id field binding)
- `@ModelAttribute` methods for loading entities from path variables
- Redirect-after-POST pattern with `RedirectAttributes` for flash messages

**Entity Relationships:**
- Owner → Pets (one-to-many, cascade)
- Pet → PetType (many-to-one)
- Pet → Visits (one-to-many, cascade)
- Vet → Specialties (many-to-many)

**Caching:** JCache (JSR-107) with Caffeine as implementation. The "vets" cache is configured in `CacheConfiguration`. Repository method `VetRepository.findAll()` is cached via `@Cacheable("vets")`.

### Database Configuration

**Default (H2):** In-memory database, auto-populated from `src/main/resources/db/h2/data.sql`. The H2 console is accessible at `/h2-console` with JDBC URL printed at startup (`jdbc:h2:mem:<uuid>`).

**MySQL Profile:** Set `spring.profiles.active=mysql`. Database initialization from `db/mysql/` scripts. Use Docker: `docker compose up mysql` or `docker run -e MYSQL_USER=petclinic -e MYSQL_PASSWORD=petclinic -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=petclinic -p 3306:3306 mysql:9.5`

**PostgreSQL Profile:** Set `spring.profiles.active=postgres`. Database initialization from `db/postgres/` scripts. Use Docker: `docker compose up postgres` or `docker run -e POSTGRES_USER=petclinic -e POSTGRES_PASSWORD=petclinic -e POSTGRES_DB=petclinic -p 5432:5432 postgres:18.1`

### Frontend

**Thymeleaf Templates:** Located in `src/main/resources/templates/`. Layout fragments in `templates/fragments/`. Views organized by feature (owners/, vets/, pets/).

**Static Resources:** CSS, images in `src/main/resources/static/resources/`. Bootstrap 5.3.8 and Font Awesome 4.7.0 via WebJars.

**CSS Compilation:** The `petclinic.css` is generated from `src/main/scss/petclinic.scss` using libsass. After modifying SCSS or upgrading Bootstrap, recompile with `./mvnw package -P css` (Maven only, no Gradle profile exists).

### Code Quality

**Spring Java Format:** This project uses `spring-javaformat-maven-plugin` for consistent formatting (not standard Google/Oracle Java Style). Before committing, run `./mvnw spring-javaformat:apply` (Maven) or `./gradlew format` (Gradle).

**Checkstyle:** Enforces nohttp (no HTTP URLs), configured in `src/checkstyle/nohttp-checkstyle.xml`. Runs during validate phase.

**DCO (Developer Certificate of Origin):** All commits must include a `Signed-off-by` trailer. Use `git commit -s` to sign commits automatically.

## Common Development Tasks

### Adding a New Entity

1. Create entity class in appropriate feature package (owner/vet)
2. Extend `BaseEntity` or `NamedEntity` from model package
3. Add JPA annotations (`@Entity`, `@Table`)
4. Update database schema files in `src/main/resources/db/{h2,mysql,postgres}/schema.sql`
5. Add test data to corresponding `data.sql` files
6. Create repository interface extending `Repository<Entity, Integer>`
7. Create controller if web UI is needed

### Adding a New Controller Endpoint

1. Add method to existing controller or create new package-private controller class
2. Use `@GetMapping` or `@PostMapping` annotations
3. Return Thymeleaf view name (e.g., "owners/ownerDetails")
4. Create corresponding template in `src/main/resources/templates/`
5. Add controller tests in `src/test/java/.../owner/` or `src/test/java/.../vet/`
6. Use `@WebMvcTest(ControllerClass.class)` for controller unit tests

### Running with Different Databases

The profile switching mechanism uses Spring profiles defined in `application-{profile}.properties`:
- Default: H2 (in-memory)
- MySQL: `-Dspring-boot.run.profiles=mysql` or environment variable `SPRING_PROFILES_ACTIVE=mysql`
- PostgreSQL: `-Dspring-boot.run.profiles=postgres` or environment variable `SPRING_PROFILES_ACTIVE=postgres`

### Debugging

Enable detailed Spring logging by uncommenting in `application.properties`:
```properties
logging.level.org.springframework.web=DEBUG
logging.level.org.springframework.context.annotation=TRACE
```

Use test application main methods for fast restart cycles with DevTools hot reload.

## GraalVM Native Image Support

The project includes GraalVM Native Image support via `native-maven-plugin`. `PetClinicRuntimeHints` provides runtime hints for native compilation. Build native image: `./mvnw -Pnative native:compile`.
