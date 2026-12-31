package structures;

// Priority Queue with a sorted linked list. Used for the emergency requests.
// The smaller number is more urgent: 1 = Critical, 2 = High, 3 = Normal
public class PriorityQueue<T> {

    private class Node<T> {

        T data;
        int priority;
        Node<T> next;

        Node(T data, int priority) {
            this.data = data;
            this.priority = priority;
            this.next = null;
        }
    }

    private Node<T> head;
    private int size;

    public PriorityQueue() {
        head = null;
        size = 0;
    }

    // O(n)
    public void add(T item, int priority) {
        Node<T> newNode = new Node<>(item, priority);
        if (head == null || priority < head.priority) {
            newNode.next = head;
            head = newNode;
        } else {
            Node<T> current = head;
            // <= keeps the arrival order when the priority is equal
            while (current.next != null && current.next.priority <= priority) {
                current = current.next;
            }
            newNode.next = current.next;
            current.next = newNode;
        }
        size++;
    }

    // O(1)
    public T poll() {
        if (isEmpty()) {
            System.out.println("Priority Queue is empty");
            return null;
        }
        T data = head.data;
        head = head.next;
        size--;
        return data;
    }

    // O(1)
    public T peek() {
        if (isEmpty()) {
            System.out.println("Priority Queue is empty");
            return null;
        }
        return head.data;
    }

    // O(n)
    public void display() {
        if (isEmpty()) {
            System.out.println("Priority Queue is empty");
            return;
        }
        Node<T> current = head;
        while (current != null) {
            System.out.println("[" + current.priority + "] " + current.data);
            current = current.next;
        }
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }
}
