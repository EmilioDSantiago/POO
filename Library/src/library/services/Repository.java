package library.services;

import java.util.ArrayList;
import java.util.HashMap;

import library.model.Person;

/** Generic in-memory storage keyed by String id. */
public class Repository<T> {

    private HashMap<String, T> elements = new HashMap<>();

    /** Adds an element to the repository if it doesn't already exist.
     * Also calls the static Person.requireText() method to validate the id and throws an IllegalArgumentException if the element is null.
     * 
    */
    public boolean addElement(String id, T element) {
        Person.requireText(id, "id");
        if (element == null) {
            throw new IllegalArgumentException("element cannot be null");
        }
        if (this.elements.containsKey(id)) {
            return false;
        }
        this.elements.put(id, element);
        return true;
    }

    public T searchById(String id) {
        return this.elements.get(Person.requireText(id, "id"));
    }

    public boolean deleteById(String id) {
        return this.elements.remove(Person.requireText(id, "id")) != null;
    }

    public ArrayList<T> obtainAll() {
        return new ArrayList<>(this.elements.values());
    }

    public int getQty() {
        return this.elements.size();
    }

    public void clear() {
        this.elements.clear();
    }
}
