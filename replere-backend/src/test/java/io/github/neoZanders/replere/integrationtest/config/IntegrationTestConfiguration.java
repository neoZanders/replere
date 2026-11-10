package io.github.neoZanders.replere.integrationtest.config;

import io.github.neoZanders.replere.integrationtest.util.DatabaseCleaner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class IntegrationTestConfiguration {

  @SuppressWarnings("resource")
  @Bean
  @ServiceConnection
  PostgreSQLContainer postgresContainer() {
    return new PostgreSQLContainer("postgres:17-alpine")
        .withDatabaseName("replere_test")
        .withUsername("replere")
        .withPassword("replere");
  }

  @Bean
  DatabaseCleaner databaseCleaner(JdbcTemplate jdbcTemplate) {
    return new DatabaseCleaner(jdbcTemplate);
  }
}
