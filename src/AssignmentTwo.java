import park.Attraction;
import park.Ride;
import park.Show;
import park.Staff;
import park.Toilet;
import park.Visitor;
import park.Park;
import park.ParkFileStore;
import park.ConcurrentParkRunner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.nio.charset.StandardCharsets;

/**
 * AssignmentTwo - main class that demonstrates the theme park attraction and
 * visitor management system.
 *
 * The demonstration is split into eight logical parts matching the assessment:
 *   Part 1 - modelling the park's people (Staff, Visitor)
 *   Part 2 - modelling the park's attractions and inspectable items
 *   Part 3 - the waiting line
 *   Part 4 - the visit history and its two orderings
 *   Part 5 - operating an attraction (running cycles)
 *   Part 6 - managing the whole park
 *   Part 7 - backing up and restoring the park
 *   Part 8 - running the park concurrently
 *
 * @author ywang225
 * @version 1.0
 */
public class AssignmentTwo {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║  THEME PARK MANAGEMENT SYSTEM - DEMONSTRATION   ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        // ==============================================
        // PART 1 - Modelling the park's people
        // ==============================================
        demonstratePart1();

        // ==============================================
        // PART 2 - Modelling the park's attractions
        // ==============================================
        demonstratePart2();

        // ==============================================
        // PART 3 - The waiting line
        // ==============================================
        demonstratePart3();

        // ==============================================
        // PART 4 - The visit history
        // ==============================================
        demonstratePart4();

        // ==============================================
        // PART 5 - Operating an attraction
        // ==============================================
        demonstratePart5();

        // ==============================================
        // PART 6 - Managing the park
        // ==============================================
        demonstratePart6();

        // ==============================================
        // PART 7 - Backing up and restoring the park
        // ==============================================
        demonstratePart7();

