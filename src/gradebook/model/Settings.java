package gradebook.model;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Properties;

/** User preferences, saved in data/settings.properties. */
public class Settings {
    private final File file;
    private int passMark = 50;
    private boolean confirmDelete = true;
    private boolean showLetter = true;
    private String sortBy = "Name"; // Name, ID or Average
    private int fontSize = 14;

    public Settings(File file) {
        this.file = file;
    }

    public void load() {
        if (!file.exists()) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file.toPath())) {
            p.load(in);
            passMark = Integer.parseInt(p.getProperty("passMark", "50"));
            confirmDelete = Boolean.parseBoolean(p.getProperty("confirmDelete", "true"));
            showLetter = Boolean.parseBoolean(p.getProperty("showLetter", "true"));
            sortBy = p.getProperty("sortBy", "Name");
            fontSize = Integer.parseInt(p.getProperty("fontSize", "14"));
        } catch (IOException | NumberFormatException ex) {
            System.err.println("Using default settings: " + ex.getMessage());
        }
    }

    public void save() throws IOException {
        Properties p = new Properties();
        p.setProperty("passMark", String.valueOf(passMark));
        p.setProperty("confirmDelete", String.valueOf(confirmDelete));
        p.setProperty("showLetter", String.valueOf(showLetter));
        p.setProperty("sortBy", sortBy);
        p.setProperty("fontSize", String.valueOf(fontSize));
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null) parent.mkdirs();
        try (OutputStream out = Files.newOutputStream(file.toPath())) {
            p.store(out, "Grade book settings");
        }
    }

    public int getPassMark() { return passMark; }
    public void setPassMark(int v) { passMark = v; }
    public boolean isConfirmDelete() { return confirmDelete; }
    public void setConfirmDelete(boolean v) { confirmDelete = v; }
    public boolean isShowLetter() { return showLetter; }
    public void setShowLetter(boolean v) { showLetter = v; }
    public String getSortBy() { return sortBy; }
    public void setSortBy(String v) { sortBy = v; }
    public int getFontSize() { return fontSize; }
    public void setFontSize(int v) { fontSize = v; }
}
