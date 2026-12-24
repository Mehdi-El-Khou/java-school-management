package com.school.dao;

import com.school.app.HibernateUtil;
import com.school.model.Enseignant;
import com.school.model.Module;
import org.hibernate.Session;

import java.util.List;

public class ModuleDAO extends GenericDAO<Module> {
    public ModuleDAO() {
        super(Module.class);
    }

    public boolean hasNotes(Long moduleId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "select count(n.id) from Note n where n.inscription.module.id = :mid",
                    Long.class
            ).setParameter("mid", moduleId)
             .uniqueResult();
            return count != null && count > 0;
        }
    }

    public List<Module> findByEnseignant(Enseignant enseignant) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "from Module m where m.enseignant.id = :enseignantId",
                    Module.class
            ).setParameter("enseignantId", enseignant.getId())
             .list();
        }
    }
}


