package campusbikeshare.model;

import java.util.ArrayList;
import java.util.List;

public class InMemoryItemRepository implements ItemRepository {
    private final List<Item> items = new ArrayList<>();
    private int nextId = 1;

    @Override
    public List<Item> findAll() {
        // Returns a defensive copy so external callers cannot mutate the internal list (Unit 7)
        return new ArrayList<>(items);
    }

    @Override
    public Item findById(int id) {
        for (Item bike : items) {
            if (bike.getId() == id) {
                return bike;
            }
        }
        return null;
    }

    @Override
    public Item save(Item bike) {
        if (bike == null) {
            throw new IllegalArgumentException("Cannot save a null bike.");
        }

        if (bike.getId() == 0) {
            // Insert new record
            bike.setId(nextId++);
            items.add(bike);
            return bike;
        } else {
            // Update existing record in-place to preserve list order
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).getId() == bike.getId()) {
                    items.set(i, bike);
                    return bike;
                }
            }
            // If a non-zero ID wasn't found in the list, add it
            items.add(bike);
            return bike;
        }
    }

    @Override
    public void deleteById(int id) {
        items.removeIf(bike -> bike.getId() == id);
    }
}
