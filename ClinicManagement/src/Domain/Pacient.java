package Domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "pacienti")
public class Pacient extends BaseEntity{
    private String nume;
    private String prenume;
    private transient int varsta;

    public Pacient() {}

    public Pacient(String nume, String prenume, int varsta) {
        this.nume = nume;
        this.prenume = prenume;
        this.varsta = varsta;
    }

    @OneToMany(mappedBy = "pacient", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Programare> programari = new HashSet<>();

    public Set<Programare> getProgramari() { return programari; }

    @JsonCreator
    public Pacient(
            @JsonProperty("id") int id,
            @JsonProperty("nume") String nume,
            @JsonProperty("prenume") String prenume,
            @JsonProperty("varsta") int varsta
    ) {
        super(id);
        this.nume = nume;
        this.prenume = prenume;
        this.varsta = varsta;
    }

    public String getNume() {

        return nume;
    }

    public String getPrenume() {

        return prenume;
    }

    public int getVarsta() {

        return varsta;
    }

    @Override
    public String toString() {
        return "Pacient{" +
                "id=" + id +
                ", nume='" + nume + '\'' +
                ", prenume='" + prenume + '\'' +
                ", varsta=" + varsta +
                '}' + "\n";
    }

}
