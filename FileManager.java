import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;
 
/**
 * Saves and loads data using text files.
 * One line = one object, fields separated by "|".
 *   persons.txt        ATTENDEE|id|name|email|SPEAKER|id|name|email|bio|affiliation
 *   events.txt         eventId|name|date|location
 *   sessions.txt       sessionId|eventId|title|speakerId|timeSlot|capacity
 *   registrations.txt  registrationId|attendeeId|sessionId
 */
public class FileManager {
    private String folder;
    public FileManager(String folder) {
        this.folder = folder;
    }
    // ---------------- SAVE ----------------
    public void saveAll(EventManager manager) {
        ArrayList<String> persons = new ArrayList<>();
        ArrayList<String> events = new ArrayList<>();
        ArrayList<String> sessions = new ArrayList<>();
        ArrayList<String> registrations = new ArrayList<>();
 
        for (Person p : manager.getPeople()) {
            if (p instanceof Speaker) {
                Speaker s = (Speaker) p;
                persons.add("SPEAKER|" + s.getId() + "|" + s.getName() + "|" + s.getEmail()
                        + "|" + s.getBio() + "|" + s.getAffiliation());
                        } else if (p instanceof Organizer) {
                persons.add("ORGANIZER|" + p.getId() + "|" + p.getName() + "|" + p.getEmail());}
             else {
                persons.add("ATTENDEE|" + p.getId() + "|" + p.getName() + "|" + p.getEmail());
            }
        }
 
        for (Event e : manager.getEvents()) {
            events.add(e.getEventId() + "|" + e.getName() + "|" + e.getDate() + "|" + e.getLocation());
            for (Session s : e.getSessions()) {
                sessions.add(s.getSessionId() + "|" + e.getEventId() + "|" + s.getTitle() + "|"
                        + s.getSpeakerId() + "|" + s.getTimeSlot() + "|" + s.getCapacity());
            }
        }
 
        for (Registration r : manager.getRegistrations()) {
            registrations.add(r.getRegistrationId() + "|" + r.getAttendeeId() + "|" + r.getSessionId());
        }
 
        new File(folder).mkdirs();   // create the data folder if missing
        writeLines("persons.txt", persons);
        writeLines("events.txt", events);
        writeLines("sessions.txt", sessions);
        writeLines("registrations.txt", registrations);
    }
 
    // ---------------- LOAD ----------------
    // Order matters: persons, events, sessions, registrations.
    public void loadAll(EventManager manager) {

        // 1. persons (ids are int, so parseInt can throw NumberFormatException on a bad line)
        for (String line : readLines("persons.txt")) {
            String[] p = line.split("\\|", -1);
            try {
                if (p[0].equals("ATTENDEE") && p.length >= 4) {
                    manager.getPeople().add(new Attendee(Integer.parseInt(p[1]), p[2], p[3]));
                } else if (p[0].equals("SPEAKER") && p.length >= 6) {
                    manager.getPeople().add(new Speaker(Integer.parseInt(p[1]), p[2], p[3], p[4], p[5]));
                } else if (p[0].equals("ORGANIZER") && p.length >= 4) {
                    manager.getPeople().add(new Organizer(Integer.parseInt(p[1]), p[2], p[3]));}
                 else {
                    System.out.println("Skipping bad line: " + line);
                }
            } catch (NumberFormatException ex) {
                System.out.println("Skipping bad line: " + line);
            }
        }

        // 2. events
        for (String line : readLines("events.txt")) {
            String[] p = line.split("\\|", -1);
            try {
                if (p.length >= 4) {
                    manager.getEvents().add(new Event(Integer.parseInt(p[0]), p[1], p[2], p[3]));
                } else {
                    System.out.println("Skipping bad line: " + line);
                }
            } catch (NumberFormatException ex) {
                System.out.println("Skipping bad line: " + line);
            }
        }

        // 3. sessions (each one is added to its event with addSession, NOT to getSessions(),
        //    because getSessions() returns a copy)
        for (String line : readLines("sessions.txt")) {
            String[] p = line.split("\\|", -1);
            try {
                if (p.length < 6) throw new Exception();
                Event event = manager.findEventById(Integer.parseInt(p[1]));
                if (event == null) throw new Exception();
                int capacity = Integer.parseInt(p[5]);
                // Session(sessionId, title, speakerId, timeSlot, capacity) - no eventId here
                event.addSession(new Session(Integer.parseInt(p[0]), p[2],
                        Integer.parseInt(p[3]), p[4], capacity));
            } catch (Exception e) {
                System.out.println("Skipping bad line: " + line);
            }
        }

        // 4. registrations (the manager adds it to its list AND to the session)
        for (String line : readLines("registrations.txt")) {
            String[] p = line.split("\\|", -1);
            try {
                if (p.length < 3) throw new Exception();
                Registration r = new Registration(Integer.parseInt(p[0]),
                        Integer.parseInt(p[1]), Integer.parseInt(p[2]));
                if (manager.findSessionById(r.getSessionId()) == null) throw new Exception();
                manager.addLoadedRegistration(r);
            } catch (Exception e) {
                System.out.println("Skipping bad line: " + line);
            }
        }

        manager.resetCounters();
    }

    // ---------------- helpers ----------------
    /** Reads all non-empty lines of a file. Returns an empty list if the file does not exist. */
    private ArrayList<String> readLines(String fileName) {
        ArrayList<String> lines = new ArrayList<>();
        try {
            Scanner sc = new Scanner(new File(folder, fileName));
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (!line.trim().isEmpty()) lines.add(line);
            }
            sc.close();
        } catch (FileNotFoundException e) {
            // first run: no file yet, start empty
        }
        return lines;
    }
 
    private void writeLines(String fileName, ArrayList<String> lines) {
        try {
            PrintWriter out = new PrintWriter(new File(folder, fileName));
            for (String line : lines) out.println(line);
            out.close();
        } catch (FileNotFoundException e) {
            System.out.println("Could not save " + fileName);
        }
    }
}