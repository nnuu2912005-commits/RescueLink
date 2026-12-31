package structures;

/**
 * Array-based Bag (fixed size). Order of the items is not important.
 * Used in RescueLink for the aid categories (Food, Water, Medical ...).
 */
public class Bag<T> {

    private final T[] items;
    private int size;

    @SuppressWarnings("unchecked")
    public Bag(int capacity) {
        items = (T[]) new Object[capacity];
        size = 0;
    }

    /** Adds an item after the last one. O(1) */
    public void add(T item) {
        if (isFull()) {
            throw new IllegalStateException("The bag is full (capacity " + items.length + ").");
        }
        items[size] = item;
        size++;
    }

    /** Removes one copy of the item. O(n) because we search for it first. */
    public boolean remove(T item) {
        int index = indexOf(item);
        if (index == -1) {
            return false;
        }
        // Order does not matter in a bag, so the last item fills the gap.
        items[index] = items[size - 1];
        items[size - 1] = null;
        size--;
        return true;
    }

    /** Linear search. O(n) */
    public boolean contains(T item) {
        return indexOf(item) != -1;
    }

    private int indexOf(T item) {
        for (int i = 0; i < size; i++) {
            if (items[i].equals(item)) {
                return i;
            }
        }
        return -1;
    }

    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Invalid bag index: " + index);
        }
        return items[index];
    }

    public String display() {
        if (isEmpty()) {
            return "(empty)";
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < size; i++) {
            text.append((i == 0 ? "" : ", ") + items[i]);
        }
        return text.toString();
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == items.length;
    }

    public int size() {
        return size;
    }
}
