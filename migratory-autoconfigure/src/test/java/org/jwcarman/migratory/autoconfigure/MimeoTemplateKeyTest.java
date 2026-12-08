/*
 * Copyright © 2026 James Carman
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jwcarman.migratory.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.ClassOrderer;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestClassOrder;
import org.jwcarman.mimeo.MimeoDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.TestPropertySource;

/**
 * Contexts that differ only in {@code migratory.*} get separate mimeo templates. The context with
 * migratory on builds its template first; the one with migratory off would otherwise be handed a
 * copy of it, tables and all. Neither application changelog creates anything, so what a context's
 * database holds is what its template held.
 */
@SpringBootTest(classes = MimeoTemplateKeyTest.Application.class)
@MimeoDatabase
@TestPropertySource(properties = "spring.liquibase.change-log=classpath:app-changelog/empty.yaml")
@TestClassOrder(ClassOrderer.OrderAnnotation.class)
class MimeoTemplateKeyTest {

  private static long inventoryTables(JdbcClient jdbc) {
    return jdbc.sql(
            "SELECT count(*) FROM information_schema.tables"
                + " WHERE table_schema = 'public' AND table_name = 'inventory_item'")
        .query(Long.class)
        .single();
  }

  @Nested
  @Order(1)
  class WithMigratoryOn {

    @Autowired private JdbcClient jdbc;

    @Test
    void theDeclaredTablesAreThere() {
      assertThat(inventoryTables(jdbc)).isEqualTo(1);
    }
  }

  @Nested
  @Order(2)
  @TestPropertySource(properties = "migratory.enabled=false")
  class WithMigratoryOff {

    @Autowired private JdbcClient jdbc;

    @Test
    void theDeclaredTablesAreNot() {
      assertThat(inventoryTables(jdbc)).isZero();
    }
  }

  @SpringBootConfiguration
  @EnableAutoConfiguration
  static class Application {}
}
