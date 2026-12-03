package park;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Attraction - the abstract base class for every attraction in the park.
 *
 * It holds all state and machinery shared by rides and shows:
 *  - a unique identifier and a name
 *  - the waiting line of visitors (Part 3)
 *  - the record of visitors already served (Part 4)
 *  - the staff member operating the attraction
 *  - how many visitors one cycle can serve, and how many cycles have run
 *
 * The class is abstract: a generic "attraction" with no concrete kind must
 * never be created. Subclasses supply their own rule for whether a cycle may
 * run through the abstract {@link #canRunCycle()} hook method (template method
 * pattern).
 *
 * @author ywang225
 * @version 1.0
 */
public abstract class Attraction {

    // Shared state - private for encapsulation
    private final String id;                       // unique identifier
    private final String name;                     // attraction name
    private final int capacityPerCycle;             // visitors served in one cycle
    private Staff operator;                        // current operator, null if none
    private int cycleCount;                        // cycles run so far today

    // Part 3: waiting line - FIFO, no fixed upper bound
    private final Queue<Visitor> waitingLine;

    // Part 4: history of served visitors (same visitor may appear more than once)
    private final List<Visitor> servedHistory;

    /**
     * Creates an attraction with its core details.
     *
     * @param id                unique identifier, digits only
     * @param name              attraction name, cannot be empty
     * @param capacityPerCycle  maximum visitors served in one cycle, positive
     * @throws IllegalArgumentException if validation fails
     */
    public Attraction(String id, String name, int capacityPerCycle) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Attraction ID must contain only numbers.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name cannot be empty.");
        }
        if (capacityPerCycle <= 0) {
            throw new IllegalArgumentException("Capacity per cycle must be positive.");
        }
        this.id = id;
        this.name = name;
        this.capacityPerCycle = capacityPerCycle;
        this.waitingLine = new LinkedList<>();
        this.servedHistory = new ArrayList<>();
        this.cycleCount = 0;
        this.operator = null;
    }

    // ---------- Shared accessors ----------

    /**
     * @return the attraction's unique identifier
     */
    public String getId() {
        return id;
    }

    /**
     * @return the attraction's name
     */
    public String getName() {
        return name;
    }

    /**
     * @return maximum visitors served in one cycle
     */
    public int getCapacityPerCycle() {
        return capacityPerCycle;
    }

    /**
     * @return the current operator, or null if none is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * @return how many cycles have run today
     */
    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * @return an unmodifiable copy of the waiting line (defensive copy)
     */
    public List<Visitor> getWaitingLine() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    /**
     * @return an unmodifiable copy of the served history (defensive copy)
     */
    public List<Visitor> getServedHistory() {
        return Collections.unmodifiableList(new ArrayList<>(servedHistory));
    }

    // ---------- Operator assignment ----------

    /**
     * Assigns a staff member as the operator.
     *
     * @param staff the staff member to assign, must not be null
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("  [Operator] Cannot assign a null operator to " + name + ".");
            return;
        }
        this.operator = staff;
        System.out.println("  [Operator] " + staff.getName() + " is now operating " + name + ".");
    }

    /**
     * Removes the current operator.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("  [Operator] " + name + " already has no operator.");
            return;
        }
        System.out.println("  [Operator] " + operator.getName() + " has left " + name + ".");
        this.operator = null;
    }

    // ---------- Part 3: waiting line ----------

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor to add
     */
    public void joinLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("  [Line] Cannot add a null visitor to " + name + ".");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("  [Line] " + visitor.getName() + " joined the queue for "
                + name + " (waiting: " + waitingLine.size() + ").");
    }

    /**
     * Removes and returns the visitor at the front of the line, or null if the
     * line is empty.
     *
     * @return the next visitor to be served, or null
     */
    public Visitor serveNext() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("  [Line] " + name + " has no one waiting to be served.");
            return null;
        }
        System.out.println("  [Line] " + next.getName() + " is next to be served by " + name + ".");
        return next;
    }

    /**
     * Prints every waiting visitor in queue order.
     */
    public void displayWaitingLine() {
        System.out.println("  [Line] Waiting for " + name + " (" + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int position = 1;
        for (Visitor v : waitingLine) {
            System.out.println("    " + position + ". " + v);
            position++;
        }
    }

    // ---------- Part 4: visit history ----------

    /**
     * Records a visitor in the served history.
     *
     * @param visitor the visitor who was served
     */
    public void recordServed(Visitor visitor) {
        if (visitor == null) {
            System.out.println("  [History] Cannot record a null visitor for " + name + ".");
            return;
        }
        servedHistory.add(visitor);
        System.out.println("  [History] " + visitor.getName() + " recorded as served at "
                + name + " (total served entries: " + servedHistory.size() + ").");
    }

    /**
     * Checks whether a particular visitor already appears in the history.
     *
     * @param visitor the visitor to look for
     * @return true if the visitor is in the history
     */
    public boolean hasServed(Visitor visitor) {
        return visitor != null && servedHistory.contains(visitor);
    }

    /**
     * @return how many served entries are in the history
     */
    public int historySize() {
        return servedHistory.size();
    }

    /**
     * Prints the history in the order visitors were served.
     */
    public void displayHistory() {
        System.out.println("  [History] Served at " + name + " (" + servedHistory.size() + "):");
        if (servedHistory.isEmpty()) {
            System.out.println("    (none)");
            return;
        }
        for (Visitor v : servedHistory) {
            System.out.println("    - " + v);
        }
    }

    /**
     * Prints the history ordered by visitor age (uses the Comparable order
     * defined in Visitor).
     */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        Collections.sort(sorted); // Visitor.compareTo orders by age
        System.out.println("  [History] " + name + " served, ordered by age:");
        printHistoryList(sorted);
    }

    /**
     * Prints the history ordered by name, and for visitors with the same name,
     * by age as the tie-breaker. This second ordering is independent of age.
     */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        sorted.sort(Comparator
                .comparing(Visitor::getName)
                .thenComparingInt(Visitor::getAge));
        System.out.println("  [History] " + name + " served, ordered by name then age:");
        printHistoryList(sorted);
    }

    /**
     * Helper that prints a supplied list of visitors.
     *
     * @param list visitors to print
     */
    private void printHistoryList(List<Visitor> list) {
        if (list.isEmpty()) {
            System.out.println("    (none)");
            return;
        }
        for (Visitor v : list) {
            System.out.println("    - " + v);
        }
    }

    // ---------- Part 5: running a cycle ----------

    /**
     * The hook each subclass supplies: whether its own rule allows a cycle to
     * run right now. Shared preconditions (operator present, not closed for
     * inspection) are checked in {@link #runCycle()} before this hook is used.
     *
     * @return true if the subclass-specific condition is met
     */
    protected abstract boolean canRunCycle();

    /**
     * A short reason describing why the subclass refuses to run, used in the
     * refusal message.
     *
     * @return refusal reason text
     */
    protected abstract String refusalReason();

    /**
     * Runs one cycle: checks the shared and subclass-specific rules, then takes
     * up to capacityPerCycle visitors from the front of the line, moves them
     * into the history, and counts the cycle.
     *
     * @return the visitors served in this cycle (empty if the cycle refused)
     */
    public final List<Visitor> runCycle() {
        List<Visitor> servedThisCycle = new ArrayList<>();
        // Shared precondition: an operator must be assigned.
        if (operator == null) {
            System.out.println("  [Cycle] " + name + " refuses to run: no operator assigned.");
            return servedThisCycle;
        }
        // Shared precondition: must not be closed for inspection.
        if (this instanceof Inspectable inspectable && inspectable.isClosedForInspection()) {
            System.out.println("  [Cycle] " + name + " refuses to run: closed for inspection.");
            return servedThisCycle;
        }
        // Subclass-specific rule (ride: someone waiting; show: always allowed).
        if (!canRunCycle()) {
            System.out.println("  [Cycle] " + name + " refuses to run: " + refusalReason() + ".");
            return servedThisCycle;
        }

        System.out.println("  [Cycle] " + name + " starts a cycle with operator "
                + operator.getName() + ".");
        int servedCount = 0;
        while (servedCount < capacityPerCycle && !waitingLine.isEmpty()) {
            Visitor v = waitingLine.poll();
            recordServed(v);
            servedThisCycle.add(v);
            servedCount++;
        }
        cycleCount++;
        System.out.println("  [Cycle] " + name + " completed cycle #" + cycleCount
                + ", served " + servedCount + " visitor(s).");
        return servedThisCycle;
    }

    // ---------- Restore support (Part 7) ----------

    /**
     * Restores an operator without logging a normal assignment message.
     *
     * @param staff the restored operator
     */
    void restoreOperator(Staff staff) {
        this.operator = staff;
    }

    /**
     * Restores a waiting visitor without logging the normal join message.
     *
     * @param visitor the visitor still waiting
     */
    void restoreWaiting(Visitor visitor) {
        waitingLine.offer(visitor);
    }

    /**
     * Restores a served visitor without logging the normal record message.
     *
     * @param visitor the visitor already served
     */
    void restoreHistory(Visitor visitor) {
        servedHistory.add(visitor);
    }

    /**
     * Restores the recorded cycle count.
     *
     * @param cycles number of cycles
     */
    void restoreCycles(int cycles) {
        this.cycleCount = cycles;
    }

    /**
     * @return a readable summary of the attraction
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{ID=" + id + ", name=" + name
                + ", capacityPerCycle=" + capacityPerCycle
                + ", waiting=" + waitingLine.size()
                + ", servedEntries=" + servedHistory.size()
                + ", cycles=" + cycleCount + "}";
    }
}