        // ==============================================
        // PART 8 - Running the park concurrently
        // ==============================================
        demonstratePart8();

        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  DEMONSTRATION COMPLETE");
        System.out.println("═══════════════════════════════════════════════════");
    }

    // ============================================================
    // PART 1 - Staff and Visitor objects, ordered by age
    // ============================================================
    private static void demonstratePart1() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  PART 1 - THE PARK'S PEOPLE");
        System.out.println("═══════════════════════════════════════════════════\n");

        Staff operatorChen = new Staff("101", "Chen Wei", 28, "ride operator");
        Staff hostWang = new Staff("102", "Wang Fang", 35, "show host");
        System.out.println("Staff members:");
        System.out.println("  " + operatorChen);
        System.out.println("  " + hostWang);

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor("201", "Ethan", 22));
        visitors.add(new Visitor("202", "Mia", 30));
        visitors.add(new Visitor("203", "Noah", 16));
        visitors.add(new Visitor("204", "Zoe", 8));
        visitors.add(new Visitor("205", "Liam", 22, true));

        System.out.println("\nVisitors (original order):");
        for (Visitor v : visitors) {
            System.out.println("  " + v);
        }

        // Visitor implements Comparable<Visitor> based on age
        List<Visitor> byAge = new ArrayList<>(visitors);
        Collections.sort(byAge);
        System.out.println("\nVisitors ordered by age (Comparable):");
        for (Visitor v : byAge) {
            System.out.println("  " + v);
        }
    }

    // ============================================================
    // PART 2 - Attraction family, Toilet, inspection
    // ============================================================
    private static void demonstratePart2() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  PART 2 - ATTRACTIONS AND INSPECTION");
        System.out.println("═══════════════════════════════════════════════════\n");

        Ride rollerCoaster = new Ride("301", "Roller Coaster", 2);
        Show magicShow = new Show("302", "Magic Show", 4);
        Toilet mainToilet = new Toilet("401", "near the main gate");

        System.out.println("Created attractions/facility:");
        System.out.println("  " + rollerCoaster);
        System.out.println("  " + magicShow);
        System.out.println("  " + mainToilet);

        Staff inspector = new Staff("103", "Liu Gang", 40, "safety inspector");

        // Assign then remove an operator on the ride
        rollerCoaster.assignOperator(inspector);
        rollerCoaster.removeOperator();

        // Inspect a ride: closed while inspection is underway, then reopened
        System.out.println("\nInspecting the ride:");
        inspector.performInspection(rollerCoaster, true);

        // Inspect a toilet through the same shared Inspectable contract
        System.out.println("\nInspecting the toilet:");
        inspector.performInspection(mainToilet, false);

        // A show cannot be inspected (does not implement Inspectable)
        System.out.println("\nNote: a Show is not Inspectable, so only rides and toilets are inspected.");
    }

    // ============================================================
    // PART 3 - The waiting line
    // ============================================================
    private static void demonstratePart3() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  PART 3 - THE WAITING LINE");
        System.out.println("═══════════════════════════════════════════════════\n");

        Ride carousel = new Ride("303", "Merry-Go-Round", 3);
        carousel.assignOperator(new Staff("104", "Sun Li", 26, "operator"));

        Visitor v1 = new Visitor("206", "Ada", 19);
        Visitor v2 = new Visitor("207", "Ben", 25);
        Visitor v3 = new Visitor("208", "Cora", 12);
        Visitor v4 = new Visitor("209", "Daisy", 33);

        carousel.joinLine(v1);
        carousel.joinLine(v2);
        carousel.joinLine(v3);
        carousel.joinLine(v4);

        System.out.println();
        carousel.displayWaitingLine();

        System.out.println("\nServing the next visitor:");
        carousel.serveNext();

        System.out.println("\nWaiting line after serving:");
        carousel.displayWaitingLine();
    }

    // ============================================================
    // PART 4 - Visit history and two orderings
    // ============================================================
    private static void demonstratePart4() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  PART 4 - THE VISIT HISTORY");
        System.out.println("═══════════════════════════════════════════════════\n");

        Show puppetShow = new Show("304", "Puppet Show", 5);

        Visitor a = new Visitor("210", "Alice", 22);
        Visitor b = new Visitor("211", "Bob", 30);
        Visitor c = new Visitor("212", "Alice", 16, true);
        Visitor d = new Visitor("213", "David", 28);

        puppetShow.recordServed(a);
        puppetShow.recordServed(b);
        puppetShow.recordServed(c);
        puppetShow.recordServed(d);

        // Check whether a visitor already appears (matched on ID)
        Visitor lookup = new Visitor("211", "Bob", 30);
        System.out.println("\nIs visitor " + lookup.getName() + " already served? "
                + puppetShow.hasServed(lookup));
        Visitor unknown = new Visitor("999", "Nobody", 40);
        System.out.println("Is visitor " + unknown.getName() + " already served? "
                + puppetShow.hasServed(unknown));

        System.out.println("\nNumber of served entries: " + puppetShow.historySize());

        System.out.println();
        puppetShow.displayHistory();

        System.out.println();
        puppetShow.displayHistoryByAge();

        System.out.println();
        puppetShow.displayHistoryByNameThenAge();
    }

    // ============================================================
    // PART 5 - Operating an attraction (cycles)
    // ============================================================
    private static void demonstratePart5() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  PART 5 - OPERATING AN ATTRACTION");
        System.out.println("═══════════════════════════════════════════════════\n");

        Staff op = new Staff("105", "Zhao Min", 31, "operator");

        Ride rollerCoaster = new Ride("305", "Big Dipper", 2);
        Show stageShow = new Show("306", "Stage Gala", 3);

        rollerCoaster.assignOperator(op);
        stageShow.assignOperator(op);

        // Ride with waiting visitors
        rollerCoaster.joinLine(new Visitor("214", "Eve", 20));
        rollerCoaster.joinLine(new Visitor("215", "Frank", 27));
        rollerCoaster.joinLine(new Visitor("216", "Grace", 34));

        System.out.println("--- Before any cycle ---");
        System.out.println("  Roller Coaster cycles: " + rollerCoaster.getCycleCount());
        System.out.println("  Stage Gala cycles: " + stageShow.getCycleCount());

        System.out.println("\n--- Run one ride cycle ---");
        rollerCoaster.runCycle();

        System.out.println("\n--- Run one show cycle to an empty house ---");
        stageShow.runCycle();

        System.out.println("\n--- Second ride cycle serves the remaining visitor ---");
        rollerCoaster.runCycle();

        System.out.println("\n--- Ride refuses: queue is now empty ---");
        rollerCoaster.runCycle();

        System.out.println("\n--- Ride refuses: closed for inspection ---");
        rollerCoaster.assignOperator(new Staff("106", "He Jing", 29, "operator"));
        ((park.Inspectable) rollerCoaster).beginInspection();
        rollerCoaster.runCycle();
        ((park.Inspectable) rollerCoaster).finishInspection(true);

        System.out.println("\n--- Final state ---");
        rollerCoaster.displayWaitingLine();
        rollerCoaster.displayHistory();
        System.out.println("  Roller Coaster cycles: " + rollerCoaster.getCycleCount());
        System.out.println("  Stage Gala cycles: " + stageShow.getCycleCount());
    }

    // ============================================================
    // PART 6 - Managing the whole park
    // ============================================================
    private static void demonstratePart6() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  PART 6 - MANAGING THE PARK");
        System.out.println("═══════════════════════════════════════════════════\n");

        Park park = new Park();

        Ride r1 = new Ride("307", "Log Flume", 2);
        Ride r2 = new Ride("308", "Ferris Wheel", 4);
        Show s1 = new Show("309", "Fireworks Show", 6);

        park.registerAttraction(r1);
        park.registerAttraction(r2);
        park.registerAttraction(s1);

        // Serve some visitors so seat counts and distinct visitors exist
        r1.assignOperator(new Staff("107", "Qian Du", 33, "operator"));
        r1.joinLine(new Visitor("217", "Helen", 24));
        r1.joinLine(new Visitor("218", "Ivan", 29));
        r1.runCycle();
        // Helen returns on another attraction - should count only once park-wide
        s1.assignOperator(new Staff("108", "Feng Hua", 38, "host"));
        s1.joinLine(new Visitor("217", "Helen", 24));
        s1.joinLine(new Visitor("219", "Jack", 21));
        s1.runCycle();

        System.out.println("\nLook up an attraction by ID:");
        Attraction found = park.findById("308");
        if (found != null) {
            System.out.println("  Found: " + found);
        }

        System.out.println("\nSeats served per attraction:");
        for (Attraction a : park.getAllAttractions()) {
            System.out.println("  " + a.getName() + ": " + park.seatsServed(a) + " seat(s)");
        }

        // Rebuild distinct visitors from all served history
        park.syncDistinctFromAttractions();
        System.out.println("\nDistinct visitors admitted across the park: "
                + park.distinctVisitorCount());
    }

    // ============================================================
    // PART 7 - Backing up and restoring the park
    // ============================================================
    private static void demonstratePart7() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  PART 7 - BACKUP AND RESTORE");
        System.out.println("═══════════════════════════════════════════════════\n");

        Park original = new Park();
        Ride ride = new Ride("310", "Steam Train", 2);
        Show show = new Show("311", "Cabaret", 3);
        ride.assignOperator(new Staff("109", "Tang Yan", 27, "driver"));
        show.assignOperator(new Staff("110", "Han Lei", 32, "host"));

        ride.joinLine(new Visitor("220", "Kathy", 18));
        ride.joinLine(new Visitor("221", "Leo", 23));
        ride.recordServed(new Visitor("222", "Mona", 31));
        show.recordServed(new Visitor("223", "Nick", 26));
        show.joinLine(new Visitor("224", "Olga", 20));

        original.registerAttraction(ride);
        original.registerAttraction(show);

        ParkFileStore store = new ParkFileStore();
        String backupFile = "park_backup.txt";

        System.out.println("--- Saving original park ---");
        store.save(original, backupFile);

        System.out.println("\n--- Restoring into a fresh park ---");
        Park restored = store.load(backupFile);

        System.out.println("\nRestored attractions:");
        for (Attraction a : restored.getAllAttractions()) {
            System.out.println("  " + a);
            System.out.println("    waiting: " + a.getWaitingLine().size()
                    + ", served entries: " + a.getServedHistory().size()
                    + ", cycles: " + a.getCycleCount());
            if (a.getOperator() != null) {
                System.out.println("    operator: " + a.getOperator().getName());
            }
        }

        System.out.println("\n--- Missing file case ---");
        store.load("does_not_exist.txt");

        System.out.println("\n--- Corrupted file case ---");
        String corruptFile = "park_corrupt.txt";
        try (java.io.PrintWriter pw = new java.io.PrintWriter(corruptFile, StandardCharsets.UTF_8)) {
            pw.println("ATTR,Ride,312,Broken Ride,2,,, ,, ,1");
            pw.println("THIS LINE IS MALFORMED");
            pw.println("HIST,312,bad,Not A Number,age,true");
        } catch (Exception e) {
            System.out.println("  [Restore] Could not create corrupt test file: " + e.getMessage());
        }
        store.load(corruptFile);
    }

    // ============================================================
    // PART 8 - Running the park concurrently
    // ============================================================
    private static void demonstratePart8() {
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  PART 8 - CONCURRENT OPERATION");
        System.out.println("═══════════════════════════════════════════════════\n");

        Park park = new Park();
        Ride coaster = new Ride("313", "Thunder Coaster", 2);
        Show revue = new Show("314", "Evening Revue", 3);

        coaster.assignOperator(new Staff("111", "Cheng Long", 30, "operator"));
        revue.assignOperator(new Staff("112", "Ding Li", 34, "host"));

        for (int i = 0; i < 6; i++) {
            coaster.joinLine(new Visitor("230" + i, "Coaster Fan" + i, 20 + i));
            revue.joinLine(new Visitor("240" + i, "Revue Fan" + i, 19 + i));
        }

        List<Attraction> attractions = new ArrayList<>();
        attractions.add(coaster);
        attractions.add(revue);

        ConcurrentParkRunner runner = new ConcurrentParkRunner();
        System.out.println("Running both attractions concurrently...");
        long finalTotal = runner.runConcurrently(park, attractions, 3);

        System.out.println("\nAll attractions have finished.");
        System.out.println("  Park-wide total visitors served: " + finalTotal);
        System.out.println("  Coaster cycles: " + coaster.getCycleCount());
        System.out.println("  Revue cycles: " + revue.getCycleCount());
    }
}
