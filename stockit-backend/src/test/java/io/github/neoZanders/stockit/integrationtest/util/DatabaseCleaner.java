package io.github.neoZanders.stockit.integrationtest.util;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.stream.Collectors;

public class DatabaseCleaner {

    private static final String TEST_DATABASE_NAME = "stockit_test";

    private final JdbcTemplate jdbcTemplate;

    public DatabaseCleaner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void clean() {
        ensureTestDatabase();

        List<String> tables = jdbcTemplate.queryForList("""
                SELECT tablename
                FROM pg_tables
                WHERE schemaname = 'public'
                  AND tablename <> 'flyway_schema_history'
                """, String.class);

        if (tables.isEmpty()) {
            return;
        }

        String tableNames = tables.stream()
                .map(this::qualifiedTableName)
                .collect(Collectors.joining(", "));

        jdbcTemplate.execute(
                "TRUNCATE TABLE " + tableNames + " RESTART IDENTITY CASCADE"
        );
    }

    private void ensureTestDatabase() {
        String databaseName = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        if (!TEST_DATABASE_NAME.equals(databaseName)) {
            throw new IllegalStateException(
                    "Refusing to clean non-test database: " + databaseName
            );
        }
    }

    private String qualifiedTableName(String tableName) {
        return "\"public\".\"" + tableName.replace("\"", "\"\"") + "\"";
    }
}
