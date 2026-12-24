package com.school.controller;

import com.school.app.AuthContext;
import com.school.dao.InscriptionDAO;
import com.school.dao.NoteDAO;
import com.school.model.Enseignant;
import com.school.model.Etudiant;
import com.school.model.Inscription;
import com.school.model.Module;
import com.school.model.Note;
import com.school.service.SchoolService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;

public class DashboardController {

    @FXML private TableView<SchoolService.EtudiantMoyenne> classementTable;
    @FXML private TableColumn<SchoolService.EtudiantMoyenne, Integer> colRang;
    @FXML private TableColumn<SchoolService.EtudiantMoyenne, String> colEtudiant;
    @FXML private TableColumn<SchoolService.EtudiantMoyenne, String> colFiliere;

    @FXML private TableView<ModuleNoteRow> studentNotesTable;
    @FXML private TableColumn<ModuleNoteRow, String> colModule;
    @FXML private TableColumn<ModuleNoteRow, String> colProf;
    @FXML private TableColumn<ModuleNoteRow, String> colNote;
    @FXML private TableColumn<ModuleNoteRow, String> colValidation;
    
    // Nouveau tableau pour les enseignants
    @FXML private TableView<EnseignantNoteRow> enseignantNotesTable;
    @FXML private TableColumn<EnseignantNoteRow, String> colEtudiantEnseignant;
    @FXML private TableColumn<EnseignantNoteRow, String> colFiliereEnseignant;
    @FXML private TableColumn<EnseignantNoteRow, String> colNoteEnseignant;
    @FXML private TableColumn<EnseignantNoteRow, String> colValidationEnseignant;
    
    // Tableau pour les admins
    @FXML private TableView<EnseignantNoteRow> adminNotesTable;
    @FXML private TableColumn<EnseignantNoteRow, String> colEtudiantAdmin;
    @FXML private TableColumn<EnseignantNoteRow, String> colFiliereAdmin;
    @FXML private TableColumn<EnseignantNoteRow, String> colNoteAdmin;
    @FXML private TableColumn<EnseignantNoteRow, String> colValidationAdmin;
    @FXML private TableColumn<EnseignantNoteRow, Void> colActionsAdmin;

    @FXML private HBox filtersBox;
    @FXML private TextField filiereFilterField;
    @FXML private Label titleLabel;
    @FXML private Label classementLabel;
    @FXML private Label detailsLabel;
    @FXML private Label enseignantTableLabel;
    @FXML private HBox enseignantButtonsBox;
    @FXML private HBox adminButtonsBox;
    @FXML private Label adminTableLabel;

    private final SchoolService service = new SchoolService();
    private final NoteDAO noteDAO = new NoteDAO();
    private final InscriptionDAO inscriptionDAO = new InscriptionDAO();
    private final ObservableList<SchoolService.EtudiantMoyenne> classementData = FXCollections.observableArrayList();
    private final ObservableList<ModuleNoteRow> studentNotesData = FXCollections.observableArrayList();
    private final ObservableList<EnseignantNoteRow> enseignantNotesData = FXCollections.observableArrayList();
    private final ObservableList<EnseignantNoteRow> adminNotesData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Colonnes classement (admin)
        colRang.setCellValueFactory(c -> {
            int index = classementData.indexOf(c.getValue()) + 1;
            return new javafx.beans.property.SimpleObjectProperty<>(index);
        });
        colEtudiant.setCellValueFactory(c -> {
            Etudiant e = c.getValue().getEtudiant();
            return new javafx.beans.property.SimpleStringProperty(e.getNom() + " " + e.getPrenom());
        });
        colFiliere.setCellValueFactory(c -> {
            String filiere = c.getValue().getEtudiant().getFiliere();
            return new javafx.beans.property.SimpleStringProperty(filiere != null ? filiere : "");
        });

