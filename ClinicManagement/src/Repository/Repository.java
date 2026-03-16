package Repository;

import Domain.BaseEntity;
import Repository.Exceptions.DuplicateIdException;
import Repository.Exceptions.EntityNotFoundException;
import Repository.Exceptions.RepositoryException;
import Repository.Exceptions.ValidationException;

import java.util.Collection;

public interface Repository<T extends BaseEntity> {
    void add(T elem) throws RepositoryException;
    void update(T newElem) throws RepositoryException;
    void delete(int id) throws RepositoryException;
    T findById(int id) throws RepositoryException;
    Collection<T> findAll();
    boolean exists(int id);
    int size();
}
