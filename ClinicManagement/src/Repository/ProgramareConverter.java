package Repository;

import Domain.Pacient;
import Domain.Programare;
import Repository.Exceptions.RepositoryException;

import java.util.Date;

public class ProgramareConverter implements BaseEntityConverter<Programare> {

    private final Repository<Pacient> pacientRepo;

    public ProgramareConverter(Repository<Pacient> pacientRepo) {
        this.pacientRepo = pacientRepo;
    }

    @Override
    public String convertToString(Programare entity) {
        return entity.getId() + "," +
                entity.getPacient().getId() + "," +
                entity.getData().getTime() + "," +
                entity.getScopul_programarii();
    }

    @Override
    public Programare convertStringToEntity(String entityAsString) {
        String[] tokens = entityAsString.split(",");

        int id = Integer.parseInt(tokens[0]);
        int pacientId = Integer.parseInt(tokens[1]);
        long time = Long.parseLong(tokens[2]);
        String scop = tokens[3];

        Pacient pacient;
        try {
            pacient = pacientRepo.findById(pacientId);
        } catch (RepositoryException e) {
            throw new RuntimeException("Pacientul cu id " + pacientId + " nu există!");
        }

        Date data = new Date(time);

        return new Programare(id, pacient, data, scop);
    }
}
