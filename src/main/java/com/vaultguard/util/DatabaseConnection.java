package com.vaultguard.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseConnection {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConnection.class);
    private static final Path DB_PATH = Paths.get(System.getProperty("user.home"), ".vaultguard", "vault.db");

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws Exception {
        Files.createDirectories(DB_PATH.getParent());
        connection = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL");
            stmt.execute("PRAGMA foreign_keys=ON");
        }
        log.info("banco conectado: {}", DB_PATH);
    }

    public static synchronized DatabaseConnection getInstance() throws Exception {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() throws Exception {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
        }
        return connection;
    }
}
