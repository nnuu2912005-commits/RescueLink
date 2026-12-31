import models.AidRequest;
import models.Priority;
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

/**
 * Console tests: first each data structure alone, then the seven
 * scenarios of the project document (section 11).
 * Run this file directly; it does not need JavaFX.
 */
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
        testFailuresChangeNothing();
        testLongHistory();
        System.out.println("\nRESULT: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------ Data structures

    private static void testBag() {
        title("Bag");
        Bag<String> bag = new Bag<>(3);
        bag.add("Food");
        bag.add("Water");
        bag.add("Medical");
        check("display", bag.display(), "Food, Water, Medical");
        checkError("add to a full bag", () -> bag.add("Shelter"));
        check("contains Water", bag.contains("Water"), true);
        check("remove Food", bag.remove("Food"), true);
        check("remove a missing item", bag.remove("Food"), false);
        check("contains Food after removal", bag.contains("Food"), false);
        check("size", bag.size(), 2);
    }

    private static void testSinglyLinkedList() {
        title("Singly Linked List");
        SinglyLinkedList list = new SinglyLinkedList();
        check("delete from an empty list", list.delete("R1"), false);
        list.insertLast("R2", 1002, "Food", "-");
        list.insertLast("R3", 1003, "Water", "-");
        list.insertFirst("R1", 1001, "Medical", "-");
        check("order", ids(list), "R1 R2 R3 ");
        check("search R2", list.search("R2").getBeneficiaryId(), 1002);
        check("search a missing ID", list.search("R9") == null, true);
        list.delete("R2");
        check("delete from the middle", ids(list), "R1 R3 ");
        list.delete("R3");
        list.insertLast("R4", 1004, "Food", "-");
        check("insert after deleting the last node", ids(list), "R1 R4 ");
        list.delete("R1");
        list.delete("R4");
        check("empty after deleting all", list.isEmpty(), true);
        list.insertLast("R5", 1005, "Food", "-");
        check("insert after becoming empty", ids(list), "R5 ");
    }

    private static String ids(SinglyLinkedList list) {
        String text = "";
        for (SinglyLinkedList.Node node : list.toArray()) {
            text += node.getRequestId() + " ";
        }
        return text;
    }

    private static void testCircularLinkedList() {
        title("Circular Linked List");
        CircularLinkedList<String> list = new CircularLinkedList<>();
        checkError("move in an empty list", list::moveToNext);
        list.add("A");
        check("one node returns to itself", list.moveToNext(), "A");
        list.add("B");
        list.add("C");
        check("rotation", list.moveToNext() + list.moveToNext() + list.moveToNext(), "BCA");
        check("display stops", list.display(), "[A] -> B -> C -> (back to A)");
    }

    private static void testStack() {
        title("Stack");
        Stack<Integer> stack = new Stack<>(3);
        checkError("Stack Underflow", stack::pop);
        stack.push(1);
        stack.push(2);
        stack.push(3);
        checkError("Stack Overflow", () -> stack.push(4));
        check("peek", stack.peek(), 3);
        check("LIFO order", "" + stack.pop() + stack.pop() + stack.pop(), "321");
        check("isEmpty", stack.isEmpty(), true);
    }

    private static void testSimpleQueue() {
        title("Simple Queue");
        SimpleQueue<Integer> queue = new SimpleQueue<>();
        checkError("dequeue from an empty queue", queue::dequeue);
        queue.enqueue(1);
        queue.enqueue(2);
        check("peek", queue.peek(), 1);
        check("FIFO order", "" + queue.dequeue() + queue.dequeue(), "12");
        queue.enqueue(3);
        check("works again after becoming empty", queue.dequeue(), 3);
    }

    private static void testCircularQueue() {
        title("Circular Queue");
        CircularQueue<String> queue = new CircularQueue<>(3);
        checkError("dequeue from an empty queue", queue::dequeue);
        queue.enqueue("A");
        queue.enqueue("B");
        queue.enqueue("C");
        checkError("enqueue in a full queue", () -> queue.enqueue("D"));
        queue.dequeue();
        queue.enqueue("D");
        check("slot 0 is used again", queue.getSlot(0), "D");
        check("display", queue.display(), "B (slot 1) -> C (slot 2) -> D (slot 0)");
    }

    private static void testPriorityQueue() {
        title("Priority Queue");
        PriorityQueue<String> queue = new PriorityQueue<>();
        checkError("remove from an empty queue", queue::remove);
        checkError("invalid priority", () -> queue.insert("X", 4));
        queue.insert("normal1", 3);
        queue.insert("high1", 2);
        queue.insert("critical1", 1);
        queue.insert("high2", 2);
        queue.insert("critical2", 1);
        String order = "";
        while (!queue.isEmpty()) {
            order += queue.remove() + " ";
        }
        check("priority, then arrival order", order, "critical1 critical2 high1 high2 normal1 ");
    }

    private static void testDeque() {
        title("Deque");
        Deque<String> deque = new Deque<>();
        checkError("remove from an empty deque", deque::removeRear);
        deque.insertRear("B");
        deque.insertRear("C");
        deque.insertFront("A");
        check("display", deque.display(), "FRONT <-> A <-> B <-> C <-> REAR");
        check("removeFront", deque.removeFront(), "A");
        check("removeRear", deque.removeRear(), "C");
        check("last element from the rear", deque.removeRear(), "B");
        deque.insertFront("D");
        check("works again after becoming empty", deque.removeRear(), "D");
    }

    private static void testBinarySearchTree() {
        title("Binary Search Tree (IDs of the project document)");
        BinarySearchTree<String> tree = new BinarySearchTree<>();
        check("search in an empty tree", tree.search(100) == null, true);
        int[] keys = {100, 50, 150, 25, 75, 125, 175};
        for (int key : keys) {
            tree.insert(key, "B" + key);
        }
        check("inorder", tree.inorder(), "25, 50, 75, 100, 125, 150, 175");
        check("preorder", tree.preorder(), "100, 50, 25, 75, 150, 125, 175");
        check("postorder", tree.postorder(), "25, 75, 50, 125, 175, 150, 100");
        check("duplicate is rejected", tree.insert(75, "other"), false);
        check("the old record is not changed", tree.search(75), "B75");
        check("search a missing ID", tree.search(60) == null, true);
        check("node types", tree.getNodeType(100) + " " + tree.getNodeType(50) + " " + tree.getNodeType(25),
                "Root Internal Leaf");
    }

    // ------------------------------------------------------------ Scenarios of section 11

    private static void testScenarios() {
        RescueService service = SampleData.createService();
        Inventory inventory = service.getInventory();

        title("Scenario 1: register a new beneficiary");
        System.out.println(service.registerBeneficiary(1010, "Nour Jaber", "North Area", "0599000110", 5));
        check("can be searched", service.findBeneficiary(1010).getName(), "Nour Jaber");

        title("Scenario 2: create a critical medical request");
        System.out.println(service.createRequest(1010, "Medical", 2, Priority.CRITICAL));
        System.out.println(service.getEmergencyRequests().display());
        // R503 is an older critical request, so the new one is second and before all HIGH requests.
        check("position in the priority queue", emergencyId(service, 1), "R506");

        title("Scenario 3: two normal requests are processed in FIFO order");
        while (!service.getNormalRequests().isEmpty()) {
            service.processNormalRequest();
        }
        service.createRequest(1001, "Food", 3, Priority.NORMAL);
        service.createRequest(1003, "Water", 5, Priority.NORMAL);
        System.out.println(service.processNormalRequest());
        System.out.println(service.processNormalRequest());
        SinglyLinkedList.Node[] archive = service.getArchive().toArray();
        check("first processed", archive[archive.length - 2].getRequestId(), "R507");
        check("second processed", archive[archive.length - 1].getRequestId(), "R508");

        title("Scenario 4: distribute supplies to a relief center");
        int warehouseBefore = inventory.getWarehouseQuantity(2);
        int totalBefore = inventory.getItemTotal(2);
        ReliefCenter center = service.getCenterTurns().peek();
        int centerBefore = inventory.getCenterQuantity(inventory.findCenter(center), 2);
        System.out.println(service.loadPackage(2, 10, true));
        System.out.println(service.dispatchFrontPackage());
        check("warehouse decreased", inventory.getWarehouseQuantity(2), warehouseBefore - 10);
        check("center increased", inventory.getCenterQuantity(inventory.findCenter(center), 2), centerBefore + 10);
        check("total did not change", inventory.getItemTotal(2), totalBefore);

        title("Scenario 5: search for an existing beneficiary");
        System.out.println(service.findBeneficiary(1004));
        check("correct record", service.findBeneficiary(1004).getName(), "Ahmed Ali");

        title("Scenario 6: rotate volunteer assignments");
        Volunteer first = service.getVolunteers().getCurrent();
        for (int i = 0; i < service.getVolunteers().size(); i++) {
            System.out.println(service.rotateVolunteer());
        }
        check("back to the first after a full round", service.getVolunteers().getCurrent(), first);

        title("Scenario 7: invalid operations");
        checkError("duplicate beneficiary ID", () -> service.registerBeneficiary(1004, "X", "Y", "0599000000", 1));
        checkError("invalid phone", () -> service.registerBeneficiary(2000, "X", "Y", "12ab", 1));
        checkError("empty name", () -> service.registerBeneficiary(2000, "  ", "Y", "0599000000", 1));
        checkError("request for an unknown beneficiary", () -> service.createRequest(9999, "Food", 1, Priority.HIGH));
        checkError("negative quantity", () -> service.addSupplies(0, -5));
        checkError("package larger than the warehouse", () -> service.loadPackage(3, 5000, false));
        checkError("processing an empty queue", service::processNormalRequest);
        checkError("center already waiting", () -> service.addCenterTurn(inventory.getCenters()[0]));
        checkError("unknown archived request", () -> service.deleteArchivedRequest("R999"));
        checkError("duplicate category (other letter case)", () -> service.addCategory("fOOD"));
    }

    private static String emergencyId(RescueService service, int position) {
        return ((AidRequest) service.getEmergencyRequests().toArray()[position]).getId();
    }

    /** A failed operation must leave the system as it was. */
    private static void testFailuresChangeNothing() {
        title("Failed operations change nothing");
        RescueService service = SampleData.createService();
        Volunteer volunteer = service.getVolunteers().getCurrent();
        service.createRequest(1001, "Medical", 9000, Priority.CRITICAL);
        service.processEmergencyRequest(); // R503, the older critical request
        Volunteer nextVolunteer = service.getVolunteers().getCurrent();
        check("a delivery moves the volunteer turn", volunteer != nextVolunteer, true);
        checkError("not enough stock", service::processEmergencyRequest);
        check("the request is still waiting", emergencyId(service, 0), "R506");
        check("the volunteer turn did not move", service.getVolunteers().getCurrent(), nextVolunteer);
        service.cancelEmergencyRequest();
        check("cancelling it lets the next request move up", emergencyId(service, 0), "R502");

        service.addSupplies(0, 5000);
        service.loadPackage(0, 5000, true);
        ReliefCenter center = service.getCenterTurns().peek();
        checkError("center without enough space", service::dispatchFrontPackage);
        check("the package is still in the loading area", service.getLoadingArea().peekFront().getQuantity(), 5000);
        check("the center kept its turn", service.getCenterTurns().peek(), center);
    }

    private static void testLongHistory() {
        title("History with more operations than its capacity");
        RescueService service = SampleData.createService();
        for (int i = 1; i <= 250; i++) {
            service.addSupplies(0, i);
        }
        check("newest operation is on top", service.peekHistory().contains("Added 250 x"), true);
        Object[] operations = service.getHistory().toArray();
        check("order is kept", operations[60].toString().contains("Added 190 x"), true);
    }

    // ------------------------------------------------------------ Helpers

    private static void title(String text) {
        System.out.println("\n--- " + text + " ---");
    }

    private static void check(String name, Object actual, Object expected) {
        if (expected.equals(actual)) {
            passed++;
            System.out.println("PASS  " + name + ": " + actual);
        } else {
            failed++;
            System.out.println("FAIL  " + name + ": expected " + expected + " but was " + actual);
        }
    }

    /** Passes only when the operation is refused with an error message. */
    private static void checkError(String name, Runnable operation) {
        try {
            operation.run();
            failed++;
            System.out.println("FAIL  " + name + ": no error was shown");
        } catch (IllegalArgumentException | IllegalStateException e) {
            passed++;
            System.out.println("PASS  " + name + ": " + e.getMessage());
        }
    }
}
