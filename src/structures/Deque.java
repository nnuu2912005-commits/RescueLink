package structures;

// Double-Ended Queue with doubly linked nodes. Used for the supply packages.
public class Deque<T> {

    private class Node<T> {

        T data;
        Node<T> next;
        Node<T> prev;

        Node(T data) {
            this.data = data;
            this.next = null;
            this.prev = null;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    public Deque() {
        front = null;
        rear = null;
        size = 0;
    }

    // O(1)
    public void addFirst(T item) {
        Node<T> newNode = new Node<>(item);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            newNode.next = front;
            front.prev = newNode;
            front = newNode;
        }
        size++;
    }

    // O(1)
    public void addLast(T item) {
        Node<T> newNode = new Node<>(item);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            newNode.prev = rear;
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    // O(1)
    public T removeFirst() {
        if (isEmpty()) {
            System.out.println("Deque is empty");
            return null;
        }
        T data = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        } else {
            front.prev = null;
        }
        size--;
        return data;
    }

    // O(1)
    public T removeLast() {
        if (isEmpty()) {
            System.out.println("Deque is empty");
            return null;
        }
        T data = rear.data;
        rear = rear.prev;
        if (rear == null) {
            front = null;
        } else {
            rear.next = null;
        }
        size--;
        return data;
    }

    // O(1)
    public T peekFirst() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    // O(n)
    public void display() {
        if (isEmpty()) {
            System.out.println("Deque is empty");
            return;
        }
        System.out.print("FRONT");
        Node<T> temp = front;
        while (temp != null) {
            System.out.print(" <-> " + temp.data);
            temp = temp.next;
        }
        System.out.println(" <-> REAR");
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
