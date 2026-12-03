package gradebook.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.table.DefaultTableModel;

import gradebook.controller.GradeBookController;

/** Window 3a: class report with a summary per course. */
public class ReportDialog extends JDialog {
    public ReportDialog(JFrame owner, GradeBookController controller) {
        super(owner, "Class Report", true);

        JLabel overall = new JLabel(controller.overallSummary());
        overall.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));

        String[] cols = { "Course", "Students", "Average", "Highest", "Lowest", "Pass rate" };
        List<Object[]> rows = controller.courseSummary();
        DefaultTableModel tm = new DefaultTableModel(rows.toArray(new Object[0][]), cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tm);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(close);

        getRootPane().setDefaultButton(close);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        getContentPane().add(overall, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(700, 340));
        pack();
        setLocationRelativeTo(owner);
    }
}
