package Service;

import Domain.Pacient;
import Domain.Programare;
import Repository.Exceptions.RepositoryException;
import Repository.Repository;
import Repository.*;
import Utils.IdGenerator;
import com.github.javafaker.Faker;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;
import java.util.Random;

public class Settings {
    private final Repository<Pacient> pacientRepo;
    private final Repository<Programare> programareRepo;
    private static IdGenerator idGen;
    private Properties prop;

    private Settings(Repository<Pacient> pacientRepo, Repository<Programare> programareRepo,  IdGenerator idGen) {
        this.pacientRepo = pacientRepo;
        this.programareRepo = programareRepo;
        Settings.idGen = idGen;
    }

    public Repository<Pacient> getPacientRepo() {
        return pacientRepo;
    }

    public Repository<Programare> getProgramareRepo() {
        return programareRepo;
    }

    private static Settings instance;

    public static Settings getInstance() {
        if (instance == null) {
            Properties settings = new Properties();
            try (var fr = new FileReader("settings.properties")) {
                settings.load(fr);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            var repoType = settings.getProperty("Repository");
            var pacientFile = settings.getProperty("Pacienti");
            var programareFile = settings.getProperty("Programari");
            var idFile = settings.getProperty("IdFile", "data/id_gen.txt");

            idGen = new IdGenerator(idFile);

            Repository<Pacient> pacientRepo = createPacientRepository(repoType, pacientFile);
            Repository<Programare> programareRepo = createProgramareRepository(repoType, programareFile, pacientRepo);

            if ("sql".equalsIgnoreCase(repoType)) {
                populateDatabase(pacientRepo, programareRepo, idGen);
            }

            instance = new Settings(pacientRepo, programareRepo, idGen);
            instance.prop = settings;
        }
        return instance;
    }

    private static Repository<Pacient> createPacientRepository(String repoType, String pacientiFile) {
        if ("text".equalsIgnoreCase(repoType)) {
            return new TextFileRepository<Pacient>(pacientiFile, new PacientConverter());
        } else if ("binary".equalsIgnoreCase(repoType)) {
            return new BinaryFileRepository<Pacient>(pacientiFile);
        } else if ("json".equalsIgnoreCase(repoType)) {
            return new JsonRepository<>(Path.of(pacientiFile), Pacient.class);
        } else if ("xml".equalsIgnoreCase(repoType)) {
            return new XmlRepository<Pacient>(Path.of(pacientiFile), Pacient.class);
        } else if ("sql".equalsIgnoreCase(repoType)) {
            return new SQLPacientRepository(pacientiFile);
        } else if ("memory".equalsIgnoreCase(repoType)) {
            return new InMemoryRepo<Pacient>();
        } else if ("nosql".equalsIgnoreCase(repoType)) {
            return new NoSQLPacientRepository("ClinicaDB", "pacienti");
        } else if("hibernate".equalsIgnoreCase(repoType)) {
            return new HibernatePacientRepository();
        }
        throw new RuntimeException("Tip de repository invalid!");
    }

    private static Repository<Programare> createProgramareRepository(String repoType, String programareFile, Repository<Pacient> pacientRepo) {
        if ("text".equalsIgnoreCase(repoType)) {
            return new TextFileRepository<Programare>(programareFile, new ProgramareConverter((pacientRepo)));
        } else if ("binary".equalsIgnoreCase(repoType)) {
            return new BinaryFileRepository<Programare>(programareFile);
        } else if ("json".equalsIgnoreCase(repoType)) {
            return new JsonRepository<>(Path.of(programareFile), Programare.class);
        } else if ("xml".equalsIgnoreCase(repoType)) {
            return new XmlRepository<Programare>(Path.of(programareFile), Programare.class);
        } else if ("memory".equalsIgnoreCase(repoType)) {
            return new InMemoryRepo<Programare>();
        } else if ("sql".equalsIgnoreCase(repoType)) {
            return new SQLProgramareRepository(programareFile, pacientRepo);
        } else if ("nosql".equalsIgnoreCase(repoType)) {
            return new NoSQLProgramareRepository("ClinicaDB", "programari", pacientRepo);
        } else if ("hibernate".equalsIgnoreCase(repoType)) {
            return new HibernateProgramareRepository();
        }
        throw new RuntimeException("Tip de repository invalid!");
    }

    private static void populateDatabase(Repository<Pacient> pacientRepo, Repository<Programare> programareRepo, IdGenerator idGen) {
        if (pacientRepo.size() > 0) {
            return;
        }

        System.out.println("Se generează date inițiale în baza de date...");
        Faker faker = new Faker();
        Random random = new Random();

        for (int i = 0; i < 100; i++) {
            int id = idGen.getNextId();
            String nume = faker.name().lastName();
            String prenume = faker.name().firstName();
            int varsta = 18 + random.nextInt(60);

            try {
                pacientRepo.add(new Pacient(id, nume, prenume, varsta));
            } catch (RepositoryException e) {
                throw new RuntimeException(e);
            }
        }

        var pacienti = pacientRepo.findAll().toArray(new Pacient[0]);
        String[] scopuriStomatologie = {
                "Consultatie de rutina",
                "Detartraj",
                "Albire dentara",
                "Plomba",
                "Tratament canal",
                "Extractie dentara",
                "Control aparat dentar",
                "Montare aparat dentar",
                "Sigilare dentara",
                "Control post-operator",
                "Aplicare coroana dentara",
                "Aplicare implant dentar",
                "Tratament gingivita",
                "Tratament paradontoza",
                "Urgenta durere dentara"
        };

        for (int i = 0; i < 100; i++) {
            int id = idGen.getNextId();
            Pacient p = pacienti[random.nextInt(pacienti.length)];

            long timpDeBaza = System.currentTimeMillis();
            long oZiInMilisecunde = 24L * 60 * 60 * 1000;

            long diferentaZile = (long) random.nextInt(30) * oZiInMilisecunde;

            long diferentaOra = random.nextInt(24 * 60 * 60) * 1000L;

            Date data = new Date(timpDeBaza + diferentaZile + diferentaOra);

            String scop = scopuriStomatologie[random.nextInt(scopuriStomatologie.length)];

            try {
                boolean exista = programareRepo.findAll().stream()
                        .anyMatch(programare -> programare.getPacient().equals(p) && programare.getData().equals(data));
                if (!exista) {
                    programareRepo.add(new Programare(id, p, data, scop));
                }

            } catch (RepositoryException e) {
                throw new RuntimeException(e);
            }
        }

        System.out.println("Baza de date populată cu 100 pacienți și 100 programări");
    }

    public String getMode() {
        return prop.getProperty("mode", "gui");
    }


}