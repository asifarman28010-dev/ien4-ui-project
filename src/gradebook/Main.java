package gradebook;

import java.io.File;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import gradebook.controller.GradeBookController;
import gradebook.model.GradeBookModel;
import gradebook.model.Settings;
import gradebook.view.MainFrame;

/** Entry point. Run this class in Eclipse (Run As > Java Application). */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            GradeBookModel model = new GradeBookModel(new File("data/students.csv"));
            model.load();
            Settings settings = new Settings(new File("data/settings.properties"));
            settings.load();
            GradeBookController controller = new GradeBookController(model, settings);
            new MainFrame(controller).setVisible(true);
        });
    }
}
