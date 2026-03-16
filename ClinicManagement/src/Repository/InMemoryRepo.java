package Repository;

import Domain.BaseEntity;
import Domain.Pacient;
import Repository.Exceptions.DuplicateIdException;
import Repository.Exceptions.EntityNotFoundException;
import Repository.Exceptions.RepositoryException;
import Repository.Exceptions.ValidationException;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class InMemoryRepo<T extends BaseEntity> implements Repository<T>, Iterable<T> {
    protected Set<T> data = new HashSet<>();

    @Override
    public void add(T elem) throws RepositoryException {
        if (elem == null) {
            throw new ValidationException("Elementul nu poate fi nul!");
        }
        if (data.contains(elem)) {
            throw new DuplicateIdException(elem.getId());
        }
        data.add(elem);
    }

    @Override
    public T findById(int id) throws RepositoryException {
        for (T entity : data) {
            if (entity.getId() == id) {
                return entity;
            }
        }
        throw new EntityNotFoundException(id);
    }

    @Override
    public Collection<T> findAll() {
        return new HashSet<>(data);
    }

    @Override
    public boolean exists(int id) {
        for (T entity : data) {
            if (entity.getId() == id) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int size() {
        return data.size();
    }

    @Override
    public void update(T newElem) throws RepositoryException {
        if (newElem == null) {
            throw new ValidationException("Elementul nu poate fi nul!");
        }
        T existing = findById(newElem.getId());
        data.remove(existing);
        data.add(newElem);
    }

    @Override
    public void delete(int id) throws RepositoryException {
        T existing = findById(id);
        data.remove(existing);
    }

    @Override
    public Iterator<T> iterator() {
        return data.iterator();
    }

    @Override
    public String toString() {
        return "InMemoryRepo{" +
                "data=" + data +
                '}';
    }

}
