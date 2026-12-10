package campusbikeshare.controller;

import campusbikeshare.model.Item;
import campusbikeshare.model.ItemRepository;
import campusbikeshare.view.ItemView;
import java.util.List;


public class ItemController {
    private final ItemRepository repository;
    private final ItemView view;

    public ItemController(ItemRepository repository, ItemView view) {
        this.repository = repository;
        this.view = view;

        view.onCreate(e -> createBike());
        view.onUpdate(e -> updateBike());
        view.onDelete(e -> deleteBike());
        view.onClear(e -> clearForm());
        view.onRowSelected(this::rowSelected);

        try {
            loadSampleBikesIfEmpty();
            refreshTable();
            view.showMessage("Ready. " + repository.findAll().size() + " bikes loaded.");
        } catch (IllegalStateException e) {
            // Brief 2.6: say plainly what failed; do not pretend the data loaded.
            reportFailure(e);
            view.showErrorDialog(e.getMessage()
                    + "\nThe window will open, but nothing can be saved until"
                    + "\nthe database can be reached.");
        }
    }

      private void createBike() {
        Item bike = readForm();
        if (bike == null) {
            return;                              
        }
        try {
            Item saved = repository.save(bike);
            refreshTable();
            view.clearForm();
            view.showMessage("Saved " + saved.getTag() + " as #" + saved.getId() + ".");
        } catch (IllegalStateException e) {
            reportFailure(e);                
        }
    }

    private void updateBike() {
        int id = view.getSelectedId();
        if (id == 0) {
            view.showError("Select a bike in the table first, then click Update.");
            return;
        }
        Item bike = readForm();
        if (bike == null) {
            return;
        }
        bike.setId(id);                          
        try {
            repository.save(bike);
            refreshTable();
            view.clearForm();
            view.showMessage("Updated " + bike.getTag() + " (#" + id + ").");
        } catch (IllegalStateException e) {
            reportFailure(e);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());      
        }
    }

    private void deleteBike() {
        int id = view.getSelectedId();
        if (id == 0) {
            view.showError("Select a bike in the table first, then click Delete.");
            return;
        }
        if (!view.confirm("Delete bike #" + id + "?")) {
            view.showMessage("Delete cancelled.");
            return;
        }
        try {
            repository.deleteById(id);
            refreshTable();
            view.clearForm();
            view.showMessage("Deleted bike #" + id + ".");
        } catch (IllegalStateException e) {
            reportFailure(e);
        }
    }

    private void clearForm() {
        view.clearForm();
        view.showMessage("Form cleared.");
    }

    
    private void rowSelected() {
        try {
            Item bike = repository.findById(view.getSelectedId());
            if (bike != null) {
                view.fillForm(bike);
                view.showMessage("Editing #" + bike.getId() + ". Change the form, then click Update.");
            }
        } catch (IllegalStateException e) {
            reportFailure(e);
        }
    }

    private Item readForm() {
        String rateText = view.getRateText().replace("$", "");
        if (rateText.isEmpty()) {
            view.showError("Enter an hourly rate, for example 4.50.");
            return null;
        }
        double rate;
        try {
            rate = Double.parseDouble(rateText);
        } catch (NumberFormatException e) {
            view.showError("\"" + view.getRateText() + "\" is not a number. Enter a rate like 4.50.");
            return null;
        }
        try {
            return new Item(view.getTagText(), view.getModelText(), rate, view.isAvailableChecked());
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());      
            return null;
        }
    }

    private void refreshTable() {
        view.showItems(repository.findAll());
    }

    private void loadSampleBikesIfEmpty() {
        if (repository.findAll().isEmpty()) {
            for (Item bike : sampleBikes()) {
                repository.save(bike);
            }
        }
    }

  
    private List<Item> sampleBikes() {
        return List.of(
                new Item("BK-101", "Trek FX 2", 5.00, true),
                new Item("BK-102", "Giant Escape 3", 4.50, true),
                new Item("BK-103", "Specialized Sirrus", 6.00, false),
                new Item("BK-104", "Cannondale Quick 4", 5.50, true),
                new Item("BK-105", "Schwinn Wayfarer", 3.75, true),
                new Item("BK-106", "Electra Townie", 4.25, false),
                new Item("BK-107", "Raleigh Cadent 2", 5.25, true),
                new Item("BK-108", "Marin Fairfax 1", 4.75, true),
                new Item("BK-109", "Aventon Soltera e-bike", 9.50, true),
                new Item("BK-110", "Linus Roadster", 4.00, false));
    }

    private void reportFailure(IllegalStateException e) {
        view.showError(e.getMessage() + " Nothing was changed.");
        System.err.println("Storage problem: " + e.getMessage() + " Cause: " + e.getCause());
    }
}
