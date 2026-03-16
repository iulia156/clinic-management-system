package Repository;

import Domain.BaseEntity;
import Repository.Exceptions.RepositoryException;
import java.util.Collection;

public class TextFileRepository<T extends BaseEntity> extends AbstractFileRepo<T> {

    public TextFileRepository(String fileName, BaseEntityConverter<T> converter) {
        super(fileName,  converter);
        loadFile();
    }

    @Override
    public void add(T elem) throws RepositoryException {
        super.add(elem);
        saveFile();
    }

    @Override
    public void update(T newElem) throws RepositoryException {
        super.update(newElem);
        saveFile();
    }

    @Override
    public void delete(int id) throws RepositoryException {
        super.delete(id);
        saveFile();
    }

    @Override
    public T findById(int id) throws RepositoryException {
        return super.findById(id);
    }

    @Override
    public Collection<T> findAll() {
        return super.findAll();
    }

    @Override
    public boolean exists(int id) {
        return super.exists(id);
    }

    @Override
    public int size() {
        return super.size();
    }
}
