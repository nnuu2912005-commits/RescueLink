package structures;

// Binary Search Tree: the smaller goes left, the larger goes right.
// Used for the beneficiaries. They are compared by ID (compareTo).
public class BinarySearchTree<T extends Comparable<T>> {

    private class Node<T extends Comparable<T>> {

        T data;
        Node<T> left;
        Node<T> right;

        Node(T data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    private Node<T> root;

    public BinarySearchTree() {
        root = null;
    }

    // O(log n) average, O(n) worst
    public void insert(T data) {
        root = insertRec(root, data);
    }

    private Node<T> insertRec(Node<T> node, T data) {
        if (node == null) {
            return new Node<>(data);
        }
        if (data.compareTo(node.data) < 0) {
            node.left = insertRec(node.left, data);
        } else if (data.compareTo(node.data) > 0) {
            node.right = insertRec(node.right, data);
        }
        return node;
    }

    // O(log n) average, O(n) worst
    public T search(T data) {
        return searchRec(root, data);
    }

    private T searchRec(Node<T> node, T data) {
        if (node == null) {
            return null;
        }
        int cmp = data.compareTo(node.data);
        if (cmp == 0) {
            return node.data;
        }
        if (cmp < 0) {
            return searchRec(node.left, data);
        }
        return searchRec(node.right, data);
    }

    // O(log n) average, O(n) worst
    public void delete(T data) {
        root = deleteRec(root, data);
    }

    private Node<T> deleteRec(Node<T> node, T data) {
        if (node == null) {
            return node;
        }
        int cmp = data.compareTo(node.data);
        if (cmp < 0) {
            node.left = deleteRec(node.left, data);
        } else if (cmp > 0) {
            node.right = deleteRec(node.right, data);
        } else {
            if (node.left == null) { // case 1 (leaf) or case 2 (one child)
                return node.right;
            }
            if (node.right == null) { // case 2 (one child)
                return node.left;
            }
            node.data = minValue(node.right); // case 3 (two children)
            node.right = deleteRec(node.right, node.data);
        }
        return node;
    }

    private T minValue(Node<T> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node.data;
    }

    // Left, Parent, Right: sorted. O(n)
    public void inOrder() {
        inOrderRec(root);
        System.out.println();
    }

    private void inOrderRec(Node<T> node) {
        if (node == null) {
            return;
        }
        inOrderRec(node.left);
        System.out.print(node.data + " ");
        inOrderRec(node.right);
    }

    // Parent, Left, Right. O(n)
    public void preOrder() {
        preOrderRec(root);
        System.out.println();
    }

    private void preOrderRec(Node<T> node) {
        if (node == null) {
            return;
        }
        System.out.print(node.data + " ");
        preOrderRec(node.left);
        preOrderRec(node.right);
    }

    // Left, Right, Parent. O(n)
    public void postOrder() {
        postOrderRec(root);
        System.out.println();
    }

    private void postOrderRec(Node<T> node) {
        if (node == null) {
            return;
        }
        postOrderRec(node.left);
        postOrderRec(node.right);
        System.out.print(node.data + " ");
    }

    // The same in-order visit, but it puts the data in our SimpleQueue instead of printing it. O(n)
    public SimpleQueue<T> toQueue() {
        SimpleQueue<T> queue = new SimpleQueue<>();
        toQueueRec(root, queue);
        return queue;
    }

    private void toQueueRec(Node<T> node, SimpleQueue<T> queue) {
        if (node == null) {
            return;
        }
        toQueueRec(node.left, queue);
        queue.enqueue(node.data);
        toQueueRec(node.right, queue);
    }

    public boolean isEmpty() {
        return root == null;
    }
}
