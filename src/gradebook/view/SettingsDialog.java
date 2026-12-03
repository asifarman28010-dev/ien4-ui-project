package gradebook.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;

import gradebook.controller.GradeBookController;
import gradebook.model.Settings;

/** Window 3b: settings (spinner, combo box, check boxes, radio buttons). */
public class SettingsDialog extends JDialog {
    private final GradeBookController controller;
    private final JSpinner passMark;
    private final JComboBox<Integer> fontSize = new JComboBox<>(new Integer[] { 12, 14, 16, 18, 20 });
    private final JCheckBox confirmDelete = new JCheckBox("Ask before deleting a student");
    private final JCheckBox showLetter = new JCheckBox("Show letter grade column");
    private final JRadioButton sortName = new JRadioButton("Name");
    private final JRadioButton sortId = new JRadioButton("ID");
    private final JRadioButton sortAvg = new JRadioButton("Average (highest first)");

    public SettingsDialog(JFrame owner, GradeBookController controller) {
        super(owner, "Settings", true);
        this.controller = controller;
        Settings s = controller.getSettings();

        passMark = new JSpinner(new SpinnerNumberModel(s.getPassMark(), 0, 100, 1));
        fontSize.setSelectedItem(s.getFontSize());
        confirmDelete.setSelected(s.isConfirmDelete());
        showLetter.setSelected(s.isShowLetter());
        ButtonGroup group = new ButtonGroup();
        group.add(sortName);
        group.add(sortId);
        group.add(sortAvg);
        switch (s.getSortBy()) {
            case "ID": sortId.setSelected(true); break;
            case "Average": sortAvg.setSelected(true); break;
            default: sortName.setSelected(true);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Pass mark (0-100):"), c);
        c.gridx = 1;
        form.add(passMark, c);

        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Table font size:"), c);
        c.gridx = 1;
        form.add(fontSize, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        form.add(confirmDelete, c);
        c.gridy = 3;
        form.add(showLetter, c);

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sortPanel.setBorder(BorderFactory.createTitledBorder("Sort students by"));
        sortPanel.add(sortName);
        sortPanel.add(sortId);
        sortPanel.add(sortAvg);
        c.gridy = 4;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(sortPanel, c);

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> onOk());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(ok);
        buttons.add(cancel);

        getRootPane().setDefaultButton(ok);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onOk() {
        Settings s = controller.getSettings();
        s.setPassMark((Integer) passMark.getValue());
        s.setFontSize((Integer) fontSize.getSelectedItem());
        s.setConfirmDelete(confirmDelete.isSelected());
        s.setShowLetter(showLetter.isSelected());
        s.setSortBy(sortId.isSelected() ? "ID" : sortAvg.isSelected() ? "Average" : "Name");
        try {
            controller.saveSettings();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save settings:\n" + ex.getMessage(),
                    "Save error", JOptionPane.ERROR_MESSAGE);
        }
        dispose();
    }
}
