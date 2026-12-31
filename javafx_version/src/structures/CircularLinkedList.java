package structures;

/**
 * Singly Circular Linked List. The last node points back to the first node.
 * Used for the rotating assignment of volunteers.
 */
public class CircularLinkedList<T> {

    private static class Node<T> {

        T data;
        Node<T> next;

        Node(T data) {
            this.data = data;
        }
    }

    private Node<T> head;
    private Node<T> tail;    // tail.next is always head
    private Node<T> current; // whose turn it is now
    private int size;

    /** Adds at the end and closes the circle again. O(1) */
    public void add(T data) {
        Node<T> node = new Node<>(data);
        if (head == null) {
            head = node;
            current = node;
        } else {
            tail.next = node;
        }
        tail = node;
        tail.next = head;
        size++;
    }

    /** The element whose turn it is now. O(1) */
    public T getCurrent() {
        checkNotEmpty();
        return current.data;
    }

    /** Moves the turn to the next element. After the last one it returns to the first. O(1) */
    public T moveToNext() {
        checkNotEmpty();
        current = current.next;
        return current.data;
    }

    /**
     * Returns the elements starting from the current turn. O(n)
     * There is no null at the end of a circular list, so we count the
     * nodes instead of waiting for null. This avoids an infinite loop.
     */
    public Object[] toArray() {
        Object[] array = new Object[size];
        Node<T> node = current;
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
        StringBuilder text = new StringBuilder();
        Node<T> node = head;
        do {
            text.append((node == current ? "[" + node.data + "]" : node.data) + " -> ");
            node = node.next;
        } while (node != head); // stop when we are back at the first node
        return text + "(back to " + head.data + ")";
    }

    private void checkNotEmpty() {
        if (isEmpty()) {
            throw new IllegalStateException("The rotation list is empty.");
        }
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }
}
