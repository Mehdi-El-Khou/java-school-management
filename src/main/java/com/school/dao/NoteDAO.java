package com.school.dao;

import com.school.app.HibernateUtil;
import com.school.model.Inscription;
import com.school.model.Note;
import org.hibernate.Session;

public class NoteDAO extends GenericDAO<Note> {
    public NoteDAO() {
        super(Note.class);
    }
    
    /**
     * Vérifie si une note existe déjà pour une inscription donnée
     */
    public boolean noteExistsForInscription(Inscription inscription) {
        if (inscription == null || inscription.getId() == null) {
            return false;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "select count(n.id) from Note n where n.inscription.id = :inscriptionId",
                    Long.class
            ).setParameter("inscriptionId", inscription.getId())
             .uniqueResult();
            return count != null && count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Vérifie directement dans la base de données si une note existe pour une inscription par son ID
     * Utilise une requête SQL native pour garantir l'exactitude
     */
    public boolean noteExistsForInscriptionId(Long inscriptionId) {
        if (inscriptionId == null) {
            return false;
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Utiliser une requête SQL native pour être absolument sûr
            // COUNT(*) retourne un BigInteger ou Number selon la base de données
            Object result = session.createNativeQuery(
                    "SELECT COUNT(*) FROM notes WHERE inscription_id = :inscriptionId"
            ).setParameter("inscriptionId", inscriptionId)
             .uniqueResult();
            
            if (result == null) {
                return false;
            }
            
            // Gérer différents types de retour (Long, BigInteger, Integer, etc.)
            if (result instanceof Number) {
                long count = ((Number) result).longValue();
                // Retourner true SEULEMENT si count > 0 (au moins une note existe)
                return count > 0;
            }
            
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            // En cas d'erreur, retourner false pour être sûr de ne pas générer un PDF incomplet
            return false;
        }
    }
    
    /**
     * Récupère la note existante pour une inscription donnée
     */
    public Note findByInscription(Inscription inscription) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Note n where n.inscription.id = :inscriptionId",
                    Note.class
            ).setParameter("inscriptionId", inscription.getId())
             .uniqueResult();
        }
    }
}


