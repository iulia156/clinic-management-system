package Repository;

import Domain.Programare;
import Repository.Exceptions.*;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Collection;
import java.util.List;

public class HibernateProgramareRepository implements Repository<Programare> {

    @Override
    public void add(Programare p) throws RepositoryException {
        if (p == null) {
            throw new ValidationException("Programarea nu poate fi null");
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(p);
            tx.commit();
        } catch (Exception e) {
            throw new RepositoryException("Eroare la adăugarea programării" + e);
        }
    }

    @Override
    public void update(Programare p) throws RepositoryException {
        if (p == null) {
            throw new ValidationException("Programarea nu poate fi null");
        }
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.merge(p);
            tx.commit();
        } catch (Exception e) {
            throw new RepositoryException("Eroare la actualizarea programării" + e);
        }
    }

    @Override
    public void delete(int id) throws RepositoryException {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Programare p = session.get(Programare.class, id);
            if (p == null) {
                throw new EntityNotFoundException(id);
            }

            session.remove(p);
            tx.commit();
        } catch (Exception e) {
            throw new RepositoryException("Eroare la ștergerea programării" + e);
        }
    }

    @Override
    public Programare findById(int id) throws RepositoryException {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Programare p = session.get(Programare.class, id);
            if (p == null) {
                throw new EntityNotFoundException(id);
            }
            return p;
        }
    }

    @Override
    public Collection<Programare> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Programare> list = session
                    .createQuery("from Programare", Programare.class)
                    .getResultList();
            return list;
        }
    }

    @Override
    public boolean exists(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Programare.class, id) != null;
        }
    }

    @Override
    public int size() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long count = session.createQuery(
                    "select count(p) from Programare p", Long.class
            ).getSingleResult();
            return count.intValue();
        }
    }
}
