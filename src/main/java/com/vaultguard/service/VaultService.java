package com.vaultguard.service;

import com.vaultguard.dao.VaultConfigDAO;
import com.vaultguard.dao.VaultEntryDAO;
import com.vaultguard.model.VaultEntry;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

public class VaultService {

    private static VaultService instance;
    private SecretKey sessionKey;

    private final CryptoService crypto = new CryptoService();
    private final VaultEntryDAO entryDAO = new VaultEntryDAO();
    private final VaultConfigDAO configDAO = new VaultConfigDAO();

    public static VaultService getInstance() {
        if (instance == null) instance = new VaultService();
        return instance;
    }

    public void setupVault(char[] masterPassword) throws Exception {
        byte[] salt = crypto.generateSalt();
        SecretKey key = crypto.deriveKey(masterPassword, salt);
        configDAO.set("salt", Base64.getEncoder().encodeToString(salt));
        configDAO.set("verification", crypto.createVerificationToken(key));
        sessionKey = key;
    }

    public boolean unlock(char[] masterPassword) throws Exception {
        String saltB64 = configDAO.get("salt");
        String token = configDAO.get("verification");
        if (saltB64 == null || token == null) throw new IllegalStateException("Cofre nao inicializado.");

        byte[] salt = Base64.getDecoder().decode(saltB64);
        SecretKey key = crypto.deriveKey(masterPassword, salt);

        if (!crypto.verify(key, token)) return false;
        sessionKey = key;
        return true;
    }

    public void lock() {
        sessionKey = null;
    }

    public boolean isUnlocked() {
        return sessionKey != null;
    }

    public boolean isFirstRun() throws Exception {
        return configDAO.get("salt") == null;
    }

    public List<VaultEntry> getAll() throws Exception {
        return entryDAO.findAll();
    }

    public List<VaultEntry> search(String query) throws Exception {
        return entryDAO.search(query);
    }

    public void save(VaultEntry entry) throws Exception {
        requireUnlocked();
        entry.setEncryptedPassword(crypto.encrypt(entry.getPassword(), sessionKey));
        if (entry.getId() == 0) entryDAO.insert(entry);
        else entryDAO.update(entry);
    }

    public void delete(int id) throws Exception {
        entryDAO.delete(id);
    }

    public String decryptPassword(VaultEntry entry) throws Exception {
        requireUnlocked();
        return crypto.decrypt(entry.getEncryptedPassword(), sessionKey);
    }

    private void requireUnlocked() {
        if (sessionKey == null) throw new IllegalStateException("Cofre esta bloqueado.");
    }
}
