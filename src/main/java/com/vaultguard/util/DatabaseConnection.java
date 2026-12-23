package com.vaultguard.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.PosixFilePermission;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.EnumSet;

public class DatabaseConnection {

    private static final Logger log = LoggerFactory.getLogger(DatabaseConnection.class);
    private static final Path DB_PATH = Paths.get(System.getProperty("user.home"), ".vaultguard", "vault.db");

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws Exception {
        Path dir = DB_PATH.getParent();
        Files.createDirectories(dir);
        restrictToOwner(dir);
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

    /**
     * Restringe a pasta do cofre ao dono (equivalente a chmod 700), impedindo que
     * outros usuarios do sistema leiam o vault.db (e seus arquivos -wal/-shm).
     * Ignorado silenciosamente em sistemas sem POSIX (ex.: Windows).
     */
    private static void restrictToOwner(Path dir) {
        if (!dir.getFileSystem().supportedFileAttributeViews().contains("posix")) {
            return;
        }
        try {
            Files.setPosixFilePermissions(dir, EnumSet.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE,
                    PosixFilePermission.OWNER_EXECUTE));
        } catch (IOException e) {
            log.warn("nao foi possivel restringir permissoes de {}: {}", dir, e.getMessage());
        }
    }
}
