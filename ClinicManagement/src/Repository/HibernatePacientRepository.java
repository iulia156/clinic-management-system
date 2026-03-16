package Repository;

import Domain.Pacient;
import Repository.Exceptions.*;
import org.hibernate.Session;

import java.util.Collection;

public class HibernatePacientRepository implements Repository<Pacient> {

    @Override
    public void add(Pacient p) throws RepositoryException {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.persist(p);
            session.getTransaction().commit();
        }
    }

    @Override
    public void update(Pacient p) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.merge(p);
            session.getTransaction().commit();
        }
    }

    @Override
    public void delete(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            Pacient p = session.get(Pacient.class, id);
            if (p != null) session.remove(p);
            session.getTransaction().commit();
        }
    }

    @Override
    public Pacient findById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Pacient.class, id);
        }
    }

    @Override
    public Collection<Pacient> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Pacient", Pacient.class).list();
        }
    }

    @Override
    public boolean exists(int id) {
        return findById(id) != null;
    }

    @Override
    public int size() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("select count(p) from Pacient p", Long.class)
                    .uniqueResult()
                    .intValue();
        }
    }
}
