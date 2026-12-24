package com.school.service;

import com.school.app.AuthContext;
import com.school.dao.EnseignantDAO;
import com.school.dao.EtudiantDAO;
import com.school.model.Enseignant;
import com.school.model.Etudiant;

public class AuthService {

    private final EnseignantDAO enseignantDAO = new EnseignantDAO();
    private final EtudiantDAO etudiantDAO = new EtudiantDAO();

    public boolean login(String identifiant, String password) {
        // Admin (hardcodé pour simplifier)
        if ("admin".equals(identifiant) && "admin123".equals(password)) {
            AuthContext.setAdmin();
            return true;
        }

        // Enseignant : email + mot de passe
        Enseignant enseignant = enseignantDAO.findByEmailAndPassword(identifiant, password);
        if (enseignant != null) {
            AuthContext.setEnseignant(enseignant);
            return true;
        }

        // Étudiant : email + mot de passe
        Etudiant etudiant = etudiantDAO.findByEmailAndPassword(identifiant, password);
        if (etudiant != null) {
            AuthContext.setEtudiant(etudiant);
            return true;
        }

        return false; // identifiants invalides
    }
}

