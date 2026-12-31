package structures;

/**
 * Fixed-size array Stack (Last In, First Out).
 * Used for the history of recent operations.
 */
public class Stack<T> {

    private final T[] items;
    private int top; // index of the last pushed item, -1 when empty

    @SuppressWarnings("unchecked")
    public Stack(int capacity) {
        items = (T[]) new Object[capacity];
        top = -1;
    }

    /** O(1) */
    public void push(T item) {
        if (isFull()) {
            throw new IllegalStateException("Stack Overflow: the stack is full (capacity " + items.length + ").");
        }
        top++;
        items[top] = item;
    }

    /** O(1) */
    public T pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack Underflow: the stack is empty.");
        }
        T item = items[top];
        items[top] = null;
        top--;
        return item;
    }

    /** Reads the top item without removing it. O(1) */
    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack Underflow: the stack is empty.");
        }
        return items[top];
    }

    /** Most recent item first. O(n) */
    public Object[] toArray() {
        Object[] array = new Object[size()];
        for (int i = top; i >= 0; i--) {
            array[top - i] = items[i];
        }
        return array;
    }

    /** Most recent item first. O(n) */
    public String display() {
        if (isEmpty()) {
            return "(empty)";
        }
        StringBuilder text = new StringBuilder();
        for (int i = top; i >= 0; i--) {
            text.append(items[i] + "\n");
        }
        return text.toString().trim();
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == items.length - 1;
    }

    public int size() {
        return top + 1;
    }
}
