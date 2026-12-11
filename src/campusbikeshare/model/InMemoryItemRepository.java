package campusbikeshare.model;

import java.util.ArrayList;
import java.util.List;

public class InMemoryItemRepository implements ItemRepository {
    private final List<Item> items = new ArrayList<>();
    private int nextId = 1;

    @Override
    public List<Item> findAll() {
  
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
          
            bike.setId(nextId++);
            items.add(bike);
            return bike;
        } else {
            
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).getId() == bike.getId()) {
                    items.set(i, bike);
                    return bike;
                }
            }
          
            items.add(bike);
            return bike;
        }
    }

    @Override
    public void deleteById(int id) {
        items.removeIf(bike -> bike.getId() == id);
    }
}
