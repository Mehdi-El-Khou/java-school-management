package com.school.dao;

import com.school.app.HibernateUtil;
import com.school.model.Enseignant;
import org.hibernate.Session;

public class EnseignantDAO extends GenericDAO<Enseignant> {
    public EnseignantDAO() {
        super(Enseignant.class);
    }

    public Enseignant findByEmailAndPassword(String email, String password) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Enseignant e where e.email = :mail and e.motDePasse = :pwd",
                    Enseignant.class)
                .setParameter("mail", email)
                .setParameter("pwd", password)
                .uniqueResult();
        }
    }
}


