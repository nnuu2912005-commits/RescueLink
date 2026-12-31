package structures;

// Circular Queue with a fixed-size array. Used for the turns of the relief centers.
public class CircularQueue<T> {

    private T[] queue;
    private int front;
    private int rear;
    private int capacity;
    private int size;

    public CircularQueue(int capacity) {
        this.capacity = capacity;
        queue = (T[]) new Object[capacity];
        front = 0;
        rear = -1; // so the first enqueue goes to index 0
        size = 0;
    }

    // O(1)
    public void enqueue(T item) {
        if (isFull()) {
            System.out.println("Circular Queue is full");
            return;
        }
        rear = (rear + 1) % capacity;
        queue[rear] = item;
        size++;
    }

    // O(1)
    public T dequeue() {
        if (isEmpty()) {
            System.out.println("Circular Queue is empty");
            return null;
        }
        T item = queue[front];
        queue[front] = null;
        front = (front + 1) % capacity;
        size--;
        return item;
    }

    // O(1)
    public T peek() {
        if (isEmpty()) {
            System.out.println("Circular Queue is empty");
            return null;
        }
        return queue[front];
    }

    // O(n)
    public boolean contains(T item) {
        for (int i = 0; i < capacity; i++) {
            if (queue[i] == item) {
                return true;
            }
        }
        return false;
    }

    // O(n)
    public void display() {
        for (int i = 0; i < capacity; i++) {
            if (queue[i] == null) {
                System.out.print("[" + i + "] free");
            } else {
                System.out.print("[" + i + "] " + queue[i]);
            }
            if (!isEmpty() && i == front) {
                System.out.print("  <- front");
            }
            if (!isEmpty() && i == rear) {
                System.out.print("  <- rear");
            }
            System.out.println();
        }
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
