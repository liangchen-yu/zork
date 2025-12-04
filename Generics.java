import java.util.ArrayList;
import java.util.List;

/**
 * Generic - Demonstrates use of Generics
 * Can store any type of game object
 */
public class Generics<T> {
    private List<T> items;

    public Generics() {
        this.items = new ArrayList<>();
    }

    public void add(T item) {
        items.add(item);
    }

    public void remove(T item) {
        items.remove(item);
    }

    public T find(String name) {
        for (T item : items) {
            // This requires objects to have getName() method
            // Used for Items, NPCs, Furniture
            if (item.toString().toLowerCase().contains(name.toLowerCase())) {
                return item;
            }
        }
        return null;
    }

    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }
}
