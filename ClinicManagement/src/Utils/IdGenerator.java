package Utils;

import java.io.*;

public class IdGenerator {
    private int lastId;
    private final String fileName;

    public IdGenerator(String fileName) {
        this.fileName = fileName;
        this.lastId = readLastId();
    }

    private int readLastId() {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line = reader.readLine();
            if (line != null) {
                return Integer.parseInt(line);
            }
        } catch (IOException e) {
            System.out.println("Fisierul de ID nu exista, se porneste de la 100.");
        }
        return 99;
    }

    public int getNextId() {
        lastId++;
        saveLastId();
        return lastId;
    }

    private void saveLastId() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write(String.valueOf(lastId));
        } catch (IOException e) {
            System.err.println("Eroare la salvarea ultimului ID: " + e.getMessage());
        }
    }

    public void setLastId(int id) {
        this.lastId = id;
        saveLastId();
    }


    public int getLastId() {
        return lastId;
    }
}
