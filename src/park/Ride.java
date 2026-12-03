package park;

/**
 * Ride - an inspectable attraction such as a roller coaster or merry-go-round.
 *
 * A ride only runs when there is someone to serve: it does nothing when its
 * line is empty. It can also be inspected for technical safety reasons; while
 * an inspection is underway the ride is closed and cannot operate.
 *
 * @author ywang225
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    private boolean closedForInspection;   // true while inspection underway
    private String inspectionResult;       // "passed", "failed", or null

    /**
     * Creates a ride.
     *
     * @param id               unique identifier, digits only
     * @param name             ride name
     * @param capacityPerCycle visitors served per dispatch
     */
    public Ride(String id, String name, int capacityPerCycle) {
        super(id, name, capacityPerCycle);
        this.closedForInspection = false;
        this.inspectionResult = null;
    }

    /**
     * A ride may run only when at least one visitor is waiting.
     *
     * @return true if the waiting line is not empty
     */
    @Override
    protected boolean canRunCycle() {
        return !getWaitingLine().isEmpty();
    }

    /**
     * @return the ride-specific refusal reason
     */
    @Override
    protected String refusalReason() {
        return "no visitors are waiting";
    }

    // ---------- Inspectable contract ----------

    /**
     * Closes the ride for inspection.
     */
    @Override
    public void beginInspection() {
        this.closedForInspection = true;
        System.out.println("  [Inspect] " + getName() + " is now CLOSED for inspection.");
    }

    /**
     * Records the inspection outcome and reopens the ride.
     *
     * @param passed true if the inspection was passed
     */
    @Override
    public void finishInspection(boolean passed) {
        this.inspectionResult = passed ? "passed" : "failed";
        this.closedForInspection = false;
        System.out.println("  [Inspect] " + getName() + " inspection " + inspectionResult
                + "; the ride is open again.");
    }

    /**
     * @return true if the ride is closed for inspection
     */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /**
     * @return the most recent inspection result, or null
     */
    @Override
    public String getInspectionResult() {
        return inspectionResult;
    }
}
