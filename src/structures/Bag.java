package structures;

// Array-based Bag. Used for the aid categories (Food, Water, Medical ...).
public class Bag<T> {

    private T[] items;
    private int capacity;
    private int size;

    public Bag(int capacity) {
        this.capacity = capacity;
        this.items = (T[]) new Object[capacity];
        this.size = 0;
    }

    // O(1)
    public void add(T item) {
        if (isFull()) {
            System.out.println("Bag is full");
            return;
        }
        addItem(item);
    }

    private void addItem(T item) {
        items[size] = item;
        size++;
    }

    // O(n)
    public void remove(T item) {
        if (isEmpty()) {
            System.out.println("Bag is empty");
            return;
        }
        int index = indexOf(item);
        if (index != -1) {
            for (int i = index; i < size - 1; i++) {
                items[i] = items[i + 1];
            }
            size--;
        } else {
            System.out.println("Item not found");
        }
    }

    // O(n)
    public boolean contains(T item) {
        return indexOf(item) != -1;
    }

    public int indexOf(T item) {
        for (int i = 0; i < size; i++) {
            if (items[i].equals(item)) {
                return i;
            }
        }
        return -1;
    }

    // O(1)
    public T get(int index) {
        if (index >= 0 && index < size) {
            return items[index];
        }
        return null;
    }

    // O(n)
    public void display() {
        if (isEmpty()) {
            System.out.println("Bag is empty");
            return;
        }
        for (int i = 0; i < size; i++) {
            System.out.print(items[i] + " ");
        }
        System.out.println();
    }

    public boolean isFull() {
        return size == capacity;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
