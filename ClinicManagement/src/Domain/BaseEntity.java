package Domain;

import java.io.Serializable;
import java.util.Objects;
import jakarta.persistence.*;

@MappedSuperclass
public abstract class BaseEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    protected int id;

    public BaseEntity(int id) {
        if (id <= 0) {
            throw  new IllegalArgumentException("Id must be a positive integer");
        }
        this.id = id;
    }

    public BaseEntity() {}

    public int getId() {

        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {

        return Objects.hash(id);
    }


    @Override
    public String toString() {
        return "IdObject{" +
                "id=" + id +
                '}';
    }
}

