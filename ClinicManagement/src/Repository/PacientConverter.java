package Repository;

import Domain.Pacient;

public class PacientConverter implements BaseEntityConverter<Pacient>{
    @Override
    public String convertToString(Pacient entity) {
        return entity.getId() + "," + entity.getNume() + "," + entity.getPrenume() + "," + entity.getVarsta();
    }

    @Override
    public Pacient convertStringToEntity(String enitityAsString) {
        String[] tokens = enitityAsString.split(",");
        int id = Integer.parseInt(tokens[0]);
        String nume = tokens[1];
        String prenume = tokens[2];
        int varsta = Integer.parseInt(tokens[3]);
        return new Pacient(id, nume, prenume, varsta);
    }
}
