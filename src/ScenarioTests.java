import models.ReliefCenter;
import models.Volunteer;
import services.Inventory;
import services.RescueService;
import services.SampleData;
import structures.Bag;
import structures.BinarySearchTree;
import structures.CircularLinkedList;
import structures.CircularQueue;
import structures.Deque;
import structures.PriorityQueue;
import structures.SimpleQueue;
import structures.SinglyLinkedList;
import structures.Stack;

// Tests: each data structure alone, then the 7 scenarios of the project document
public class ScenarioTests {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testBag();
        testSinglyLinkedList();
        testCircularLinkedList();
        testStack();
        testSimpleQueue();
        testCircularQueue();
        testPriorityQueue();
        testDeque();
        testBinarySearchTree();
        testScenarios();
        testFailures();
        System.out.println();
        System.out.println("RESULT: " + passed + " passed, " + failed + " failed");
    }

    private static void testBag() {
        title("Bag");
        Bag<String> bag = new Bag<>(3);
        bag.add("Food");
        bag.add("Water");
        bag.add("Medical");
        check("isFull", bag.isFull());
        bag.add("Shelter");
        check("size is still 3", bag.size() == 3);
        check("contains Water", bag.contains("Water"));
        bag.remove("Food");
        check("Food is removed", !bag.contains("Food"));
        check("Shift Left: Water is first now", bag.get(0).equals("Water") && bag.get(1).equals("Medical"));
        bag.remove("Food");
        check("size is 2", bag.size() == 2);
    }

    private static void testSinglyLinkedList() {
        title("Singly Linked List");
        SinglyLinkedList list = new SinglyLinkedList();
        check("delete from an empty list is refused", !list.delete("R1"));
        list.insertAtEnd("R2", 1002, "Food", "-");
        list.insertAtEnd("R3", 1003, "Water", "-");
        list.insertAtBeginning("R1", 1001, "Medical", "-");
        list.display();
        check("size is 3", list.size() == 3);
        check("search R2", list.search("R2"));
        check("search R9 (not found)", !list.search("R9"));
        check("delete from the middle (R2)", list.delete("R2") && !list.search("R2"));
        check("delete the last (R3)", list.delete("R3") && list.size() == 1);
        check("delete the first (R1)", list.delete("R1") && list.isEmpty());
        list.insertAtEnd("R4", 1004, "Food", "-");
        check("insert again after it became empty", list.search("R4"));
    }

    private static void testCircularLinkedList() {
        title("Circular Linked List");
        CircularLinkedList<String> list = new CircularLinkedList<>();
        check("moveToNext in an empty list returns null", list.moveToNext() == null);
        list.insertAtEnd("A");
        check("one node returns to itself", list.moveToNext().equals("A"));
        list.insertAtEnd("B");
        list.insertAtEnd("C");
        list.insertAtEnd("D");
        list.display();
        check("deleteFromBeginning", list.deleteFromBeginning().equals("A"));
        check("the turn moved to B", list.getCurrent().equals("B"));
        list.moveToNext();
        list.moveToNext();
        check("deleteFromEnd", list.deleteFromEnd().equals("D"));
        check("the turn returned to B", list.getCurrent().equals("B"));
        check("the next is C", list.moveToNext().equals("C"));
        check("then back to B", list.moveToNext().equals("B"));
        list.deleteFromEnd();
        list.deleteFromEnd();
        check("empty after deleting all", list.isEmpty());
        check("deleteFromEnd in an empty list returns null", list.deleteFromEnd() == null);
    }

    private static void testStack() {
        title("Stack");
        Stack<Integer> stack = new Stack<>();
        check("Stack Underflow: pop returns null", stack.pop() == null);
        stack.push(1);
        stack.push(2);
        stack.push(3);
        check("peek is 3", stack.peek() == 3);
        check("LIFO: 3, 2, 1", stack.pop() == 3 && stack.pop() == 2 && stack.pop() == 1);
        check("isEmpty", stack.isEmpty());
    }

    private static void testSimpleQueue() {
        title("Simple Queue");
        SimpleQueue<Integer> queue = new SimpleQueue<>();
        check("dequeue from an empty queue returns null", queue.dequeue() == null);
        queue.enqueue(1);
        queue.enqueue(2);
        check("peek is 1", queue.peek() == 1);
        check("FIFO: 1, 2", queue.dequeue() == 1 && queue.dequeue() == 2);
        queue.enqueue(3);
        check("works again after it became empty", queue.dequeue() == 3);
    }

    private static void testCircularQueue() {
        title("Circular Queue");
        CircularQueue<String> queue = new CircularQueue<>(3);
        check("dequeue from an empty queue returns null", queue.dequeue() == null);
        queue.enqueue("A");
        queue.enqueue("B");
        queue.enqueue("C");
        queue.enqueue("D");
        check("D is refused", queue.size() == 3 && !queue.contains("D"));
        check("dequeue A", queue.dequeue().equals("A"));
        queue.enqueue("D");
        queue.display();
        check("order: B, C, D", queue.dequeue().equals("B") && queue.dequeue().equals("C")
                && queue.dequeue().equals("D"));
    }

    private static void testPriorityQueue() {
        title("Priority Queue");
        PriorityQueue<String> queue = new PriorityQueue<>();
        check("poll from an empty queue returns null", queue.poll() == null);
        queue.add("normal", 3);
        queue.add("high 1", 2);
        queue.add("critical 1", 1);
        queue.add("high 2", 2);
        queue.add("critical 2", 1);
        queue.display();
        check("critical first, in arrival order", queue.poll().equals("critical 1")
                && queue.poll().equals("critical 2"));
        check("then high, in arrival order", queue.poll().equals("high 1") && queue.poll().equals("high 2"));
        check("normal is the last", queue.poll().equals("normal") && queue.isEmpty());
    }

    private static void testDeque() {
        title("Deque");
        Deque<String> deque = new Deque<>();
        check("removeLast from an empty deque returns null", deque.removeLast() == null);
        deque.addLast("B");
        deque.addLast("C");
        deque.addFirst("A");
        deque.display();
        check("removeFirst", deque.removeFirst().equals("A"));
        check("removeLast", deque.removeLast().equals("C"));
        check("the last element", deque.removeLast().equals("B") && deque.isEmpty());
        deque.addFirst("D");
        check("works again after it became empty", deque.removeLast().equals("D"));
    }

    private static void testBinarySearchTree() {
        title("Binary Search Tree (the IDs of the project document)");
        BinarySearchTree<Integer> tree = new BinarySearchTree<>();
        check("search in an empty tree returns null", tree.search(100) == null);
        int[] ids = {100, 50, 150, 25, 75, 125, 175};
        for (int i = 0; i < ids.length; i++) {
            tree.insert(ids[i]);
        }
        System.out.print("In-order:   ");
        tree.inOrder();
        System.out.print("Pre-order:  ");
        tree.preOrder();
        System.out.print("Post-order: ");
        tree.postOrder();
        check("search 75", tree.search(75) == 75);
        check("search 60 (not found)", tree.search(60) == null);
        tree.insert(75);
        check("a duplicate is not added", tree.toQueue().size() == 7);

        tree.delete(25);
        System.out.print("Delete 25  (leaf):         ");
        tree.preOrder();
        tree.delete(50);
        System.out.print("Delete 50  (one child):    ");
        tree.preOrder();
        tree.delete(100);
        System.out.print("Delete 100 (two children): ");
        tree.preOrder();
        check("the deleted IDs are not found", tree.search(25) == null && tree.search(50) == null
                && tree.search(100) == null);
        check("4 IDs are left", tree.toQueue().size() == 4);
        tree.delete(125);
        tree.delete(75);
        tree.delete(150);
        tree.delete(175);
        check("empty after deleting all", tree.isEmpty());
    }

    private static void testScenarios() {
        RescueService service = SampleData.createService();
        Inventory inventory = service.getInventory();

        title("Scenario 1: register a new beneficiary");
        service.registerBeneficiary(1010, "Nour Jaber", "North Area", "0599000110", 5);
        check("found by search", service.findBeneficiary(1010).getName().equals("Nour Jaber"));

        title("Scenario 2: create a critical medical request");
        service.createRequest(1010, "Medical", 2, 1);
        service.getEmergencyRequests().display();
        service.processEmergencyRequest();
        check("R506 is next, before the High requests", service.getEmergencyRequests().peek().getId().equals("R506"));

        title("Scenario 3: two normal requests are processed in FIFO order");
        service.processNormalRequest();
        service.processNormalRequest();
        service.createRequest(1001, "Food", 3, 3);
        service.createRequest(1003, "Water", 5, 3);
        check("R507 is first", service.getNormalRequests().peek().getId().equals("R507"));
        service.processNormalRequest();
        check("then R508", service.getNormalRequests().peek().getId().equals("R508"));
        service.processNormalRequest();
        check("both are in the archive", service.searchArchive("R507") && service.searchArchive("R508"));

        title("Scenario 4: distribute supplies to a relief center");
        int warehouseBefore = inventory.getWarehouse(2);
        int centerBefore = inventory.getCenterStock(0, 2);
        int totalBefore = inventory.getItemTotal(2);
        service.loadPackage(2, 10, true);
        service.sendPackage();
        check("the warehouse decreased by 10", inventory.getWarehouse(2) == warehouseBefore - 10);
        check("the center increased by 10", inventory.getCenterStock(0, 2) == centerBefore + 10);
        check("the total did not change", inventory.getItemTotal(2) == totalBefore);

        title("Scenario 5: search for an existing beneficiary");
        System.out.println(service.findBeneficiary(1004).getDetails());
        check("the correct record", service.findBeneficiary(1004).getName().equals("Ahmed Ali"));

        title("Scenario 6: rotate the volunteers");
        Volunteer first = service.getVolunteers().getCurrent();
        service.nextVolunteer();
        service.nextVolunteer();
        service.nextVolunteer();
        service.nextVolunteer();
        check("after 4 moves we are back to the first", service.getVolunteers().getCurrent() == first);

        title("Scenario 7: invalid operations");
        check("duplicate ID", !service.registerBeneficiary(1004, "Test", "Test", "0599000000", 1));
        check("wrong phone", !service.registerBeneficiary(2000, "Test", "Test", "12ab", 1));
        check("empty name", !service.registerBeneficiary(2000, "", "Test", "0599000000", 1));
        check("unknown beneficiary", !service.createRequest(9999, "Food", 1, 2));
        check("wrong priority", !service.createRequest(1001, "Food", 1, 7));
        check("negative quantity", !service.addSupplies(0, -5));
        check("more than the warehouse", !service.loadPackage(3, 5000, false));
        check("empty queue", !service.processNormalRequest());
        check("the center is already waiting", !service.addCenterTurn(inventory.getCenters()[0]));
        check("unknown request", !service.deleteFromArchive("R999"));
        check("duplicate category", !service.addCategory("Food"));
        check("delete a beneficiary with a waiting request", !service.deleteBeneficiary(1010));
        check("delete a beneficiary without requests", service.deleteBeneficiary(1003));
    }

    private static void testFailures() {
        title("Failed operations change nothing");
        RescueService service = SampleData.createService();
        service.createRequest(1001, "Medical", 9000, 1);
        service.processEmergencyRequest();
        Volunteer volunteer = service.getVolunteers().getCurrent();
        check("not enough supplies", !service.processEmergencyRequest());
        check("the request is still waiting", service.getEmergencyRequests().peek().getId().equals("R506"));
        check("the volunteer's turn did not move", service.getVolunteers().getCurrent() == volunteer);
        service.cancelEmergencyRequest();
        check("after cancelling, R502 is next", service.getEmergencyRequests().peek().getId().equals("R502"));
        check("the beneficiary can be deleted now", service.deleteBeneficiary(1001));

        service.addSupplies(0, 5000);
        service.loadPackage(0, 5000, true);
        ReliefCenter center = service.getCenterTurns().peek();
        check("the center has no space", !service.sendPackage());
        check("the package is still at the front", service.getLoadingArea().peekFirst().getQuantity() == 5000);
        check("the center kept its turn", service.getCenterTurns().peek() == center);
    }

    private static void title(String text) {
        System.out.println();
        System.out.println("--- " + text + " ---");
    }

    private static void check(String name, boolean correct) {
        if (correct) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }
}
