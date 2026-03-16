package UI;

import Domain.Pacient;
import Domain.Programare;
import Repository.Exceptions.DuplicateIdException;
import Repository.Exceptions.EntityNotFoundException;
import Repository.Exceptions.RepositoryException;
import Repository.Exceptions.ValidationException;
import Service.PacientService;
import Service.ProgramareService;
import Service.UltimaProgramareInfo;
import Utils.IdGenerator;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Month;
import java.util.Date;
import java.util.Map;
import java.util.Scanner;

public class ConsoleUI {

    private final PacientService pacientSevice;
    private final ProgramareService programareSevice;
    private final IdGenerator idGen;
    private final Scanner scanner;

    public ConsoleUI(PacientService pacientSevice, ProgramareService programareSevice, IdGenerator idGen) {
        this.pacientSevice = pacientSevice;
        this.programareSevice = programareSevice;
        this.idGen = idGen;
        this.scanner = new Scanner(System.in);
    }

    private void showMenu() {
        System.out.println("--Meniu--\n");
        System.out.println("--Meniu pacienti--");
        System.out.println("1. Adauga un pacient");
        System.out.println("2. Gaseste un pacient dupa ID");
        System.out.println("3. Modifica un pacient");
        System.out.println("4. Sterge un pacient");
        System.out.println("5. Afiseaza toti pacientii\n");
        System.out.println("--Meniu programari--");
        System.out.println("6. Adauga o programare");
        System.out.println("7. Gaseste o programare dupa ID");
        System.out.println("8. Modifica o programare");
        System.out.println("9. Sterge o programare");
        System.out.println("10. Afiseaza toate programarile\n");
        System.out.println("--Meniu rapoarte--");
        System.out.println("11. Afiseaza meniul de rapoarte");
        System.out.println("0. Iesire\n");
        System.out.println("Alege optiunea: ");
    }

    public void start() {
        boolean running = true;

        while (running) {
            showMenu();
            int option = scanner.nextInt();
            scanner.nextLine();

            switch (option) {
                case 1 -> addPacient();
                case 2 -> findPacientById();
                case 3 -> updatePacient();
                case 4 -> deletePacient();
                case 5 -> printAllPacients();
                case 6 -> addProgramare();
                case 7 -> findProgramareById();
                case 8 -> updateProgramare();
                case 9 -> deleteProgramare();
                case 10 -> printAllProgramari();
                case 11 -> showRapoarteMenu();
                case 0 -> {
                    running = false;
                    System.out.println("Iesire");
                }
                default -> System.out.println("Optiune invalida");
            }
        }
    }

