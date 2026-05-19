package com.vaultguard;

import com.vaultguard.util.DatabaseInitializer;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main extends Application {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        try {
            DatabaseInitializer.initialize();
        } catch (Exception e) {
            log.error("falha ao inicializar banco de dados", e);
            throw e;
        }

        Parent root = FXMLLoader.load(getClass().getResource("/fxml/unlock.fxml"));
        stage.setScene(new Scene(root, 440, 500));
        stage.setTitle("VaultGuard — Bloqueado");
        stage.setResizable(false);
        stage.show();
    }
}
