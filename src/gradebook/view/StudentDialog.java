package gradebook.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;

import gradebook.controller.GradeBookController;
import gradebook.model.Student;

/** Window 2: add / edit form with an error message next to each field. */
public class StudentDialog extends JDialog {
    private final GradeBookController controller;
    private final String oldId;

    private final JTextField idField = new JTextField(14);
    private final JTextField nameField = new JTextField(14);
    private final JComboBox<String> courseBox = new JComboBox<>();
    private final JTextField assignField = new JTextField(14);
    private final JTextField midField = new JTextField(14);
    private final JTextField finalField = new JTextField(14);
    private final Map<String, JLabel> errorLabels = new LinkedHashMap<>();

    public StudentDialog(JFrame owner, GradeBookController controller, Student existing) {
        super(owner, existing == null ? "Add Student" : "Edit Student", true);
        this.controller = controller;
        this.oldId = existing == null ? null : existing.getId();

        courseBox.setEditable(true);
        for (String c : controller.courses()) courseBox.addItem(c);
        courseBox.setSelectedItem("");

        if (existing != null) {
            idField.setText(existing.getId());
            nameField.setText(existing.getName());
            courseBox.setSelectedItem(existing.getCourse());
            assignField.setText(String.valueOf(existing.getAssignments()));
            midField.setText(String.valueOf(existing.getMidterm()));
            finalField.setText(String.valueOf(existing.getFinalExam()));
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        int row = 0;
        addRow(form, row++, "Student ID:", idField, "id");
        addRow(form, row++, "Full name:", nameField, "name");
        addRow(form, row++, "Course:", courseBox, "course");
        addRow(form, row++, "Assignments (0-100, 30%):", assignField, "assignments");
        addRow(form, row++, "Midterm (0-100, 30%):", midField, "midterm");
        addRow(form, row++, "Final exam (0-100, 40%):", finalField, "finalExam");

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(save);
        buttons.add(cancel);

        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel form, int row, String label, JComponent field, String key) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        form.add(new JLabel(label), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        form.add(field, c);

        JLabel error = new JLabel(" ");
        error.setForeground(new Color(0xB00020));
        errorLabels.put(key, error);
        c.gridx = 2;
        c.fill = GridBagConstraints.NONE;
        c.weightx = 0;
        form.add(error, c);
    }

    private void onSave() {
        Map<String, String> errors = controller.save(oldId,
                idField.getText(), nameField.getText(),
                String.valueOf(courseBox.getEditor().getItem()),
                assignField.getText(), midField.getText(), finalField.getText());

        for (Map.Entry<String, JLabel> e : errorLabels.entrySet()) {
            String msg = errors.get(e.getKey());
            e.getValue().setText(msg == null ? " " : msg);
        }
        if (errors.containsKey("general")) {
            JOptionPane.showMessageDialog(this, errors.get("general"),
                    "Save error", JOptionPane.ERROR_MESSAGE);
        }
        if (errors.isEmpty()) {
            dispose();
        } else {
            pack();
        }
    }
}