    public void addPacient(){
        System.out.println("Introduceti datele pacientului: ");
        int id = idGen.getNextId();
        System.out.println("Nume: "); String nume = scanner.nextLine();
        System.out.println("Prenume: "); String prenume = scanner.nextLine();
        System.out.println("Varsta: "); int varsta = scanner.nextInt(); scanner.nextLine();
        try {
            Pacient pacient = new Pacient(id, nume, prenume, varsta);
            pacientSevice.addPacient(pacient);
            System.out.println("Pacientul a fost adaugat cu succes!\n");
        } catch (IllegalArgumentException | RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    public void deletePacient() {
        System.out.println("Introduceti id-ul pacientului de sters: "); int id = scanner.nextInt();
        try {
            pacientSevice.deletePacient(id);
            System.out.println("Pacientul cu id-ul " + id + " a fost sters cu succes!\n");
        } catch (RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    public void updatePacient() {
        System.out.println("Introduceti id-ul pacientului de modificat: ");
        int id = scanner.nextInt();  scanner.nextLine();
        System.out.println("Noul nume: "); String nume = scanner.nextLine();
        System.out.println("Noul prenume: "); String prenume = scanner.nextLine();
        System.out.println("Noua varsta: "); int varsta = scanner.nextInt(); scanner.nextLine();
        Pacient pacient = new Pacient(id, nume, prenume, varsta);
        try {
            pacientSevice.updatePacient(pacient);
            System.out.println("Pacientul cu id-ul " + id + " a fost modificat cu succes!\n");
        } catch (RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    public void findPacientById() {
        System.out.println("Introduceti id-ul pacientului cautat: ");
        int id = scanner.nextInt(); scanner.nextLine();
        try {
            Pacient result = pacientSevice.findPacientById(id);
            System.out.println("Pacientul cautat este: " + result + "\n");
        } catch (RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    public void printAllPacients() {
        System.out.println("Lista pacientilor: ");
        System.out.println(pacientSevice.getAllPacients());
    }

    public void addProgramare() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        System.out.println("Introduceti datele programarii: ");
        int id = idGen.getNextId();
        System.out.println("ID-ul pacientului: "); int idPacient = scanner.nextInt(); scanner.nextLine();
        System.out.println("Data programarii (format: yyyy-MM-dd HH:mm): "); String dataStr = scanner.nextLine();
        System.out.println("Scopul programarii: "); String scop = scanner.nextLine();
        try {
            Date data = sdf.parse(dataStr);
            Pacient pacient = pacientSevice.findPacientById(idPacient);
            Programare programare = new Programare(id, pacient, data, scop);
            programareSevice.addProgramare(programare);
            System.out.println("Programarea a fost adaugata cu succes!\n");
        } catch (IllegalArgumentException | ParseException | RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    public void deleteProgramare() {
        System.out.println("Introduceti id-ul programarii de sters: "); int id = scanner.nextInt();
        try {
            programareSevice.deleteProgramare(id);
            System.out.println("Programarea cu id-ul " + id + " a fost sters cu succes!\n");
        } catch (RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    public void updateProgramare() {
        System.out.println("Introduceti id-ul programarii de modificat: ");
        int id = scanner.nextInt();  scanner.nextLine();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        System.out.println("ID-ul noului pacient: "); int idPacient = scanner.nextInt(); scanner.nextLine();
        System.out.println("Noua data (format: yyyy-MM-dd HH:mm): "); String dataStr = scanner.nextLine();
        System.out.println("Scopul programarii: "); String scop = scanner.nextLine();
        try {
            Date data = sdf.parse(dataStr);
            Pacient pacient = pacientSevice.findPacientById(idPacient);
            Programare programare = new Programare(id, pacient, data, scop);
            programareSevice.updateProgramare(programare);
            System.out.println("Programarea a fost modificata cu succes!\n");
        } catch (IllegalArgumentException | ParseException | RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    public void findProgramareById() {
        System.out.println("Introduceti id-ul programarii cautate: ");
        int id = scanner.nextInt(); scanner.nextLine();
        try {
            Programare result = programareSevice.findProgramareById(id);
            System.out.println("Programarea cautata este: " + result + "\n");
        } catch (RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    public void printAllProgramari() {
        System.out.println("Lista programarilor: ");
        System.out.println(programareSevice.getAllProgramari());
    }

    private void showRapoarteMenu() {
        boolean runningRapoarte = true;

        while (runningRapoarte) {
            System.out.println("\n--- Meniu Rapoarte ---");
            System.out.println("R1. Programari pentru fiecare pacient (desc)");
            System.out.println("R2. Programari pentru fiecare lună (desc)");
            System.out.println("R3. Zile trecute de la ultima programare (desc)");
            System.out.println("R0. Inapoi la Meniul Principal");
            System.out.println("Alege optiunea de raport: ");

            String option = scanner.nextLine().toUpperCase();

            try {
                switch (option) {
                    case "R1" -> printProgramariPerPacient();
                    case "R2" -> printProgramariPerLuna();
                    case "R3" -> printZileDeLaUltimaProgramare();
                    case "R0" -> runningRapoarte = false;
                    default -> System.out.println("Optiune invalida");
                }
            } catch (Exception e) {
                System.out.println("Eroare la generarea raportului: " + e.getMessage());
            }
        }
    }

    public void printProgramariPerPacient() {
        System.out.println("\n--- Raport: Programări pe Pacient ---");
        Map<Pacient, Long> raport = programareSevice.getProgramariPerPacient();

        if (raport.isEmpty()) {
            System.out.println("Nu există programări de afișat.");
            return;
        }

        raport.forEach((pacient, count) ->
                System.out.printf("Pacient: %s %s (ID: %d) -> Total Programări: %d\n",
                        pacient.getNume(), pacient.getPrenume(), pacient.getId(), count));
    }

    public void printProgramariPerLuna() {
        System.out.println("\n--- Raport: Programări pe Lună ---");
        Map<Month, Long> raport = programareSevice.getProgramariPerLuna();

        if (raport.isEmpty()) {
            System.out.println("Nu există programări de afișat.");
            return;
        }

        raport.forEach((month, count) -> {
            // Afișează numele lunii
            System.out.printf("Luna %s -> Total Programări: %d\n",
                    month.toString(), count);
        });
    }

    public void printZileDeLaUltimaProgramare() {
        System.out.println("\n--- Raport: Zile de la Ultima Programare ---");
        java.util.List<UltimaProgramareInfo> raport = programareSevice.getZileDeLaUltimaProgramare();

        if (raport.isEmpty()) {
            System.out.println("Nu există programări de afișat.");
            return;
        }

        raport.forEach(info ->
                System.out.printf("Pacient: %s %s (ID: %d) | Ultima dată: %s | Zile trecute: %d\n",
                        info.getPacient().getNume(),
                        info.getPacient().getPrenume(),
                        info.getPacient().getId(),
                        info.getUltimaData(), // Afișează LocalDate
                        info.getZileTrecute()));
    }


}
