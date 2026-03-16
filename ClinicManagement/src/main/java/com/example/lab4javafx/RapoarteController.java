package com.example.lab4javafx;

import Domain.Pacient;
import Service.ProgramareService;
import Service.UltimaProgramareInfo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.Month;
import java.util.Map;

public class RapoarteController {

    @FXML
    private TableView<PacientRaport> raportPacientTable;
    @FXML
    private TableColumn<PacientRaport, String> colPacientNume;
    @FXML
    private TableColumn<PacientRaport, String> colPacientPrenume;
    @FXML
    private TableColumn<PacientRaport, Long> colNrProgramari;

    @FXML
    private TableView<LunaRaport> raportLunaTable;
    @FXML
    private TableColumn<LunaRaport, String> colLuna;
    @FXML
    private TableColumn<LunaRaport, Long> colNrProgramariLuna;

    @FXML
    private TableView<UltimaProgramareInfo> raportZileTable;
    @FXML
    private TableColumn<UltimaProgramareInfo, String> colZileNume;
    @FXML
    private TableColumn<UltimaProgramareInfo, String> colZileUltimaData;
    @FXML
    private TableColumn<UltimaProgramareInfo, Long> colZileTrecute;

    private ProgramareService service;

    public void setService(ProgramareService service) {
        this.service = service;
        initTables();
        loadRaportPacient();
        loadRaportLuna();
        loadZileDeLaUltimaProgramare();
    }

    private void initTables() {
        colPacientNume.setCellValueFactory(new PropertyValueFactory<>("nume"));
        colPacientPrenume.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        colNrProgramari.setCellValueFactory(new PropertyValueFactory<>("nrProgramari"));

        colLuna.setCellValueFactory(new PropertyValueFactory<>("luna"));
        colNrProgramariLuna.setCellValueFactory(new PropertyValueFactory<>("nrProgramari"));

        colZileNume.setCellValueFactory(cell ->
                javafx.beans.binding.Bindings.createStringBinding(
                        () -> cell.getValue().getPacient().getNume() + " " + cell.getValue().getPacient().getPrenume()
                )
        );
        colZileUltimaData.setCellValueFactory(cell ->
                javafx.beans.binding.Bindings.createStringBinding(
                        () -> cell.getValue().getUltimaData() != null ? cell.getValue().getUltimaData().toString() : "N/A"
                )
        );
        colZileTrecute.setCellValueFactory(new PropertyValueFactory<>("zileTrecute"));
    }

    private void loadRaportPacient() {
        Map<Pacient, Long> map = service.getProgramariPerPacient();
        ObservableList<PacientRaport> data = FXCollections.observableArrayList();
        map.forEach((pacient, count) -> data.add(new PacientRaport(pacient.getNume(), pacient.getPrenume(), count)));
        raportPacientTable.setItems(data);
    }

    private void loadRaportLuna() {
        Map<Month, Long> map = service.getProgramariPerLuna();
        ObservableList<LunaRaport> data = FXCollections.observableArrayList();
        map.forEach((month, count) -> data.add(new LunaRaport(month.name(), count)));
        raportLunaTable.setItems(data);
    }

    private void loadZileDeLaUltimaProgramare() {
        ObservableList<UltimaProgramareInfo> data = FXCollections.observableArrayList(service.getZileDeLaUltimaProgramare());
        raportZileTable.setItems(data);
    }

    public static class PacientRaport {
        private final String nume;
        private final String prenume;
        private final Long nrProgramari;

        public PacientRaport(String nume, String prenume, Long nrProgramari) {
            this.nume = nume;
            this.prenume = prenume;
            this.nrProgramari = nrProgramari;
        }

        public String getNume() { return nume; }
        public String getPrenume() { return prenume; }
        public Long getNrProgramari() { return nrProgramari; }
    }

    public static class LunaRaport {
        private final String luna;
        private final Long nrProgramari;

        public LunaRaport(String luna, Long nrProgramari) {
            this.luna = luna;
            this.nrProgramari = nrProgramari;
        }

        public String getLuna() { return luna; }
        public Long getNrProgramari() { return nrProgramari; }
    }
}
