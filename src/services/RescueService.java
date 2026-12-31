package services;

import models.AidRequest;
import models.Beneficiary;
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

// The logic of the system. It connects all the data structures.
// We check everything first, so an operation that fails changes nothing.
public class RescueService {

    private Inventory inventory;
    private BinarySearchTree<Beneficiary> beneficiaries;
    private SimpleQueue<AidRequest> normalRequests;
    private PriorityQueue<AidRequest> emergencyRequests;
    private SinglyLinkedList archive;
    private Bag<String> categories;
    private CircularQueue<ReliefCenter> centerTurns;
    private Deque<SupplyPackage> loadingArea;
    private CircularLinkedList<Volunteer> volunteers;
    private Stack<String> history;

    private int requestNumber;
    private int volunteerNumber;
    private int packageNumber;
    private boolean showMessages;

    public RescueService(Inventory inventory) {
        this.inventory = inventory;
        beneficiaries = new BinarySearchTree<>();
        normalRequests = new SimpleQueue<>();
        emergencyRequests = new PriorityQueue<>();
        archive = new SinglyLinkedList();
        categories = new Bag<>(10);
        centerTurns = new CircularQueue<>(inventory.getCenters().length);
        loadingArea = new Deque<>();
        volunteers = new CircularLinkedList<>();
        history = new Stack<>();
        requestNumber = 501;
        volunteerNumber = 301;
        packageNumber = 1;
        showMessages = true;
    }

    public void setShowMessages(boolean showMessages) {
        this.showMessages = showMessages;
    }

    private boolean success(String message) {
        history.push(message);
        if (showMessages) {
            System.out.println("SUCCESS: " + message);
        }
        return true;
    }

    private boolean error(String message) {
        System.out.println("ERROR: " + message);
        return false;
    }

    // ---------------------- Beneficiaries (Binary Search Tree) ----------------------

    public Beneficiary findBeneficiary(int id) {
        return beneficiaries.search(new Beneficiary(id));
    }

    public boolean registerBeneficiary(int id, String name, String area, String phone, int familySize) {
        if (id <= 0) {
            return error("The ID must be a positive number");
        }
        if (findBeneficiary(id) != null) {
            return error("Beneficiary " + id + " is already registered");
        }
        if (name.equals("") || area.equals("")) {
            return error("The name and the area are required");
        }
        if (!isPhone(phone)) {
            return error("The phone must be 7 to 15 digits");
        }
        if (familySize < 1 || familySize > 50) {
            return error("The family size must be from 1 to 50");
        }
        beneficiaries.insert(new Beneficiary(id, name, area, phone, familySize));
        return success("Registered beneficiary " + id + " (" + name + ")");
    }

