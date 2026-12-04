package gradebook.controller;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import gradebook.model.GradeBookModel;
import gradebook.model.Settings;
import gradebook.model.Student;

/** Business logic: validation, searching, statistics. Contains no Swing code. */
public class GradeBookController {
    private final GradeBookModel model;
    private final Settings settings;

    public GradeBookController(GradeBookModel model, Settings settings) {
        this.model = model;
        this.settings = settings;
    }

    public Settings getSettings() { return settings; }

    // ---------- queries ----------

    public List<String> courses() {
        TreeSet<String> set = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Student s : model.getAll()) set.add(s.getCourse());
        return new ArrayList<>(set);
    }

    /** Search by ID, name or course text; optional course filter ("All courses" = none). */
    public List<Student> query(String text, String course, boolean failingOnly) {
        String t = text == null ? "" : text.trim().toLowerCase();
        List<Student> out = new ArrayList<>();
        for (Student s : model.getAll()) {
            boolean textOk = t.isEmpty()
                    || s.getId().toLowerCase().contains(t)
                    || s.getName().toLowerCase().contains(t)
                    || s.getCourse().toLowerCase().contains(t);
            boolean courseOk = course == null || course.equals("All courses")
                    || s.getCourse().equalsIgnoreCase(course);
            boolean failOk = !failingOnly || s.getAverage() < settings.getPassMark();
            if (textOk && courseOk && failOk) out.add(s);
        }
        Comparator<Student> cmp;
        switch (settings.getSortBy()) {
            case "ID":
                cmp = Comparator.comparing(Student::getId, String.CASE_INSENSITIVE_ORDER);
                break;
            case "Average":
                cmp = Comparator.comparingDouble(Student::getAverage).reversed();
                break;
            default:
                cmp = Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER);
        }
        Collections.sort(out, cmp);
        return out;
    }

    // ---------- create / update / delete ----------

    /**
     * Validates the form values and saves the record.
     * @param oldId null when adding a new student, otherwise the ID being edited
     * @return map of field name to error message; empty map means success
     */
    public Map<String, String> save(String oldId, String id, String name, String course,
                                    String assignments, String midterm, String finalExam) {
        Map<String, String> errors = new LinkedHashMap<>();
        id = id == null ? "" : id.trim();
        name = name == null ? "" : name.trim();
        course = course == null ? "" : course.trim();

        if (id.isEmpty()) {
            errors.put("id", "Student ID is required.");
        } else if (!id.matches("[A-Za-z0-9-]{1,12}")) {
            errors.put("id", "Use 1-12 letters, digits or dashes.");
        } else {
            Student existing = model.findById(id);
            boolean sameRecord = oldId != null && id.equalsIgnoreCase(oldId);
            if (existing != null && !sameRecord) errors.put("id", "This ID already exists.");
        }
        if (name.isEmpty()) {
            errors.put("name", "Name is required.");
        } else if (!name.matches("[\\p{L} .'-]{2,40}")) {
            errors.put("name", "Use 2-40 letters (spaces, . ' - allowed).");
        }
        if (course.isEmpty()) {
            errors.put("course", "Course is required.");
        } else if (course.length() > 40) {
            errors.put("course", "Maximum 40 characters.");
        }
        Double a = parseScore(assignments, "assignments", errors);
        Double m = parseScore(midterm, "midterm", errors);
        Double f = parseScore(finalExam, "finalExam", errors);

        if (!errors.isEmpty()) return errors;

        Student s = new Student(id, name, course, a, m, f);
        if (oldId == null) model.add(s); else model.replace(oldId, s);
        try {
            model.save();
        } catch (IOException ex) {
            errors.put("general", "Could not save data: " + ex.getMessage());
        }
        return errors;
    }

    private Double parseScore(String text, String key, Map<String, String> errors) {
        if (text == null || text.trim().isEmpty()) {
            errors.put(key, "Score is required.");
            return null;
        }
        try {
            double v = Double.parseDouble(text.trim().replace(',', '.'));
            if (Double.isNaN(v) || v < 0 || v > 100) {
                errors.put(key, "Enter a number from 0 to 100.");
                return null;
            }
            return v;
        } catch (NumberFormatException ex) {
            errors.put(key, "Enter a number from 0 to 100.");
            return null;
        }
    }

    public void delete(String id) throws IOException {
        model.remove(id);
        model.save();
    }

    /** Puts a deleted student back. Returns false if the ID is already used again. */
    public boolean restore(Student s) throws IOException {
        if (model.findById(s.getId()) != null) return false;
        model.add(s);
        model.save();
        return true;
    }

    public void exportTo(File file) throws IOException {
        model.writeTo(file);
    }

    public void saveSettings() throws IOException {
        settings.save();
    }

    // ---------- statistics for the report window ----------

    public String overallSummary() {
        List<Student> all = model.getAll();
        if (all.isEmpty()) return "No students yet.";
        double sum = 0;
        int pass = 0;
        Student best = all.get(0);
        for (Student s : all) {
            sum += s.getAverage();
            if (s.getAverage() >= settings.getPassMark()) pass++;
            if (s.getAverage() > best.getAverage()) best = s;
        }
        return String.format("%d students  |  class average %.1f  |  pass rate %.0f%%  |  top: %s (%.1f)",
                all.size(), sum / all.size(), 100.0 * pass / all.size(), best.getName(), best.getAverage());
    }

    /** Rows: course, students, average, highest, lowest, pass rate. */
    public List<Object[]> courseSummary() {
        List<Object[]> rows = new ArrayList<>();
        for (String course : courses()) {
            int n = 0, pass = 0;
            double sum = 0, hi = 0, lo = 100;
            for (Student s : model.getAll()) {
                if (!s.getCourse().equalsIgnoreCase(course)) continue;
                n++;
                double avg = s.getAverage();
                sum += avg;
                hi = Math.max(hi, avg);
                lo = Math.min(lo, avg);
                if (avg >= settings.getPassMark()) pass++;
            }
            rows.add(new Object[] { course, n, round(sum / n), round(hi), round(lo),
                    Math.round(100.0 * pass / n) + "%" });
        }
        return rows;
    }

    public static double round(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
