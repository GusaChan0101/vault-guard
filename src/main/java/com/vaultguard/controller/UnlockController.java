package com.vaultguard.controller;

import com.vaultguard.service.VaultService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class UnlockController {

    private static final Logger log = LoggerFactory.getLogger(UnlockController.class);

    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmField;
    @FXML private VBox confirmBox;
    @FXML private Button submitButton;
    @FXML private Label errorLabel;

    private boolean firstRun;

    @FXML
    private void initialize() {
        try {
            firstRun = VaultService.getInstance().isFirstRun();
        } catch (Exception e) {
            log.error("erro ao verificar cofre", e);
            firstRun = true;
        }

        if (firstRun) {
            titleLabel.setText("Criar cofre");
            subtitleLabel.setText("Defina sua senha mestra. Ela nao pode ser recuperada.");
            confirmBox.setVisible(true);
            confirmBox.setManaged(true);
            submitButton.setText("Criar cofre");
        } else {
            titleLabel.setText("VaultGuard");
            subtitleLabel.setText("Digite sua senha mestra para desbloquear");
            confirmBox.setVisible(false);
            confirmBox.setManaged(false);
            submitButton.setText("Desbloquear");
        }
    }

    @FXML
    private void handleSubmit() {
        if (firstRun) setup();
        else unlock();
    }

    private void setup() {
        // PasswordField.getText() passa por String antes do char[] —
        // Arrays.fill e melhor esforco possivel no JavaFX
        char[] password = passwordField.getText().toCharArray();
        char[] confirm  = confirmField.getText().toCharArray();

        if (password.length < 8) {
            showError("A senha mestra deve ter no minimo 8 caracteres.");
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
            return;
        }
        if (!Arrays.equals(password, confirm)) {
            showError("As senhas nao coincidem.");
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
            return;
        }

        try {
            VaultService.getInstance().setupVault(password);
            openVault();
        } catch (Exception e) {
            log.error("erro ao criar cofre", e);
            showError("Erro ao criar o cofre.");
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirm, '\0');
        }
    }

    private void unlock() {
        char[] password = passwordField.getText().toCharArray();
        try {
            boolean ok = VaultService.getInstance().unlock(password);
            if (ok) openVault();
            else    showError("Senha incorreta.");
        } catch (Exception e) {
            log.error("erro ao desbloquear cofre", e);
            showError("Erro ao desbloquear o cofre.");
        } finally {
            Arrays.fill(password, '\0');
            passwordField.clear();
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void openVault() throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/vault.fxml"));
        Stage stage = (Stage) submitButton.getScene().getWindow();
        stage.setScene(new Scene(root, 920, 580));
        stage.setTitle("VaultGuard");
        stage.setResizable(true);
    }
}
