package Repository;

import Domain.BaseEntity;
import Repository.Exceptions.RepositoryException;

import java.io.*;
import java.util.Collection;

public abstract class AbstractFileRepo<E extends BaseEntity> extends InMemoryRepo<E> {
    protected String fileName;
    protected BaseEntityConverter<E> converter;

    public AbstractFileRepo(String fileName, BaseEntityConverter<E> converter) {
        this.fileName = fileName;
        this.converter = converter;
    }

    protected void loadFile(){
        try(BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while( (line = br.readLine()) != null ) {
                E entity = converter.convertStringToEntity(line);
                super.add(entity);
            }

        } catch(IOException e) {
            System.out.println("Fisierul nu a fost gasit, se creeaza un repo nou");
        } catch (RepositoryException e) {
            throw new RuntimeException("Eroare la citire: " + e.getMessage());
        }
    }

    protected void saveFile() {
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (E entity: super.findAll()) {
                bw.write(converter.convertToString(entity));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Eroare la salvarea fisierului: " + e.getMessage());
        }
    }

    @Override
    public void add(E entity) throws RepositoryException {
        super.add(entity);
        saveFile();
    }

    @Override
    public void update(E entity) throws RepositoryException {
        super.update(entity);
        saveFile();
    }

    @Override
    public void delete(int id) throws RepositoryException {
        super.delete(id);
        saveFile();
    }

    @Override
    public E findById(int id) throws RepositoryException {
        return super.findById(id);
    }

    @Override
    public Collection<E> findAll() {
        return super.findAll();
    }
}
