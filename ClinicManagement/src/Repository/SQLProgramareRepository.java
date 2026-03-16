package Repository;

import Domain.Pacient;
import Domain.Programare;
import Repository.Exceptions.*;
import org.sqlite.SQLiteDataSource;

import java.sql.*;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;

public class SQLProgramareRepository implements Repository<Programare>, AutoCloseable {

    private final String JDBC_URL;
    private final Repository<Pacient> pacientRepo;
    private Connection conn;

    public SQLProgramareRepository(String dbPath, Repository<Pacient> pacientRepo) {
        this.JDBC_URL = "jdbc:sqlite:" + dbPath;
        this.pacientRepo = pacientRepo;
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
            CREATE TABLE IF NOT EXISTS programari(
                id INTEGER PRIMARY KEY,
                pacient_id INTEGER NOT NULL,
                data INTEGER NOT NULL,
                scop TEXT NOT NULL,
                FOREIGN KEY (pacient_id) REFERENCES pacienti(id) ON DELETE CASCADE
            );
            """;

        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la crearea tabelei programari", e);
        }
    }


    @Override
    public void add(Programare p) throws RepositoryException {
        if (p == null) {
            throw new ValidationException("Programarea nu poate fi null");
        }

        if (exists(p.getId())) {
            throw new DuplicateIdException(p.getId());
        }

        int pacientId = p.getPacient().getId();

        pacientRepo.findById(pacientId);

        String sql = "INSERT INTO programari(id, pacient_id, data, scop)  VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            ps.setInt(2, pacientId);
            ps.setLong(3, p.getData().getTime());
            ps.setString(4, p.getScopul_programarii());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la adăugarea programării" + e.getMessage());
        }
    }

    @Override
    public void update(Programare p) throws RepositoryException {
        if (p == null) {
            throw new ValidationException("Programarea nu poate fi null");
        }

        String sql = """
            UPDATE programari
            SET pacient_id = ?, data = ?, scop = ?
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.getPacient().getId());
            ps.setLong(2, p.getData().getTime());
            ps.setString(3, p.getScopul_programarii());
            ps.setInt(4, p.getId());

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new EntityNotFoundException(p.getId());
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la actualizarea programării" + e.getMessage());
        }
    }

    @Override
    public void delete(int id) throws RepositoryException {
        String sql = "DELETE FROM programari WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new EntityNotFoundException(id);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la ștergerea programării" + e.getMessage());
        }
    }

    @Override
    public Programare findById(int id) throws RepositoryException {
        String sql = "SELECT * FROM programari WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pacient pacient = pacientRepo.findById(rs.getInt("pacient_id"));
                    Date data = new Date(rs.getLong("data"));
                    return new Programare(
                            rs.getInt("id"),
                            pacient,
                            data,
                            rs.getString("scop")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la căutarea programării" + e.getMessage());
        }

        throw new EntityNotFoundException(id);
    }

    @Override
    public Collection<Programare> findAll() {
        Collection<Programare> result = new HashSet<>();
        String sql = "SELECT * FROM programari";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pacient pacient = pacientRepo.findById(rs.getInt("pacient_id"));
                Date data = new Date(rs.getLong("data"));

                result.add(new Programare(
                        rs.getInt("id"),
                        pacient,
                        data,
                        rs.getString("scop")
                ));
            }
        } catch (SQLException | RepositoryException e) {
            throw new RuntimeException("Eroare la citirea programărilor", e);
        }

        return result;
    }

    @Override
    public boolean exists(int id) {
        String sql = "SELECT 1 FROM programari WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Eroare la verificarea existenței programării", e);
        }
    }

    @Override
    public int size() {
        String sql = "SELECT COUNT(*) FROM programari";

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
