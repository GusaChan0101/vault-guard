package com.vaultguard.controller;

import com.vaultguard.model.VaultEntry;
import com.vaultguard.service.VaultService;
import com.vaultguard.util.ClipboardManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class VaultController {

    private static final Logger log = LoggerFactory.getLogger(VaultController.class);

    @FXML private TextField searchField;
    @FXML private TableView<VaultEntry> entriesTable;
    @FXML private TableColumn<VaultEntry, String> titleCol;
    @FXML private TableColumn<VaultEntry, String> usernameCol;
    @FXML private TableColumn<VaultEntry, String> urlCol;
    @FXML private TableColumn<VaultEntry, String> categoryCol;
    @FXML private TableColumn<VaultEntry, String> updatedCol;
    @FXML private Label statusLabel;

    private final VaultService vault = VaultService.getInstance();

    @FXML
    private void initialize() {
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        urlCol.setCellValueFactory(new PropertyValueFactory<>("url"));
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        updatedCol.setCellValueFactory(new PropertyValueFactory<>("updatedAtFormatted"));

        entriesTable.setRowFactory(tv -> {
            TableRow<VaultEntry> row = new TableRow<>();

            ContextMenu menu = new ContextMenu();
            MenuItem copy   = new MenuItem("Copiar senha");
            MenuItem edit   = new MenuItem("Editar");
            MenuItem delete = new MenuItem("Deletar");
            copy.setOnAction(e   -> copyPassword(row.getItem()));
            edit.setOnAction(e   -> openDialog(row.getItem()));
            delete.setOnAction(e -> confirmDelete(row.getItem()));
            menu.getItems().addAll(copy, new SeparatorMenuItem(), edit, delete);

            row.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !row.isEmpty()) openDialog(row.getItem()); });
            row.contextMenuProperty().bind(
                javafx.beans.binding.Bindings.when(row.emptyProperty()).then((ContextMenu) null).otherwise(menu)
            );
            return row;
        });

        searchField.textProperty().addListener((obs, old, val) -> loadEntries(val));
        loadEntries("");
    }

    private void loadEntries(String query) {
        try {
            List<VaultEntry> entries = query.isBlank() ? vault.getAll() : vault.search(query);
            entriesTable.setItems(FXCollections.observableArrayList(entries));
            statusLabel.setText(entries.size() + " entrada(s)");
        } catch (Exception e) {
            log.error("erro ao carregar entradas", e);
        }
    }

    @FXML
    private void handleNewEntry() {
        openDialog(null);
    }

    @FXML
    private void handleLock() {
        try {
            vault.lock();
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/unlock.fxml"));
            Stage stage = (Stage) searchField.getScene().getWindow();
            stage.setScene(new Scene(root, 440, 500));
            stage.setTitle("VaultGuard — Bloqueado");
            stage.setResizable(false);
        } catch (Exception e) {
            log.error("erro ao bloquear cofre", e);
        }
    }

    private void copyPassword(VaultEntry entry) {
        if (entry == null) return;
        try {
            String pw = vault.decryptPassword(entry);
            ClipboardManager.copyWithAutoClear(pw, 30);
            statusLabel.setText("Senha copiada! Sera limpa em 30 segundos.");
        } catch (Exception e) {
            log.error("erro ao copiar senha", e);
        }
    }

    private void confirmDelete(VaultEntry entry) {
        if (entry == null) return;
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION,
            "Deletar \"" + entry.getTitle() + "\"?", ButtonType.YES, ButtonType.NO);
        dialog.setHeaderText(null);
        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    vault.delete(entry.getId());
                    loadEntries(searchField.getText());
                } catch (Exception e) {
                    log.error("erro ao deletar entrada", e);
                }
            }
        });
    }

    private void openDialog(VaultEntry entry) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/entry_dialog.fxml"));
            Parent root = loader.load();
            EntryDialogController controller = loader.getController();
            controller.setup(entry);

            Stage dialog = new Stage();
            dialog.setScene(new Scene(root, 480, 520));
            dialog.setTitle(entry == null ? "Nova entrada" : "Editar entrada");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.showAndWait();

            loadEntries(searchField.getText());
        } catch (Exception e) {
            log.error("erro ao abrir dialog", e);
        }
    }
}
