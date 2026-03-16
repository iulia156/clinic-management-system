package Service;

import Domain.Pacient;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class UltimaProgramareInfo {
    private final Pacient pacient;
    private final LocalDate ultimaData;
    private final long zileTrecute;

    public UltimaProgramareInfo(Pacient pacient, LocalDate ultimaData, long zileTrecute) {
        this.pacient = pacient;
        this.ultimaData = ultimaData;
        this.zileTrecute = zileTrecute;
    }

    public Pacient getPacient() { return pacient; }
    public LocalDate getUltimaData() { return ultimaData; }
    public long getZileTrecute() { return zileTrecute; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String dataStr = ultimaData != null ? ultimaData.format(formatter) : "Nu exista";
        return String.format("Pacient: %s %s, Ultima Programare: %s, Zile Trecute: %d",
                pacient.getNume(), pacient.getPrenume(), dataStr, zileTrecute);
    }
}