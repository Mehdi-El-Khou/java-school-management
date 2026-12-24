package com.school.service;

import com.school.dao.EnseignantDAO;
import com.school.dao.EtudiantDAO;
import com.school.dao.InscriptionDAO;
import com.school.dao.ModuleDAO;
import com.school.dao.NoteDAO;
import com.school.model.Enseignant;
import com.school.model.Etudiant;
import com.school.model.Inscription;
import com.school.model.Module;
import com.school.model.Note;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SchoolService {

    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final EnseignantDAO enseignantDAO = new EnseignantDAO();
    private final ModuleDAO moduleDAO = new ModuleDAO();
    private final InscriptionDAO inscriptionDAO = new InscriptionDAO();
    private final NoteDAO noteDAO = new NoteDAO();

    // === CRUD Étudiant ===
    public List<Etudiant> getAllEtudiants() {
        return etudiantDAO.findAll();
    }

    public void saveEtudiant(Etudiant e) {
        etudiantDAO.saveOrUpdate(e);
    }

    public void deleteEtudiant(Etudiant e) {
        etudiantDAO.delete(e);
    }

    // === CRUD Enseignant ===
    public List<Enseignant> getAllEnseignants() {
        return enseignantDAO.findAll();
    }

    public void saveEnseignant(Enseignant e) {
        enseignantDAO.saveOrUpdate(e);
    }

    // === CRUD Module ===
    public List<Module> getAllModules() {
        return moduleDAO.findAll();
    }

    public List<Module> getModulesByEnseignant(Enseignant enseignant) {
        return moduleDAO.findByEnseignant(enseignant);
    }

    public void saveModule(Module m) {
        moduleDAO.saveOrUpdate(m);
    }

    public boolean deleteModule(Module m) {
        if (moduleDAO.hasNotes(m.getId())) {
            return false;
        }
        moduleDAO.delete(m);
        return true;
    }

    // === Inscriptions & Notes ===
    public List<Inscription> getAllInscriptions() {
        return inscriptionDAO.findAll();
    }

    public List<Inscription> getInscriptionsByEtudiant(Etudiant etudiant) {
        return getAllInscriptions().stream()
                .filter(ins -> ins.getEtudiant().getId().equals(etudiant.getId()))
                .collect(Collectors.toList());
    }

    // Récupérer toutes les notes directement (évite les problèmes de lazy loading sur Inscription.notes)
    public List<Note> getAllNotes() {
        return noteDAO.findAll();
    }

    public void inscrireEtudiant(Etudiant e, Module m) {
        Inscription ins = new Inscription();
        ins.setEtudiant(e);
        ins.setModule(m);
        inscriptionDAO.saveOrUpdate(ins);
    }

    public void saisirNote(Inscription ins, double valeur) {
        // Vérifier si une note existe déjà pour cette inscription
        if (noteDAO.noteExistsForInscription(ins)) {
            throw new IllegalArgumentException("Une note existe déjà pour cet étudiant dans ce module. " +
                    "Vous ne pouvez pas enregistrer une nouvelle note.");
        }
        
        Note n = new Note();
        n.setInscription(ins);
        n.setValeur(valeur);
        noteDAO.saveOrUpdate(n);
    }
    
    /**
     * Vérifie si une note existe déjà pour un étudiant et un module donnés
     */
    public boolean noteExistsForEtudiantModule(Etudiant etudiant, Module module) {
        List<Inscription> inscriptions = getAllInscriptions().stream()
                .filter(ins -> ins.getEtudiant().getId().equals(etudiant.getId()) &&
                        ins.getModule().getId().equals(module.getId()))
                .collect(Collectors.toList());
        
        if (inscriptions.isEmpty()) {
            return false;
        }
        
        Inscription inscription = inscriptions.get(0);
        return noteDAO.noteExistsForInscription(inscription);
    }
    
    /**
     * Vérifie si toutes les notes de tous les étudiants dans tous les modules sont entrées (pour admin)
     */
    public boolean toutesNotesEntreesPourTous() {
        List<Inscription> toutesInscriptions = getAllInscriptions();
        
        if (toutesInscriptions.isEmpty()) {
            return false;
        }
        
        // Vérifier directement dans la base de données que chaque inscription a au moins une note
        for (Inscription ins : toutesInscriptions) {
            if (!noteDAO.noteExistsForInscription(ins)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Vérifie si un enseignant a entré toutes les notes de son module à tous les étudiants
     */
    public boolean toutesNotesEntreesPourEnseignant(Enseignant enseignant) {
        List<Module> modulesEnseignant = getModulesByEnseignant(enseignant);
        
        if (modulesEnseignant.isEmpty()) {
            return false;
        }
        
        // Pour chaque module de l'enseignant, vérifier directement dans la base de données 
        // que tous les étudiants inscrits ont une note
        for (Module module : modulesEnseignant) {
            List<Inscription> inscriptions = getAllInscriptions().stream()
                    .filter(ins -> ins.getModule().getId().equals(module.getId()))
                    .collect(Collectors.toList());
            
            for (Inscription ins : inscriptions) {
                if (!noteDAO.noteExistsForInscription(ins)) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Vérifie si tous les enseignants ont entré leurs notes pour un étudiant donné
     */
    public boolean toutesNotesEntreesPourEtudiant(Etudiant etudiant) {
        // Récupérer toutes les inscriptions de l'étudiant
        List<Inscription> inscriptionsEtudiant = getInscriptionsByEtudiant(etudiant);
        
        if (inscriptionsEtudiant.isEmpty()) {
            return false;
        }
        
        // Vérifier directement dans la base de données que chaque inscription a au moins une note
        for (Inscription ins : inscriptionsEtudiant) {
            if (!noteDAO.noteExistsForInscription(ins)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Calcule la moyenne générale finale de tous les étudiants (pour admin)
     * Ne doit être appelée que si toutesNotesEntreesPourTous() retourne true
     */
    public double calculMoyenneGeneraleFinale() {
        List<Etudiant> tousEtudiants = getAllEtudiants();
        
        if (tousEtudiants.isEmpty()) {
            return 0.0;
        }
        
        double sommeMoyennes = 0.0;
        int nombreEtudiants = 0;
        
        for (Etudiant etudiant : tousEtudiants) {
            double moyenne = calculMoyenneEtudiant(etudiant);
            if (moyenne > 0.0) {
                sommeMoyennes += moyenne;
                nombreEtudiants++;
            }
        }
        
        return nombreEtudiants == 0 ? 0.0 : sommeMoyennes / nombreEtudiants;
    }
    
    /**
     * Calcule la moyenne générale finale pour les modules d'un enseignant
     * Ne doit être appelée que si toutesNotesEntreesPourEnseignant() retourne true
     */
    public double calculMoyenneGeneraleFinaleEnseignant(Enseignant enseignant) {
        List<Etudiant> tousEtudiants = getAllEtudiants();
        
        if (tousEtudiants.isEmpty()) {
            return 0.0;
        }
        
        double sommeMoyennes = 0.0;
        int nombreEtudiants = 0;
        
        for (Etudiant etudiant : tousEtudiants) {
            double moyenne = calculMoyenneEtudiantPourEnseignant(etudiant, enseignant);
            if (moyenne > 0.0) {
                sommeMoyennes += moyenne;
                nombreEtudiants++;
            }
        }
        
        return nombreEtudiants == 0 ? 0.0 : sommeMoyennes / nombreEtudiants;
    }

    // === Moyennes & classement ===
    public double calculMoyenneEtudiant(Etudiant e) {
        List<Inscription> insList = getAllInscriptions().stream()
                .filter(i -> i.getEtudiant().getId().equals(e.getId()))
                .collect(Collectors.toList());

        double somme = 0;
        double sommeCoeff = 0;

        for (Inscription ins : insList) {
            double moyenneModule = ins.getNotes().stream()
                    .mapToDouble(Note::getValeur)
                    .average()
                    .orElse(Double.NaN);
            if (!Double.isNaN(moyenneModule)) {
                double coeff = ins.getModule().getCoefficient();
                somme += moyenneModule * coeff;
                sommeCoeff += coeff;
            }
        }
        return sommeCoeff == 0 ? 0 : somme / sommeCoeff;
    }

    // Calculer la moyenne d'un étudiant uniquement pour les modules d'un enseignant
    public double calculMoyenneEtudiantPourEnseignant(Etudiant e, Enseignant enseignant) {
        List<Module> modulesEnseignant = getModulesByEnseignant(enseignant);
        if (modulesEnseignant.isEmpty()) {
            return 0;
        }

        List<Long> moduleIds = modulesEnseignant.stream()
                .map(Module::getId)
                .collect(Collectors.toList());

        List<Inscription> insList = getAllInscriptions().stream()
                .filter(i -> i.getEtudiant().getId().equals(e.getId()) &&
                        moduleIds.contains(i.getModule().getId()))
                .collect(Collectors.toList());

        double somme = 0;
        double sommeCoeff = 0;

        for (Inscription ins : insList) {
            double moyenneModule = ins.getNotes().stream()
                    .mapToDouble(Note::getValeur)
                    .average()
                    .orElse(Double.NaN);
            if (!Double.isNaN(moyenneModule)) {
                double coeff = ins.getModule().getCoefficient();
                somme += moyenneModule * coeff;
                sommeCoeff += coeff;
            }
        }
        return sommeCoeff == 0 ? 0 : somme / sommeCoeff;
    }

    // Obtenir les étudiants inscrits aux modules d'un enseignant
    public List<Etudiant> getEtudiantsByEnseignant(Enseignant enseignant) {
        List<Module> modulesEnseignant = getModulesByEnseignant(enseignant);
        if (modulesEnseignant.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> moduleIds = modulesEnseignant.stream()
                .map(Module::getId)
                .collect(Collectors.toList());

        return getAllInscriptions().stream()
                .filter(ins -> moduleIds.contains(ins.getModule().getId()))
                .map(Inscription::getEtudiant)
                .collect(Collectors.toMap(
                        Etudiant::getId,
                        e -> e,
                        (e1, e2) -> e1
                ))
                .values()
                .stream()
                .collect(Collectors.toList());
    }

    public List<EtudiantMoyenne> getClassement() {
        List<Etudiant> etudiants = getAllEtudiants();
        List<EtudiantMoyenne> list = new ArrayList<>();
        for (Etudiant e : etudiants) {
            double m = calculMoyenneEtudiant(e);
            list.add(new EtudiantMoyenne(e, m));
        }
        return list.stream()
                .sorted((a, b) -> Double.compare(b.getMoyenne(), a.getMoyenne()))
                .collect(Collectors.toList());
    }

    // Classement filtré pour un enseignant (seulement ses étudiants et leurs modules)
    public List<EtudiantMoyenne> getClassementByEnseignant(Enseignant enseignant) {
        List<Etudiant> etudiants = getEtudiantsByEnseignant(enseignant);
        List<EtudiantMoyenne> list = new ArrayList<>();
        for (Etudiant e : etudiants) {
            double m = calculMoyenneEtudiantPourEnseignant(e, enseignant);
            list.add(new EtudiantMoyenne(e, m));
        }
        return list.stream()
                .sorted((a, b) -> Double.compare(b.getMoyenne(), a.getMoyenne()))
                .collect(Collectors.toList());
    }

    // Classement pour un étudiant (seulement lui-même)
    public List<EtudiantMoyenne> getClassementForEtudiant(Etudiant etudiant) {
        List<EtudiantMoyenne> list = new ArrayList<>();
        double m = calculMoyenneEtudiant(etudiant);
        list.add(new EtudiantMoyenne(etudiant, m));
        return list;
    }

    public static class EtudiantMoyenne {
        private final Etudiant etudiant;
        private final double moyenne;

        public EtudiantMoyenne(Etudiant etudiant, double moyenne) {
            this.etudiant = etudiant;
            this.moyenne = moyenne;
        }

        public Etudiant getEtudiant() {
            return etudiant;
        }

        public double getMoyenne() {
            return moyenne;
        }
    }
}


