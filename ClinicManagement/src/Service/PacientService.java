package Service;

import Domain.Pacient;
import Repository.Exceptions.DuplicateIdException;
import Repository.Exceptions.EntityNotFoundException;
import Repository.Exceptions.RepositoryException;
import Repository.Exceptions.ValidationException;
import Repository.Repository;
import Repository.HibernatePacientRepository;

import java.util.Collection;

public class PacientService {

    private final Repository<Pacient> pacientRepo;

    public PacientService(Repository<Pacient> pacientRepo) {
        this.pacientRepo = pacientRepo;
    }

    public void addPacient(Pacient pacient) throws RepositoryException {
        if (pacientRepo instanceof HibernatePacientRepository) {
            Pacient hibernatePacient = new Pacient(pacient.getNume(), pacient.getPrenume(), pacient.getVarsta());
            pacientRepo.add(hibernatePacient);
        } else {
            pacientRepo.add(pacient);
        }
    }

    public void updatePacient(Pacient pacient) throws RepositoryException {
        this.pacientRepo.update(pacient);
    }

    public void deletePacient(int id) throws RepositoryException {
        this.pacientRepo.delete(id);
    }

    public Pacient findPacientById(int id) throws RepositoryException {
        return this.pacientRepo.findById(id);
    }

    public Collection<Pacient> getAllPacients() {
        return this.pacientRepo.findAll();
    }


    @Override
    public String toString() {
        return "PacientService{" +
                "pacientRepo=" + pacientRepo +
                '}';
    }
}
