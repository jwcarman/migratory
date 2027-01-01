# Getting Started

## In a library

Depend on the starter. Import the BOM to keep migratory's modules aligned:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.jwcarman.migratory</groupId>
            <artifactId>migratory-bom</artifactId>
            <version>0.2.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>org.jwcarman.migratory</groupId>
        <artifactId>migratory-spring-boot-starter</artifactId>
    </dependency>
</dependencies>
```

Write the library's Liquibase changelog, in a package of its own:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- src/main/resources/com/example/inventory/db/inventory-changelog.xml -->
<databaseChangeLog xmlns="http://www.liquibase.org/xml/ns/dbchangelog"
                   xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                   xsi:schemaLocation="http://www.liquibase.org/xml/ns/dbchangelog https://www.liquibase.org/xml/ns/dbchangelog/dbchangelog-latest.xsd">
    <changeSet id="inventory-1" author="example">
        <createTable tableName="inventory_item">
            <column name="id" type="bigint"><constraints primaryKey="true"/></column>
            <column name="name" type="varchar(100)"><constraints nullable="false"/></column>
        </createTable>
    </changeSet>
</databaseChangeLog>
```

Declare it in `src/main/resources/META-INF/migratory.properties`:

```properties
name=inventory
changelog=classpath:com/example/inventory/db/inventory-changelog.xml
```

That's all. [Declaring Migrations](declaring-migrations.md) covers the file, and
[Ordering](ordering.md) covers `after` and `before`.

## In an application

An application that uses such libraries adds no dependency and lists no migrations: the libraries
bring the starter. If it has no Liquibase changelog of its own, it needs one setting; see
[below](#an-application-without-a-changelog). At startup migratory logs the order it runs them in:

```text
Running migrations in order: inventory, orders
```

Then Spring Boot runs the application's own changelog, which can reference the libraries' tables.

### An application without a changelog

The starter turns on Spring Boot's Liquibase, which fails startup when the application has no
changelog (`db/changelog/db.changelog-master.yaml` by default). An application with no tables of its
own turns off Spring Boot's run; migratory still runs the libraries' migrations:

```properties
# src/main/resources/application.properties
spring.liquibase.enabled=false
```

Or it adds an empty changelog, to fill in later:

```yaml
# src/main/resources/db/changelog/db.changelog-master.yaml
databaseChangeLog: []
```

## The example

[`migratory-examples`](https://github.com/jwcarman/migratory/tree/main/migratory-examples) has two
libraries, `inventory` and `orders` (which runs after inventory), and an application using both.
