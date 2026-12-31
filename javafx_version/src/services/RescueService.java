package services;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import models.AidRequest;
import models.Beneficiary;
import models.Priority;
import models.ReliefCenter;
import models.SupplyPackage;
import models.Volunteer;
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
 * The application logic. It connects the data structures together and knows
 * nothing about the user interface.
 *
 * Every operation returns a success message. If the operation is not possible
 * it throws an exception with a clear message and changes nothing.
 */
public class RescueService {

    private static final int CATEGORY_CAPACITY = 10;
    private static final int HISTORY_CAPACITY = 100;
    private static final int MAX_QUANTITY = 10000;

    private final Inventory inventory;
    private final BinarySearchTree<Beneficiary> beneficiaries = new BinarySearchTree<>();
    private final SimpleQueue<AidRequest> normalRequests = new SimpleQueue<>();
    private final PriorityQueue<AidRequest> emergencyRequests = new PriorityQueue<>();
    private final SinglyLinkedList archive = new SinglyLinkedList();
    private final Bag<String> categories = new Bag<>(CATEGORY_CAPACITY);
    private final CircularQueue<ReliefCenter> centerTurns;
    private final Deque<SupplyPackage> loadingArea = new Deque<>();
    private final CircularLinkedList<Volunteer> volunteers = new CircularLinkedList<>();
    private final Stack<String> history = new Stack<>(HISTORY_CAPACITY);

    private int nextRequestNumber = 501;
    private int nextVolunteerNumber = 301;
    private int nextPackageNumber = 1;

    public RescueService(Inventory inventory) {
        this.inventory = inventory;
        this.centerTurns = new CircularQueue<>(inventory.getCenters().length);
    }

    // ---------------------------------------------------------------- Beneficiaries (BST)

    public String registerBeneficiary(int id, String name, String area, String phone, int familySize) {
        if (id <= 0) {
            throw new IllegalArgumentException("The beneficiary ID must be a positive number.");
        }
        name = requireText(name, "Name");
        area = requireText(area, "Area");
        phone = requireText(phone, "Phone");
        if (!phone.matches("[0-9]{7,15}")) {
            throw new IllegalArgumentException("Phone must contain 7 to 15 digits only.");
        }
        if (familySize < 1 || familySize > 50) {
            throw new IllegalArgumentException("Family size must be between 1 and 50.");
        }
        Beneficiary beneficiary = new Beneficiary(id, name, area, phone, familySize);
        if (!beneficiaries.insert(id, beneficiary)) {
            throw new IllegalArgumentException("Beneficiary ID " + id + " is already registered.");
        }
        return record("Registered beneficiary " + id + " (" + name + ")");
    }

    public Beneficiary findBeneficiary(int id) {
        Beneficiary beneficiary = beneficiaries.search(id);
        if (beneficiary == null) {
            throw new IllegalArgumentException("No beneficiary is registered with ID " + id + ".");
        }
        return beneficiary;
    }

    // ---------------------------------------------------------------- Requests (Queue, Priority Queue, Linked List)

    /** Normal requests enter the Queue. Critical and High requests enter the Priority Queue. */
    public String createRequest(int beneficiaryId, String aidType, int quantity, Priority priority) {
        findBeneficiary(beneficiaryId); // throws if not registered
        if (aidType == null || !categories.contains(aidType)) {
            throw new IllegalArgumentException("Choose an aid type from the category list.");
        }
        if (priority == null) {
            throw new IllegalArgumentException("Choose a priority.");
        }
        checkQuantity(quantity);

        AidRequest request = new AidRequest("R" + nextRequestNumber, beneficiaryId, aidType, quantity, priority);
        nextRequestNumber++;
        if (priority == Priority.NORMAL) {
            normalRequests.enqueue(request);
            return record("Created request " + request.getId() + " (" + aidType + ") in the normal queue");
        }
        emergencyRequests.insert(request, priority.getLevel());
        return record("Created " + priority + " request " + request.getId() + " (" + aidType
                + ") in the priority queue");
    }

    /** Processes the most urgent emergency request. */
    public String processEmergencyRequest() {
        AidRequest request = emergencyRequests.peek();
        String message = deliver(request);
        emergencyRequests.remove(); // removed only after the delivery succeeded
        return message;
    }

