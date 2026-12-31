package structures;

/**
 * Simple Queue (First In, First Out) built with linked nodes.
 * Used for the normal (non-emergency) aid requests.
 */
public class SimpleQueue<T> {

    private static class Node<T> {

        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> front; // removed from here
    private Node<T> rear;  // added here
    private int size;

    /** O(1) */
    public void enqueue(T item) {
        Node<T> node = new Node<>(item);
        if (isEmpty()) {
            front = node;
        } else {
            rear.next = node;
        }
        rear = node;
        size++;
    }

    /** O(1) */
    public T dequeue() {
        checkNotEmpty();
        T item = front.data;
        front = front.next;
        if (front == null) {
            rear = null; // the queue became empty
        }
        size--;
        return item;
    }

    /** O(1) */
    public T peek() {
        checkNotEmpty();
        return front.data;
    }

    /** From front to rear. O(n) */
    public Object[] toArray() {
        Object[] array = new Object[size];
        Node<T> node = front;
        for (int i = 0; i < size; i++) {
            array[i] = node.data;
            node = node.next;
        }
        return array;
    }

    /** From front to rear. O(n) */
    public String display() {
        if (isEmpty()) {
            return "(empty)";
        }
        StringBuilder text = new StringBuilder();
        Node<T> node = front;
        while (node != null) {
            text.append(node.data + "\n");
            node = node.next;
        }
        return text.toString().trim();
    }

    private void checkNotEmpty() {
        if (isEmpty()) {
            throw new IllegalStateException("The normal request queue is empty.");
        }
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }
}
