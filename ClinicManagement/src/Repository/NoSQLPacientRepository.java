package Repository;

import Domain.Pacient;
import Repository.Exceptions.*;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.Collection;
import java.util.HashSet;

import static com.mongodb.client.model.Filters.eq;

public class NoSQLPacientRepository implements Repository<Pacient> {

    private final MongoClient client;
    private final MongoDatabase database;
    private final MongoCollection<Document> collection;

    public NoSQLPacientRepository(String dbName, String collectionName) {
        client = MongoClients.create("mongodb://localhost:27017");
        database = client.getDatabase(dbName);
        collection = database.getCollection(collectionName);
    }

    @Override
    public void add(Pacient p) throws RepositoryException {
        if (p == null) throw new ValidationException("Pacientul nu poate fi null");
        if (exists(Math.toIntExact(p.getId()))) throw new DuplicateIdException(Math.toIntExact(p.getId()));

        Document doc = new Document()
                .append("id", p.getId())
                .append("nume", p.getNume())
                .append("prenume", p.getPrenume())
                .append("varsta", p.getVarsta());

        collection.insertOne(doc);
    }

    @Override
    public void update(Pacient p) throws RepositoryException {
        if (p == null) throw new ValidationException("Pacientul nu poate fi null");
        if (!exists(Math.toIntExact(p.getId()))) throw new EntityNotFoundException(Math.toIntExact(p.getId()));

        Document update = new Document("$set", new Document()
                .append("nume", p.getNume())
                .append("prenume", p.getPrenume())
                .append("varsta", p.getVarsta())
        );

        collection.updateOne(eq("id", p.getId()), update);
    }

    @Override
    public void delete(int id) throws RepositoryException {
        if (!exists(id)) throw new EntityNotFoundException(id);
        collection.deleteOne(eq("id", id));
    }

    @Override
    public Pacient findById(int id) throws RepositoryException {
        Document doc = collection.find(eq("id", id)).first();
        if (doc == null) throw new EntityNotFoundException(id);

        return new Pacient(
                doc.getInteger("id"),
                doc.getString("nume"),
                doc.getString("prenume"),
                doc.getInteger("varsta")
        );
    }

    @Override
    public Collection<Pacient> findAll() {
        Collection<Pacient> result = new HashSet<>();
        for (Document doc : collection.find()) {
            result.add(new Pacient(
                    doc.getInteger("id"),
                    doc.getString("nume"),
                    doc.getString("prenume"),
                    doc.getInteger("varsta")
            ));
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
