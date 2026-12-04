package gradebook.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import gradebook.controller.GradeBookController;
import gradebook.model.Student;

/** Window 1: the main window with the student table, search and toolbar. */
public class MainFrame extends JFrame {
    private final GradeBookController controller;
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override public boolean isCellEditable(int r, int c) { return false; }
        @Override public Class<?> getColumnClass(int c) {
            return (c >= 3 && c <= 6) ? Double.class : String.class;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> courseFilter = new JComboBox<>();
    private final JCheckBox failingOnly = new JCheckBox("Failing only");
    private final JLabel status = new JLabel(" ");
    private final JButton clearButton = new JButton("Clear");
    private final JPanel cards = new JPanel(new CardLayout());
    private final JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);
    private Student lastDeleted = null;
    private String notice = "";
    private List<Student> shown = new ArrayList<>();
    private boolean refreshing = false;

    private Action addAction, editAction, deleteAction, reportAction,
            settingsAction, exportAction, exitAction, findAction, undoAction;

    public MainFrame(GradeBookController controller) {
        super("Student Grade Book");
        this.controller = controller;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { exitApp(); }
        });

        createActions();
        setJMenuBar(buildMenuBar());

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        content.add(buildFilterPanel(), BorderLayout.NORTH);
        cards.add(new JScrollPane(table), "table");
        cards.add(emptyLabel, "empty");
        content.add(cards, BorderLayout.CENTER);
        content.add(status, BorderLayout.SOUTH);

        getContentPane().add(buildToolBar(), BorderLayout.NORTH);
        getContentPane().add(content, BorderLayout.CENTER);

        configureTable();
        applyFont();
        refreshCourseFilter();
        refresh();

        setMinimumSize(new Dimension(760, 420));
        setSize(960, 560);
        setLocationRelativeTo(null);
    }

    // ---------- actions, menu, toolbar ----------

    private KeyStroke ctrl(int key) {
        return KeyStroke.getKeyStroke(key, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx());
    }

    private KeyStroke ctrlShift(int key) {
        return KeyStroke.getKeyStroke(key,
                Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx() | java.awt.event.InputEvent.SHIFT_DOWN_MASK);
    }

    private Action make(String name, KeyStroke key, String tip, Runnable r) {
        Action a = new AbstractAction(name) {
            @Override public void actionPerformed(ActionEvent e) { r.run(); }
        };
        if (key != null) a.putValue(Action.ACCELERATOR_KEY, key);
        a.putValue(Action.SHORT_DESCRIPTION, tip);
        return a;
    }

    private void createActions() {
        addAction = make("Add Student", ctrl(KeyEvent.VK_N), "Add a new student (Ctrl+N)", this::addStudent);
        editAction = make("Edit", ctrl(KeyEvent.VK_E), "Edit the selected student (Ctrl+E). Select a row in the table first.", this::editStudent);
        deleteAction = make("Delete", KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0),
                "Delete the selected student (Del). Select a row in the table first.", this::deleteStudent);
        reportAction = make("Class Report", ctrl(KeyEvent.VK_R), "Open the class report (Ctrl+R)", this::openReport);
        settingsAction = make("Settings", ctrl(KeyEvent.VK_COMMA), "Open settings (Ctrl+,)", this::openSettings);
        exportAction = make("Export CSV...", ctrlShift(KeyEvent.VK_E), "Export all students to a CSV file", this::exportCsv);
        exitAction = make("Exit", ctrl(KeyEvent.VK_Q), "Close the program (Ctrl+Q)", this::exitApp);
        findAction = make("Find", ctrl(KeyEvent.VK_F), "Jump to the search box (Ctrl+F)", () -> {
            searchField.requestFocusInWindow();
            searchField.selectAll();
        });
        undoAction = make("Undo Delete", ctrl(KeyEvent.VK_Z),
                "Bring back the student you just deleted (Ctrl+Z)", this::undoDelete);
        editAction.setEnabled(false);
        deleteAction.setEnabled(false);
        undoAction.setEnabled(false);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        file.setMnemonic(KeyEvent.VK_F);
        file.add(new JMenuItem(exportAction));
        file.addSeparator();
        file.add(new JMenuItem(exitAction));

        JMenu students = new JMenu("Students");
        students.setMnemonic(KeyEvent.VK_S);
        students.add(new JMenuItem(addAction));
        students.add(new JMenuItem(editAction));
        students.add(new JMenuItem(deleteAction));
        students.add(new JMenuItem(undoAction));
        students.addSeparator();
        students.add(new JMenuItem(findAction));

        JMenu view = new JMenu("View");
        view.setMnemonic(KeyEvent.VK_V);
        view.add(new JMenuItem(reportAction));
        view.add(new JMenuItem(settingsAction));

        JMenu help = new JMenu("Help");
        help.setMnemonic(KeyEvent.VK_H);
        JMenuItem about = new JMenuItem("Keyboard shortcuts");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Ctrl+N  Add student\nCtrl+E  Edit selected\nDel  Delete selected\nCtrl+Z  Undo delete\n"
                        + "Ctrl+F  Search\nCtrl+R  Class report\nCtrl+,  Settings\n"
                        + "Ctrl+Shift+E  Export CSV\nCtrl+Q  Exit",
                "Keyboard shortcuts", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);

        bar.add(file);
        bar.add(students);
        bar.add(view);
        bar.add(help);
        return bar;
    }

    private JToolBar buildToolBar() {
        JToolBar tb = new JToolBar();
        tb.setFloatable(false);
        tb.add(addAction);
        tb.add(editAction);
        tb.add(deleteAction);
        tb.add(undoAction);
        tb.addSeparator();
        tb.add(reportAction);
        tb.add(settingsAction);
        return tb;
    }

    private JPanel buildFilterPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.add(new JLabel("Search:"));
        p.add(searchField);
        p.add(new JLabel("Course:"));
        p.add(courseFilter);
        p.add(failingOnly);
        clearButton.setToolTipText("Clear the search box and all filters");
        clearButton.addActionListener(e -> clearFilters());
        p.add(clearButton);

        searchField.setToolTipText("Type an ID, name or course (Ctrl+F)");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        courseFilter.addActionListener(e -> { if (!refreshing) refresh(); });
        failingOnly.addActionListener(e -> refresh());
        return p;
    }

    private void configureTable() {
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                int modelRow = t.convertRowIndexToModel(row);
                if (!sel && modelRow < shown.size()
                        && shown.get(modelRow).getAverage() < controller.getSettings().getPassMark()) {
                    c.setForeground(new Color(0xB00020));
                } else if (!sel) {
                    c.setForeground(t.getForeground());
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Double.class, renderer);

        table.getSelectionModel().addListSelectionListener(e -> {
            boolean has = table.getSelectedRow() >= 0;
            editAction.setEnabled(has);
            deleteAction.setEnabled(has);
            if (has) notice = "";
            updateStatus();
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) editStudent();
            }
        });
    }

    private void applyFont() {
        int size = controller.getSettings().getFontSize();
        Font f = new Font(Font.SANS_SERIF, Font.PLAIN, size);
        table.setFont(f);
        table.getTableHeader().setFont(f.deriveFont(Font.BOLD));
        table.setRowHeight(size + 12);
        searchField.setFont(f);
        courseFilter.setFont(f);
        failingOnly.setFont(f);
        status.setFont(f);
        clearButton.setFont(f);
        emptyLabel.setFont(f.deriveFont(f.getSize2D() + 2f));
    }

    // ---------- data refresh ----------

    private void refreshCourseFilter() {
        refreshing = true;
        Object selected = courseFilter.getSelectedItem();
        courseFilter.removeAllItems();
        courseFilter.addItem("All courses");
        for (String c : controller.courses()) courseFilter.addItem(c);
        if (selected != null) courseFilter.setSelectedItem(selected);
        if (courseFilter.getSelectedIndex() < 0) courseFilter.setSelectedIndex(0);
        refreshing = false;
    }

    private void refresh() {
        String course = (String) courseFilter.getSelectedItem();
        shown = controller.query(searchField.getText(), course, failingOnly.isSelected());
        boolean letter = controller.getSettings().isShowLetter();
        String[] cols = letter
                ? new String[] { "ID", "Name", "Course", "Assignments", "Midterm", "Final", "Average", "Grade" }
                : new String[] { "ID", "Name", "Course", "Assignments", "Midterm", "Final", "Average" };
        Object[][] rows = new Object[shown.size()][];
        for (int i = 0; i < shown.size(); i++) {
            Student s = shown.get(i);
            Object[] r = new Object[cols.length];
            r[0] = s.getId();
            r[1] = s.getName();
            r[2] = s.getCourse();
            r[3] = GradeBookController.round(s.getAssignments());
            r[4] = GradeBookController.round(s.getMidterm());
            r[5] = GradeBookController.round(s.getFinalExam());
            r[6] = GradeBookController.round(s.getAverage());
            if (letter) r[7] = s.getLetter();
            rows[i] = r;
        }
        tableModel.setDataVector(rows, cols);
        showEmptyStateIfNeeded();
        updateStatus();
    }

    /** Shows a helpful message instead of a blank table. */
    private void showEmptyStateIfNeeded() {
        CardLayout cl = (CardLayout) cards.getLayout();
        if (!shown.isEmpty()) {
            cl.show(cards, "table");
            return;
        }
        if (filtersActive()) {
            emptyLabel.setText("<html><div style='text-align:center'>No students match your search or filters.<br>"
                    + "Change the search text or click <b>Clear</b>.</div></html>");
        } else {
            emptyLabel.setText("<html><div style='text-align:center'>No students yet.<br>"
                    + "Click <b>Add Student</b> or press Ctrl+N to add the first one.</div></html>");
        }
        cl.show(cards, "empty");
    }

    private boolean filtersActive() {
        return !searchField.getText().trim().isEmpty()
                || courseFilter.getSelectedIndex() > 0
                || failingOnly.isSelected();
    }

    private void clearFilters() {
        refreshing = true;
        searchField.setText("");
        courseFilter.setSelectedIndex(0);
        failingOnly.setSelected(false);
        refreshing = false;
        refresh();
        searchField.requestFocusInWindow();
    }

    /** Status bar: counts, a hint when nothing is selected, and the last action. */
    private void updateStatus() {
        String base = shown.size() + " student(s) shown   |   pass mark: "
                + controller.getSettings().getPassMark();
        Student sel = selectedStudent();
        if (sel != null) {
            base += "   |   Selected: " + sel.getName() + " (" + sel.getId() + ")";
        } else if (!shown.isEmpty()) {
            base += "   |   Select a row to edit or delete a student";
        }
        if (!notice.isEmpty()) base += "   |   " + notice;
        status.setText(base);
    }

    // ---------- commands ----------

    private Student selectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        try {
            int modelRow = table.convertRowIndexToModel(row);
            return modelRow >= 0 && modelRow < shown.size() ? shown.get(modelRow) : null;
        } catch (IndexOutOfBoundsException ex) {
            return null;
        }
    }

    private void addStudent() {
        notice = "";
        new StudentDialog(this, controller, null).setVisible(true);
        refreshCourseFilter();
        refresh();
    }

    private void editStudent() {
        notice = "";
        Student s = selectedStudent();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Please select a student first.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        new StudentDialog(this, controller, s).setVisible(true);
        refreshCourseFilter();
        refresh();
    }

    private void deleteStudent() {
        Student s = selectedStudent();
        if (s == null) return;
        if (controller.getSettings().isConfirmDelete()) {
            String msg = "Delete this student?\n\n"
                    + "Name: " + s.getName() + "\n"
                    + "ID: " + s.getId() + "\n"
                    + "Course: " + s.getCourse() + "\n"
                    + String.format("Average: %.1f (%s)", s.getAverage(), s.getLetter()) + "\n\n"
                    + "You can bring the student back with Students > Undo Delete (Ctrl+Z).";
            int answer = JOptionPane.showConfirmDialog(this, msg,
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) return;
        }
        try {
            controller.delete(s.getId());
            lastDeleted = s;
            undoAction.setEnabled(true);
            notice = "Deleted " + s.getName() + ". Press Ctrl+Z to undo.";
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save after deleting:\n" + ex.getMessage(),
                    "Save error", JOptionPane.ERROR_MESSAGE);
        }
        refreshCourseFilter();
        refresh();
    }

    private void undoDelete() {
        if (lastDeleted == null) return;
        try {
            if (controller.restore(lastDeleted)) {
                notice = "Restored " + lastDeleted.getName() + ".";
            } else {
                JOptionPane.showMessageDialog(this,
                        "Cannot restore: a student with ID " + lastDeleted.getId() + " already exists.",
                        "Undo failed", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save after restoring:\n" + ex.getMessage(),
                    "Save error", JOptionPane.ERROR_MESSAGE);
        }
        lastDeleted = null;
        undoAction.setEnabled(false);
        refreshCourseFilter();
        refresh();
    }

    private void openReport() {
        new ReportDialog(this, controller).setVisible(true);
    }

    private void openSettings() {
        new SettingsDialog(this, controller).setVisible(true);
        applyFont();
        refresh();
    }

    private void exportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Export students to CSV");
        fc.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        fc.setSelectedFile(new File("grades-export.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getPath() + ".csv");
        try {
            controller.exportTo(f);
            JOptionPane.showMessageDialog(this, "Exported to:\n" + f.getAbsolutePath(),
                    "Export complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Export failed:\n" + ex.getMessage(),
                    "Export error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exitApp() {
        dispose();
        System.exit(0); // data is already saved after every change
    }
}
