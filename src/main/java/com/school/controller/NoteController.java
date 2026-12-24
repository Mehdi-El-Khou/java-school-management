package com.school.controller;

import com.school.app.AuthContext;
import com.school.model.Enseignant;
import com.school.model.Etudiant;
import com.school.model.Inscription;
import com.school.model.Module;
import com.school.model.Note;
import com.school.service.SchoolService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.stream.Collectors;

public class NoteController {

    @FXML private TableView<Note> noteTable;
    @FXML private TableColumn<Note, Long> colId;
    @FXML private TableColumn<Note, String> colEtudiant;
    @FXML private TableColumn<Note, String> colModule;
    @FXML private TableColumn<Note, Double> colValeur;

    @FXML private ComboBox<Etudiant> etudiantCombo;
    @FXML private ComboBox<Module> moduleCombo;
    @FXML private TextField valeurField;
    @FXML private TextField searchField;

    private final SchoolService service = new SchoolService();
    private final ObservableList<Note> noteData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colEtudiant.setCellValueFactory(c -> {
            Etudiant e = c.getValue().getInscription().getEtudiant();
            return new javafx.beans.property.SimpleStringProperty(e != null ? e.getNom() + " " + e.getPrenom() : "");
        });
        colModule.setCellValueFactory(c -> {
            Module m = c.getValue().getInscription().getModule();
            return new javafx.beans.property.SimpleStringProperty(m != null ? m.getNom() : "");
        });
        colValeur.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getValeur()));

        configureColumnVisibility();
        loadNotes();
        loadEtudiants();
        loadModules();
        
        // Si c'est un enseignant, configurer l'interface en conséquence
        configureForEnseignant();
    }
    
    private void configureColumnVisibility() {
        // Étudiant connecté : masquer les colonnes qu'il ne peut pas voir
        if (AuthContext.getCurrentEtudiant() != null) {
            // Les étudiants ne peuvent pas voir : ID, Étudiant, Module
            // Ils ne voient que : Note (Valeur)
            colId.setVisible(false);
            colId.setMinWidth(0);
            colId.setPrefWidth(0);
            colId.setMaxWidth(0);
            colEtudiant.setVisible(false);
            colEtudiant.setMinWidth(0);
            colEtudiant.setPrefWidth(0);
            colEtudiant.setMaxWidth(0);
            colModule.setVisible(false);
            colModule.setMinWidth(0);
            colModule.setPrefWidth(0);
            colModule.setMaxWidth(0);
        }
        // Enseignant : peut voir toutes les colonnes
        // Admin : peut voir toutes les colonnes
    }

    private void loadNotes() {
        // on récupère directement toutes les notes via le service pour éviter le lazy loading
        List<Note> notes = service.getAllNotes();
        
        // Si c'est un enseignant, filtrer pour ne montrer que les notes de ses modules
        Enseignant enseignantConnecte = AuthContext.getCurrentEnseignant();
        if (enseignantConnecte != null) {
            notes = notes.stream()
                    .filter(note -> {
                        Module module = note.getInscription().getModule();
                        return module != null && 
                               module.getEnseignant() != null && 
                               module.getEnseignant().getId().equals(enseignantConnecte.getId());
                    })
                    .collect(Collectors.toList());
        }
        
        noteData.setAll(notes);
        noteTable.setItems(noteData);
    }

    private void loadEtudiants() {
        List<Etudiant> etudiants = service.getAllEtudiants();
        etudiantCombo.setItems(FXCollections.observableArrayList(etudiants));
    }

    private void loadModules() {
        List<Module> modules;
        
        // Si c'est un enseignant, récupérer directement ses modules
        Enseignant enseignantConnecte = AuthContext.getCurrentEnseignant();
        if (enseignantConnecte != null) {
            modules = service.getModulesByEnseignant(enseignantConnecte);
        } else {
            // Admin : tous les modules
            modules = service.getAllModules();
        }
        
        moduleCombo.setItems(FXCollections.observableArrayList(modules));
        
        // Si l'enseignant a au moins un module, le sélectionner automatiquement
        if (enseignantConnecte != null && !modules.isEmpty()) {
            moduleCombo.setValue(modules.get(0));
        }
    }
    
    private void configureForEnseignant() {
        Enseignant enseignantConnecte = AuthContext.getCurrentEnseignant();
        if (enseignantConnecte != null) {
            // Désactiver le ComboBox de module pour l'enseignant
            moduleCombo.setDisable(true);
            // Si l'enseignant n'a qu'un seul module, on peut aussi le masquer visuellement
            // mais pour l'instant on le laisse visible mais désactivé
        }
    }

    @FXML
    private void onSave() {
        try {
            Etudiant etudiant = etudiantCombo.getValue();
            Module module = moduleCombo.getValue();
            double valeur = Double.parseDouble(valeurField.getText());

            if (etudiant == null || module == null) {
                showError("Erreur", "Veuillez sélectionner un étudiant et un module.");
                return;
            }

            // Vérifier que l'enseignant ne peut enregistrer une note que pour ses propres modules
            Enseignant enseignantConnecte = AuthContext.getCurrentEnseignant();
            if (enseignantConnecte != null) {
                if (module.getEnseignant() == null || 
                    !module.getEnseignant().getId().equals(enseignantConnecte.getId())) {
                    showError("Erreur", "Vous ne pouvez enregistrer des notes que pour vos propres modules.");
                    return;
                }
            }

            // Vérifier si une note existe déjà pour cet étudiant et ce module
            if (service.noteExistsForEtudiantModule(etudiant, module)) {
                showError("Note déjà enregistrée", 
                    "Une note a déjà été enregistrée pour l'étudiant " + 
                    etudiant.getNom() + " " + etudiant.getPrenom() + 
                    " dans le module " + module.getNom() + ".\n" +
                    "Vous ne pouvez pas enregistrer une nouvelle note.");
                return;
            }

            // Chercher ou créer l'inscription
            List<Inscription> inscriptions = service.getAllInscriptions().stream()
                    .filter(ins -> ins.getEtudiant().getId().equals(etudiant.getId()) &&
                            ins.getModule().getId().equals(module.getId()))
                    .collect(Collectors.toList());

            Inscription inscription;
            if (inscriptions.isEmpty()) {
                service.inscrireEtudiant(etudiant, module);
                inscription = service.getAllInscriptions().stream()
                        .filter(ins -> ins.getEtudiant().getId().equals(etudiant.getId()) &&
                                ins.getModule().getId().equals(module.getId()))
                        .findFirst()
                        .orElse(null);
            } else {
                inscription = inscriptions.get(0);
            }

            if (inscription != null) {
                service.saisirNote(inscription, valeur);
                loadNotes();
                
                // Réinitialiser les champs du formulaire
                valeurField.clear();
                etudiantCombo.setValue(null);
                
                // Recharger les modules pour s'assurer que la liste est à jour
                // Pour les enseignants, le module reste sélectionné automatiquement
                // Pour les admins, réinitialiser la sélection du module
                if (enseignantConnecte != null) {
                    // Enseignant : recharger les modules et remettre le premier module sélectionné
                    loadModules();
                } else {
                    // Admin : recharger les modules et réinitialiser la sélection
                    loadModules();
                    // S'assurer que le ComboBox est activé et réinitialisé
                    moduleCombo.setDisable(false);
                    moduleCombo.setValue(null);
                    // Forcer la mise à jour du ComboBox
                    moduleCombo.getSelectionModel().clearSelection();
                }
                
                // Afficher un message de succès
                showSuccess("Succès", "La note a été enregistrée avec succès.");
            }
        } catch (NumberFormatException e) {
            showError("Erreur", "La note doit être un nombre valide.");
        } catch (IllegalArgumentException e) {
            showError("Erreur", e.getMessage());
        } catch (Exception ex) {
            showError("Erreur enregistrement", ex.getMessage());
        }
    }

    @FXML
    private void onSearch() {
        String filter = searchField.getText().toLowerCase();
        List<Note> filtered = noteData.stream()
                .filter(n -> {
                    String etudiant = n.getInscription().getEtudiant().getNom() + " " +
                            n.getInscription().getEtudiant().getPrenom();
                    String module = n.getInscription().getModule().getNom();
                    return etudiant.toLowerCase().contains(filter) || module.toLowerCase().contains(filter);
                })
                .collect(Collectors.toList());
        noteTable.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    private void onReset() {
        searchField.clear();
        loadNotes();
    }

    private void showError(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(header);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    
    private void showSuccess(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(header);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}

