package Repository;

import Domain.BaseEntity;
import Repository.Exceptions.RepositoryException;

import java.io.*;
import java.util.Collection;
import java.util.List;

public class BinaryFileRepository<E extends BaseEntity> extends InMemoryRepo<E> {
    private String fileName;

    public BinaryFileRepository(String fileName) {
        this.fileName = fileName;
        try {
            loadFile();
        }  catch (FileNotFoundException e) {
            System.out.println("Initializam un repository nou");
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private void loadFile() throws IOException, ClassNotFoundException {
        try(var is = new FileInputStream(fileName); var ois = new ObjectInputStream(is)) {
            this.data = (java.util.Set<E>) ois.readObject();
        }
    }

    private void saveFile() throws IOException {
        try(var os = new FileOutputStream(fileName); var oos = new ObjectOutputStream(os)) {
            oos.writeObject(data);
        }
    }

    @Override
    public void add(E elem) throws RepositoryException {
        super.add(elem);
        try {
            saveFile();
        } catch (IOException e) {
            throw new RepositoryException("Eroare la salvarea fisierului: " + e.getMessage());
        }
    }

    @Override
    public void update(E newElem) throws RepositoryException {
        super.update(newElem);
        try {
            saveFile();
        } catch (IOException e) {
            throw new RepositoryException("Eroare la salvarea fisierului: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) throws RepositoryException {
        super.delete(id);
        try {
            saveFile();
        } catch (IOException e) {
            throw new RepositoryException("Eroare la salvarea fisierului: " + e.getMessage());
        }

    }

    @Override
    public E findById(int id) throws RepositoryException {
        return super.findById(id);
    }

    @Override
    public Collection<E> findAll() {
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
