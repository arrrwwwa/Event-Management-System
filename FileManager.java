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
            } else {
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
 
        // 1. persons
        for (String line : readLines("persons.txt")) {
            String[] p = line.split("\\|", -1);
            if (p[0].equals("ATTENDEE") && p.length >= 4) {
                manager.getPeople().add(new Attendee(p[1], p[2], p[3]));
            } else if (p[0].equals("SPEAKER") && p.length >= 6) {
                manager.getPeople().add(new Speaker(p[1], p[2], p[3], p[4], p[5]));
            } else {
                System.out.println("Skipping bad line: " + line);
            }
        }
 
        // 2. events
        for (String line : readLines("events.txt")) {
            String[] p = line.split("\\|", -1);
            if (p.length >= 4) {
                manager.getEvents().add(new Event(p[0], p[1], p[2], p[3]));
            } else {
                System.out.println("Skipping bad line: " + line);
            }
        }
 
        // 3. sessions (each one is added to its event)
        for (String line : readLines("sessions.txt")) {
            String[] p = line.split("\\|", -1);
            Event event = null;
            if (p.length >= 6) {
                event = findEvent(manager, p[1]);
            }
            try {
                if (event == null) throw new Exception();
                int capacity = Integer.parseInt(p[5]);
                event.getSessions().add(new Session(p[0], p[1], p[2], p[3], p[4], capacity));
            } catch (Exception e) {
                System.out.println("Skipping bad line: " + line);
            }
        }
 
        // 4. registrations (each one is added to the master list and to its session)
        for (String line : readLines("registrations.txt")) {
            String[] p = line.split("\\|", -1);
            Session session = null;
            if (p.length >= 3) {
                session = findSession(manager, p[2]);
            }
            if (session == null) {
                System.out.println("Skipping bad line: " + line);
            } else {
                Registration r = new Registration(p[0], p[1], p[2]);
                manager.getRegistrations().add(r);
                session.getRegistrations().add(r);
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
 
    private Event findEvent(EventManager manager, String eventId) {
        for (Event e : manager.getEvents()) {
            if (e.getEventId().equals(eventId)) return e;
        }
        return null;
    }
 
    private Session findSession(EventManager manager, String sessionId) {
        for (Event e : manager.getEvents()) {
            for (Session s : e.getSessions()) {
                if (s.getSessionId().equals(sessionId)) return s;
            }
        }
        return null;
    }
}
 
