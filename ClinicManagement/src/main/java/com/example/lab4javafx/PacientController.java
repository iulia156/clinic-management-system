package com.example.lab4javafx;

import Domain.Pacient;
import Service.PacientService;
import Utils.IdGenerator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class PacientController {

    private PacientService pacientService;
    private IdGenerator idGen;

    @FXML
    private TableView<Pacient> pacientTable;

    @FXML
    private TextField txtNume, txtPrenume, txtVarsta;

    @FXML
    private Label lblMessage;

    private final ObservableList<Pacient> pacientiData = FXCollections.observableArrayList();

    public void setService(PacientService pacientService, IdGenerator idGen) {
        this.pacientService = pacientService;
        this.idGen = idGen;
        initModel();
    }

    @FXML
    public void initialize() {
        TableColumn<Pacient, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Pacient, String> numeCol = new TableColumn<>("Nume");
        numeCol.setCellValueFactory(new PropertyValueFactory<>("nume"));

        TableColumn<Pacient, String> prenumeCol = new TableColumn<>("Prenume");
        prenumeCol.setCellValueFactory(new PropertyValueFactory<>("prenume"));

        TableColumn<Pacient, Integer> varstaCol = new TableColumn<>("Vârstă");
        varstaCol.setCellValueFactory(new PropertyValueFactory<>("varsta"));

        pacientTable.getColumns().addAll(idCol, numeCol, prenumeCol, varstaCol);
        pacientTable.setItems(pacientiData);
    }

    private void initModel() {
        pacientiData.setAll(pacientService.getAllPacients());
    }

    @FXML
    private void handleAddPacient() {
        try {
            int id = idGen.getNextId();
            String nume = txtNume.getText();
            String prenume = txtPrenume.getText();
            int varsta = Integer.parseInt(txtVarsta.getText());

            pacientService.addPacient(new Pacient(id, nume, prenume, varsta));
            initModel();
            lblMessage.setText("Pacient adăugat cu succes!");
        } catch (Exception e) {
            lblMessage.setText("Eroare: " + e.getMessage());
        }
    }

    @FXML
    private void handleDeletePacient() {
        Pacient selected = pacientTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                pacientService.deletePacient(selected.getId());
                initModel();
                lblMessage.setText("Pacient șters cu succes!");
            } catch (Exception e) {
                lblMessage.setText("Eroare: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleUpdatePacient() {
        Pacient selected = pacientTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                String nume = txtNume.getText();
                String prenume = txtPrenume.getText();
                int varsta = Integer.parseInt(txtVarsta.getText());

                pacientService.updatePacient(new Pacient(selected.getId(), nume, prenume, varsta));
                initModel();
                lblMessage.setText("Pacient actualizat!");
            } catch (Exception e) {
                lblMessage.setText("Eroare: " + e.getMessage());
            }
        }
    }
}
