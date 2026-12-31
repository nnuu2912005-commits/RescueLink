package structures;

// Singly Circular Linked List: the last node points to the head.
public class CircularLinkedList<T> {

    private class CircularNode<T> {

        T data;
        CircularNode<T> next;

        CircularNode(T data) {
            this.data = data;
            this.next = null;
        }
    }

    private CircularNode<T> head;
    private CircularNode<T> current; // whose turn it is now

    public CircularLinkedList() {
        head = null;
        current = null;
    }

    // O(n)
    public void insertAtEnd(T data) {
        CircularNode<T> newNode = new CircularNode<>(data);
        if (head == null) {
            head = newNode;
            newNode.next = head;
            current = head;
        } else {
            CircularNode<T> temp = head;
            while (temp.next != head) {
                temp = temp.next;
            }
            temp.next = newNode;
            newNode.next = head;
        }
    }

    // O(n): the last node must point to the new head
    public T deleteFromBeginning() {
        if (head == null) {
            System.out.println("List is empty");
            return null;
        }
        T data = head.data;
        if (head.next == head) {
            head = null;
            current = null;
            return data;
        }
        CircularNode<T> temp = head;
        while (temp.next != head) {
            temp = temp.next;
        }
        if (current == head) {
            current = head.next;
        }
        head = head.next;
        temp.next = head;
        return data;
    }

    // O(n)
    public T deleteFromEnd() {
        if (head == null) {
            System.out.println("List is empty");
            return null;
        }
        if (head.next == head) {
            return deleteFromBeginning();
        }
        CircularNode<T> temp = head;
        while (temp.next != head) {
            temp = temp.next;
        }
        CircularNode<T> prev = head;
        while (prev.next != temp) {
            prev = prev.next;
        }
        if (current == temp) {
            current = head;
        }
        prev.next = head;
        return temp.data;
    }

    // O(1)
    public T getCurrent() {
        if (isEmpty()) {
            System.out.println("List is empty");
            return null;
        }
        return current.data;
    }

    // O(1)
    public T moveToNext() {
        if (isEmpty()) {
            System.out.println("List is empty");
            return null;
        }
        current = current.next;
        return current.data;
    }

    // O(n): do-while, because temp == head at the beginning
    public void display() {
        if (isEmpty()) {
            System.out.println("List is empty");
            return;
        }
        CircularNode<T> temp = head;
        do {
            if (temp == current) {
                System.out.print("[" + temp.data + "] -> ");
            } else {
                System.out.print(temp.data + " -> ");
            }
            temp = temp.next;
        } while (temp != head);
        System.out.println("(back to head)");
    }

    public boolean isEmpty() {
        return head == null;
    }
}
