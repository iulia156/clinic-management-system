import Repository.*;
import Service.PacientService;
import Service.ProgramareService;
import Service.Settings;
import UI.ConsoleUI;
import Utils.IdGenerator;
import com.example.lab4javafx.HelloApplication;

public class Main {
    public static void main(String[] args) {
        IdGenerator idGen = new IdGenerator("data/id_gen.txt");

        Settings settings = Settings.getInstance();
        String mode = settings.getMode();

        var pacientRepo = settings.getPacientRepo();
        var programareRepo = settings.getProgramareRepo();

        PacientService pacientService = new PacientService(pacientRepo);
        ProgramareService programareService = new ProgramareService(programareRepo);

        if ("cli".equalsIgnoreCase(mode)) {
            ConsoleUI console = new ConsoleUI(pacientService, programareService, idGen);
            console.start();
        } else {
            HelloApplication.launch(HelloApplication.class, args);
        }


    }
}
