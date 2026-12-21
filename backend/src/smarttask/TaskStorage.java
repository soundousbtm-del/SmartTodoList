package smarttask;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TaskStorage {
    private final Path file;

    public TaskStorage(Path file) {
        this.file = file;
    }

    @SuppressWarnings("unchecked")
    public List<Task> load() {
        if (!Files.exists(file)) return new ArrayList<>();

        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            return (List<Task>) input.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.err.println("Could not load saved tasks: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void save(List<Task> tasks) {
        try {
            Files.createDirectories(file.getParent());
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(file))) {
                output.writeObject(new ArrayList<>(tasks));
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not save tasks.", e);
        }
    }
}
