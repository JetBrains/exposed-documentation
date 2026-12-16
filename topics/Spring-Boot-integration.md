[//]: # (title: Spring Boot integration)

<show-structure for="chapter,procedure" depth="2"/>
<var name="artifact_name" value="exposed-spring-boot4-starter"/>
<var name="artifact2_name" value="exposed-spring-boot-starter"/>
<tldr>

  **Required dependencies**: `org.jetbrains.exposed:%artifact_name%` or `org.jetbrains.exposed:%artifact2_name%`

  <include from="lib.topic" element-id="jdbc-supported"/>
  <include from="lib.topic" element-id="r2dbc-supported"/>

  **Code examples**: [`exposed-spring`](https://github.com/JetBrains/exposed-documentation/tree/main/snippets/exposed-spring/),[`exposed-spring-r2dbc`](https://github.com/JetBrains/exposed-documentation/tree/main/snippets/exposed-spring-r2dbc/)

</tldr>

Exposed provides Spring Boot 3 and Spring Boot 4 integration through the [Exposed Spring Boot starter](#add-dependencies).

The starter integrates Exposed with Spring Boot’s autoconfiguration model and transaction infrastructure. It registers
an Exposed-specific transaction manager and allows you to [configure Exposed](#configure-exposed) using standard Spring
Boot configuration properties.

It also contributes the required runtime hints for [GraalVM native image support](#graalvm-support), so you
can build native executables without additional configuration in most cases.

## Requirements

To use Exposed with Spring Boot, your project must meet the following requirements:

* Kotlin 2.1.x
* JDK 17 or newer

Spring Boot 3 and Spring Boot 4 both require JDK 17 or later. Ensure that your build tool (Gradle or Maven) and IDE target a compatible JDK version.

If you use Gradle, configure the JVM toolchain accordingly:

```kotlin
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}
```

## Add dependencies

### Spring Boot 4

To use Exposed with Spring Boot 4, add the `%artifact_name%` or `%artifact_name%-r2dbc` artifact to your build script:

<tabs group="connectivity">
  <tab id="jdbc-dependency" title="JDBC" group-key="jdbc">
    <include from="lib.topic" element-id="add-dependency"/>

This starter includes the latest version of Exposed and its custom [`SpringTransactionManager`](https://jetbrains.github.io/exposed-api-docs/spring7-transaction/org.jetbrains.exposed.v1.spring7.transaction/-spring-transaction-manager/index.html)
class from the `spring7-transaction` library along with the [Spring Boot Starter JDBC](http://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-jdbc).

  </tab>
  <tab id="r2dbc-dependency" title="R2DBC" group-key="r2dbc">
    <var name="artifact_name" value="exposed-spring-boot4-starter-r2dbc"/>
    <include from="lib.topic" element-id="add-dependency"/>

This starter includes the latest version of Exposed and its custom [`SpringReactiveTransactionManager`](https://jetbrains.github.io/exposed-api-docs/spring7-reactive-transaction/org.jetbrains.exposed.v1.spring7.reactive.transaction/-spring-reactive-transaction-manager/index.html)
class from the `spring7-reactive-transaction` library along with the [Spring Boot Starter R2DBC](https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-r2dbc).

  </tab>
</tabs>


### Spring Boot 3
<secondary-label ref="jdbc-only"/>

For applications using Spring Boot 3, use the `%artifact2_name%` artifact:

<var name="artifact_name" value="exposed-spring-boot-starter"/>
<include from="lib.topic" element-id="add-dependency"/>

> Support for Spring Boot 3 support will be removed in the next major Exposed release.
> 
{style="warning"}

## Configure a database connection {id="configure-db"}

The JDBC starter depends on [`spring-boot-starter-jdbc`](https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-jdbc),
and the R2DBC starter depends on [`spring-boot-starter-r2dbc`](https://mvnrepository.com/artifact/org.springframework.boot/spring-boot-starter-r2dbc).
This means that you can use [all standard Spring Boot data properties](https://docs.spring.io/spring-boot/appendix/application-properties/index.html#appendix.application-properties.data),
such as `spring.datasource.*` for JDBC or `spring.r2dbc.*` for R2DBC, to configure the database connection.

To configure a connection, add the required properties to your
<path>src/main/resources/application.properties</path> or <path>src/main/resources/application.yml</path> file.
The following example configures the connection for an H2 in-memory database:

<tabs group="connectivity">
  <tab id="jdbc-db-connection" title="JDBC" group-key="jdbc">

  ```generic
  spring.datasource.url=jdbc:h2:mem:testdb
  spring.datasource.driverClassName=org.h2.Driver
  spring.datasource.username=sa
  spring.datasource.password=password
  ```
  </tab>
  <tab id="r2dbc-db-connection" title="R2DBC" group-key="r2dbc">

```yaml
```
{src="exposed-spring-r2dbc/src/main/resources/application.yml" include-lines="1,4-7"}

The R2DBC driver for your database must also be on the classpath. For H2, add the `io.r2dbc:r2dbc-h2` dependency.

  </tab>
</tabs>


## Configure Exposed {id="configure-exposed"}

To integrate Exposed with Spring’s transaction infrastructure, you need to do the following:

1. [Enable Exposed auto-configuration](#auto-config).
2. Optionally, [customize Exposed's default behavior](#custom-config) by registering a database configuration bean.

### Enable Exposed auto-configuration {id="auto-config"}

To ensure that Exposed’s transaction manager is used with JDBC, you need to first enable it and disable Spring Boot’s
default `DataSourceTransactionManagerAutoConfiguration`. You can apply the autoconfiguration directly to the class
annotated with `@SpringBootApplication`.

The R2DBC starter applies its autoconfiguration automatically, so no additional annotations are required:

<tabs group="connectivity">
  <tab id="jdbc-auto-config" title="JDBC" group-key="jdbc">

```kotlin
```
{src="exposed-spring/src/main/kotlin/com/example/exposedspring/ExposedSpringApplication.kt" include-symbol="ExposedSpringApplication,main"}

  </tab>
  <tab id="r2dbc-auto-config" title="R2DBC" group-key="r2dbc">

```kotlin
```
{src="exposed-spring-r2dbc/src/main/kotlin/Application.kt" include-symbol="Application,main"}

In addition to registering a [`SpringReactiveTransactionManager`](https://jetbrains.github.io/exposed-api-docs/spring7-reactive-transaction/org.jetbrains.exposed.v1.spring7.reactive.transaction/-spring-reactive-transaction-manager/index.html)
bean, [`ExposedReactiveAutoConfiguration`](https://jetbrains.github.io/exposed-api-docs/exposed-spring-boot4-starter-r2dbc/org.jetbrains.exposed.v1.spring.boot4.r2dbc.autoconfigure/-exposed-reactive-auto-configuration/index.html)
applies [`@EnableExposedReactiveTransactionManagement`](https://jetbrains.github.io/exposed-api-docs/spring7-reactive-transaction/org.jetbrains.exposed.v1.spring7.reactive.transaction/-enable-exposed-reactive-transaction-management/index.html),
so that suspend functions annotated with `@Transactional` can access the current Exposed transaction.

  </tab>
</tabs>

> For additional options for excluding autoconfiguration classes, see the [official Spring Boot documentation](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html#using.auto-configuration.disabling-specific).
> 
{style="tip"}

### Customize Exposed behavior {id="custom-config"}

To customize the default Exposed behavior, register a database configuration bean. For JDBC, register a
[`DatabaseConfig`](https://jetbrains.github.io/exposed-api-docs/exposed-spring-boot4-starter/org.jetbrains.exposed.v1.spring.boot4.autoconfigure/-exposed-auto-configuration/database-config.html)
bean. For R2DBC, register an [`R2dbcDatabaseConfig.Builder`](https://jetbrains.github.io/exposed-api-docs/exposed-spring-boot4-starter-r2dbc/org.jetbrains.exposed.v1.spring.boot4.r2dbc.autoconfigure/-exposed-reactive-auto-configuration/database-config.html)
bean:

<tabs group="connectivity">
  <tab id="jdbc-custom-config" title="JDBC" group-key="jdbc">

```kotlin
@Configuration
@ImportAutoConfiguration(
    value = [ExposedAutoConfiguration::class],
    exclude = [DataSourceTransactionManagerAutoConfiguration::class]
)
class ExposedConfig {
    @Bean
    fun databaseConfig() = DatabaseConfig {
        useNestedTransactions = true
    }
}
```

  </tab>
  <tab id="r2dbc-custom-config" title="R2DBC" group-key="r2dbc">

```kotlin
@Configuration
class ExposedConfig {
    @Bean
    fun databaseConfig(connectionDetails: R2dbcConnectionDetails) = R2dbcDatabaseConfig {
        useNestedTransactions = true
        connectionFactoryOptions {
            from(connectionDetails.connectionFactoryOptions)
        }
    }
}
```

Unlike the default configuration, a custom `R2dbcDatabaseConfig.Builder` does not automatically use the connection
options from the `spring.r2dbc.url` property. Copy them from Spring's `R2dbcConnectionDetails`, as shown above, or set
the URL explicitly with `setUrl()`. This makes sure that Exposed detects the same database as Spring's `ConnectionFactory`.

  </tab>
</tabs>

> `ExposedAutoConfiguration` and `ExposedReactiveAutoConfiguration` register `@EnableTransactionManagement` with
> default attribute values. In particular:
> ```generic
> mode = AdviceMode.PROXY
> proxyTargetClass = false
> ```
> If you need different proxy settings (for example, class-based proxies), declare a separate `@EnableTransactionManagement`
> annotation on your main configuration class or configure the `spring.aop.proxy-target-class` property in your 
> <path>application.properties</path> file.
>
{style="note"}

#### Settings ignored by `@Transactional` {id="transaction-block-settings"}

Some `DatabaseConfig` settings are only honored by Exposed's own [`transaction {}`](Transactions.md) block. If an
operation is managed by Spring's `@Transactional` instead, these settings have no effect.

For example, this applies to the settings that control how Exposed
[retries a failed transaction](Transactions.md#maxattempts):

* `defaultMaxAttempts`
* `defaultMinRetryDelay`
* `defaultMaxRetryDelay`

A method annotated with `@Transactional` is invoked only once, and any exception is thrown without the operation being
retried. To retry such an operation, use one of the following options:

* Wrap the operation in a `transaction {}` block instead of using `@Transactional`.
* Use the native retry options provided by Spring, such as the
  [`@Retryable`](https://docs.spring.io/spring-framework/reference/core/resilience.html) annotation in Spring
  Framework 7, or the [Spring Retry](https://github.com/spring-projects/spring-retry) library for earlier versions.

The same applies to the `defaultIsolationLevel` setting, which is ignored for operations managed by `@Transactional`,
even if you set it in a custom `DatabaseConfig` bean. In this case, the database's default isolation level is used.

If you are not using Exposed-managed transactions, set the isolation level with the `isolation` attribute of the
annotation instead:

```kotlin
@Transactional(isolation = Isolation.REPEATABLE_READ)
fun doSomething() {
    // ...
}
```


### Enable automatic schema creation

To generate database schemas from Exposed table definitions at startup, set the `spring.exposed.generate-ddl`
property in your <path>application.properties</path> file:

```none
spring.exposed.generate-ddl=true
```

When enabled, the starter detects all classes extending `org.jetbrains.exposed.v1.core.Table` and creates the schema
during application startup.

### Exclude packages

To exclude specific packages from automatic schema generation, use the `spring.exposed.excluded-packages` property
in your <path>application.properties</path> file:

```none
spring.exposed.excluded-packages=com.example.models.ignore,com.example.utils
```

This is useful for shared modules or tables managed outside the application lifecycle.

### Enable SQL logging

To log SQL statements executed by Exposed, enable the `spring.exposed.show-sql` property in your
<path>application.properties</path> file:

```none
spring.exposed.show-sql=true
```

This replaces the need to manually call `addLogger()` inside transactions and integrates with Spring Boot's
logging system.

## Manage transactions

The Exposed Spring Boot starter integrates directly with Spring’s declarative transaction model.

### Use `@Transactional` {id="transactional"}

By annotating a service class or method with Spring’s [`@Transactional`](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html),
Spring opens and closes the transaction for you.
Inside the method, you can freely use Exposed DSL or DAO APIs without wrapping your code in `transaction {}` or
`suspendTransaction {}` blocks:

<tabs group="connectivity">
  <tab id="jdbc-transactional" title="JDBC" group-key="jdbc">

```kotlin
@Transactional
class MessageService {
    fun findMessageById(id: MessageId): Message? {
        return MessageEntity.selectAll().where { MessageEntity.id eq id.value }.firstOrNull()?.let {
            Message(
                id = MessageId(it[MessageEntity.id].value),
                text = it[MessageEntity.text]
            )
        }
    }
}
```

  </tab>
  <tab id="r2dbc-transactional" title="R2DBC" group-key="r2dbc">

```kotlin
```
{src="exposed-spring-r2dbc/src/main/kotlin/MessageService.kt" include-symbol="MessageService"}

With R2DBC, declare the transactional methods as `suspend` functions and call them from a coroutine, for example,
from a `suspend` handler function of a Spring WebFlux controller:

```kotlin
```
{src="exposed-spring-r2dbc/src/main/kotlin/MessageController.kt" include-symbol="MessageController"}

  </tab>
</tabs>

Spring opens the transaction before invoking the method and commits or rolls it back when the method completes.

### Use `TransactionalOperator` {id="transactional-operator"}

With R2DBC, Spring can't apply `@Transactional` to a regular, non-`suspend` function that returns `Unit`, such as
`ApplicationRunner.run()`. In such cases, create a transaction programmatically with Spring's
[`TransactionalOperator`](https://docs.spring.io/spring-framework/reference/data-access/transaction/programmatic.html#tx-prog-operator)
and wrap the call in [`withExposedReactiveContext {}`](https://jetbrains.github.io/exposed-api-docs/spring7-reactive-transaction/org.jetbrains.exposed.v1.spring7.reactive.transaction/with-exposed-reactive-context.html).
This makes the Spring-managed transaction available to Exposed:

```kotlin
@Component
class UserSeeder(
    transactionManager: SpringReactiveTransactionManager
) : ApplicationRunner {
    private val transactionalOperator = TransactionalOperator.create(transactionManager)

    override fun run(args: ApplicationArguments) {
        mono {
            withExposedReactiveContext {
                transactionalOperator.executeAndAwait {
                    UserEntity.insert {
                        it[name] = "Alice"
                        it[age] = 30
                    }
                }
            }
        }.block()
    }
}
```

> Without `withExposedReactiveContext {}`, Exposed can't resolve the current transaction inside
> `TransactionalOperator.executeAndAwait {}`, and its operations fail.
>
{style="note"}

### Roll back on additional exception types {id="rollback-rules"}

By default, Spring only rolls back a transaction when a `RuntimeException` or an `Error` is thrown. Any other exception,
such as a checked `IOException` or a custom class that extends `Exception` directly, causes the transaction to be
committed.

Exceptions thrown by Exposed when a statement fails already trigger a rollback:

* With JDBC, a failed statement throws an [`ExposedSQLException`](https://jetbrains.github.io/exposed-api-docs/exposed-core/org.jetbrains.exposed.v1.exceptions/-exposed-s-q-l-exception/index.html),
  which is a `SQLException` and would not be rolled back by default. For this reason, the JDBC starters register an
  [`ExposedSpringTransactionAttributeSource`](https://jetbrains.github.io/exposed-api-docs/spring7-transaction/org.jetbrains.exposed.v1.spring7.transaction/-exposed-spring-transaction-attribute-source/index.html)
  bean, which adds a rollback rule for such exceptions.
* With R2DBC, a failed statement throws an [`ExposedR2dbcException`](https://jetbrains.github.io/exposed-api-docs/exposed-r2dbc/org.jetbrains.exposed.v1.r2dbc/-exposed-r2dbc-exception/index.html),
  which is a `RuntimeException`. Database errors are therefore rolled back by default, and the R2DBC starter does not
  register an additional bean.

To roll back on other exception types, set the `rollbackFor` attribute of `@Transactional`. The rule then applies to the
annotated method or class:

<tabs group="connectivity">
  <tab id="jdbc-rollback-for" title="JDBC" group-key="jdbc">

```kotlin
@Service
class MessageService {
    @Transactional(rollbackFor = [IOException::class])
    fun importMessages(path: Path) {
        // ...
    }
}
```

  </tab>
  <tab id="r2dbc-rollback-for" title="R2DBC" group-key="r2dbc">

```kotlin
@Service
class MessageService {
    @Transactional(rollbackFor = [IOException::class])
    suspend fun importMessages(path: Path) {
        // ...
    }
}
```

With R2DBC, you can also apply a rollback rule to all `@Transactional` methods. To do this, register a custom
`TransactionAttributeSource` bean:

```kotlin
@Configuration
class TransactionConfig {
    @Bean
    @Primary
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    fun transactionAttributeSource(): TransactionAttributeSource {
        return AnnotationTransactionAttributeSource(false).apply {
            addDefaultRollbackRule(RollbackRuleAttribute(IOException::class.java))
        }
    }
}
```

The `@Primary` annotation is required, because Spring registers its own `TransactionAttributeSource` bean as well.

> This option is not available with the JDBC starters, because they already register a primary
> `TransactionAttributeSource` bean.
>
{style="note"}

  </tab>
</tabs>

### Register additional transaction managers

After configuring Exposed, you may still want to register additional transaction managers (for example, a plain JDBC,
R2DBC, or JPA manager).

Define them in separate `@Configuration` classes as usual:

<tabs group="connectivity">
  <tab id="jdbc-additional-tm" title="JDBC" group-key="jdbc">

```kotlin
@Configuration
class JdbcTransactionManagerConfig {
    @Bean(name = ["jdbcTransactionManager"])
    fun jdbcTransactionManager(
        dataSource: DataSource
    ): PlatformTransactionManager =
        DataSourceTransactionManager(dataSource)
}
```

  </tab>
  <tab id="r2dbc-additional-tm" title="R2DBC" group-key="r2dbc">

```kotlin
@Configuration
class R2dbcTransactionManagerConfig {
    @Bean(name = ["r2dbcTransactionManager"])
    fun r2dbcTransactionManager(
        connectionFactory: ConnectionFactory
    ): ReactiveTransactionManager =
        R2dbcTransactionManager(connectionFactory)
}
```

  </tab>
</tabs>

Select a specific transaction manager using the `transactionManager` attribute of `@Transactional`:

<tabs group="connectivity">
  <tab id="jdbc-select-tm" title="JDBC" group-key="jdbc">

```kotlin
@Transactional(transactionManager = "jdbcTransactionManager")
fun doSomething() {
    // ...
}
```

  </tab>
  <tab id="r2dbc-select-tm" title="R2DBC" group-key="r2dbc">

```kotlin
@Transactional(transactionManager = "r2dbcTransactionManager")
suspend fun doSomething() {
    // ...
}
```

  </tab>
</tabs>

### Define composed annotations

To reduce repetition, you can define composed annotations. Both starters register the Exposed transaction manager
bean under the name `springTransactionManager`:

```kotlin
@Transactional(transactionManager = "springTransactionManager")
annotation class ExposedTransactional

@ExposedTransactional
fun doSomething() {
    // ...
}
```

### Configure the primary transaction manager

If you register multiple transaction managers, annotate the bean of the default one with `@Primary`. Spring then uses it
by default when `@Transactional` does not specify a manager.

Otherwise, any `@Transactional` method that does not specify a transaction manager fails with a
`NoUniqueBeanDefinitionException`, because Spring can't choose between the registered managers.

## GraalVM native image support {id="graalvm-support"}

You can build a GraalVM native image of a Spring Boot application that uses the Exposed Spring starter without 
additional configuration.

The starter contributes the required runtime hints through the `ExposedAotContribution` class
([JDBC](https://jetbrains.github.io/exposed-api-docs/exposed-spring-boot4-starter/org.jetbrains.exposed.v1.spring.boot4/-exposed-aot-contribution/index.html),
[R2DBC](https://jetbrains.github.io/exposed-api-docs/exposed-spring-boot4-starter-r2dbc/org.jetbrains.exposed.v1.spring.boot4.r2dbc/-exposed-aot-contribution/index.html)),
which enables compatibility with Spring Boot’s AOT (Ahead-of-Time) processing.

### AOT limitations

When you build a native image, Spring Boot applies AOT processing. AOT restricts dynamic configuration at runtime.

In particular, beans declared with `@ConditionalOnProperty` cannot change their behavior at runtime. As a result,
setting `spring.exposed.generate-ddl=true` does not enable automatic schema creation in a native image.

Instead, create the database schema programmatically. For example:

<tabs group="connectivity">
  <tab id="jdbc-schema-init" title="JDBC" group-key="jdbc">

```kotlin
```
{src="exposed-spring/src/main/kotlin/com/example/exposedspring/SchemaInitialize.kt" include-symbol="SchemaInitialize"}

  </tab>
  <tab id="r2dbc-schema-init" title="R2DBC" group-key="r2dbc">

Remove the `spring.exposed.generate-ddl` property and add a class that extends the starter's
[`DatabaseInitializer`](https://jetbrains.github.io/exposed-api-docs/exposed-spring-boot4-starter-r2dbc/org.jetbrains.exposed.v1.spring.boot4.r2dbc/-database-initializer/index.html).
Override `initializeSchema()` to create the tables by referring to them directly:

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

`DatabaseInitializer` invokes `initializeSchema()` in a transaction when the application starts, before it accepts any
requests. For more information about creating transactions without `@Transactional`, see [](#transactional-operator).

  </tab>
</tabs>

### Resolve `KotlinReflectionInternalError: Unresolved class`

If the native image build or runtime fails with `KotlinReflectionInternalError: Unresolved class` the application likely
lacks required runtime hints for reflection.

To resolve this issue, implement `RuntimeHintsRegistrar` and register the missing types explicitly:

```kotlin
class ExposedHints : RuntimeHintsRegistrar {
    override fun registerHints(hints: RuntimeHints, classLoader: ClassLoader?) {
        hints.reflection().registerType(IntegerColumnType::class.java, *MemberCategory.entries.toTypedArray())
    }
}
```

To register your implementation, use one of the following approaches:
* Annotate a configuration class with `@ImportRuntimeHints`:
  ```kotlin
  @Configuration
  @ImportRuntimeHints(ExposedHints::class)
  class NativeHintsConfiguration
  ```
* Register the implementation in a `META-INF/spring.factories` file:
  ```generic
  org.springframework.aot.hint.RuntimeHintsRegistrar=com.example.ExposedHints
  ```
  Replace `com.example.ExposedHints` with the fully qualified name of your implementation.

> For more information, see [the Spring Boot documentation on GraalVM native images](https://docs.spring.io/spring-boot/reference/packaging/native-image/index.html).
>
{style="tip"}
