package campusbikeshare.view;

import campusbikeshare.model.Item;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;


public class ItemView extends JFrame {
    private static final String TITLE = "Campus Bike Share";
    private static final Color ERROR_COLOR = new Color(180, 0, 0);

    private final JTextField tagField = new JTextField(10);
    private final JTextField modelField = new JTextField(10);
    private final JTextField rateField = new JTextField(10);
    private final JCheckBox availableBox = new JCheckBox("Available", true);

    private final JButton createButton = new JButton("Create");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton clearButton = new JButton("Clear");

    private final JLabel statusLabel = new JLabel(" ");
    private final Color normalColor = statusLabel.getForeground();

    private final ItemTableModel tableModel = new ItemTableModel();
    private final JTable table = new JTable(tableModel);

    public ItemView() {
        super(TITLE + " - Manage Bikes");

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
        buttons.add(clearButton);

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

  
    public void onCreate(ActionListener action) {
        createButton.addActionListener(action);
    }

    public void onUpdate(ActionListener action) {
        updateButton.addActionListener(action);
    }

    public void onDelete(ActionListener action) {
        deleteButton.addActionListener(action);
    }

    public void onClear(ActionListener action) {
        clearButton.addActionListener(action);
    }

    /** Runs the action each time the user selects a row in the table. */
    public void onRowSelected(Runnable action) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                action.run();
            }
        });
    }

   
    public String getTagText() {
        return tagField.getText().trim();
    }

    public String getModelText() {
        return modelField.getText().trim();
    }

    public String getRateText() {
        return rateField.getText().trim();
    }

    public boolean isAvailableChecked() {
        return availableBox.isSelected();
    }

  
    public void fillForm(Item bike) {
        tagField.setText(bike.getTag());
        modelField.setText(bike.getModel());
        rateField.setText(String.format("%.2f", bike.getHourlyRate()));
        availableBox.setSelected(bike.isAvailable());
    }

    public void clearForm() {
        tagField.setText("");
        modelField.setText("");
        rateField.setText("");
        availableBox.setSelected(true);
        table.clearSelection();
    }

  
    public void showItems(List<Item> bikes) {
        tableModel.setItems(bikes);
    }

   
    public int getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return 0;
        }
        return tableModel.getItemAt(table.convertRowIndexToModel(row)).getId();
    }


    public void showMessage(String message) {
        statusLabel.setForeground(normalColor);
        statusLabel.setText(message);
    }

    public void showError(String message) {
        statusLabel.setForeground(ERROR_COLOR);
        statusLabel.setText(message);
    }

    public boolean confirm(String question) {
        int answer = JOptionPane.showConfirmDialog(this, question, TITLE,
                JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

  
    public void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, TITLE, JOptionPane.ERROR_MESSAGE);
    }
}
