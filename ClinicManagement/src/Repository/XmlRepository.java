package Repository;

import Domain.BaseEntity;
import Repository.Exceptions.RepositoryException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class XmlRepository<E extends BaseEntity> extends InMemoryRepo<E> {
    private final Path file;
    private final XmlMapper xmlMapper;
    private final Class<E> entityClass;

    public XmlRepository(Path fileName, Class<E> usedClass) {
        this.file = fileName;
        this.xmlMapper = new XmlMapper();
        this.entityClass = usedClass;
        loadFile();
    }

    private void loadFile() {
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent() != null ? file.getParent() : Path.of("."));
                Files.writeString(file, "<root></root>");
                return;
            }

            if (Files.size(file) == 0) {
                System.out.println("Fisierul xml nu exista, se creează un repo nou");
                return;
            }

            try (var reader = Files.newBufferedReader(file)) {
                List<E> list = xmlMapper.readValue(reader,
                        xmlMapper.getTypeFactory().constructCollectionType(List.class, entityClass));

                for (E e : list) {
                    super.add(e);
                }
            }

        } catch (IOException ex) {
            throw new RuntimeException("Eroare la citirea xml: " + ex.getMessage(), ex);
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

            List<E> list = new ArrayList<>(super.findAll());

            try (var writer = Files.newBufferedWriter(file)) {
                xmlMapper.writerWithDefaultPrettyPrinter().writeValue(writer, list);
            }

        } catch (IOException ex) {
            throw new RuntimeException("Eroare la salvarea xml: " + ex.getMessage(), ex);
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
