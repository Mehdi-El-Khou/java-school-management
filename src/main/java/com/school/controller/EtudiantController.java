package com.school.controller;

import com.school.app.AuthContext;
import com.school.model.Etudiant;
import com.school.service.SchoolService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class EtudiantController {

    @FXML private TableView<Etudiant> etudiantTable;
    @FXML private TableColumn<Etudiant, Long> colId;
    @FXML private TableColumn<Etudiant, String> colNom;
    @FXML private TableColumn<Etudiant, String> colPrenom;
    @FXML private TableColumn<Etudiant, String> colEmail;
    @FXML private TableColumn<Etudiant, String> colFiliere;
    @FXML private TableColumn<Etudiant, Double> colMoyenne;

    @FXML private TextField searchField;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField filiereField;

    private final SchoolService service = new SchoolService();
    private final ObservableList<Etudiant> etudiantData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colNom.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNom()));
        colPrenom.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPrenom()));
        colEmail.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEmail()));
        colFiliere.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFiliere()));
        
        // Colonne moyenne : calcule la moyenne de l'étudiant
        colMoyenne.setCellValueFactory(c -> {
            Etudiant etudiant = c.getValue();
            double moyenne = service.calculMoyenneEtudiant(etudiant);
            return new javafx.beans.property.SimpleObjectProperty<>(moyenne);
        });
        
        // Formater l'affichage de la moyenne avec 2 décimales
        colMoyenne.setCellFactory(column -> new TableCell<Etudiant, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    if (item == 0.0) {
                        setText("-");
                    } else {
                        setText(String.format("%.2f", item));
                    }
                }
            }
        });

        configureColumnVisibility();
        loadEtudiants();

        etudiantTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> showDetails(newSel)
        );
    }
    
    private void configureColumnVisibility() {
        // Étudiant connecté : masquer les colonnes qu'il ne peut pas voir
        if (AuthContext.getCurrentEtudiant() != null) {
            // Les étudiants ne peuvent pas voir : ID, Email, Filière, Moyenne
            // Ils ne voient que : Nom, Prénom
            colId.setVisible(false);
            colId.setMinWidth(0);
            colId.setPrefWidth(0);
            colId.setMaxWidth(0);
            colEmail.setVisible(false);
            colEmail.setMinWidth(0);
            colEmail.setPrefWidth(0);
            colEmail.setMaxWidth(0);
            colFiliere.setVisible(false);
            colFiliere.setMinWidth(0);
            colFiliere.setPrefWidth(0);
            colFiliere.setMaxWidth(0);
            colMoyenne.setVisible(false);
            colMoyenne.setMinWidth(0);
            colMoyenne.setPrefWidth(0);
            colMoyenne.setMaxWidth(0);
        }
        // Enseignant : peut voir toutes les colonnes sauf certaines
        else if (AuthContext.getCurrentEnseignant() != null) {
            // Les enseignants voient toutes les colonnes sauf peut-être certaines
            // Pour l'instant, ils voient tout
        }
        // Admin : voit toutes les colonnes
        // Rien à masquer
    }

    private void loadEtudiants() {
        List<Etudiant> list = service.getAllEtudiants();
        etudiantData.setAll(list);
        etudiantTable.setItems(etudiantData);
    }

    private void showDetails(Etudiant e) {
        if (e != null) {
            nomField.setText(e.getNom());
            prenomField.setText(e.getPrenom());
            emailField.setText(e.getEmail());
            filiereField.setText(e.getFiliere());
        } else {
            nomField.clear();
            prenomField.clear();
            emailField.clear();
            filiereField.clear();
        }
    }

    @FXML
    private void onNew() {
        etudiantTable.getSelectionModel().clearSelection();
        showDetails(null);
    }

    @FXML
    private void onSave() {
        try {
            Etudiant selected = etudiantTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                selected = new Etudiant();
            }
            selected.setNom(nomField.getText());
            selected.setPrenom(prenomField.getText());
            selected.setEmail(emailField.getText());
            selected.setFiliere(filiereField.getText());

            service.saveEtudiant(selected);
            loadEtudiants();
        } catch (Exception ex) {
            showError("Erreur enregistrement", ex.getMessage());
        }
    }

    @FXML
    private void onDelete() {
        Etudiant selected = etudiantTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            service.deleteEtudiant(selected);
            loadEtudiants();
        }
    }

    @FXML
    private void onSearch() {
        String filter = searchField.getText().toLowerCase();
        List<Etudiant> filtered = etudiantData.stream()
                .filter(e -> 
                    (e.getNom() != null && e.getNom().toLowerCase().contains(filter)) ||
                    (e.getPrenom() != null && e.getPrenom().toLowerCase().contains(filter)) ||
                    (e.getEmail() != null && e.getEmail().toLowerCase().contains(filter))
                )
                .collect(Collectors.toList());
        etudiantTable.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void onReset() {
        searchField.clear();
        loadEtudiants();
    }

    private void showError(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(header);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}