    private boolean isPhone(String phone) {
        if (phone.length() < 7 || phone.length() > 15) {
            return false;
        }
        for (int i = 0; i < phone.length(); i++) {
            if (phone.charAt(i) < '0' || phone.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    public boolean deleteBeneficiary(int id) {
        Beneficiary beneficiary = findBeneficiary(id);
        if (beneficiary == null) {
            return error("Beneficiary " + id + " is not registered");
        }
        if (beneficiary.getWaitingRequests() > 0) {
            return error("Beneficiary " + id + " still has a waiting request");
        }
        beneficiaries.delete(beneficiary);
        return success("Deleted beneficiary " + id + " (" + beneficiary.getName() + ")");
    }

    // ---------------------- Requests (Queue, Priority Queue, Linked List) ----------------------

    public boolean createRequest(int beneficiaryId, String aidType, int quantity, int priority) {
        Beneficiary beneficiary = findBeneficiary(beneficiaryId);
        if (beneficiary == null) {
            return error("Beneficiary " + beneficiaryId + " is not registered");
        }
        if (!categories.contains(aidType)) {
            return error("Category " + aidType + " does not exist");
        }
        if (!isQuantity(quantity)) {
            return error("The quantity must be from 1 to 10000");
        }
        if (priority < 1 || priority > 3) {
            return error("The priority must be 1, 2 or 3");
        }
        AidRequest request = new AidRequest("R" + requestNumber, beneficiaryId, aidType, quantity, priority);
        requestNumber++;
        beneficiary.addWaitingRequest();
        if (priority == 3) {
            normalRequests.enqueue(request);
            return success("Request " + request.getId() + " entered the Queue");
        }
        emergencyRequests.add(request, priority);
        return success("Request " + request.getId() + " entered the Priority Queue ("
                + request.getPriorityName() + ")");
    }

    public boolean processEmergencyRequest() {
        if (emergencyRequests.isEmpty()) {
            return error("There are no emergency requests");
        }
        if (!deliver(emergencyRequests.peek())) {
            return false;
        }
        emergencyRequests.poll();
        return true;
    }

    public boolean processNormalRequest() {
        if (normalRequests.isEmpty()) {
            return error("There are no normal requests");
        }
        if (!deliver(normalRequests.peek())) {
            return false;
        }
        normalRequests.dequeue();
        return true;
    }

    // Choose a center -> update the inventory -> assign a volunteer -> archive -> history
    private boolean deliver(AidRequest request) {
        if (volunteers.isEmpty()) {
            return error("There are no volunteers");
        }
        Volunteer volunteer = volunteers.getCurrent();
        ReliefCenter center = volunteer.getCenter();
        int item = inventory.findItem(request.getAidType());
        if (item != -1) { // -1 means a service without supplies, such as Transport
            int best = inventory.findBestCenter(item, request.getQuantity());
            if (best == -1) {
                return error("Request " + request.getId() + " must wait: no center has "
                        + request.getQuantity() + " of " + inventory.getItems()[item].getName());
            }
            inventory.changeCenter(best, item, -request.getQuantity());
            center = inventory.getCenters()[best];
        }
        volunteer.setCenter(center);
        volunteers.moveToNext();
        request.setStatus("Processed");
        findBeneficiary(request.getBeneficiaryId()).removeWaitingRequest();
        String details = request.getQuantity() + " from " + center.getName() + " by " + volunteer.getName();
        archive.insertAtEnd(request.getId(), request.getBeneficiaryId(), request.getAidType(), details);
        return success("Processed request " + request.getId() + ": " + details);
    }

    public boolean cancelEmergencyRequest() {
        if (emergencyRequests.isEmpty()) {
            return error("There are no emergency requests");
        }
        return cancel(emergencyRequests.poll());
    }

    public boolean cancelNormalRequest() {
        if (normalRequests.isEmpty()) {
            return error("There are no normal requests");
        }
        return cancel(normalRequests.dequeue());
    }

    private boolean cancel(AidRequest request) {
        findBeneficiary(request.getBeneficiaryId()).removeWaitingRequest();
        return success("Cancelled request " + request.getId());
    }

    public boolean searchArchive(String requestId) {
        if (!archive.search(requestId)) {
            return error("Request " + requestId + " is not in the archive");
        }
        return true;
    }

    public boolean deleteFromArchive(String requestId) {
        if (!archive.delete(requestId)) {
            return error("Request " + requestId + " is not in the archive");
        }
        return success("Deleted request " + requestId + " from the archive");
    }

    // ---------------------- Inventory (Arrays) and categories (Bag) ----------------------

    public boolean addSupplies(int item, int quantity) {
        if (!isQuantity(quantity)) {
            return error("The quantity must be from 1 to 10000");
        }
        inventory.changeWarehouse(item, quantity);
        return success("Added " + quantity + " x " + inventory.getItems()[item].getName() + " to the warehouse");
    }

    private boolean isQuantity(int quantity) {
        return quantity >= 1 && quantity <= 10000;
    }

    public boolean addCategory(String category) {
        if (category.equals("")) {
            return error("The category is required");
        }
        if (categories.contains(category)) {
            return error("Category " + category + " already exists");
        }
        if (categories.isFull()) {
            return error("The bag of categories is full");
        }
        categories.add(category);
        return success("Added category " + category);
    }

    public boolean removeCategory(String category) {
        if (!categories.contains(category)) {
            return error("Category " + category + " does not exist");
        }
        categories.remove(category);
        return success("Removed category " + category);
    }

    // ---------------------- Distribution (Deque and Circular Queue) ----------------------

    public boolean loadPackage(int item, int quantity, boolean urgent) {
        if (!isQuantity(quantity)) {
            return error("The quantity must be from 1 to 10000");
        }
        String itemName = inventory.getItems()[item].getName();
        if (inventory.getWarehouse(item) < quantity) {
            return error("The warehouse has only " + inventory.getWarehouse(item) + " of " + itemName);
        }
        inventory.changeWarehouse(item, -quantity);
        SupplyPackage newPackage = new SupplyPackage("P" + packageNumber, item, itemName, quantity);
        packageNumber++;
        if (urgent) {
            loadingArea.addFirst(newPackage);
            return success("Loaded " + newPackage + " at the front");
        }
        loadingArea.addLast(newPackage);
        return success("Loaded " + newPackage + " at the rear");
    }

    // The front package goes to the center whose turn it is. Then the center waits again at the rear.
    public boolean sendPackage() {
        if (loadingArea.isEmpty()) {
            return error("There are no packages");
        }
        if (centerTurns.isEmpty()) {
            return error("No center is waiting");
        }
        SupplyPackage first = loadingArea.peekFirst();
        ReliefCenter center = centerTurns.peek();
        int index = inventory.findCenter(center);
        if (inventory.getFreeSpace(index) < first.getQuantity()) {
            return error(center.getName() + " has space for only " + inventory.getFreeSpace(index) + " units");
        }
        loadingArea.removeFirst();
        inventory.changeCenter(index, first.getItemIndex(), first.getQuantity());
        centerTurns.dequeue();
        centerTurns.enqueue(center);
        return success("Sent " + first + " to " + center.getName());
    }

    public boolean returnLastPackage() {
        if (loadingArea.isEmpty()) {
            return error("There are no packages");
        }
        SupplyPackage last = loadingArea.removeLast();
        inventory.changeWarehouse(last.getItemIndex(), last.getQuantity());
        return success("Returned " + last + " to the warehouse");
    }

    public boolean addCenterTurn(ReliefCenter center) {
        if (centerTurns.contains(center)) {
            return error(center.getName() + " is already waiting");
        }
        if (centerTurns.isFull()) {
            return error("The Circular Queue is full");
        }
        centerTurns.enqueue(center);
        return success(center.getName() + " entered the turns");
    }

    public boolean removeCenterTurn() {
        if (centerTurns.isEmpty()) {
            return error("No center is waiting");
        }
        return success(centerTurns.dequeue().getName() + " left the turns");
    }

    // ---------------------- Volunteers (Circular Linked List) ----------------------

    public boolean registerVolunteer(String name, ReliefCenter center) {
        if (name.equals("")) {
            return error("The name is required");
        }
        Volunteer volunteer = new Volunteer("V" + volunteerNumber, name, center);
        volunteerNumber++;
        volunteers.insertAtEnd(volunteer);
        return success("Registered volunteer " + volunteer);
    }

    public boolean nextVolunteer() {
        if (volunteers.isEmpty()) {
            return error("There are no volunteers");
        }
        return success("The turn moved to " + volunteers.moveToNext());
    }

    public boolean removeFirstVolunteer() {
        if (volunteers.isEmpty()) {
            return error("There are no volunteers");
        }
        return success("Removed volunteer " + volunteers.deleteFromBeginning());
    }

    public boolean removeLastVolunteer() {
        if (volunteers.isEmpty()) {
            return error("There are no volunteers");
        }
        return success("Removed volunteer " + volunteers.deleteFromEnd());
    }

    // ---------------------- Getters: the menu uses them to display the structures ----------------------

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
