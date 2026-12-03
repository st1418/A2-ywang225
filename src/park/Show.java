package park;

/**
 * Show - an attraction such as a live stage performance.
 *
 * Unlike a ride, a show runs whether or not anyone is waiting: a performance
 * goes ahead even to an empty house, and an empty performance still counts as a
 * cycle. A show does not need to be inspected (performers on a stage), so it
 * does not implement {@link Inspectable}.
 *
 * @author ywang225
 * @version 1.0
 */
public class Show extends Attraction {

    /**
     * Creates a show.
     *
     * @param id               unique identifier, digits only
     * @param name             show name
     * @param capacityPerCycle visitors admitted per performance
     */
    public Show(String id, String name, int capacityPerCycle) {
        super(id, name, capacityPerCycle);
    }

    /**
     * A show may run regardless of the queue, so this hook always allows the
     * cycle (the shared operator precondition is still checked in the base
     * class).
     *
     * @return true
     */
    @Override
    protected boolean canRunCycle() {
        return true;
    }

    /**
     * @return the show-specific refusal reason (normally unreachable)
     */
    @Override
    protected String refusalReason() {
        return "show conditions not met";
    }
}
