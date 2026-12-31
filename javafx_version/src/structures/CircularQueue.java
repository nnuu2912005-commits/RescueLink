package structures;

/**
 * Circular Queue built with a fixed-size array.
 * The modulo operator (%) returns the index to 0 after the last position,
 * so positions that became free are used again.
 * Used for the distribution turns of the relief centers.
 */
public class CircularQueue<T> {

    private final T[] items;
    private int front; // index of the first element
    private int rear;  // index of the last element
    private int size;

    @SuppressWarnings("unchecked")
    public CircularQueue(int capacity) {
        items = (T[]) new Object[capacity];
        front = 0;
        rear = -1;
        size = 0;
    }

    /** O(1) */
    public void enqueue(T item) {
        if (isFull()) {
            throw new IllegalStateException("The circular queue is full (capacity " + items.length + ").");
        }
        rear = (rear + 1) % items.length;
        items[rear] = item;
        size++;
    }

    /** O(1) */
    public T dequeue() {
        checkNotEmpty();
        T item = items[front];
        items[front] = null;
        front = (front + 1) % items.length;
        size--;
        return item;
    }

    /** O(1) */
    public T peek() {
        checkNotEmpty();
        return items[front];
    }

    /** O(n) */
    public boolean contains(T item) {
        for (int i = 0; i < size; i++) {
            if (items[(front + i) % items.length].equals(item)) {
                return true;
            }
        }
        return false;
    }

    /** From front to rear. O(n) */
    public String display() {
        if (isEmpty()) {
            return "(empty)";
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < size; i++) {
            int index = (front + i) % items.length;
            text.append((i == 0 ? "" : " -> ") + items[index] + " (slot " + index + ")");
        }
        return text.toString();
    }

    /** What is stored in this array position (null = free). Used to draw the array. */
    public T getSlot(int index) {
        return items[index];
    }

    public int getFrontIndex() {
        return front;
    }

    public int getRearIndex() {
        return rear;
    }

    private void checkNotEmpty() {
        if (isEmpty()) {
            throw new IllegalStateException("The circular queue is empty: no center is waiting.");
        }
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

    public int capacity() {
        return items.length;
    }
}
