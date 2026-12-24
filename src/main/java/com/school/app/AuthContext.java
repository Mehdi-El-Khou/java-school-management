package com.school.app;

import com.school.model.Enseignant;
import com.school.model.Etudiant;

public class AuthContext {
    public enum Role {
        ADMIN, ENSEIGNANT, ETUDIANT
    }

    private static Role currentRole;
    private static Enseignant currentEnseignant;
    private static Etudiant currentEtudiant;

    public static void setAdmin() {
        currentRole = Role.ADMIN;
        currentEnseignant = null;
        currentEtudiant = null;
    }

    public static void setEnseignant(Enseignant enseignant) {
        currentRole = Role.ENSEIGNANT;
        currentEnseignant = enseignant;
        currentEtudiant = null;
    }

    public static void setEtudiant(Etudiant etudiant) {
        currentRole = Role.ETUDIANT;
        currentEnseignant = null;
        currentEtudiant = etudiant;
    }

    public static Role getCurrentRole() {
        return currentRole;
    }

    public static Enseignant getCurrentEnseignant() {
        return currentEnseignant;
    }

    public static Etudiant getCurrentEtudiant() {
        return currentEtudiant;
    }

    public static void clear() {
        currentRole = null;
        currentEnseignant = null;
        currentEtudiant = null;
    }
}

