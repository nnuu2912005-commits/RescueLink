package structures;

/**
 * Priority Queue built as a sorted linked list.
 * A smaller number is more urgent (1 = Critical, 2 = High, 3 = Normal).
 * Used for the emergency aid requests.
 */
public class PriorityQueue<T> {

    private static class Node<T> {

        T data;
        int priority;
        Node<T> next;

        Node(T data, int priority) {
            this.data = data;
            this.priority = priority;
        }
    }

    private Node<T> front; // always the most urgent element
    private int size;

    /**
     * Inserts the element in its sorted place. O(n) in the worst case.
     * We pass nodes with the same priority too (<=), so equal priorities
     * keep their arrival order.
     */
    public void insert(T data, int priority) {
        if (priority < 1 || priority > 3) {
            throw new IllegalArgumentException("Priority must be 1, 2 or 3.");
        }
        Node<T> node = new Node<>(data, priority);
        if (front == null || priority < front.priority) {
            node.next = front;
            front = node;
        } else {
            Node<T> current = front;
            while (current.next != null && current.next.priority <= priority) {
                current = current.next;
            }
            node.next = current.next;
            current.next = node;
        }
        size++;
    }

    /** Removes the most urgent element, which is always at the front. O(1) */
    public T remove() {
        checkNotEmpty();
        T data = front.data;
        front = front.next;
        size--;
        return data;
    }

    /** O(1) */
    public T peek() {
        checkNotEmpty();
        return front.data;
    }

    /** From the most urgent to the least urgent. O(n) */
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
        StringBuilder text = new StringBuilder();
        Node<T> node = front;
        while (node != null) {
            text.append("[" + node.priority + "] " + node.data + "\n");
            node = node.next;
        }
        return text.toString().trim();
    }

    private void checkNotEmpty() {
        if (isEmpty()) {
            throw new IllegalStateException("The emergency priority queue is empty.");
        }
    }

    public boolean isEmpty() {
        return front == null;
    }

    public int size() {
        return size;
    }
}
