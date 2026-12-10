package campusbikeshare.view;

import campusbikeshare.model.Item;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;


public class ItemTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"ID", "Tag", "Model", "Rate/hr", "Status"};

    private List<Item> items = new ArrayList<>();

  
    public void setItems(List<Item> newItems) {
        items = new ArrayList<>(newItems);  
        fireTableDataChanged();
    }

    public Item getItemAt(int row) {
        return items.get(row);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        Item bike = items.get(row);
        switch (column) {
            case 0:
                return bike.getId();
            case 1:
                return bike.getTag();
            case 2:
                return bike.getModel();
            case 3:
                return String.format("$%.2f", bike.getHourlyRate());
            case 4:
                return bike.isAvailable() ? "Available" : "In use";
            default:
                return "";
        }
    }
}
