package campusbikeshare.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class ItemView extends JFrame {
    private final JTextField tagField = new JTextField(10);
    private final JTextField modelField = new JTextField(10);
    private final JTextField rateField = new JTextField(10);
    private final JCheckBox availableBox = new JCheckBox("Available", true);

    private final JButton createButton = new JButton("Create");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");

    private final JLabel statusLabel = new JLabel(" ");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "Tag", "Model", "Rate/hr", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public ItemView() {
        super("Campus Bike Share - Manage Bikes");

      
        JPanel inputs = new JPanel(new GridLayout(2, 4, 8, 4));
        inputs.add(new JLabel("Tag"));
        inputs.add(new JLabel("Model"));
        inputs.add(new JLabel("Hourly Rate ($)"));
        inputs.add(new JLabel());
        inputs.add(tagField);
        inputs.add(modelField);
        inputs.add(rateField);
        inputs.add(availableBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(createButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.add(inputs, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.CENTER);
        top.add(statusLabel, BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        setContentPane(content);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(650, 450);
        setLocationRelativeTo(null);
    }

    public JTextField getTagField() { return tagField; }
    public JTextField getModelField() { return modelField; }
    public JTextField getRateField() { return rateField; }
    public JCheckBox getAvailableBox() { return availableBox; }
    public JButton getCreateButton() { return createButton; }
    public JButton getUpdateButton() { return updateButton; }
    public JButton getDeleteButton() { return deleteButton; }
    public JTable getTable() { return table; }

    public void setStatus(String msg) {
        statusLabel.setText(msg);
    }

    public void clearForm() {
        tagField.setText("");
        modelField.setText("");
        rateField.setText("");
        availableBox.setSelected(true);
        table.clearSelection();
    }
}
