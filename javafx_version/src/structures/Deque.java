package structures;

/**
 * Double-Ended Queue built with doubly linked nodes.
 * Elements can be added and removed from both ends.
 * Used for the supply packages in the loading area.
 */
public class Deque<T> {

    private static class Node<T> {

        T data;
        Node<T> previous; // needed to remove from the rear in O(1)
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    /** O(1) */
    public void insertFront(T item) {
        Node<T> node = new Node<>(item);
        if (isEmpty()) {
            rear = node;
        } else {
            node.next = front;
            front.previous = node;
        }
        front = node;
        size++;
    }

    /** O(1) */
    public void insertRear(T item) {
        Node<T> node = new Node<>(item);
        if (isEmpty()) {
            front = node;
        } else {
            node.previous = rear;
            rear.next = node;
        }
        rear = node;
        size++;
    }

    /** O(1) */
    public T removeFront() {
        checkNotEmpty();
        T item = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        } else {
            front.previous = null;
        }
        size--;
        return item;
    }

    /** O(1) */
    public T removeRear() {
        checkNotEmpty();
        T item = rear.data;
        rear = rear.previous;
        if (rear == null) {
            front = null;
        } else {
            rear.next = null;
        }
        size--;
        return item;
    }

    /** O(1) */
    public T peekFront() {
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

    public String display() {
        if (isEmpty()) {
            return "(empty)";
        }
        StringBuilder text = new StringBuilder("FRONT");
        Node<T> node = front;
        while (node != null) {
            text.append(" <-> " + node.data);
            node = node.next;
        }
        return text + " <-> REAR";
    }

    private void checkNotEmpty() {
        if (isEmpty()) {
            throw new IllegalStateException("The loading area is empty: there are no packages.");
        }
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }
}
