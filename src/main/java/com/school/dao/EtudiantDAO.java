package com.school.dao;

import com.school.app.HibernateUtil;
import com.school.model.Etudiant;
import org.hibernate.Session;

public class EtudiantDAO extends GenericDAO<Etudiant> {
    public EtudiantDAO() {
        super(Etudiant.class);
    }

    public Etudiant findByEmailAndPassword(String email, String password) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Etudiant e where e.email = :mail and e.motDePasse = :pwd",
                    Etudiant.class)
                .setParameter("mail", email)
                .setParameter("pwd", password)
                .uniqueResult();
        }
    }
}


