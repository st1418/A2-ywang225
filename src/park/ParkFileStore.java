package park;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * ParkFileStore - backs up a park's data to a text file and restores it on
 * restart (Part 7, Module 5).
 *
 * Storage format: one record per line, comma-separated. Record types:
 *  ATTR,type,id,name,capacity,operatorId,operatorName,operatorAge,operatorRole,cycles
 *  WAIT,attractionId,visitorId,visitorName,visitorAge,seasonPass
 *  HIST,attractionId,visitorId,visitorName,visitorAge,seasonPass
 *
 * Missing files, unreadable files and malformed lines are reported clearly and
 * the program keeps running; a single bad line does not lose the rest of the
 * park. Files are closed automatically through try-with-resources.
 *
 * @author ywang225
 * @version 1.0
 */
public class ParkFileStore {

    /**
     * Saves the park's attractions, operators, waiting lines and served history
     * to a single text file.
     *
     * @param park     the park to back up
     * @param filePath destination file path
     */
    public void save(Park park, String filePath) {
        File file = new File(filePath);
        // try-with-resources guarantees the writer is closed whether or not an error occurs
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            int attractionCount = 0;
            int visitorLines = 0;

            for (Attraction attraction : park.getAllAttractions()) {
                Staff op = attraction.getOperator();
                String opId = op == null ? "" : op.getId();
                String opName = op == null ? "" : op.getName();
                String opAge = op == null ? "" : String.valueOf(op.getAge());
                String opRole = op == null ? "" : op.getRole();

                writer.write(String.join(",",
                        "ATTR",
                        attraction.getClass().getSimpleName(),
                        attraction.getId(),
                        attraction.getName(),
                        String.valueOf(attraction.getCapacityPerCycle()),
                        opId, opName, opAge, opRole,
                        String.valueOf(attraction.getCycleCount())));
                writer.newLine();
                attractionCount++;

                for (Visitor v : attraction.getWaitingLine()) {
                    writer.write(String.join(",",
                            "WAIT", attraction.getId(),
                            v.getId(), v.getName(),
                            String.valueOf(v.getAge()),
                            String.valueOf(v.hasSeasonPass())));
                    writer.newLine();
                    visitorLines++;
                }
                for (Visitor v : attraction.getServedHistory()) {
                    writer.write(String.join(",",
                            "HIST", attraction.getId(),
                            v.getId(), v.getName(),
                            String.valueOf(v.getAge()),
                            String.valueOf(v.hasSeasonPass())));
                    writer.newLine();
                    visitorLines++;
                }
            }
            System.out.println("  [Backup] Saved " + attractionCount + " attraction(s) and "
                    + visitorLines + " visitor record(s) to " + file.getName() + ".");
        } catch (IOException e) {
            System.out.println("  [Backup] FAILED to write file: " + e.getMessage());
        }
    }

    /**
     * Loads a park back from a previously saved text file into a fresh Park.
     *
     * @param filePath source file path
     * @return the restored Park, or an empty Park if the file could not be read
     */
    public Park load(String filePath) {
        Park restored = new Park();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("  [Restore] File not found: " + file.getName()
                    + ". Starting with an empty park.");
            return restored;
        }

        // try-with-resources guarantees the reader is closed
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            int badLines = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] parts = line.split(",");
                    String type = parts[0];

                    switch (type) {
                        case "ATTR" -> readAttraction(restored, parts);
                        case "WAIT", "HIST" -> readVisitorRecord(restored, parts, type);
                        default -> throw new IllegalArgumentException("unknown record type: " + type);
                    }
                } catch (RuntimeException e) {
                    badLines++;
                    System.out.println("  [Restore] Skipping malformed line " + lineNumber
                            + ": \"" + line + "\" (" + e.getMessage() + ").");
                }
            }
            restored.syncDistinctFromAttractions();
            System.out.println("  [Restore] Loaded park from " + file.getName()
                    + " with " + restored.attractionCount() + " attraction(s)"
                    + (badLines > 0 ? "; skipped " + badLines + " bad line(s)." : "."));
        } catch (FileNotFoundException e) {
            System.out.println("  [Restore] File could not be opened: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("  [Restore] File could not be read: " + e.getMessage());
        }
        return restored;
    }

    /**
     * Reconstructs an attraction from an ATTR record and registers it.
     *
     * @param park  destination park
     * @param parts split record tokens
     */
    private void readAttraction(Park park, String[] parts) {
        // ATTR,type,id,name,capacity,opId,opName,opAge,opRole,cycles
        if (parts.length < 10) {
            throw new IllegalArgumentException("ATTR record has too few fields");
        }
        String type = parts[1];
        String id = parts[2];
        String name = parts[3];
        int capacity = Integer.parseInt(parts[4]);
        String opId = parts[5];
        String opName = parts[6];
        int opAge = parts[7].isEmpty() ? 0 : Integer.parseInt(parts[7]);
        String opRole = parts[8];
        int cycles = Integer.parseInt(parts[9]);

        Attraction attraction;
        switch (type) {
            case "Ride" -> attraction = new Ride(id, name, capacity);
            case "Show" -> attraction = new Show(id, name, capacity);
            default -> throw new IllegalArgumentException("unknown attraction type: " + type);
        }
        if (!opId.isEmpty()) {
            attraction.restoreOperator(new Staff(opId, opName, opAge, opRole));
        }
        attraction.restoreCycles(cycles);
        park.registerAttraction(attraction);
    }

    /**
     * Reconstructs a visitor record and attaches it to the matching attraction.
     *
     * @param park  destination park
     * @param parts split record tokens
     * @param type  WAIT or HIST
     */
    private void readVisitorRecord(Park park, String[] parts, String type) {
        // WAIT/HIST,attractionId,visitorId,visitorName,visitorAge,seasonPass
        if (parts.length < 6) {
            throw new IllegalArgumentException(type + " record has too few fields");
        }
        String attractionId = parts[1];
        Visitor visitor = new Visitor(parts[2], parts[3],
                Integer.parseInt(parts[4]), Boolean.parseBoolean(parts[5]));

        Attraction attraction = park.getByIdSilent(attractionId);
        if (attraction == null) {
            throw new IllegalArgumentException("referenced attraction " + attractionId + " not found");
        }
        if (type.equals("WAIT")) {
            attraction.restoreWaiting(visitor);
        } else {
            attraction.restoreHistory(visitor);
        }
    }
}
