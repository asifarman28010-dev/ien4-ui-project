package gradebook.model;

import java.util.ArrayList;
import java.util.List;

/** One student record. Final grade = 30% assignments + 30% midterm + 40% final exam. */
public class Student {
    private final String id;
    private final String name;
    private final String course;
    private final double assignments;
    private final double midterm;
    private final double finalExam;

    public Student(String id, String name, String course,
                   double assignments, double midterm, double finalExam) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.assignments = assignments;
        this.midterm = midterm;
        this.finalExam = finalExam;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public double getAssignments() { return assignments; }
    public double getMidterm() { return midterm; }
    public double getFinalExam() { return finalExam; }

    public double getAverage() {
        return assignments * 0.3 + midterm * 0.3 + finalExam * 0.4;
    }

    public String getLetter() {
        double a = getAverage();
        if (a >= 90) return "A";
        if (a >= 80) return "B";
        if (a >= 70) return "C";
        if (a >= 60) return "D";
        return "F";
    }

    // ---------- CSV helpers ----------

    public String toCsv() {
        return String.join(",", quote(id), quote(name), quote(course),
                String.valueOf(assignments), String.valueOf(midterm), String.valueOf(finalExam));
    }

    public static Student fromCsv(String line) {
        List<String> f = split(line);
        if (f.size() < 6) throw new IllegalArgumentException("Bad line: " + line);
        return new Student(f.get(0), f.get(1), f.get(2),
                Double.parseDouble(f.get(3)), Double.parseDouble(f.get(4)),
                Double.parseDouble(f.get(5)));
    }

    private static String quote(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private static List<String> split(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        out.add(cur.toString());
        return out;
    }
}
