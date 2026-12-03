package park;

/**
 * Staff - represents a member of staff who operates an attraction in the park.
 *
 * A staff member is identifiable by a numeric ID, has a name and an age, and
 * also records their role (job title) and the attraction they are currently
 * assigned to. All fields are kept private so external code can only read the
 * data through controlled getters; an object can never be placed into an
 * invalid state after construction.
 *
 * @author ywang225
 * @version 1.0
 */
public class Staff {

    // Fields - private for encapsulation
    private final String id;      // numeric identifier (digits only)
    private final String name;    // full name
    private final int age;        // age in years
    private final String role;    // job title, e.g. "ride operator"

    /**
     * Full constructor - creates a Staff member with every detail supplied.
     *
     * @param id   unique identifier, digits only
     * @param name staff member's full name, cannot be empty
     * @param age  age in years, must be positive
     * @param role job title, cannot be empty
     * @throws IllegalArgumentException if any argument fails validation
     */
    public Staff(String id, String name, int age, String role) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Staff ID must contain only numbers.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff name cannot be empty.");
        }
        if (age <= 0) {
            throw new IllegalArgumentException("Staff age must be positive.");
        }
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff role cannot be empty.");
        }
        this.id = id;
        this.name = name;
        this.age = age;
        this.role = role;
    }

    /**
     * Convenience constructor that supplies a sensible default role when the
     * caller does not specify one.
     *
     * @param id   unique identifier, digits only
     * @param name staff member's full name
     * @param age  age in years
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, "attraction operator");
    }

    /**
     * Carries out an inspection on anything that can be inspected. The item is
     * closed first, then the inspection outcome is recorded and the item is
     * reopened. The same method works for a ride and a toilet because both
     * honour the Inspectable contract.
     *
     * @param item   the inspectable item
     * @param passed true if the inspection is passed
     */
    public void performInspection(Inspectable item, boolean passed) {
        if (item == null) {
            System.out.println("  [Inspect] No item supplied for inspection.");
            return;
        }
        System.out.println("  [Inspect] " + name + " begins inspecting the item.");
        item.beginInspection();
        System.out.println("  [Inspect] Item is closed during inspection: "
                + item.isClosedForInspection());
        item.finishInspection(passed);
    }

    // ---------- Getters (read-only access) ----------

    /**
     * @return the staff member's numeric ID
     */
    public String getId() {
        return id;
    }

    /**
     * @return the staff member's full name
     */
    public String getName() {
        return name;
    }

    /**
     * @return the staff member's age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * @return the staff member's job title
     */
    public String getRole() {
        return role;
    }

    /**
     * Two staff members are equal when they share the same numeric ID.
     *
     * @param obj the object to compare with
     * @return true if both are Staff with the same ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Staff)) return false;
        Staff other = (Staff) obj;
        return this.id.equals(other.id);
    }

    /**
     * Hash code consistent with equals(), based on the ID.
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /**
     * Returns a readable string showing all details of the staff member.
     *
     * @return formatted string representation
     */
    @Override
    public String toString() {
        return "Staff{ID=" + id + ", name=" + name + ", age=" + age
                + ", role=" + role + "}";
    }
}
