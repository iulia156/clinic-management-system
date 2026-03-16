package Repository;

import Domain.Pacient;
import Domain.Programare;
import Repository.Exceptions.*;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.Collection;
import java.util.Date;
import java.util.HashSet;

import static com.mongodb.client.model.Filters.eq;

public class NoSQLProgramareRepository implements Repository<Programare> {

    private final MongoClient client;
    private final MongoDatabase database;
    private final MongoCollection<Document> collection;
    private final Repository<Pacient> pacientRepo;

    public NoSQLProgramareRepository(
            String dbName,
            String collectionName,
            Repository<Pacient> pacientRepo
    ) {
        this.client = MongoClients.create("mongodb://localhost:27017");
        this.database = client.getDatabase(dbName);
        this.collection = database.getCollection(collectionName);
        this.pacientRepo = pacientRepo;
    }

    @Override
    public void add(Programare p) throws RepositoryException {
        if (p == null)
            throw new ValidationException("Programarea nu poate fi null");

        if (exists(p.getId()))
            throw new DuplicateIdException(p.getId());
        pacientRepo.findById(p.getPacient().getId());

        Document doc = new Document()
                .append("id", p.getId())
                .append("pacient_id", p.getPacient().getId())
                .append("data", p.getData().getTime())
                .append("scop", p.getScopul_programarii());

        collection.insertOne(doc);
    }

    @Override
    public void update(Programare p) throws RepositoryException {
        if (p == null)
            throw new ValidationException("Programarea nu poate fi null");

        if (!exists(p.getId()))
            throw new EntityNotFoundException(p.getId());

        Document update = new Document("$set", new Document()
                .append("pacient_id", p.getPacient().getId())
                .append("data", p.getData().getTime())
                .append("scop", p.getScopul_programarii())
        );

        collection.updateOne(eq("id", p.getId()), update);
    }

    @Override
    public void delete(int id) throws RepositoryException {
        if (!exists(id))
            throw new EntityNotFoundException(id);

        collection.deleteOne(eq("id", id));
    }

    @Override
    public Programare findById(int id) throws RepositoryException {
        Document doc = collection.find(eq("id", id)).first();

        if (doc == null)
            throw new EntityNotFoundException(id);

        Pacient pacient = pacientRepo.findById(doc.getInteger("pacient_id"));
        Date data = new Date(doc.getLong("data"));

        return new Programare(
                doc.getInteger("id"),
                pacient,
                data,
                doc.getString("scop")
        );
    }

    @Override
    public Collection<Programare> findAll() {
        Collection<Programare> result = new HashSet<>();

        for (Document doc : collection.find()) {
            try {
                Pacient pacient = pacientRepo.findById(doc.getInteger("pacient_id"));
                Date data = new Date(doc.getLong("data"));

                result.add(new Programare(
                        doc.getInteger("id"),
                        pacient,
                        data,
                        doc.getString("scop")
                ));
            } catch (RepositoryException e) {
                throw new RuntimeException("Eroare la citirea programărilor", e);
            }
        }
        return result;
    }

    @Override
    public boolean exists(int id) {
        return collection.find(eq("id", id)).first() != null;
    }

    @Override
    public int size() {
        return (int) collection.countDocuments();
    }

    public void close() {
        client.close();
    }
}