        // Colonnes notes pour étudiant
        if (studentNotesTable != null) {
            colModule.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getModule()));
            colProf.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getProfesseur()));
            colNote.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNote()));
            colValidation.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getValidation()));
            
            // Formater la colonne validation avec des couleurs
            colValidation.setCellFactory(column -> new TableCell<ModuleNoteRow, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        // Appliquer des couleurs selon le statut
                        if (item.contains("Validé")) {
                            setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                        } else if (item.contains("Rattrapage")) {
                            setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                        } else if (item.contains("Redouble")) {
                            setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                        } else {
                            setStyle("");
                        }
                    }
                }
            });
        }
        
        // Colonnes pour le tableau enseignant
        if (enseignantNotesTable != null) {
            colEtudiantEnseignant.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEtudiant()));
            colFiliereEnseignant.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFiliere()));
            colNoteEnseignant.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNote()));
            colValidationEnseignant.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getValidation()));
            
            // Formater la colonne validation avec des couleurs
            colValidationEnseignant.setCellFactory(column -> new TableCell<EnseignantNoteRow, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        // Appliquer des couleurs selon le statut
                        if (item.contains("Validé")) {
                            setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                        } else if (item.contains("Rattrapage")) {
                            setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                        } else if (item.contains("Redouble")) {
                            setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                        } else {
                            setStyle("");
                        }
                    }
                }
            });
        }
        
        // Colonnes pour le tableau admin
        if (adminNotesTable != null) {
            colEtudiantAdmin.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEtudiant()));
            colFiliereAdmin.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFiliere()));
            colNoteAdmin.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNote()));
            colValidationAdmin.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getValidation()));
            
            // Formater la colonne validation avec des couleurs
            colValidationAdmin.setCellFactory(column -> new TableCell<EnseignantNoteRow, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        // Appliquer des couleurs selon le statut
                        if (item.contains("Validé")) {
                            setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                        } else if (item.contains("Rattrapage")) {
                            setStyle("-fx-text-fill: #ffc107; -fx-font-weight: bold;");
                        } else if (item.contains("Redouble")) {
                            setStyle("-fx-text-fill: #dc3545; -fx-font-weight: bold;");
                        } else if (item.contains("Pas complet")) {
                            setStyle("-fx-text-fill: #6c757d; -fx-font-weight: bold;");
                        } else {
                            setStyle("");
                        }
                    }
                }
            });
            
            // Colonne Actions avec bouton PDF
            colActionsAdmin.setCellFactory(column -> new TableCell<EnseignantNoteRow, Void>() {
                private final Button pdfButton = new Button("📄 PDF");
                
                {
                    pdfButton.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 5 10;");
                    pdfButton.setOnAction(event -> {
                        EnseignantNoteRow row = getTableView().getItems().get(getIndex());
                        if (row.getEtudiantObject() != null) {
                            generateBulletinPDF(row.getEtudiantObject());
                        }
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                    } else {
                        setGraphic(pdfButton);
                    }
                }
            });
        }

        // Mettre à jour le titre selon le rôle
        if (AuthContext.getCurrentEnseignant() != null) {
            if (titleLabel != null) {
                titleLabel.setText("📊 Tableau de bord - Notes des étudiants");
            }
        } else if (AuthContext.getCurrentEnseignant() == null && AuthContext.getCurrentEtudiant() == null) {
            // Admin
            if (titleLabel != null) {
                titleLabel.setText("📊 Tableau de bord - Notes de tous les étudiants");
            }
        }
        
        configureColumnVisibility();
        
        // Ajouter un listener pour la sélection d'étudiant dans le tableau de classement (uniquement pour admin)
        if (AuthContext.getCurrentEnseignant() == null && AuthContext.getCurrentEtudiant() == null) {
            classementTable.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldSel, newSel) -> {
                        if (newSel != null) {
                            // Charger les notes de l'étudiant sélectionné
                            loadStudentNotesForEnseignant(newSel.getEtudiant());
                        } else {
                            // Vider le tableau si aucun étudiant n'est sélectionné
                            studentNotesData.clear();
                            if (studentNotesTable != null) {
                                studentNotesTable.setItems(studentNotesData);
                            }
                        }
                    }
            );
        }
        
        loadClassement();
    }
    
    private void configureColumnVisibility() {
        // Étudiant connecté : masquer les colonnes du tableau de classement
        if (AuthContext.getCurrentEtudiant() != null) {
            // Masquer toutes les colonnes du tableau de classement
            colRang.setVisible(false);
            colRang.setMinWidth(0);
            colRang.setPrefWidth(0);
            colRang.setMaxWidth(0);
            colEtudiant.setVisible(false);
            colEtudiant.setMinWidth(0);
            colEtudiant.setPrefWidth(0);
            colEtudiant.setMaxWidth(0);
            colFiliere.setVisible(false);
            colFiliere.setMinWidth(0);
            colFiliere.setPrefWidth(0);
            colFiliere.setMaxWidth(0);
            
            // Pour les étudiants : masquer la colonne "Professeur" de leur tableau de notes
            if (colProf != null) {
                colProf.setVisible(false);
                colProf.setMinWidth(0);
                colProf.setPrefWidth(0);
                colProf.setMaxWidth(0);
            }
            return;
        }
        
        // Enseignant : masquer le tableau de classement et afficher uniquement le tableau enseignant
        if (AuthContext.getCurrentEnseignant() != null) {
            // Masquer le tableau de classement
            if (classementTable != null) {
                classementTable.setVisible(false);
                classementTable.setManaged(false);
            }
            // Masquer les labels du classement et détails
            if (classementLabel != null) {
                classementLabel.setVisible(false);
                classementLabel.setManaged(false);
            }
            if (detailsLabel != null) {
                detailsLabel.setVisible(false);
                detailsLabel.setManaged(false);
            }
            // Masquer les filtres
            if (filtersBox != null) {
                filtersBox.setVisible(false);
                filtersBox.setManaged(false);
            }
            // Masquer le tableau de notes étudiant
            if (studentNotesTable != null) {
                studentNotesTable.setVisible(false);
                studentNotesTable.setManaged(false);
            }
            // Afficher le tableau enseignant, son label et le bouton de réinitialisation
            if (enseignantNotesTable != null) {
                enseignantNotesTable.setVisible(true);
                enseignantNotesTable.setManaged(true);
            }
            if (enseignantButtonsBox != null) {
                enseignantButtonsBox.setVisible(true);
                enseignantButtonsBox.setManaged(true);
            }
            return;
        }
        
        // Admin : masquer le tableau de classement et afficher le tableau admin
        if (AuthContext.getCurrentEnseignant() == null && AuthContext.getCurrentEtudiant() == null) {
            // Masquer le tableau de classement
            if (classementTable != null) {
                classementTable.setVisible(false);
                classementTable.setManaged(false);
            }
            // Masquer les labels du classement et détails
            if (classementLabel != null) {
                classementLabel.setVisible(false);
                classementLabel.setManaged(false);
            }
            if (detailsLabel != null) {
                detailsLabel.setVisible(false);
                detailsLabel.setManaged(false);
            }
            // Masquer les filtres
            if (filtersBox != null) {
                filtersBox.setVisible(false);
                filtersBox.setManaged(false);
            }
            // Masquer le tableau de notes étudiant
            if (studentNotesTable != null) {
                studentNotesTable.setVisible(false);
                studentNotesTable.setManaged(false);
            }
            // Masquer le tableau enseignant
            if (enseignantNotesTable != null) {
                enseignantNotesTable.setVisible(false);
                enseignantNotesTable.setManaged(false);
            }
            if (enseignantButtonsBox != null) {
                enseignantButtonsBox.setVisible(false);
                enseignantButtonsBox.setManaged(false);
            }
            // Afficher le tableau admin, son label et le bouton de réinitialisation
            if (adminNotesTable != null) {
                adminNotesTable.setVisible(true);
                adminNotesTable.setManaged(true);
            }
            if (adminButtonsBox != null) {
                adminButtonsBox.setVisible(true);
                adminButtonsBox.setManaged(true);
            }
        }
    }

    private void loadClassement() {
        // Étudiant connecté : ne voir que ses propres notes
        if (AuthContext.getCurrentEtudiant() != null) {
            // Masquer le tableau classement et les filtres, afficher le tableau de notes
            classementTable.setVisible(false);
            classementTable.setManaged(false);
            filtersBox.setVisible(false);
            filtersBox.setManaged(false);
            studentNotesTable.setVisible(true);
            studentNotesTable.setManaged(true);

            loadStudentNotes(AuthContext.getCurrentEtudiant());
            return;
        }
        // Enseignant : charger les données dans le tableau enseignant
        else if (AuthContext.getCurrentEnseignant() != null) {
            loadEnseignantNotes();
            return; // Ne pas charger le classement pour les enseignants
        }
        // Admin : charger les données dans le tableau admin
        else {
            loadAdminNotes();
            return; // Ne pas charger le classement pour les admins
        }
    }
    
    private void loadStudentNotesForEnseignant(Etudiant etudiant) {
        if (etudiant == null) {
            studentNotesData.clear();
            if (studentNotesTable != null) {
                studentNotesTable.setItems(studentNotesData);
            }
            return;
        }
        
        studentNotesData.clear();

        // Charger TOUTES les inscriptions de l'étudiant (tous ses modules)
        List<Inscription> inscriptions = service.getInscriptionsByEtudiant(etudiant);
        
        for (Inscription ins : inscriptions) {
            Module module = ins.getModule();
            if (module != null) {
                ModuleNoteRow row = new ModuleNoteRow();
                row.module = module.getNom();
                
                // Afficher le nom du professeur du module
                if (module.getEnseignant() != null) {
                    row.professeur = module.getEnseignant().getNom();
                } else {
                    row.professeur = "Non assigné";
                }
                
                // Calculer la moyenne des notes pour ce module
                double moyenne = 0.0;
                if (ins.getNotes() != null && !ins.getNotes().isEmpty()) {
                    moyenne = ins.getNotes().stream()
                            .mapToDouble(n -> n.getValeur())
                            .average()
                            .orElse(Double.NaN);
                } else {
                    moyenne = Double.NaN;
                }
                
                if (Double.isNaN(moyenne)) {
                    row.note = "Pas encore saisie";
                    row.validation = "-";
                } else {
                    row.note = String.format("%.2f", moyenne);
                    // Calculer le statut de validation selon les règles :
                    // >= 10 : Validé
                    // < 10 et > 5 : Rattrapage
                    // <= 5 : Redouble tout l'année
                    if (moyenne >= 10) {
                        row.validation = "✓ Validé";
                    } else if (moyenne > 5) {
                        row.validation = "⚠ Rattrapage";
                    } else {
                        row.validation = "✗ Redouble tout l'année";
                    }
                }
                
                studentNotesData.add(row);
            }
        }
        
        // S'assurer que le tableau est visible et géré
        if (studentNotesTable != null) {
            studentNotesTable.setVisible(true);
            studentNotesTable.setManaged(true);
            studentNotesTable.setItems(studentNotesData);
        }
    }

    private void loadStudentNotes(Etudiant etudiant) {
        studentNotesData.clear();

        service.getInscriptionsByEtudiant(etudiant).forEach(ins -> {
            ModuleNoteRow row = new ModuleNoteRow();
            row.module = ins.getModule().getNom();
            row.professeur = ins.getModule().getEnseignant() != null ? ins.getModule().getEnseignant().getNom() : "";
            double moyenne = ins.getNotes().stream().mapToDouble(n -> n.getValeur()).average().orElse(Double.NaN);
            
            if (Double.isNaN(moyenne)) {
                row.note = "Pas encore saisie";
                row.validation = "-";
            } else {
                row.note = String.format("%.2f", moyenne);
                // Calculer le statut de validation selon les règles :
                // >= 10 : Validé
                // < 10 et > 5 : Rattrapage
                // <= 5 : Redouble tout l'année
                if (moyenne >= 10) {
                    row.validation = "✓ Validé";
                } else if (moyenne > 5) {
                    row.validation = "⚠ Rattrapage";
                } else {
                    row.validation = "✗ Redouble tout l'année";
                }
            }
            
            studentNotesData.add(row);
        });
        studentNotesTable.setItems(studentNotesData);
    }

    @FXML
    private void onFilter() {
        String filiereFilter = filiereFilterField.getText().toLowerCase();

        // Utiliser la liste déjà chargée (filtrée par enseignant si nécessaire)
        ObservableList<SchoolService.EtudiantMoyenne> filtered = FXCollections.observableArrayList();
        for (SchoolService.EtudiantMoyenne em : classementData) {
            Etudiant e = em.getEtudiant();
            if ((filiereFilter.isEmpty() || (e.getFiliere() != null && e.getFiliere().toLowerCase().contains(filiereFilter)))) {
                filtered.add(em);
            }
        }
        classementTable.setItems(filtered);
    }

    @FXML
    private void onReset() {
        filiereFilterField.clear();
        loadClassement();
    }
    
    @FXML
    private void onResetEnseignant() {
        // Recharger les notes des étudiants pour l'enseignant
        loadEnseignantNotes();
    }
    
    @FXML
    private void onResetAdmin() {
        // Recharger les notes de tous les étudiants pour l'admin
        loadAdminNotes();
    }

    private void showError(String header, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(header);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    
    private void showSuccess(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    
    @FXML
    private void generateBulletinPDF(Etudiant etudiant) {
        try {
            // ANALYSER ET VÉRIFIER DIRECTEMENT DANS LA BASE DE DONNÉES
            // Récupérer TOUTES les inscriptions de l'étudiant directement depuis la base de données
            List<Inscription> inscriptions = inscriptionDAO.findByEtudiant(etudiant);
            
            if (inscriptions == null || inscriptions.isEmpty()) {
                showError("Informations non complètes", 
                    "Impossible de générer le bulletin.\n\n" +
                    "Cet étudiant n'est inscrit à aucun module.\n" +
                    "Veuillez d'abord inscrire l'étudiant à des modules.");
                return;
            }
            
            // Vérifier DIRECTEMENT DANS LA BASE DE DONNÉES chaque inscription pour voir si elle a une note
            List<String> modulesSansNotes = new java.util.ArrayList<>();
            int totalModules = inscriptions.size();
            int modulesAvecNotes = 0;
            
            // VÉRIFICATION STRICTE : Pour chaque inscription, vérifier si une note existe dans la BD
            for (Inscription ins : inscriptions) {
                if (ins == null || ins.getId() == null) {
                    continue; // Ignorer les inscriptions invalides
                }
                
                // Vérification directe dans la base de données par ID d'inscription
                // Utiliser l'ID directement pour éviter les problèmes de session Hibernate
                boolean noteExiste = noteDAO.noteExistsForInscriptionId(ins.getId());
                
                // Récupérer les informations du module et de l'enseignant
                Module module = ins.getModule();
                String moduleNom = module != null ? module.getNom() : "Module inconnu";
                
                if (!noteExiste) {
                    // Module SANS note - AJOUTER à la liste des modules manquants
                    String enseignantNom = "Non assigné";
                    if (module != null && module.getEnseignant() != null) {
                        enseignantNom = module.getEnseignant().getNom();
                    }
                    modulesSansNotes.add("• " + moduleNom + " (Enseignant: " + enseignantNom + ")");
                } else {
                    // Module AVEC note
                    modulesAvecNotes++;
                }
            }
            
            // VÉRIFICATION CRITIQUE : Si AU MOINS UN module n'a pas de note, BLOQUER la génération
            // On vérifie que le nombre de modules avec notes = nombre total de modules
            boolean toutesNotesPresentes = (modulesAvecNotes == totalModules && modulesSansNotes.isEmpty());
            
            if (!toutesNotesPresentes) {
                // Il manque au moins une note - BLOQUER la génération
                StringBuilder message = new StringBuilder();
                message.append("Impossible de générer le bulletin.\n\n");
                message.append("Tous les enseignants n'ont pas encore saisi leurs notes pour cet étudiant.\n\n");
                message.append("Statut : ").append(modulesAvecNotes).append(" / ").append(totalModules).append(" modules notés\n\n");
                
                if (!modulesSansNotes.isEmpty()) {
                    message.append("Modules en attente de notes :\n");
                    for (String module : modulesSansNotes) {
                        message.append(module).append("\n");
                    }
                }
                message.append("\nVeuillez attendre que toutes les notes soient saisies avant de générer le bulletin.");
                
                showError("Informations non complètes", message.toString());
                return; // BLOQUER la génération - NE PAS CONTINUER
            }
            
            // Si on arrive ici, TOUTES les inscriptions ont des notes (modulesAvecNotes == totalModules)
            // On peut générer le PDF
            
            // Si toutes les notes sont présentes, continuer avec la génération
            // Ouvrir un dialogue pour choisir l'emplacement de sauvegarde
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Enregistrer le bulletin");
            fileChooser.setInitialFileName("Bulletin_" + etudiant.getNom() + "_" + etudiant.getPrenom() + ".pdf");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
            
            Stage stage = (Stage) adminNotesTable.getScene().getWindow();
            File file = fileChooser.showSaveDialog(stage);
            
            if (file == null) {
                return; // L'utilisateur a annulé
            }
            
            // Couleurs professionnelles
            DeviceRgb primaryColor = new DeviceRgb(30, 60, 114); // #1e3c72
            DeviceRgb secondaryColor = new DeviceRgb(42, 82, 152); // #2a5298
            DeviceRgb successColor = new DeviceRgb(40, 163, 74); // #28a745
            DeviceRgb warningColor = new DeviceRgb(255, 193, 7); // #ffc107
            DeviceRgb dangerColor = new DeviceRgb(220, 38, 38); // #dc3545
            DeviceRgb lightGray = new DeviceRgb(241, 245, 249); // #f1f5f9
            DeviceRgb whiteColor = new DeviceRgb(255, 255, 255); // Blanc
            DeviceRgb borderColor = new DeviceRgb(225, 232, 237); // #e1e8ed
            
            // Créer le document PDF avec marges
            PdfWriter writer = new PdfWriter(new FileOutputStream(file));
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            document.setMargins(50, 50, 50, 50);
            
            // ========== EN-TÊTE PROFESSIONNEL ==========
            Table headerTable = new Table(UnitValue.createPercentArray(new float[]{1}))
                    .useAllAvailableWidth()
                    .setMarginBottom(30);
            
            Cell headerCell = new Cell()
                    .setBackgroundColor(primaryColor)
                    .setPadding(25)
                    .setBorder(new SolidBorder(primaryColor, 0))
                    .setTextAlignment(TextAlignment.CENTER);
            
            Paragraph title = new Paragraph("BULLETIN DE NOTES")
                    .setFontSize(28)
                    .setBold()
                    .setFontColor(ColorConstants.WHITE)
                    .setMarginBottom(5);
            
            Paragraph subtitle = new Paragraph("Année Scolaire " + LocalDate.now().getYear() + " - " + (LocalDate.now().getYear() + 1))
                    .setFontSize(12)
                    .setFontColor(new DeviceRgb(255, 255, 255))
                    .setOpacity(0.9f);
            
            headerCell.add(title);
            headerCell.add(subtitle);
            headerTable.addCell(headerCell);
            document.add(headerTable);
            
            // ========== INFORMATIONS DE L'ÉTUDIANT ==========
            Table infoTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                    .useAllAvailableWidth()
                    .setMarginBottom(25);
            
            // Cellule gauche - Informations étudiant
            Cell infoLeftCell = new Cell()
                    .setBackgroundColor(lightGray)
                    .setPadding(20)
                    .setBorder(new SolidBorder(borderColor, 1));
            
            Paragraph studentLabel = new Paragraph("INFORMATIONS ÉTUDIANT")
                    .setFontSize(11)
                    .setBold()
                    .setFontColor(primaryColor)
                    .setMarginBottom(10);
            
            Paragraph studentName = new Paragraph("Nom et Prénom :")
                    .setFontSize(10)
                    .setMarginBottom(2);
            Paragraph studentNameValue = new Paragraph(etudiant.getNom() + " " + etudiant.getPrenom())
                    .setFontSize(12)
                    .setBold()
                    .setMarginBottom(8);
            
            Paragraph filiereLabel = new Paragraph("Filière :")
                    .setFontSize(10)
                    .setMarginBottom(2);
            Paragraph filiereValue = new Paragraph(etudiant.getFiliere() != null ? etudiant.getFiliere() : "Non spécifiée")
                    .setFontSize(12)
                    .setBold();
            
            infoLeftCell.add(studentLabel);
            infoLeftCell.add(studentName);
            infoLeftCell.add(studentNameValue);
            infoLeftCell.add(filiereLabel);
            infoLeftCell.add(filiereValue);
            
            // Cellule droite - Date et référence
            Cell infoRightCell = new Cell()
                    .setBackgroundColor(lightGray)
                    .setPadding(20)
                    .setBorder(new SolidBorder(borderColor, 1));
            
            Paragraph dateLabel = new Paragraph("DATE D'ÉMISSION")
                    .setFontSize(11)
                    .setBold()
                    .setFontColor(primaryColor)
                    .setMarginBottom(10);
            
            Paragraph dateValue = new Paragraph(LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.FRENCH)))
                    .setFontSize(12)
                    .setBold()
                    .setMarginBottom(8);
            
            Paragraph refLabel = new Paragraph("Référence :")
                    .setFontSize(10)
                    .setMarginBottom(2);
            Paragraph refValue = new Paragraph("BUL-" + etudiant.getId() + "-" + LocalDate.now().getYear())
                    .setFontSize(10)
                    .setFontColor(new DeviceRgb(100, 100, 100));
            
            infoRightCell.add(dateLabel);
            infoRightCell.add(dateValue);
            infoRightCell.add(refLabel);
            infoRightCell.add(refValue);
            
            infoTable.addCell(infoLeftCell);
            infoTable.addCell(infoRightCell);
            document.add(infoTable);
            
            // ========== TABLEAU DES NOTES ==========
            // Réutiliser la variable inscriptions déjà déclarée plus haut
            
            if (inscriptions.isEmpty()) {
                Paragraph noData = new Paragraph("Aucune inscription enregistrée.")
                        .setFontSize(12)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setPadding(20)
                        .setFontColor(new DeviceRgb(100, 100, 100));
                document.add(noData);
            } else {
                // Créer un tableau professionnel pour les notes
                Table notesTable = new Table(UnitValue.createPercentArray(new float[]{3, 2.5f, 1.5f, 1.5f, 1.5f}))
                        .useAllAvailableWidth()
                        .setMarginBottom(25);
                
                // En-têtes du tableau avec style professionnel
                String[] headers = {"Module", "Enseignant", "Coeff.", "Note", "Moyenne"};
                for (String header : headers) {
                    Cell tableHeaderCell = new Cell()
                            .setBackgroundColor(secondaryColor)
                            .setPadding(12)
                            .setBorder(new SolidBorder(borderColor, 1))
                            .setTextAlignment(TextAlignment.CENTER)
                            .setVerticalAlignment(VerticalAlignment.MIDDLE);
                    
                    Paragraph headerText = new Paragraph(header)
                            .setFontSize(11)
                            .setBold()
                            .setFontColor(ColorConstants.WHITE);
                    
                    tableHeaderCell.add(headerText);
                    notesTable.addHeaderCell(tableHeaderCell);
                }
                
                // Remplir le tableau avec les notes
                double sommePonderee = 0;
                double sommeCoeff = 0;
                boolean isEven = false;
                
                for (Inscription ins : inscriptions) {
                    Module module = ins.getModule();
                    String moduleNom = module.getNom();
                    String enseignantNom = module.getEnseignant() != null ? module.getEnseignant().getNom() : "Non assigné";
                    double coefficient = module.getCoefficient();
                    
                    // Calculer la moyenne des notes pour ce module
                    double moyenneModule = 0;
                    if (ins.getNotes() != null && !ins.getNotes().isEmpty()) {
                        moyenneModule = ins.getNotes().stream()
                                .mapToDouble(Note::getValeur)
                                .average()
                                .orElse(0.0);
                    }
                    
                    // Alterner les couleurs de fond pour les lignes
                    DeviceRgb rowColor = isEven ? lightGray : whiteColor;
                    isEven = !isEven;
                    
                    // Cellule Module
                    Cell moduleCell = new Cell()
                            .setBackgroundColor(rowColor)
                            .setPadding(10)
                            .setBorder(new SolidBorder(borderColor, 1))
                            .setVerticalAlignment(VerticalAlignment.MIDDLE);
                    moduleCell.add(new Paragraph(moduleNom).setFontSize(11));
                    notesTable.addCell(moduleCell);
                    
                    // Cellule Enseignant
                    Cell enseignantCell = new Cell()
                            .setBackgroundColor(rowColor)
                            .setPadding(10)
                            .setBorder(new SolidBorder(borderColor, 1))
                            .setVerticalAlignment(VerticalAlignment.MIDDLE);
                    enseignantCell.add(new Paragraph(enseignantNom).setFontSize(10));
                    notesTable.addCell(enseignantCell);
                    
                    // Cellule Coefficient
                    Cell coeffCell = new Cell()
                            .setBackgroundColor(rowColor)
                            .setPadding(10)
                            .setBorder(new SolidBorder(borderColor, 1))
                            .setTextAlignment(TextAlignment.CENTER)
                            .setVerticalAlignment(VerticalAlignment.MIDDLE);
                    coeffCell.add(new Paragraph(String.format("%.1f", coefficient)).setFontSize(11));
                    notesTable.addCell(coeffCell);
                    
                    // Cellule Note
                    Cell noteCell = new Cell()
                            .setBackgroundColor(rowColor)
                            .setPadding(10)
                            .setBorder(new SolidBorder(borderColor, 1))
                            .setTextAlignment(TextAlignment.CENTER)
                            .setVerticalAlignment(VerticalAlignment.MIDDLE);
                    
                    if (moyenneModule > 0) {
                        Paragraph noteText = new Paragraph(String.format("%.2f", moyenneModule))
                                .setFontSize(11)
                                .setBold();
                        noteCell.add(noteText);
                        sommePonderee += moyenneModule * coefficient;
                        sommeCoeff += coefficient;
                    } else {
                        noteCell.add(new Paragraph("Non noté")
                                .setFontSize(10)
                                .setFontColor(new DeviceRgb(150, 150, 150)));
                    }
                    notesTable.addCell(noteCell);
                    
                    // Cellule Moyenne
                    Cell moyenneCell = new Cell()
                            .setBackgroundColor(rowColor)
                            .setPadding(10)
                            .setBorder(new SolidBorder(borderColor, 1))
                            .setTextAlignment(TextAlignment.CENTER)
                            .setVerticalAlignment(VerticalAlignment.MIDDLE);
                    
                    if (moyenneModule > 0) {
                        moyenneCell.add(new Paragraph(String.format("%.2f", moyenneModule))
                                .setFontSize(11)
                                .setBold());
                    } else {
                        moyenneCell.add(new Paragraph("-")
                                .setFontSize(10)
                                .setFontColor(new DeviceRgb(150, 150, 150)));
                    }
                    notesTable.addCell(moyenneCell);
                }
                
                document.add(notesTable);
                
                // ========== RÉSUMÉ ET STATUT ==========
                if (sommeCoeff > 0) {
                    double moyenneGenerale = sommePonderee / sommeCoeff;
                    
                    // Tableau de résumé
                    Table summaryTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                            .useAllAvailableWidth()
                            .setMarginTop(20);
                    
                    // Cellule moyenne générale
                    Cell moyenneCell = new Cell()
                            .setBackgroundColor(primaryColor)
                            .setPadding(20)
                            .setBorder(new SolidBorder(borderColor, 1))
                            .setTextAlignment(TextAlignment.CENTER);
                    
                    Paragraph moyenneLabel = new Paragraph("MOYENNE GÉNÉRALE")
                            .setFontSize(11)
                            .setBold()
                            .setFontColor(ColorConstants.WHITE)
                            .setMarginBottom(8);
                    
                    Paragraph moyenneValue = new Paragraph(String.format("%.2f / 20", moyenneGenerale))
                            .setFontSize(24)
                            .setBold()
                            .setFontColor(ColorConstants.WHITE);
                    
                    moyenneCell.add(moyenneLabel);
                    moyenneCell.add(moyenneValue);
                    
                    // Cellule statut
                    Cell statutCell = new Cell()
                            .setPadding(20)
                            .setBorder(new SolidBorder(borderColor, 1))
                            .setTextAlignment(TextAlignment.CENTER);
                    
                    String statut;
                    DeviceRgb statutColor;
                    if (moyenneGenerale >= 10) {
                        statut = "VALIDÉ";
                        statutColor = successColor;
                    } else if (moyenneGenerale > 5) {
                        statut = "RATTRAPAGE";
                        statutColor = warningColor;
                    } else {
                        statut = "REDOUBLEMENT";
                        statutColor = dangerColor;
                    }
                    
                    statutCell.setBackgroundColor(statutColor);
                    
                    Paragraph statutLabel = new Paragraph("STATUT")
                            .setFontSize(11)
                            .setBold()
                            .setFontColor(ColorConstants.WHITE)
                            .setMarginBottom(8);
                    
                    Paragraph statutValue = new Paragraph(statut)
                            .setFontSize(18)
                            .setBold()
                            .setFontColor(ColorConstants.WHITE);
                    
                    statutCell.add(statutLabel);
                    statutCell.add(statutValue);
                    
                    summaryTable.addCell(moyenneCell);
                    summaryTable.addCell(statutCell);
                    document.add(summaryTable);
                }
            }
            
            // ========== PIED DE PAGE ==========
            Paragraph footer = new Paragraph()
                    .setFontSize(9)
                    .setFontColor(new DeviceRgb(150, 150, 150))
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginTop(30)
                    .add("Ce document est généré automatiquement par le système de gestion scolaire.\n")
                    .add("Pour toute question, veuillez contacter l'administration.");
            
            document.add(footer);
            
            // Fermer le document
            document.close();
            
            showSuccess("Succès", "Le bulletin professionnel a été généré avec succès :\n" + file.getAbsolutePath());
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Erreur lors de la génération du PDF :\n" + e.getMessage());
        }
    }

    private void loadEnseignantNotes() {
        enseignantNotesData.clear();
        
        Enseignant enseignant = AuthContext.getCurrentEnseignant();
        if (enseignant == null) {
            return;
        }
        
        // Récupérer tous les modules de l'enseignant
        List<Module> modules = service.getModulesByEnseignant(enseignant);
        if (modules.isEmpty()) {
            if (enseignantNotesTable != null) {
                enseignantNotesTable.setItems(enseignantNotesData);
            }
            return;
        }
        
        // Récupérer tous les étudiants inscrits aux modules de l'enseignant
        java.util.Map<Long, Etudiant> etudiantsMap = new java.util.HashMap<>();
        java.util.Map<Long, java.util.List<Double>> notesParEtudiant = new java.util.HashMap<>();
        
        // Pour chaque module, récupérer les inscriptions (étudiants inscrits)
        for (Module module : modules) {
            List<Inscription> inscriptions = service.getAllInscriptions().stream()
                    .filter(ins -> ins.getModule().getId().equals(module.getId()))
                    .collect(Collectors.toList());
            
            for (Inscription ins : inscriptions) {
                Etudiant etudiant = ins.getEtudiant();
                if (etudiant == null) continue;
                
                // Stocker l'étudiant
                etudiantsMap.put(etudiant.getId(), etudiant);
                
                // Récupérer la note pour cette inscription (module de l'enseignant)
                if (ins.getNotes() != null && !ins.getNotes().isEmpty()) {
                    double note = ins.getNotes().stream()
                            .mapToDouble(Note::getValeur)
                            .average()
                            .orElse(Double.NaN);
                    
                    if (!Double.isNaN(note)) {
                        notesParEtudiant.computeIfAbsent(etudiant.getId(), k -> new java.util.ArrayList<>()).add(note);
                    }
                }
            }
        }
        
        // Créer une ligne pour chaque étudiant avec sa note moyenne
        for (Etudiant etudiant : etudiantsMap.values()) {
            EnseignantNoteRow row = new EnseignantNoteRow();
            row.etudiant = etudiant.getNom() + " " + etudiant.getPrenom();
            row.filiere = etudiant.getFiliere() != null ? etudiant.getFiliere() : "";
            
            // Calculer la note moyenne pour tous les modules de l'enseignant
            List<Double> notes = notesParEtudiant.get(etudiant.getId());
            if (notes == null || notes.isEmpty()) {
                row.note = "Pas encore saisie";
                row.validation = "-";
            } else {
                double moyenne = notes.stream().mapToDouble(Double::doubleValue).average().orElse(Double.NaN);
                if (Double.isNaN(moyenne)) {
                    row.note = "Pas encore saisie";
                    row.validation = "-";
                } else {
                    row.note = String.format("%.2f", moyenne);
                    // Calculer le statut de validation
                    if (moyenne >= 10) {
                        row.validation = "✓ Validé";
                    } else if (moyenne > 5) {
                        row.validation = "⚠ Rattrapage";
                    } else {
                        row.validation = "✗ Redouble tout l'année";
                    }
                }
            }
            
            enseignantNotesData.add(row);
        }
        
        if (enseignantNotesTable != null) {
            enseignantNotesTable.setItems(enseignantNotesData);
        }
    }
    
    private void loadAdminNotes() {
        adminNotesData.clear();
        
        // Récupérer tous les étudiants
        List<Etudiant> etudiants = service.getAllEtudiants();
        
        // Pour chaque étudiant, vérifier ses notes pour tous les modules
        for (Etudiant etudiant : etudiants) {
            EnseignantNoteRow row = new EnseignantNoteRow();
            row.etudiant = etudiant.getNom() + " " + etudiant.getPrenom();
            row.etudiantObject = etudiant; // Stocker l'objet étudiant pour le PDF
            row.filiere = etudiant.getFiliere() != null ? etudiant.getFiliere() : "";
            
            // Récupérer toutes les inscriptions de l'étudiant
            List<Inscription> inscriptions = service.getInscriptionsByEtudiant(etudiant);
            
            // Vérifier si l'étudiant a des inscriptions
            if (inscriptions.isEmpty()) {
                row.note = "Pas d'inscription";
                row.validation = "Pas complet";
                adminNotesData.add(row);
                continue;
            }
            
            // Vérifier si toutes les notes sont présentes pour TOUS les modules où l'étudiant est inscrit
            // Un étudiant doit avoir une note pour chaque module où il est inscrit
            boolean toutesNotesPresentes = true;
            
            for (Inscription ins : inscriptions) {
                if (ins.getNotes() == null || ins.getNotes().isEmpty()) {
                    toutesNotesPresentes = false;
                    break; // Dès qu'une note manque, on sait que ce n'est pas complet
                }
            }
            
            // Si toutes les notes ne sont pas présentes, afficher "Pas complet"
            // On ne peut voir le statut de validation que si TOUTES les notes sont présentes
            if (!toutesNotesPresentes) {
                // Calculer une moyenne partielle si certaines notes existent
                double moyennePartielle = service.calculMoyenneEtudiant(etudiant);
                if (moyennePartielle > 0) {
                    row.note = String.format("%.2f", moyennePartielle) + " (partiel)";
                } else {
                    row.note = "Pas encore saisie";
                }
                row.validation = "Pas complet";
            } else {
                // Toutes les notes sont présentes : calculer la moyenne générale avec coefficients
                // La validation dépend de TOUTES les notes de TOUS les modules
                double moyenne = service.calculMoyenneEtudiant(etudiant);
                
                if (moyenne == 0) {
                    row.note = "Pas encore saisie";
                    row.validation = "Pas complet";
                } else {
                    row.note = String.format("%.2f", moyenne);
                    // Calculer le statut de validation basé sur la moyenne générale
                    if (moyenne >= 10) {
                        row.validation = "✓ Validé";
                    } else if (moyenne > 5) {
                        row.validation = "⚠ Rattrapage";
                    } else {
                        row.validation = "✗ Redouble tout l'année";
                    }
                }
            }
            
            adminNotesData.add(row);
        }
        
        if (adminNotesTable != null) {
            adminNotesTable.setItems(adminNotesData);
        }
    }

    public static class ModuleNoteRow {
        private String module;
        private String professeur;
        private String note;
        private String validation;

        public String getModule() { return module; }
        public String getProfesseur() { return professeur; }
        public String getNote() { return note; }
        public String getValidation() { return validation; }
    }
    
    public static class EnseignantNoteRow {
        private String etudiant;
        private Etudiant etudiantObject; // Pour le PDF
        private String filiere;
        private String note;
        private String validation;

        public String getEtudiant() { return etudiant; }
        public Etudiant getEtudiantObject() { return etudiantObject; }
        public String getFiliere() { return filiere; }
        public String getNote() { return note; }
        public String getValidation() { return validation; }
    }
}

