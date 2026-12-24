package com.school.controller;

import com.school.service.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        // Permettre la connexion avec la touche Entrée
        usernameField.setOnKeyPressed(this::handleKeyPress);
        passwordField.setOnKeyPressed(this::handleKeyPress);
        
        // Focus automatique sur le champ username au démarrage
        usernameField.requestFocus();
    }

    private void handleKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            loginButton.fire();
        }
    }

    @FXML
    private void onLogin(ActionEvent event) {
        String identifiant = usernameField.getText().trim();
        String password = passwordField.getText();

        // Validation des champs
        if (identifiant.isEmpty() || password.isEmpty()) {
            showError("Champs vides", "Veuillez remplir tous les champs.");
            highlightEmptyFields(identifiant.isEmpty(), password.isEmpty());
            return;
        }

        // Désactiver le bouton pendant la connexion
        loginButton.setDisable(true);
        loginButton.setText("Connexion...");

        // Tentative de connexion
        boolean success = authService.login(identifiant, password);
        
        if (!success) {
            showError("Identifiants invalides", "Email/mot de passe incorrect.");
            passwordField.clear();
            passwordField.requestFocus();
            loginButton.setDisable(false);
            loginButton.setText("Se connecter");
            return;
        }

        // Connexion réussie - charger l'interface principale
        try {
            Stage currentStage = (Stage) loginButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/MainView.fxml"));
            Scene scene = new Scene(loader.load(), 1000, 600);

            Stage stage = new Stage();
            stage.setTitle("Gestion d'école");
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.show();

            currentStage.close();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible de charger l'interface principale.\n" + e.getMessage());
            loginButton.setDisable(false);
            loginButton.setText("Se connecter");
        }
    }

    private void showError(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur de connexion");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void highlightEmptyFields(boolean usernameEmpty, boolean passwordEmpty) {
        if (usernameEmpty) {
            usernameField.requestFocus();
        } else if (passwordEmpty) {
            passwordField.requestFocus();
        }
    }
}