    /** Processes the oldest normal request. */
    public String processNormalRequest() {
        AidRequest request = normalRequests.peek();
        String message = deliver(request);
        normalRequests.dequeue(); // removed only after the delivery succeeded
        return message;
    }

    /** Removes the front emergency request without delivery, so it does not block the others. */
    public String cancelEmergencyRequest() {
        return record("Cancelled emergency request " + emergencyRequests.remove().getId());
    }

    /** Removes the front normal request without delivery, so it does not block the others. */
    public String cancelNormalRequest() {
        return record("Cancelled normal request " + normalRequests.dequeue().getId());
    }

    /** Select center -> update inventory -> assign volunteer -> archive -> record operation. */
    private String deliver(AidRequest request) {
        if (volunteers.isEmpty()) {
            throw new IllegalStateException("Register a volunteer before processing requests.");
        }
        Volunteer volunteer = volunteers.getCurrent();
        ReliefCenter center;
        int item = inventory.findItemByCategory(request.getAidType());
        if (item == -1) {
            // A service without stock, such as Transport: the volunteer's own center handles it.
            center = volunteer.getAssignedCenter();
        } else {
            int centerIndex = inventory.findBestCenter(item, request.getQuantity());
            if (centerIndex == -1) {
                throw new IllegalStateException("Request " + request.getId() + " must wait: no center has "
                        + request.getQuantity() + " of " + inventory.getItems()[item].getName()
                        + ". Send a package to a center first.");
            }
            inventory.takeFromCenter(centerIndex, item, request.getQuantity());
            center = inventory.getCenters()[centerIndex];
        }
        volunteer.setAssignedCenter(center);
        volunteers.moveToNext();
        request.markProcessed();
        String details = request.getQuantity() + " unit(s) from " + center.getName() + " by " + volunteer.getName();
        archive.insertLast(request.getId(), request.getBeneficiaryId(), request.getAidType(), details);
        return record("Processed " + request.getPriority() + " request " + request.getId() + ": " + details);
    }

    public SinglyLinkedList.Node findArchivedRequest(String requestId) {
        SinglyLinkedList.Node node = archive.search(requireText(requestId, "Request ID"));
        if (node == null) {
            throw new IllegalArgumentException("Request " + requestId.trim() + " is not in the archive.");
        }
        return node;
    }

    public String deleteArchivedRequest(String requestId) {
        String id = findArchivedRequest(requestId).getRequestId();
        archive.delete(id);
        return record("Deleted request " + id + " from the archive");
    }

    // ---------------------------------------------------------------- Inventory (arrays) and categories (Bag)

    public String addSupplies(int item, int quantity) {
        checkItem(item);
        checkQuantity(quantity);
        inventory.addToWarehouse(item, quantity);
        return record("Added " + quantity + " x " + inventory.getItems()[item].getName() + " to the warehouse");
    }

    public String addCategory(String category) {
        category = formatCategory(category);
        if (categories.contains(category)) {
            throw new IllegalArgumentException("Category " + category + " already exists.");
        }
        categories.add(category);
        return record("Added aid category " + category);
    }

    public String removeCategory(String category) {
        category = formatCategory(category);
        if (!categories.remove(category)) {
            throw new IllegalArgumentException("Category " + category + " does not exist.");
        }
        return record("Removed aid category " + category);
    }

    public boolean hasCategory(String category) {
        return categories.contains(formatCategory(category));
    }

    /** "mEDICAL" -> "Medical", so the same category is not added twice. */
    private String formatCategory(String category) {
        category = requireText(category, "Category");
        return category.substring(0, 1).toUpperCase() + category.substring(1).toLowerCase();
    }

    // ---------------------------------------------------------------- Distribution (Deque and Circular Queue)

    /** Prepares a package from the warehouse. Urgent packages enter from the front. */
    public String loadPackage(int item, int quantity, boolean urgent) {
        checkItem(item);
        checkQuantity(quantity);
        inventory.takeFromWarehouse(item, quantity);
        SupplyPackage supplyPackage = new SupplyPackage("P" + nextPackageNumber, item,
                inventory.getItems()[item].getName(), quantity);
        nextPackageNumber++;
        if (urgent) {
            loadingArea.insertFront(supplyPackage);
        } else {
            loadingArea.insertRear(supplyPackage);
        }
        return record("Loaded package " + supplyPackage + " at the " + (urgent ? "front" : "rear"));
    }

