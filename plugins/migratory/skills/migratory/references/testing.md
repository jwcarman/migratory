# Testing

**Contents**

- In an application
- In a library

## In an application

`@SpringBootTest` runs migratory as the application does. So do Spring Boot's database test slices,
`@JdbcTest`, `@DataJpaTest` and `@DataJdbcTest`: they run Spring Boot's Liquibase, and migratory
runs before it. Keep such slices on a real database of the kind the libraries' changelogs are
written for:

```java
package com.example.app;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@JdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class OrderLineTest {

  @Container @ServiceConnection
  static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16");

  @Autowired private JdbcClient jdbc;

  @Test
  void storesAnOrderLine() {
    jdbc.sql("INSERT INTO inventory_item (id, name) VALUES (1, 'coconut')").update();
    jdbc.sql("INSERT INTO order_line (id, item_id, quantity) VALUES (1, 1, 2)").update();

    assertThat(jdbc.sql("SELECT quantity FROM order_line").query(Integer.class).single())
        .isEqualTo(2);
  }
}
```

`@JdbcTest` is in `spring-boot-starter-jdbc-test`. `@DataJpaTest` is in
`spring-boot-starter-data-jpa-test`, in the package `org.springframework.boot.data.jpa.test.autoconfigure`.

A slice that never touches the libraries' tables can set `migratory.enabled=false`.

### With mimeo

[mimeo](https://github.com/jwcarman/mimeo) migrates one template database per test run and gives
each Spring test context a copy of it. Migratory tells mimeo about itself, so with both on the test
class path the template holds the libraries' tables as well as the application's, made in the same
order as at startup. Nothing to configure. Contexts that set `migratory.*` differently get templates
of their own.

## In a library

Test the library's migration the way an application meets it: start Spring Boot against a real
database and check the tables. A library has no application class and no application changelog, so
the test brings a configuration of its own and turns off Spring Boot's Liquibase run; migratory still
runs:

```java
package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

// turns off only Spring Boot's own run, which needs an application changelog; migratory still runs
@SpringBootTest(properties = "spring.liquibase.enabled=false")
@Testcontainers
class OrdersMigrationTest {

  @Container @ServiceConnection
  static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:16");

  @Autowired private JdbcClient jdbc;

  @Test
  void createsTheOrderLineTable() {
    assertThat(jdbc.sql("SELECT count(*) FROM order_line").query(Long.class).single()).isZero();
  }

  @SpringBootConfiguration
  @EnableAutoConfiguration
  static class TestApplication {}
}
```

Its test dependencies, with versions from Spring Boot's dependency management:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-testcontainers</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers-junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers-postgresql</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
</dependency>
```

When the library's tables reference another library's, that library has to be on the test class path too.
migratory has no test module of its own.
