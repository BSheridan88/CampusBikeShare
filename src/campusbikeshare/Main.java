package campusbikeshare;

import campusbikeshare.controller.ItemController;
import campusbikeshare.model.InMemoryItemRepository;
import campusbikeshare.model.ItemRepository;
import campusbikeshare.model.PersistentItemRepository;
import campusbikeshare.view.ItemView;
import javax.swing.SwingUtilities;


public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ItemRepository repo = new PersistentItemRepository();
         
            ItemView view = new ItemView();
            new ItemController(repo, view);
            view.setVisible(true);
        });
    }
}
