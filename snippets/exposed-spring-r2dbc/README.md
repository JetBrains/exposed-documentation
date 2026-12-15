# Exposed Spring R2DBC

This Spring Boot 4-based project uses Exposed with R2DBC and Spring WebFlux for CRUD (Create, Read, Update, Delete)
operations. It uses the `exposed-spring-boot4-starter-r2dbc` starter and an H2 in-memory database.

* [`UserEntity.kt`](src/main/kotlin/UserEntity.kt) and
  [`MessageEntity.kt`](src/main/kotlin/MessageEntity.kt) describe the database schema,
  in which each message references the user who wrote it.
* [`UserService.kt`](src/main/kotlin/UserService.kt) handles CRUD operations for
  users. This class determines transaction boundaries through `@Transactional` on `suspend` functions, fetches data
  using the Exposed R2DBC DSL, and handles domain objects. Creating a user along with their messages shows how all
  statements in a transaction are rolled back if one of them fails, which happens when two of the messages have the
  same text.
* [`MessageService.kt`](src/main/kotlin/MessageService.kt) handles CRUD operations for
  messages in the same way, including queries that join both tables.
* [`UserController.kt`](src/main/kotlin/UserController.kt) and
  [`MessageController.kt`](src/main/kotlin/MessageController.kt) define `suspend`
  WebFlux endpoints that call `UserService` and `MessageService` to process requests.
* [`ControllerExceptionHandler.kt`](src/main/kotlin/ControllerExceptionHandler.kt)
  responds with a conflict status when a request violates a database constraint.
* [`application.yml`](src/main/resources/application.yml) configures the R2DBC connection and sets
  `spring.exposed.generate-ddl`, so that the database schema is initialized when the application is run.
* [`Application.kt`](src/main/kotlin/Application.kt) starts the application and
  defines a custom database configuration bean, which replaces the default one provided by the Exposed starter's
  `ExposedReactiveAutoConfiguration`. The custom configuration sets a logger, so that every executed SQL statement is
  shown in the application's output. This could have similarly been done by setting `spring.exposed.show-sql`.

## Run

To run this sample, execute the following command in this project's directory:

```bash
./gradlew bootRun
```

Then, test the endpoints by sending requests from the [`requests.http`](requests.http) file.

## Test

* [`ApplicationTest.kt`](src/test/kotlin/ApplicationTest.kt) is a base class of all
  tests, which starts the application on a random port.
* [`UserControllerTest.kt`](src/test/kotlin/UserControllerTest.kt) and
  [`MessageControllerTest.kt`](src/test/kotlin/MessageControllerTest.kt) call all the
  user and message endpoints over HTTP.
* [`DatabaseConfigTest.kt`](src/test/kotlin/DatabaseConfigTest.kt) checks that the
  custom database configuration is used by Exposed, by reading the logged SQL statements.

To execute the tests, run the following command in this project's directory:

```bash
./gradlew test
```

## Build a native image

You can build the sample as a GraalVM native image. The Exposed starter registers the runtime hints that Exposed needs,
so the sample does not have to define any hints itself.

### Change how the schema is created

`spring.exposed.generate-ddl` finds the tables to create by scanning the classpath when the application starts, which
is not possible in a native image. If the property remains, no tables will be found and no schema will be generated.

1. Remove the `spring.exposed.generate-ddl` property from
   [`application.yml`](src/main/resources/application.yml).
2. Add a class that extends the starter's `DatabaseInitializer` and creates the schema by referring to the tables
   directly:

```kotlin
@Component
class SchemaInitializer(
    applicationContext: ApplicationContext,
    transactionManager: SpringReactiveTransactionManager,
) : DatabaseInitializer(applicationContext, emptyList(), TransactionalOperator.create(transactionManager)) {

    override suspend fun initializeSchema() {
        SchemaUtils.create(UserEntity, MessageEntity)
    }
}
```

`initializeSchema()` is invoked in a transaction when the application starts, before it accepts any requests.

### Build and run the image

Docker must be running to build the image, but GraalVM does not need to be installed.
To build the image, run the following command in this project's directory:

```bash
./gradlew bootBuildImage
```

This creates an image named `exposed-spring-r2dbc:0.0.1-SNAPSHOT`. To run it, use the following command:

```bash
docker run -p 8080:8080 exposed-spring-r2dbc:0.0.1-SNAPSHOT
```
