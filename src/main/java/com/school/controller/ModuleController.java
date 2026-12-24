package com.school.controller;

import com.school.app.AuthContext;
import com.school.model.Enseignant;
import com.school.model.Module;
import com.school.service.SchoolService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class ModuleController {

    @FXML private TableView<Module> moduleTable;
    @FXML private TableColumn<Module, Long> colId;
    @FXML private TableColumn<Module, String> colNom;
    @FXML private TableColumn<Module, Double> colCoefficient;
    @FXML private TableColumn<Module, String> colEnseignant;

    @FXML private TextField searchField;
    @FXML private TextField nomField;
    @FXML private TextField coefficientField;
    @FXML private ComboBox<Enseignant> enseignantCombo;

    private final SchoolService service = new SchoolService();
    private final ObservableList<Module> moduleData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colNom.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNom()));
        colCoefficient.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getCoefficient()));
        colEnseignant.setCellValueFactory(c -> {
            Enseignant e = c.getValue().getEnseignant();
            return new javafx.beans.property.SimpleStringProperty(e != null ? e.getNom() : "");
        });

        configureColumnVisibility();
        loadModules();
        loadEnseignants();

        moduleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> showDetails(newSel)
        );
    }
    
    private void configureColumnVisibility() {
        // Étudiant connecté : masquer les colonnes qu'il ne peut pas voir
        if (AuthContext.getCurrentEtudiant() != null) {
            // Les étudiants ne peuvent pas voir : ID, Coefficient, Enseignant
            // Ils ne voient que : Nom du module
            colId.setVisible(false);
            colId.setMinWidth(0);
            colId.setPrefWidth(0);
            colId.setMaxWidth(0);
            colCoefficient.setVisible(false);
            colCoefficient.setMinWidth(0);
            colCoefficient.setPrefWidth(0);
            colCoefficient.setMaxWidth(0);
            colEnseignant.setVisible(false);
            colEnseignant.setMinWidth(0);
            colEnseignant.setPrefWidth(0);
            colEnseignant.setMaxWidth(0);
        }
        // Enseignant : peut voir toutes les colonnes
        // Admin : peut voir toutes les colonnes
    }

    private void loadModules() {
        List<Module> list = service.getAllModules();
        moduleData.setAll(list);
        moduleTable.setItems(moduleData);
    }

    private void loadEnseignants() {
        List<Enseignant> enseignants = service.getAllEnseignants();
        enseignantCombo.setItems(FXCollections.observableArrayList(enseignants));
    }

    private void showDetails(Module m) {
        if (m != null) {
            nomField.setText(m.getNom());
            coefficientField.setText(String.valueOf(m.getCoefficient()));
            enseignantCombo.setValue(m.getEnseignant());
        } else {
            nomField.clear();
            coefficientField.clear();
            enseignantCombo.setValue(null);
        }
    }

    @FXML
    private void onNew() {
        moduleTable.getSelectionModel().clearSelection();
        showDetails(null);
    }

    @FXML
    private void onSave() {
        try {
            Module selected = moduleTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                selected = new Module();
            }
            selected.setNom(nomField.getText());
            selected.setCoefficient(Double.parseDouble(coefficientField.getText()));
            selected.setEnseignant(enseignantCombo.getValue());

            service.saveModule(selected);
            loadModules();
        } catch (Exception ex) {
            showError("Erreur enregistrement", ex.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Module selected = moduleTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (!service.deleteModule(selected)) {
                showError("Suppression impossible", "Ce module contient des notes. Impossible de le supprimer.");
            } else {
                loadModules();
            }
        }
    }

    @FXML
    private void onSearch() {
        String filter = searchField.getText().toLowerCase();
        List<Module> filtered = moduleData.stream()
                .filter(m -> m.getNom() != null && m.getNom().toLowerCase().contains(filter))
                .collect(Collectors.toList());
        moduleTable.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void onReset() {
        searchField.clear();
        loadModules();
    }

    private void showError(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(header);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

