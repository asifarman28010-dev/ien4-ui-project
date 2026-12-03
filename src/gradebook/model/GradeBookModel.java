package gradebook.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Holds all students in memory and persists them to a CSV file. */
public class GradeBookModel {
    private static final String HEADER = "id,name,course,assignments,midterm,final";

    private final List<Student> students = new ArrayList<>();
    private final File file;

    public GradeBookModel(File file) {
        this.file = file;
    }

    public void load() {
        students.clear();
        if (!file.exists()) return;
        try (BufferedReader r = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line = r.readLine(); // header
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    students.add(Student.fromCsv(line));
                } catch (RuntimeException ex) {
                    System.err.println("Skipping bad line: " + line);
                }
            }
        } catch (IOException ex) {
            System.err.println("Could not read data file: " + ex.getMessage());
        }
    }

    public void save() throws IOException {
        writeTo(file);
    }

    public void writeTo(File target) throws IOException {
        File parent = target.getAbsoluteFile().getParentFile();
        if (parent != null) parent.mkdirs();
        try (BufferedWriter w = Files.newBufferedWriter(target.toPath(), StandardCharsets.UTF_8)) {
            w.write(HEADER);
            w.newLine();
            for (Student s : students) {
                w.write(s.toCsv());
                w.newLine();
            }
        }
    }

    public List<Student> getAll() {
        return new ArrayList<>(students);
    }

    public Student findById(String id) {
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(id)) return s;
        }
        return null;
    }

    public void add(Student s) {
        students.add(s);
    }

    public void replace(String oldId, Student updated) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equalsIgnoreCase(oldId)) {
                students.set(i, updated);
                return;
            }
        }
    }

    public void remove(String id) {
        students.removeIf(s -> s.getId().equalsIgnoreCase(id));
    }
}
