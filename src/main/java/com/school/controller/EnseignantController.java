package com.school.controller;

import com.school.app.AuthContext;
import com.school.model.Enseignant;
import com.school.service.SchoolService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class EnseignantController {

    @FXML private TableView<Enseignant> enseignantTable;
    @FXML private TableColumn<Enseignant, Long> colId;
    @FXML private TableColumn<Enseignant, String> colNom;
    @FXML private TableColumn<Enseignant, String> colSpecialite;
    @FXML private TableColumn<Enseignant, String> colEmail;

    @FXML private TextField searchField;
    @FXML private TextField nomField;
    @FXML private TextField specialiteField;
    @FXML private TextField emailField;

    private final SchoolService service = new SchoolService();
    private final ObservableList<Enseignant> enseignantData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colNom.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNom()));
        colSpecialite.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getSpecialite()));
        colEmail.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEmail()));

        configureColumnVisibility();
        loadEnseignants();

        enseignantTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> showDetails(newSel)
        );
    }
    
    private void configureColumnVisibility() {
        // Étudiant connecté : masquer les colonnes qu'il ne peut pas voir
        if (AuthContext.getCurrentEtudiant() != null) {
            // Les étudiants ne peuvent pas voir : ID, Email, Spécialité
            // Ils ne voient que : Nom
            colId.setVisible(false);
            colId.setMinWidth(0);
            colId.setPrefWidth(0);
            colId.setMaxWidth(0);
            colEmail.setVisible(false);
            colEmail.setMinWidth(0);
            colEmail.setPrefWidth(0);
            colEmail.setMaxWidth(0);
            colSpecialite.setVisible(false);
            colSpecialite.setMinWidth(0);
            colSpecialite.setPrefWidth(0);
            colSpecialite.setMaxWidth(0);
        }
        // Enseignant : peut voir toutes les colonnes
        // Admin : peut voir toutes les colonnes
    }

    private void loadEnseignants() {
        List<Enseignant> list = service.getAllEnseignants();
        enseignantData.setAll(list);
        enseignantTable.setItems(enseignantData);
    }

    private void showDetails(Enseignant e) {
        if (e != null) {
            nomField.setText(e.getNom());
            specialiteField.setText(e.getSpecialite());
            emailField.setText(e.getEmail());
        } else {
            nomField.clear();
            specialiteField.clear();
            emailField.clear();
        }
    }

    @FXML
    private void onNew() {
        enseignantTable.getSelectionModel().clearSelection();
        showDetails(null);
    }

    @FXML
    private void onSave() {
        try {
            Enseignant selected = enseignantTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                selected = new Enseignant();
            }
            selected.setNom(nomField.getText());
            selected.setSpecialite(specialiteField.getText());
            selected.setEmail(emailField.getText());

            service.saveEnseignant(selected);
            loadEnseignants();
        } catch (Exception ex) {
            showError("Erreur enregistrement", ex.getMessage());
        }
    }

    @FXML
    private void onSearch() {
        String filter = searchField.getText().toLowerCase();
        List<Enseignant> filtered = enseignantData.stream()
                .filter(e -> e.getNom() != null && e.getNom().toLowerCase().contains(filter))
                .collect(Collectors.toList());
        enseignantTable.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void onReset() {
        searchField.clear();
        loadEnseignants();
    }

    private void showError(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(header);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

