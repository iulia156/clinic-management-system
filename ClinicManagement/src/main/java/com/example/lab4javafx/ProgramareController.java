package com.example.lab4javafx;

import Domain.Pacient;
import Domain.Programare;
import Service.PacientService;
import Service.ProgramareService;
import Utils.IdGenerator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ProgramareController {

    private ProgramareService programareService;
    private PacientService pacientService;
    private IdGenerator idGen;

    @FXML
    private TableView<Programare> tableProgramari;

    @FXML
    private TextField txtProgPacientId, txtProgData, txtProgScop;

    @FXML
    private Label lblMessage;

    private ObservableList<Programare> programariData = FXCollections.observableArrayList();

    public void setService(ProgramareService programareService, PacientService pacientService, IdGenerator idGen) {
        this.programareService = programareService;
        this.pacientService = pacientService;
        this.idGen = idGen;
        initModel();
    }

    @FXML
    public void initialize() {
        TableColumn<Programare, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Programare, String> pacientCol = new TableColumn<>("Pacient");
        pacientCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getPacient().getNume() + " " + cell.getValue().getPacient().getPrenume()
        ));

        TableColumn<Programare, String> dataCol = new TableColumn<>("Data și Ora");
        dataCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                new SimpleDateFormat("dd-MM-yyyy HH:mm").format(cell.getValue().getData())
        ));

        TableColumn<Programare, String> scopCol = new TableColumn<>("Scop");
        scopCol.setCellValueFactory(new PropertyValueFactory<>("scopul_programarii"));

        tableProgramari.getColumns().addAll(idCol, pacientCol, dataCol, scopCol);
        tableProgramari.setItems(programariData);
    }

    private void initModel() {
        programariData.setAll(programareService.getAllProgramari());
        tableProgramari.refresh();
    }

    @FXML
    private void handleAddProgramare() {
        try {
            int id = idGen.getNextId();
            int pacId = Integer.parseInt(txtProgPacientId.getText());
            Pacient p = pacientService.findPacientById(pacId);
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
            Date data = sdf.parse(txtProgData.getText().trim());
            String scop = txtProgScop.getText();
            programareService.addProgramare(new Programare(id, p, data, scop));
            initModel();
            lblMessage.setText("Programare adăugată!");
        } catch (Exception e) {
            lblMessage.setText("Eroare: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeleteProgramare() {
        Programare selected = tableProgramari.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                programareService.deleteProgramare(selected.getId());
                initModel();
                lblMessage.setText("Programare ștearsă!");
            } catch (Exception e) {
                lblMessage.setText("Eroare: " + e.getMessage());
            }
        }
    }

    public void handleShowRapoarte() {
        try {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("rapoarte-view.fxml"));
        TabPane rapoarteLayout = fxmlLoader.load();

        Stage rapoarteStage = new Stage();
        rapoarteStage.setTitle("Rapoarte");

        rapoarteStage.initModality(Modality.APPLICATION_MODAL);

        Scene scene = new Scene(rapoarteLayout, 800, 600);
        rapoarteStage.setScene(scene);

        RapoarteController rapoarteController = fxmlLoader.getController();

        if (rapoarteController != null) {
            rapoarteController.setService(this.programareService);
        }
        rapoarteStage.show();
    } catch (IOException e) {
        new Alert(Alert.AlertType.ERROR, "Nu s-a putut încărca fereastra de Rapoarte: " + e.getMessage()).show();
        }
    }

    @FXML
    private void handleRefreshProgramari() {
        initModel();
        tableProgramari.refresh();
        lblMessage.setText("Lista programărilor a fost actualizată.");
    }
}

