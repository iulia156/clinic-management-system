package Repository;

import Domain.Pacient;
import Repository.Exceptions.*;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.Collection;
import java.util.HashSet;

public class SQLPacientRepository implements Repository<Pacient>, AutoCloseable {

    private final String JDBC_URL;
    private Connection conn;

    public SQLPacientRepository(String dbPath) {
        this.JDBC_URL = "jdbc:sqlite:" + dbPath;
        openConnection();
        createSchema();
    }

    private void openConnection() {
        try {
            SQLiteDataSource ds = new SQLiteDataSource();
            ds.setUrl(JDBC_URL);
            conn = ds.getConnection();
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la conectarea cu baza de date", e);
        }
    }

    private void createSchema() {
        String sql = """
            CREATE TABLE IF NOT EXISTS pacienti(
                id INTEGER PRIMARY KEY,
                nume TEXT NOT NULL,
                prenume TEXT NOT NULL,
                varsta INTEGER
            );
            """;

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelei", e);
        }
    }

    @Override
    public void add(Pacient p) throws RepositoryException {
        if (p == null) {
            throw new ValidationException("Pacientul nu poate fi null");
        }

        if (exists(p.getId())) {
            throw new DuplicateIdException(p.getId());
        }

        String sql = "INSERT INTO pacienti(id, nume, prenume, varsta) VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setString(2, p.getNume());
            ps.setString(3, p.getPrenume());
            ps.setInt(4, p.getVarsta());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la adăugarea pacientului" + e.getMessage());
        }
    }

    @Override
    public void update(Pacient p) throws RepositoryException {
        if (p == null) {
            throw new ValidationException("Pacientul nu poate fi null");
        }

        String sql = """
            UPDATE pacienti
            SET nume = ?, prenume = ?, varsta = ?
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNume());
            ps.setString(2, p.getPrenume());
            ps.setInt(3, p.getVarsta());
            ps.setInt(4, p.getId());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new EntityNotFoundException(p.getId());
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la actualizarea pacientului" + e.getMessage());
        }
    }

    @Override
    public void delete(int id) throws RepositoryException {
        String sql = "DELETE FROM pacienti WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new EntityNotFoundException(id);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la ștergerea pacientului" + e.getMessage());
        }
    }

    @Override
    public Pacient findById(int id) throws RepositoryException {
        String sql = "SELECT * FROM pacienti WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pacient(
                            rs.getInt("id"),
                            rs.getString("nume"),
                            rs.getString("prenume"),
                            rs.getInt("varsta")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la căutarea pacientului" + e.getMessage());
        }

        throw new EntityNotFoundException(id);
    }

    @Override
    public Collection<Pacient> findAll() {
        Collection<Pacient> result = new HashSet<>();
        String sql = "SELECT * FROM pacienti";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new Pacient(
                        rs.getInt("id"),
                        rs.getString("nume"),
                        rs.getString("prenume"),
                        rs.getInt("varsta")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la citirea pacienților", e);
        }

        return result;
    }

    @Override
    public boolean exists(int id) {
        String sql = "SELECT 1 FROM pacienti WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la verificarea existenței", e);
        }
    }

    @Override
    public int size() {
        String sql = "SELECT COUNT(*) FROM pacienti";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.getInt(1);

        } catch (SQLException e) {
            throw new RuntimeException("Eroare la calcularea dimensiunii", e);
        }
    }

    @Override
    public void close() {
        try {
            if (conn != null) conn.close();
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la închiderea conexiunii", e);
        }
    }
}
