package com.vaultguard.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    public static void initialize() {
        try {
            try (InputStream is = DatabaseInitializer.class.getResourceAsStream("/db/schema.sql")) {
                String sql = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                try (Connection conn = DatabaseConnection.getInstance().getConnection();
                     Statement stmt = conn.createStatement()) {
                    for (String statement : sql.split(";")) {
                        String trimmed = statement.trim();
                        if (!trimmed.isEmpty()) stmt.execute(trimmed);
                    }
                }
            }
        } catch (Exception e) {
            log.error("erro ao inicializar banco", e);
        }
    }
}
