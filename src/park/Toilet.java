package park;

/**
 * Toilet - a park facility that is NOT an attraction but can still be inspected
 * for safety.
 *
 * It shares no common ancestor with a ride; it honours the {@link Inspectable}
 * contract through the interface, demonstrating that inspection behaviour can
 * be reused across otherwise-unrelated types.
 *
 * @author ywang225
 * @version 1.0
 */
public class Toilet implements Inspectable {

    private final String id;                  // unique identifier
    private final String location;            // where the toilet is located
    private boolean closedForInspection;       // true while inspection underway
    private String inspectionResult;          // "passed", "failed", or null

    /**
     * Creates a toilet.
     *
     * @param id       unique identifier, digits only
     * @param location description of its location
     */
    public Toilet(String id, String location) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Toilet ID must contain only numbers.");
        }
        this.id = id;
        this.location = location;
        this.closedForInspection = false;
        this.inspectionResult = null;
    }

    /**
     * @return the toilet's unique identifier
     */
    public String getId() {
        return id;
    }

    /**
     * @return the toilet's location
     */
    public String getLocation() {
        return location;
    }

    // ---------- Inspectable contract ----------

    /**
     * Closes the toilet for inspection.
     */
    @Override
    public void beginInspection() {
        this.closedForInspection = true;
        System.out.println("  [Inspect] Toilet at " + location + " is now CLOSED for inspection.");
    }

    /**
     * Records the inspection outcome and reopens the toilet.
     *
     * @param passed true if the inspection was passed
     */
    @Override
    public void finishInspection(boolean passed) {
        this.inspectionResult = passed ? "passed" : "failed";
        this.closedForInspection = false;
        System.out.println("  [Inspect] Toilet at " + location + " inspection " + inspectionResult
                + "; it is open again.");
    }

    /**
     * @return true if the toilet is closed for inspection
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

    /**
     * @return a readable summary of the toilet
     */
    @Override
    public String toString() {
        return "Toilet{ID=" + id + ", location=" + location
                + ", closed=" + closedForInspection + "}";
    }
}
