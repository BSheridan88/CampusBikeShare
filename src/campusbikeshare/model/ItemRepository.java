package campusbikeshare.model;

import java.util.List;

public interface ItemRepository {


    List<Item> findAll();

    Item findById(int id);

  
    Item save(Item bike);

  
    void deleteById(int id);
}
