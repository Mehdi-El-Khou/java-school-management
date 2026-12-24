package com.school.dao;

import com.school.app.HibernateUtil;
import com.school.model.Etudiant;
import com.school.model.Inscription;
import org.hibernate.Session;

import java.util.List;

public class InscriptionDAO extends GenericDAO<Inscription> {
    public InscriptionDAO() {
        super(Inscription.class);
    }
    
    /**
     * Récupère toutes les inscriptions d'un étudiant directement depuis la base de données
     */
    public List<Inscription> findByEtudiant(Etudiant etudiant) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Inscription i where i.etudiant.id = :etudiantId",
                    Inscription.class
            ).setParameter("etudiantId", etudiant.getId())
             .list();
        }
    }
}


