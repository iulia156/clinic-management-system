package com.example.lab4javafx;

import Service.PacientService;
import Service.ProgramareService;
import Utils.IdGenerator;
import javafx.fxml.FXML;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class HelloController {
    public VBox pacientView;
    public BorderPane programareView;

    @FXML
    private PacientController pacientViewController;

    @FXML
    private ProgramareController programareViewController;

    @FXML
    private RapoarteController rapoarteViewController;


    public void setServices(PacientService pacientService, ProgramareService programareService, IdGenerator idGen) {
        if (pacientViewController != null) {
            pacientViewController.setService(pacientService, idGen);
        }
        if (programareViewController != null) {
            programareViewController.setService(programareService, pacientService, idGen);
        }
        if (rapoarteViewController != null) {
            rapoarteViewController.setService(programareService);
        }
    }

    @FXML
    public void initialize() {
        System.out.println("HelloController inițializat cu succes!");
    }

}

