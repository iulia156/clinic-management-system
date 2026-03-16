package com.example.lab4javafx;

import Domain.BaseEntity;
import Service.PacientService;
import Service.ProgramareService;
import Service.Settings;
import Utils.IdGenerator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        IdGenerator idGen = new IdGenerator("data/id_gen.txt");
        Settings settings = Settings.getInstance();
        var pacientRepo = settings.getPacientRepo();
        var programareRepo = settings.getProgramareRepo();

        int maxPacientId = pacientRepo.findAll().stream()
                .mapToInt(BaseEntity::getId)
                .max()
                .orElse(99);

        int maxProgramareId = programareRepo.findAll().stream()
                .mapToInt(BaseEntity::getId)
                .max()
                .orElse(99);

        idGen.setLastId(Math.max(maxPacientId, maxProgramareId));

        PacientService pacientService = new PacientService(pacientRepo);
        ProgramareService programareService = new ProgramareService(programareRepo);

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 650);

        HelloController mainController = fxmlLoader.getController();
        if (mainController != null) {
            mainController.setServices(pacientService, programareService, idGen);
        }
        stage.setTitle("Gestiune Clinica");
        stage.setScene(scene);
        stage.show();
    }
}
