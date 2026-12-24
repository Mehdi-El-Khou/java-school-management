package com.school.controller;

import com.school.app.AuthContext;
import com.school.model.Etudiant;
import com.school.model.Enseignant;
import com.school.service.SchoolService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.util.List;

public class MoyenneController {

    @FXML private Label titleLabel;
    @FXML private Label etudiantLabel;
    @FXML private Label moyenneLabel;
    @FXML private Label infoLabel;
    @FXML private VBox tableContainer;
    @FXML private TableView<EtudiantMoyenneRow> etudiantsTable;
    @FXML private TableColumn<EtudiantMoyenneRow, String> colNomEtudiant;
    @FXML private TableColumn<EtudiantMoyenneRow, String> colPrenomEtudiant;
    @FXML private TableColumn<EtudiantMoyenneRow, String> colFiliereEtudiant;
    @FXML private TableColumn<EtudiantMoyenneRow, Double> colMoyenneEtudiant;

    private final SchoolService service = new SchoolService();
    private final ObservableList<EtudiantMoyenneRow> etudiantsData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configurer les colonnes du tableau
        if (etudiantsTable != null) {
            colNomEtudiant.setCellValueFactory(new PropertyValueFactory<>("nom"));
            colPrenomEtudiant.setCellValueFactory(new PropertyValueFactory<>("prenom"));
            colFiliereEtudiant.setCellValueFactory(new PropertyValueFactory<>("filiere"));
            colMoyenneEtudiant.setCellValueFactory(new PropertyValueFactory<>("moyenne"));
            
            // Formater l'affichage de la moyenne avec 2 décimales
            colMoyenneEtudiant.setCellFactory(column -> new javafx.scene.control.TableCell<EtudiantMoyenneRow, Double>() {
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
            
            etudiantsTable.setItems(etudiantsData);
        }
        
        loadMoyenne();
    }

    private void loadMoyenne() {
        Etudiant etudiantConnecte = AuthContext.getCurrentEtudiant();
        Enseignant enseignantConnecte = AuthContext.getCurrentEnseignant();
        
        // Si c'est un enseignant, calculer la moyenne générale de tous les étudiants pour ses modules
        if (enseignantConnecte != null) {
            loadMoyenneGeneraleTousEtudiants();
            return;
        }
        
        // Si c'est un admin (ni étudiant ni enseignant), calculer la moyenne générale de tous les étudiants dans toutes les matières
        if (etudiantConnecte == null) {
            loadMoyenneGeneraleAdmin();
            return;
        }

        // Si c'est un étudiant, afficher sa moyenne personnelle
        // Masquer le tableau pour les étudiants
        if (tableContainer != null) {
            tableContainer.setVisible(false);
            tableContainer.setManaged(false);
        }
        
        // Afficher le nom de l'étudiant
        String nomComplet = etudiantConnecte.getNom() + " " + etudiantConnecte.getPrenom();
        etudiantLabel.setText(nomComplet);
        
        // Calculer et afficher la moyenne générale
        double moyenne = service.calculMoyenneEtudiant(etudiantConnecte);
        
        if (moyenne == 0.0) {
            moyenneLabel.setText("-");
            infoLabel.setText("Aucune note saisie pour le moment.");
        } else {
            moyenneLabel.setText(String.format("%.2f", moyenne));
            String filiere = etudiantConnecte.getFiliere() != null ? etudiantConnecte.getFiliere() : "";
            infoLabel.setText("Filière : " + filiere + " | Moyenne calculée sur 20");
        }
    }
    
    private void loadMoyenneGeneraleTousEtudiants() {
        Enseignant enseignantConnecte = AuthContext.getCurrentEnseignant();
        
        if (enseignantConnecte == null) {
            etudiantLabel.setText("Aucun enseignant connecté");
            moyenneLabel.setText("-");
            infoLabel.setText("Veuillez vous connecter en tant qu'enseignant.");
            return;
        }
        
        // Changer le titre pour les enseignants
        if (titleLabel != null) {
            titleLabel.setText("📊 Moyenne Générale - Mes Modules");
        }
        
        // Masquer le tableau pour les enseignants
        if (tableContainer != null) {
            tableContainer.setVisible(false);
            tableContainer.setManaged(false);
        }
        
        List<Etudiant> tousEtudiants = service.getAllEtudiants();
        
        if (tousEtudiants.isEmpty()) {
            etudiantLabel.setText("Aucun étudiant enregistré");
            moyenneLabel.setText("-");
            infoLabel.setText("Il n'y a aucun étudiant dans le système.");
            return;
        }
        
        // Calculer la moyenne générale de tous les étudiants uniquement pour les modules de l'enseignant connecté
        double sommeMoyennes = 0.0;
        int nombreEtudiantsAvecNotes = 0;
        
        for (Etudiant etudiant : tousEtudiants) {
            // Utiliser calculMoyenneEtudiantPourEnseignant pour ne prendre en compte que les modules de l'enseignant
            double moyenneEtudiant = service.calculMoyenneEtudiantPourEnseignant(etudiant, enseignantConnecte);
            if (moyenneEtudiant > 0.0) {
                sommeMoyennes += moyenneEtudiant;
                nombreEtudiantsAvecNotes++;
            }
        }
        
        if (nombreEtudiantsAvecNotes == 0) {
            etudiantLabel.setText("Moyenne générale - Mes modules");
            moyenneLabel.setText("-");
            infoLabel.setText("Aucune note saisie pour vos modules pour le moment.");
        } else {
            double moyenneGenerale = sommeMoyennes / nombreEtudiantsAvecNotes;
            etudiantLabel.setText("Moyenne générale - Mes modules");
            moyenneLabel.setText(String.format("%.2f", moyenneGenerale));
            infoLabel.setText("Nombre d'étudiants : " + tousEtudiants.size() + 
                           " | Étudiants avec notes dans mes modules : " + nombreEtudiantsAvecNotes + 
                           " | Moyenne calculée sur 20");
        }
    }
    
    private void loadMoyenneGeneraleAdmin() {
        // Changer le titre pour les admins
        if (titleLabel != null) {
            titleLabel.setText("📊 Moyenne Générale de Tous les Étudiants");
        }
        
        // Afficher le tableau pour les admins
        if (tableContainer != null) {
            tableContainer.setVisible(true);
            tableContainer.setManaged(true);
        }
        
        List<Etudiant> tousEtudiants = service.getAllEtudiants();
        
        if (tousEtudiants.isEmpty()) {
            etudiantLabel.setText("Aucun étudiant enregistré");
            moyenneLabel.setText("-");
            infoLabel.setText("Il n'y a aucun étudiant dans le système.");
            if (tableContainer != null) {
                tableContainer.setVisible(false);
                tableContainer.setManaged(false);
            }
            return;
        }
        
        // Remplir le tableau avec les moyennes de chaque étudiant
        etudiantsData.clear();
        double sommeMoyennes = 0.0;
        int nombreEtudiantsAvecNotes = 0;
        
        for (Etudiant etudiant : tousEtudiants) {
            // Calculer la moyenne de l'étudiant dans toutes les matières
            double moyenneEtudiant = service.calculMoyenneEtudiant(etudiant);
            
            // Ajouter l'étudiant au tableau
            EtudiantMoyenneRow row = new EtudiantMoyenneRow();
            row.setNom(etudiant.getNom());
            row.setPrenom(etudiant.getPrenom());
            row.setFiliere(etudiant.getFiliere() != null ? etudiant.getFiliere() : "");
            row.setMoyenne(moyenneEtudiant);
            etudiantsData.add(row);
            
            if (moyenneEtudiant > 0.0) {
                sommeMoyennes += moyenneEtudiant;
                nombreEtudiantsAvecNotes++;
            }
        }
        
        if (nombreEtudiantsAvecNotes == 0) {
            etudiantLabel.setText("Moyenne générale de tous les étudiants");
            moyenneLabel.setText("-");
            infoLabel.setText("Aucune note saisie pour le moment.");
        } else {
            double moyenneGenerale = sommeMoyennes / nombreEtudiantsAvecNotes;
            etudiantLabel.setText("Moyenne générale de tous les étudiants");
            moyenneLabel.setText(String.format("%.2f", moyenneGenerale));
            infoLabel.setText("Nombre d'étudiants : " + tousEtudiants.size() + 
                           " | Étudiants avec notes : " + nombreEtudiantsAvecNotes + 
                           " | Moyenne calculée sur 20 (toutes les matières)");
        }
    }
    
    // Classe pour représenter une ligne du tableau des moyennes par étudiant
    public static class EtudiantMoyenneRow {
        private String nom;
        private String prenom;
        private String filiere;
        private Double moyenne;
        
        public String getNom() {
            return nom;
        }
        
        public void setNom(String nom) {
            this.nom = nom;
        }
        
        public String getPrenom() {
            return prenom;
        }
        
        public void setPrenom(String prenom) {
            this.prenom = prenom;
        }
        
        public String getFiliere() {
            return filiere;
        }
        
        public void setFiliere(String filiere) {
            this.filiere = filiere;
        }
        
        public Double getMoyenne() {
            return moyenne;
        }
        
        public void setMoyenne(Double moyenne) {
            this.moyenne = moyenne;
        }
    }
}

