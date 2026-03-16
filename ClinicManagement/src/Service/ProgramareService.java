package Service;

import Domain.Pacient;
import Domain.Programare;
import Repository.Exceptions.RepositoryException;
import Repository.Exceptions.ValidationException;
import Repository.Repository;
import Repository.HibernateProgramareRepository;

import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class ProgramareService {

    private final Repository<Programare> programareRepo;

    public ProgramareService(Repository<Programare> programareRepo) {
        this.programareRepo = programareRepo;
    }

    private boolean suprapunereProgramari(Programare p1, Programare p2) {
        if (p1.getId() == p2.getId()) {
            return false;
        }
        long durata = 60*60*1000;
        long start1 = p1.getData().getTime();
        long end1 = start1 + durata;
        long start2 = p2.getData().getTime();
        long end2 = start2 + durata;

        return (start1 < end2) && (start2 < end1);
    }

    public void addProgramare(Programare programare) throws RepositoryException {
        for (Programare existing: programareRepo.findAll()) {
            if (suprapunereProgramari(existing, programare)) {
                throw new ValidationException("Programarea se suprapune cu alta existenta!");
            }
        }
        if (programareRepo instanceof HibernateProgramareRepository) {
            Programare hibernateProgramare = new Programare(programare.getPacient(), programare.getData(), programare.getScopul_programarii());
            programareRepo.add(hibernateProgramare);
        } else {
            programareRepo.add(programare);
        }
    }

    public void deleteProgramare(int id) throws RepositoryException {
        this.programareRepo.delete(id);
    }

    public void updateProgramare(Programare programare) throws RepositoryException {
        for (Programare existing: programareRepo.findAll()) {
            if (suprapunereProgramari(existing, programare)) {
                throw new ValidationException("Programarea se suprapune cu alta existenta!");
            }
        }
        programareRepo.update(programare);
    }

    public Programare findProgramareById(int id) throws RepositoryException {
        return this.programareRepo.findById(id);
    }

    public Collection<Programare> getAllProgramari() {
        return this.programareRepo.findAll();
    }

    public Map<Pacient, Long> getProgramariPerPacient() {
        return programareRepo.findAll().stream()
                .collect(Collectors.groupingBy(Programare::getPacient, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Pacient, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ));
    }


    public Map<Month, Long> getProgramariPerLuna() {

        Map<Month, Long> result = new EnumMap<>(Month.class);
        for (Month month : Month.values()) {
            result.put(month, 0L);
        }

        Map<Month, Long> fromData = programareRepo.findAll().stream()
                .map(p -> p.getData().toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .getMonth())
                .collect(Collectors.groupingBy(m -> m, Collectors.counting()));

        result.putAll(fromData);

        return result.entrySet().stream()
                .sorted(Map.Entry.<Month, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }


    public List<UltimaProgramareInfo> getZileDeLaUltimaProgramare() {
        LocalDate today = LocalDate.now();
        return programareRepo.findAll().stream()
                .collect(Collectors.groupingBy(
                        Programare::getPacient,
                        Collectors.maxBy(Comparator.comparing(Programare::getData))))
                .entrySet().stream()
                .map(entry -> {
                    Pacient p = entry.getKey();

                    LocalDate ultimaData = entry.getValue()
                            .map(programare -> programare.getData().toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()).orElse(null);

                    long zileTrecute = (ultimaData != null) ? Math.max(0, ChronoUnit.DAYS.between(ultimaData, today)) : 0;

                    return new UltimaProgramareInfo(p, ultimaData, zileTrecute);
                })
                .sorted(Comparator.comparing(UltimaProgramareInfo::getZileTrecute, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return "ProgramareService{" +
                "programareRepo=" + programareRepo +
                '}';
    }
}
