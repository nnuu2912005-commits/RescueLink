package structures;

/**
 * Binary Search Tree. Smaller keys go to the left, larger keys to the right.
 * Used for the beneficiary records, with the beneficiary ID as the key.
 *
 * Root     = the first inserted node; every search starts from it.
 * Internal = a node with at least one child; it directs the search left or right.
 * Leaf     = a node without children; an unsuccessful search ends below it.
 */
public class BinarySearchTree<T> {

    private static class Node<T> {

        int key;
        T data;
        Node<T> left;
        Node<T> right;

        Node(int key, T data) {
            this.key = key;
            this.data = data;
        }
    }

    private Node<T> root;
    private int size;

    /**
     * O(log n) on average, O(n) if the tree is not balanced.
     * Returns false (and changes nothing) when the key already exists.
     */
    public boolean insert(int key, T data) {
        Node<T> node = new Node<>(key, data);
        if (root == null) {
            root = node;
            size++;
            return true;
        }
        Node<T> current = root;
        while (true) {
            if (key == current.key) {
                return false; // duplicate ID
            } else if (key < current.key) {
                if (current.left == null) {
                    current.left = node;
                    break;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = node;
                    break;
                }
                current = current.right;
            }
        }
        size++;
        return true;
    }

    /** O(log n) on average, O(n) in the worst case. Returns null if not found. */
    public T search(int key) {
        Node<T> node = findNode(key);
        return node == null ? null : node.data;
    }

    private Node<T> findNode(int key) {
        Node<T> current = root;
        while (current != null && current.key != key) {
            current = key < current.key ? current.left : current.right;
        }
        return current;
    }

    /** Tells if the node is the root, an internal node or a leaf. */
    public String getNodeType(int key) {
        Node<T> node = findNode(key);
        if (node == null) {
            return "Not found";
        }
        if (node == root) {
            return "Root";
        }
        return node.left == null && node.right == null ? "Leaf" : "Internal";
    }

    /** Left, Root, Right: gives the keys in ascending order. O(n) */
    public String inorder() {
        StringBuilder text = new StringBuilder();
        inorder(root, text);
        return removeLastComma(text);
    }

    private void inorder(Node<T> node, StringBuilder text) {
        if (node == null) {
            return;
        }
        inorder(node.left, text);
        text.append(node.key).append(", ");
        inorder(node.right, text);
    }

    /** Root, Left, Right. O(n) */
    public String preorder() {
        StringBuilder text = new StringBuilder();
        preorder(root, text);
        return removeLastComma(text);
    }

    private void preorder(Node<T> node, StringBuilder text) {
        if (node == null) {
            return;
        }
        text.append(node.key).append(", ");
        preorder(node.left, text);
        preorder(node.right, text);
    }

    /** Left, Right, Root. O(n) */
    public String postorder() {
        StringBuilder text = new StringBuilder();
        postorder(root, text);
        return removeLastComma(text);
    }

    private void postorder(Node<T> node, StringBuilder text) {
        if (node == null) {
            return;
        }
        postorder(node.left, text);
        postorder(node.right, text);
        text.append(node.key).append(", ");
    }

    private String removeLastComma(StringBuilder text) {
        return text.isEmpty() ? "(empty)" : text.substring(0, text.length() - 2);
    }

    /** The stored records sorted by key (an inorder traversal). O(n) */
    public Object[] toArray() {
        Object[] array = new Object[size];
        fillInorder(root, array, 0);
        return array;
    }

    /** Fills the array from this position and returns the next free position. */
    private int fillInorder(Node<T> node, Object[] array, int position) {
        if (node == null) {
            return position;
        }
        position = fillInorder(node.left, array, position);
        array[position] = node.data;
        return fillInorder(node.right, array, position + 1);
    }

    public boolean isEmpty() {
        return root == null;
    }

    public int size() {
        return size;
    }
}
