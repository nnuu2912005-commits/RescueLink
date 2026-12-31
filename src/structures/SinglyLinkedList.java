package structures;

// Singly Linked List. Used for the archive of processed requests.
public class SinglyLinkedList {

    private class Node {

        String requestId;
        int beneficiaryId;
        String aidType;
        String details;
        Node next;

        Node(String requestId, int beneficiaryId, String aidType, String details) {
            this.requestId = requestId;
            this.beneficiaryId = beneficiaryId;
            this.aidType = aidType;
            this.details = details;
            this.next = null;
        }

        void print() {
            System.out.println(requestId + " | beneficiary " + beneficiaryId + " | " + aidType + " | " + details);
        }
    }

    private Node head;
    private int size;

    public SinglyLinkedList() {
        head = null;
        size = 0;
    }

    // O(1)
    public void insertAtBeginning(String requestId, int beneficiaryId, String aidType, String details) {
        Node newNode = new Node(requestId, beneficiaryId, aidType, details);
        newNode.next = head;
        head = newNode;
        size++;
    }

    // O(n)
    public void insertAtEnd(String requestId, int beneficiaryId, String aidType, String details) {
        if (head == null) {
            insertAtBeginning(requestId, beneficiaryId, aidType, details);
            return;
        }
        Node newNode = new Node(requestId, beneficiaryId, aidType, details);
        Node current = head;
        while (current.next != null) {
            current = current.next;
        }
        current.next = newNode;
        size++;
    }

    // O(n): we stop at the node BEFORE the one we want to delete
    public boolean delete(String requestId) {
        if (isEmpty()) {
            return false;
        }
        if (head.requestId.equals(requestId)) {
            head = head.next;
            size--;
            return true;
        }
        Node current = head;
        while (current.next != null) {
            if (current.next.requestId.equals(requestId)) {
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // O(n)
    public boolean search(String requestId) {
        Node current = head;
        while (current != null) {
            if (current.requestId.equals(requestId)) {
                current.print();
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // O(n)
    public void display() {
        if (isEmpty()) {
            System.out.println("List is empty");
            return;
        }
        Node current = head;
        while (current != null) {
            current.print();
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
