package structures;

/**
 * Singly Linked List of processed aid requests (the archive).
 * head -> node -> node -> ... -> null
 */
public class SinglyLinkedList {

    /** One archived request and the reference to the next one. */
    public static class Node {

        private final String requestId;
        private final int beneficiaryId;
        private final String aidType;
        private final String details; // who handled it and from which center
        private Node next;

        private Node(String requestId, int beneficiaryId, String aidType, String details) {
            this.requestId = requestId;
            this.beneficiaryId = beneficiaryId;
            this.aidType = aidType;
            this.details = details;
        }

        public String getRequestId() {
            return requestId;
        }

        public int getBeneficiaryId() {
            return beneficiaryId;
        }

        public String getAidType() {
            return aidType;
        }

        public String getDetails() {
            return details;
        }

        @Override
        public String toString() {
            return requestId + " | beneficiary " + beneficiaryId + " | " + aidType + " | " + details;
        }
    }

    private Node head;
    private Node tail; // keeps insertLast at O(1)
    private int size;

    /** O(1) */
    public void insertFirst(String requestId, int beneficiaryId, String aidType, String details) {
        Node node = new Node(requestId, beneficiaryId, aidType, details);
        node.next = head;
        head = node;
        if (tail == null) {
            tail = node;
        }
        size++;
    }

    /** O(1) because we keep a tail reference. */
    public void insertLast(String requestId, int beneficiaryId, String aidType, String details) {
        Node node = new Node(requestId, beneficiaryId, aidType, details);
        if (head == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /** Deletes the node with this request ID. O(n) */
    public boolean delete(String requestId) {
        Node previous = null;
        Node current = head;
        while (current != null && !current.requestId.equalsIgnoreCase(requestId)) {
            previous = current;
            current = current.next;
        }
        if (current == null) {
            return false; // not found, or the list is empty
        }
        if (previous == null) {
            head = current.next; // deleting the first node
        } else {
            previous.next = current.next;
        }
        if (current == tail) {
            tail = previous; // deleting the last node
        }
        size--;
        return true;
    }

    /** Linear search. O(n). Returns null when the ID is not in the list. */
    public Node search(String requestId) {
        Node current = head;
        while (current != null) {
            if (current.requestId.equalsIgnoreCase(requestId)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }

    /** Copies the node references into an array so the interface can show them. */
    public Node[] toArray() {
        Node[] nodes = new Node[size];
        Node current = head;
        for (int i = 0; i < size; i++) {
            nodes[i] = current;
            current = current.next;
        }
        return nodes;
    }

    public String display() {
        if (isEmpty()) {
            return "(empty)";
        }
        StringBuilder text = new StringBuilder();
        Node current = head;
        while (current != null) {
            text.append(current + "\n");
            current = current.next;
        }
        return text.toString().trim();
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }
}
