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

import java.util.List;

import org.junit.jupiter.api.Test;
import org.jwcarman.mimeo.Mimeo;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/**
 * A mimeo template holds the tables migratory creates, made before the application's own changelog
 * as in a running application: nothing but the template migrates the database a copy is taken from.
 */
class MimeoTemplateTest {

  @Test
  void aCopyHoldsTheDeclaredTablesAndTheApplicationsOwn() {
    Mimeo.Database copy = Mimeo.newDatabase();
    JdbcClient jdbc =
        JdbcClient.create(
            new DriverManagerDataSource(copy.url(), copy.username(), copy.password()));

    List<String> tables =
        jdbc.sql("SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'")
            .query(String.class)
            .list();

    // app_note references order_line, so the application's changelog ran after the declared ones
    assertThat(tables).contains("inventory_item", "order_line", "app_note");
  }
}
