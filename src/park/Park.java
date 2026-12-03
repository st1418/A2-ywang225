package park;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Park - manages the whole collection of attractions for the day.
 *
 * Responsibilities:
 *  - hold many attractions and look one up directly by its identifier (HashMap)
 *  - report how many "seats" each attraction has served (repeat visits count)
 *  - report how many distinct visitors the park admitted across the day
 *    (HashSet, so a returning visitor counts only once)
 *  - keep a park-wide, thread-safe tally of visitors served (Part 8)
 *
 * @author ywang225
 * @version 1.0
 */
public class Park {

    // Identifier -> attraction, single-step lookup
    private final Map<String, Attraction> attractionsById = new HashMap<>();

    // All distinct visitors admitted today (uniqueness enforced by Visitor equals/hashCode;
    // concurrent set so multiple threads can add safely)
    private final Set<Visitor> distinctVisitors = ConcurrentHashMap.newKeySet();

    // Park-wide total of visitors served, shared and updated by concurrent threads
    private final AtomicLong totalServed = new AtomicLong(0);

    /**
     * Registers an attraction with the park.
     *
     * @param attraction the attraction to register
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("  [Park] Cannot register a null attraction.");
            return;
        }
        attractionsById.put(attraction.getId(), attraction);
        System.out.println("  [Park] Registered " + attraction.getClass().getSimpleName()
                + " \"" + attraction.getName() + "\" (ID " + attraction.getId() + ").");
    }

    /**
     * Looks up an attraction directly by its identifier.
     *
     * @param id the attraction identifier
     * @return the matching attraction, or null if none matches
     */
    public Attraction findById(String id) {
        Attraction attraction = attractionsById.get(id);
        if (attraction == null) {
            System.out.println("  [Park] No attraction found with ID " + id + ".");
            return null;
        }
        System.out.println("  [Park] Looked up ID " + id + " -> " + attraction.getName() + ".");
        return attraction;
    }

    /**
     * Reports how many seats an attraction has served (repeat visits count).
     *
     * @param attraction the attraction
     * @return number of served entries in its history
     */
    public int seatsServed(Attraction attraction) {
        return attraction == null ? 0 : attraction.historySize();
    }

    /**
     * Records a visitor as served: adds them to the distinct-visitor set and
     * increments the park-wide total. Safe to call from multiple threads.
     *
     * @param visitor the visitor who was served
     */
    public void noteServed(Visitor visitor) {
        if (visitor == null) {
            return;
        }
        distinctVisitors.add(visitor);
        totalServed.incrementAndGet();
    }

    /**
     * @return how many distinct visitors the park has admitted
     */
    public int distinctVisitorCount() {
        return distinctVisitors.size();
    }

    /**
     * @return the park-wide total of visitors served (thread-safe)
     */
    public long getTotalServed() {
        return totalServed.get();
    }

    /**
     * Internal silent lookup used while restoring data from storage.
     *
     * @param id attraction identifier
     * @return the matching attraction, or null
     */
    Attraction getByIdSilent(String id) {
        return attractionsById.get(id);
    }

    /**
     * @return all registered attractions
     */
    public Collection<Attraction> getAllAttractions() {
        return attractionsById.values();
    }

    /**
     * @return the number of registered attractions
     */
    public int attractionCount() {
        return attractionsById.size();
    }

    /**
     * Rebuilds the distinct-visitor set from every registered attraction's
     * history. Used after restoring a park from storage.
     */
    public void syncDistinctFromAttractions() {
        distinctVisitors.clear();
        for (Attraction attraction : attractionsById.values()) {
            distinctVisitors.addAll(attraction.getServedHistory());
        }
    }

    /**
     * Clears all attractions and visitor records (used when restoring a fresh
     * park from storage).
     */
    public void clear() {
        attractionsById.clear();
        distinctVisitors.clear();
        totalServed.set(0);
    }
}
