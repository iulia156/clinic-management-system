package Domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "programari")
public class Programare extends BaseEntity{

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pacient_id", nullable = false)
    private Pacient pacient;

    @Temporal(TemporalType.TIMESTAMP)
    private Date data;

    private String scopul_programarii;

    public Programare() {}

    public Programare(Pacient pacient, Date data, String scopul_programarii) {
        this.pacient = pacient;
        this.data = data;
        this.scopul_programarii = scopul_programarii;
    }

    @JsonCreator
    public Programare(
            @JsonProperty("id") int id,
            @JsonProperty("pacient") Pacient pacient,
            @JsonProperty("data") Date data,
            @JsonProperty("ora") String scopul_programarii
    ) {
        super(id);
        this.pacient = pacient;
        this.data = data;
        this.scopul_programarii = scopul_programarii;
    }

    public Pacient getPacient() {
        return pacient;
    }

    public Date getData() {
        return data;
    }

    public String getScopul_programarii() {
        return scopul_programarii;
    }

    @Override
    public String toString() {
        return "Programare{" +
                "id= " + id +
                ", pacient= '" + pacient + '\'' +
                ", data= '" + data + '\'' +
                ", scopul programarii= " + scopul_programarii + '}' + "\n";
    }

}
