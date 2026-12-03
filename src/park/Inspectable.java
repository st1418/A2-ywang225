package park;

/**
 * Inspectable - a shared contract for anything in the park that staff can
 * inspect for safety.
 *
 * The contract deliberately contains only inspection-related behaviour. Things
 * specific to running an attraction (waiting line, served history, cycles) do
 * NOT belong here, because unrelated facilities such as toilets must honour the
 * same contract. A future car park or first-aid station can implement this
 * interface without sharing any common ancestor with a ride.
 *
 * @author ywang225
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Records the result of an inspection and returns the object to an open,
     * usable state once the inspection finishes.
     *
     * @param passed true if the inspection was passed, false if it failed
     */
    void finishInspection(boolean passed);

    /**
     * Reports whether the object is currently closed because an inspection is
     * underway. While closed it cannot be used.
     *
     * @return true if the object is closed for inspection
     */
    boolean isClosedForInspection();

    /**
     * Reports the most recent inspection outcome, or null if it has never been
     * inspected.
     *
     * @return "passed", "failed", or null
     */
    String getInspectionResult();

    /**
     * Closes the object so it cannot be used while an inspection is underway.
     */
    void beginInspection();
}
