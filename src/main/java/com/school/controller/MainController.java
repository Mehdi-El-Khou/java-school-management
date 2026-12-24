package com.school.controller;

import com.school.app.AuthContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainController {

    @FXML private TabPane tabPane;
    @FXML private Tab etudiantsTab;
    @FXML private Tab enseignantsTab;
    @FXML private Tab modulesTab;
    @FXML private Tab notesTab;
    @FXML private Tab dashboardTab;
    @FXML private Button logoutButton;

    @FXML
    public void initialize() {
        AuthContext.Role role = AuthContext.getCurrentRole();
        if (role == null) {
            return;
        }

        switch (role) {
            case ADMIN:
                // L'admin ne peut pas entrer les notes, seulement les consulter dans le tableau de bord
                notesTab.setDisable(true);
                break;
            case ENSEIGNANT:
                etudiantsTab.setDisable(true);
                enseignantsTab.setDisable(true);
                modulesTab.setDisable(true);
                // dashboardTab reste accessible pour l'enseignant
                tabPane.getSelectionModel().select(notesTab);
                break;
            case ETUDIANT:
                etudiantsTab.setDisable(true);
                enseignantsTab.setDisable(true);
                modulesTab.setDisable(true);
                notesTab.setDisable(true);
                tabPane.getSelectionModel().select(dashboardTab);
                break;
        }
    }

    @FXML
    private void onLogout(ActionEvent event) {
        try {
            // Réinitialiser le contexte d'authentification
            AuthContext.clear();
            
            // Fermer la fenêtre actuelle
            Stage currentStage = (Stage) logoutButton.getScene().getWindow();
            
            // Ouvrir l'écran de login
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoginView.fxml"));
            Scene scene = new Scene(loader.load(), 550, 700);
            
            Stage loginStage = new Stage();
            loginStage.setTitle("Connexion - Gestion d'École");
            loginStage.setScene(scene);
            loginStage.setResizable(true);
            loginStage.setMinWidth(500);
            loginStage.setMinHeight(600);
            loginStage.centerOnScreen();
            loginStage.show();
            
            currentStage.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