    /** Sends the front package to the center whose turn it is, then the center waits again at the rear. */
    public String dispatchFrontPackage() {
        SupplyPackage supplyPackage = loadingArea.peekFront();
        ReliefCenter center = centerTurns.peek();
        inventory.addToCenter(inventory.findCenter(center), supplyPackage.getItemIndex(), supplyPackage.getQuantity());
        loadingArea.removeFront();
        centerTurns.dequeue();
        centerTurns.enqueue(center);
        return record("Sent package " + supplyPackage + " to " + center.getName());
    }

    /** Cancels the rear package and returns its units to the warehouse. */
    public String cancelRearPackage() {
        SupplyPackage supplyPackage = loadingArea.removeRear();
        inventory.addToWarehouse(supplyPackage.getItemIndex(), supplyPackage.getQuantity());
        return record("Returned package " + supplyPackage + " to the warehouse");
    }

    public String addCenterTurn(ReliefCenter center) {
        if (center == null) {
            throw new IllegalArgumentException("Choose a relief center.");
        }
        if (centerTurns.contains(center)) {
            throw new IllegalArgumentException(center.getName() + " is already waiting for its turn.");
        }
        centerTurns.enqueue(center);
        return record(center.getName() + " joined the distribution turns");
    }

    public String removeCenterTurn() {
        ReliefCenter center = centerTurns.dequeue();
        return record(center.getName() + " left the distribution turns");
    }

    // ---------------------------------------------------------------- Volunteers (Circular Linked List)

    public String registerVolunteer(String name, ReliefCenter center) {
        name = requireText(name, "Volunteer name");
        if (center == null) {
            throw new IllegalArgumentException("Choose a relief center.");
        }
        Volunteer volunteer = new Volunteer("V" + nextVolunteerNumber, name, center);
        nextVolunteerNumber++;
        volunteers.add(volunteer);
        return record("Registered volunteer " + volunteer);
    }

    public String rotateVolunteer() {
        Volunteer next = volunteers.moveToNext();
        return record("The turn moved to volunteer " + next);
    }

    // ---------------------------------------------------------------- History (Stack)

    /** Saves the operation in the history and returns the same text as a message. */
    private String record(String operation) {
        if (history.isFull()) {
            keepNewestHalf();
        }
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        history.push(time + "  " + operation);
        return operation + ".";
    }

    /** Makes room in a full history: the oldest half is dropped with the help of a second stack. */
    private void keepNewestHalf() {
        Stack<String> newest = new Stack<>(HISTORY_CAPACITY / 2);
        while (!newest.isFull()) {
            newest.push(history.pop());
        }
        while (!history.isEmpty()) {
            history.pop();
        }
        while (!newest.isEmpty()) {
            history.push(newest.pop()); // the second reversal restores the order
        }
    }

    public String peekHistory() {
        return history.peek();
    }

    /** Removes the last record only. It does not undo the operation itself. */
    public String popHistory() {
        return "Removed from the history: " + history.pop();
    }

    // ---------------------------------------------------------------- Validation

    private String requireText(String text, String fieldName) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return text.trim();
    }

    private void checkQuantity(int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY + ".");
        }
    }

    private void checkItem(int item) {
        if (item < 0 || item >= inventory.getItems().length) {
            throw new IllegalArgumentException("Choose a supply item.");
        }
    }

    // ---------------------------------------------------------------- Structures for the interface to display

    public Inventory getInventory() {
        return inventory;
    }

    public BinarySearchTree<Beneficiary> getBeneficiaries() {
        return beneficiaries;
    }

    public SimpleQueue<AidRequest> getNormalRequests() {
        return normalRequests;
    }

    public PriorityQueue<AidRequest> getEmergencyRequests() {
        return emergencyRequests;
    }

    public SinglyLinkedList getArchive() {
        return archive;
    }

    public Bag<String> getCategories() {
        return categories;
    }

    public CircularQueue<ReliefCenter> getCenterTurns() {
        return centerTurns;
    }

    public Deque<SupplyPackage> getLoadingArea() {
        return loadingArea;
    }

    public CircularLinkedList<Volunteer> getVolunteers() {
        return volunteers;
    }

    public Stack<String> getHistory() {
        return history;
    }
}
