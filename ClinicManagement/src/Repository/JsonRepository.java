package Repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import Domain.BaseEntity;
import Repository.Exceptions.RepositoryException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;

public class JsonRepository<E extends BaseEntity> extends InMemoryRepo<E> {
    private final Path file;
    private final ObjectMapper objectMapper;
    private final Class<E> entityClass;

    public JsonRepository(Path fileName, Class<E> usedClass) {
        this.file = fileName;
        this.objectMapper = new ObjectMapper();
        this.entityClass = usedClass;
        loadFile();
    }

    private void loadFile() {
        if (!Files.exists(file)) {
            System.out.println("Fisierul json nu există, se creeaza un repo nou");
            return;
        }

        try (var reader = Files.newBufferedReader(file)) {
            List<E> list = objectMapper.readValue(reader, objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, entityClass));
            for (E e : list) {
                super.add(e);
            }

        } catch (IOException ex) {
            throw new RuntimeException("Eroare la citirea JSON: " + ex.getMessage(), ex);
        } catch (RepositoryException e) {
            throw new RuntimeException("Eroare la salvarea in memorie: " + e.getMessage(), e);
        }
    }

    private void saveFile() {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (var writer = Files.newBufferedWriter(file)) {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(writer, super.findAll());
            }
        } catch (IOException ex) {
            throw new RuntimeException("Eroare la salvarea JSON: " + ex.getMessage(), ex);
        }
    }


    @Override
    public void add(E elem) throws RepositoryException {
        super.add(elem);
        saveFile();
    }

    @Override
    public E findById(int id) throws RepositoryException {
       return super.findById(id);
    }

    @Override
    public void update(E elem) throws RepositoryException {
        super.update(elem);
        saveFile();
    }

    @Override
    public void delete(int id) throws RepositoryException {
        super.delete(id);
        saveFile();
    }

    @Override
    public Collection<E> findAll() {
        return super.findAll();
    }
}
