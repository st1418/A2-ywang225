package park;

import java.util.Objects;

/**
 * Visitor - represents a visitor who comes to the park to enjoy its attractions.
 *
 * A visitor is identifiable by a numeric ID, has a name and an age, and also
 * records whether they hold a season pass. The class implements
 * {@link Comparable} so visitors can be ordered directly by age, and overrides
 * {@code equals}/{@code hashCode} so the system can recognise two objects that
 * refer to the same person (matched on ID) - this lets a returning visitor be
 * counted only once where uniqueness matters.
 *
 * @author ywang225
 * @version 1.0
 */
public class Visitor implements Comparable<Visitor> {

    // Fields - private for encapsulation
    private final String id;        // numeric identifier (digits only)
    private final String name;      // full name
    private final int age;          // age in years
    private final boolean seasonPass; // true if the visitor holds a season pass

    /**
     * Full constructor.
     *
     * @param id          unique identifier, digits only
     * @param name        visitor's full name, cannot be empty
     * @param age         age in years, must be non-negative
     * @param seasonPass  true if the visitor holds a season pass
     * @throws IllegalArgumentException if any argument fails validation
     */
    public Visitor(String id, String name, int age, boolean seasonPass) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Visitor ID must contain only numbers.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor name cannot be empty.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Visitor age cannot be negative.");
        }
        this.id = id;
        this.name = name;
        this.age = age;
        this.seasonPass = seasonPass;
    }

    /**
     * Convenience constructor that assumes a visitor does not hold a season
     * pass when this fact is not supplied.
     *
     * @param id   unique identifier, digits only
     * @param name visitor's full name
     * @param age  age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, false);
    }

    // ---------- Getters (read-only access) ----------

    /**
     * @return the visitor's numeric ID
     */
    public String getId() {
        return id;
    }

    /**
     * @return the visitor's full name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the visitor's age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * @return true if the visitor holds a season pass
     */
    public boolean hasSeasonPass() {
        return seasonPass;
    }

    /**
     * Orders visitors by age, as required for Part 1. A negative/zero/positive
     * result means this visitor is younger than, the same age as, or older than
     * the other visitor respectively.
     *
     * @param other the visitor to compare against
     * @return comparison result based on age
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.age, other.age);
    }

    /**
     * Two visitors are the same person when their IDs match.
     *
     * @param obj the object to compare with
     * @return true if both are Visitors with the same ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Visitor)) return false;
        Visitor other = (Visitor) obj;
        return this.id.equals(other.id);
    }

    /**
     * Hash code consistent with equals(), based on the ID.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a readable string showing all details of the visitor.
     *
     * @return formatted string representation
     */
    @Override
    public String toString() {
        return "Visitor{ID=" + id + ", name=" + name + ", age=" + age
                + ", seasonPass=" + seasonPass + "}";
    }
}
