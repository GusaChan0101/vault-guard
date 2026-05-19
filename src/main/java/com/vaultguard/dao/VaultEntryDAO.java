package com.vaultguard.dao;

import com.vaultguard.model.VaultEntry;
import com.vaultguard.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VaultEntryDAO {

    public List<VaultEntry> findAll() throws Exception {
        String sql = "SELECT * FROM vault_entries ORDER BY title ASC";
        List<VaultEntry> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<VaultEntry> search(String query) throws Exception {
        String sql = "SELECT * FROM vault_entries WHERE LOWER(title) LIKE ? OR LOWER(username) LIKE ? OR LOWER(url) LIKE ? ORDER BY title ASC";
        String pattern = "%" + query.toLowerCase() + "%";
        List<VaultEntry> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void insert(VaultEntry entry) throws Exception {
        String sql = "INSERT INTO vault_entries (title, username, encrypted_password, url, notes, category) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, entry);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) entry.setId(keys.getInt(1));
            }
        }
    }

    public void update(VaultEntry entry) throws Exception {
        String sql = "UPDATE vault_entries SET title=?, username=?, encrypted_password=?, url=?, notes=?, category=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, entry);
            ps.setInt(7, entry.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM vault_entries WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, VaultEntry e) throws SQLException {
        ps.setString(1, e.getTitle());
        ps.setString(2, e.getUsername());
        ps.setString(3, e.getEncryptedPassword());
        ps.setString(4, e.getUrl());
        ps.setString(5, e.getNotes());
        ps.setString(6, e.getCategory());
    }

    private VaultEntry mapRow(ResultSet rs) throws SQLException {
        VaultEntry e = new VaultEntry();
        e.setId(rs.getInt("id"));
        e.setTitle(rs.getString("title"));
        e.setUsername(rs.getString("username"));
        e.setEncryptedPassword(rs.getString("encrypted_password"));
        e.setUrl(rs.getString("url"));
        e.setNotes(rs.getString("notes"));
        e.setCategory(rs.getString("category"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) e.setCreatedAt(created.toLocalDateTime());
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) e.setUpdatedAt(updated.toLocalDateTime());
        return e;
    }
}
