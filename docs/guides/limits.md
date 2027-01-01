# What migratory Doesn't Do

## Flyway

migratory does not run Flyway migrations. It is built on Liquibase, and a library's changelog has to
be a Liquibase changelog.

An application that uses Flyway for its own tables can still use libraries that declare migrations:
migratory runs them with Liquibase first, then Flyway runs. Turn off Spring Boot's Liquibase run, and
let Flyway start in a schema that already has the libraries' tables:

```properties
# src/main/resources/application.properties
spring.liquibase.enabled=false
spring.flyway.baseline-on-migrate=true
spring.flyway.baseline-version=0
```

## Several data sources, or a schema per tenant

migratory runs all the migrations once, against one database: the one Spring Boot's Liquibase would
use. With several `DataSource` beans, mark the one that gets the libraries' tables `@Primary` or
`@LiquibaseDataSource`, or set `spring.liquibase.url`; with none of these, startup fails.

To create the tables in several databases, or in a schema per tenant, set `migratory.enabled=false`
and include the libraries' changelogs in the changelog you run for each; see
[Turning It Off](turning-it-off.md).

## Declaring a migration in Java

There is no annotation, bean or Java API for declaring a migration. The only way is
`META-INF/migratory.properties` in the library's jar; see
[Declaring Migrations](declaring-migrations.md).

## Use without Spring Boot

migratory runs only in a Spring Boot application. `migratory-core` reads and sorts declarations in
plain Java, but runs nothing. Without Spring Boot, include the libraries' changelogs in your own
changelog and run that with Liquibase.

## Rollback

migratory only runs changesets forward. To undo a released change, add a changeset that reverses it;
see [Changelog Rules](changelog-rules.md#undoing-a-released-change).

## Filtering by context or label

migratory runs every changeset of every declared changelog, whatever its contexts and labels; see
[Changelog Rules](changelog-rules.md#settings-that-apply).

## Settings for one library

There is one switch, `migratory.enabled`, for all the libraries.
