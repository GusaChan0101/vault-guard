package com.vaultguard.controller;

import com.vaultguard.model.VaultEntry;
import com.vaultguard.service.PasswordGenerator;
import com.vaultguard.service.VaultService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EntryDialogController {

    private static final Logger log = LoggerFactory.getLogger(EntryDialogController.class);

    @FXML private TextField titleField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisible;
    @FXML private TextField urlField;
    @FXML private TextArea notesArea;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private Label strengthLabel;
    @FXML private Label errorLabel;

    private VaultEntry entry;
    private boolean showingPassword = false;
    private final VaultService vault = VaultService.getInstance();

    @FXML
    private void initialize() {
        categoryCombo.getItems().addAll("Geral", "Email", "Banco", "Redes Sociais", "Trabalho", "Outros");
        categoryCombo.setValue("Geral");

        passwordField.textProperty().addListener((obs, old, val) -> {
            passwordVisible.setText(val);
            updateStrength(val);
        });
        passwordVisible.textProperty().addListener((obs, old, val) -> {
            if (showingPassword) passwordField.setText(val);
        });
    }

    public void setup(VaultEntry existing) {
        this.entry = existing;
        if (existing == null) return;

        titleField.setText(existing.getTitle());
        usernameField.setText(existing.getUsername());
        urlField.setText(existing.getUrl());
        notesArea.setText(existing.getNotes());
        if (existing.getCategory() != null) categoryCombo.setValue(existing.getCategory());

        try {
            String pw = vault.decryptPassword(existing);
            passwordField.setText(pw);
            passwordVisible.setText(pw);
            updateStrength(pw);
        } catch (Exception e) {
            log.error("erro ao descriptografar senha", e);
        }
    }

    @FXML
    private void handleToggleVisibility() {
        showingPassword = !showingPassword;
        passwordField.setVisible(!showingPassword);
        passwordField.setManaged(!showingPassword);
        passwordVisible.setVisible(showingPassword);
        passwordVisible.setManaged(showingPassword);
    }

    @FXML
    private void handleGenerate() {
        try {
            String pw = new PasswordGenerator().generate(20, true, true, true, true);
            passwordField.setText(pw);
            passwordVisible.setText(pw);
        } catch (Exception e) {
            log.error("erro ao gerar senha", e);
        }
    }

    @FXML
    private void handleSave() {
        String title = titleField.getText().trim();
        String pw    = showingPassword ? passwordVisible.getText() : passwordField.getText();

        if (title.isEmpty()) { showError("O titulo e obrigatorio."); return; }
        if (pw.isEmpty())    { showError("A senha e obrigatoria.");  return; }

        try {
            if (entry == null) entry = new VaultEntry();
            entry.setTitle(title);
            entry.setUsername(usernameField.getText().trim());
            entry.setPassword(pw);
            entry.setUrl(urlField.getText().trim());
            entry.setNotes(notesArea.getText().trim());
            entry.setCategory(categoryCombo.getValue());

            vault.save(entry);
            closeDialog();
        } catch (Exception e) {
            log.error("erro ao salvar entrada", e);
            showError("Erro ao salvar.");
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void updateStrength(String pw) {
        if (pw == null || pw.isEmpty()) {
            strengthLabel.setText("");
            strengthLabel.setStyle("");
            return;
        }
        int score = 0;
        if (pw.length() >= 8)  score++;
        if (pw.length() >= 16) score++;
        if (pw.matches(".*[A-Z].*")) score++;
        if (pw.matches(".*[0-9].*")) score++;
        if (pw.matches(".*[^A-Za-z0-9].*")) score++;

        String[] labels = {"Muito fraca", "Fraca", "Razoavel", "Boa", "Forte"};
        String[] colors = {"#f38ba8", "#fab387", "#f9e2af", "#a6e3a1", "#89dceb"};
        int idx = Math.min(score, 4);
        strengthLabel.setText(labels[idx]);
        strengthLabel.setStyle("-fx-text-fill: " + colors[idx] + ";");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void closeDialog() {
        ((Stage) titleField.getScene().getWindow()).close();
    }
}
