import java.util.ArrayList;
import java.util.Scanner;
 
/**
 * OWNER: Member 4. The console menu.
 * App only asks the user for input and calls EventManager. It stores no data itself.
 */
public class App {
    private static Scanner in = new Scanner(System.in);
 
    public static void main(String[] args) {
        EventManager manager = new EventManager();
        FileManager files = new FileManager("data");
        files.loadAll(manager);
 
        while (true) {
            System.out.println("=== Event Management System ===");
            System.out.println("1. Organizer login");
            System.out.println("2. Add organizer");
            System.out.println("3. List events");
            System.out.println("4. Search event");
            System.out.println("5. List sessions of an event");
            System.out.println("6. Add attendee");
            System.out.println("7. Add speaker");
            System.out.println("8. List attendees");
            System.out.println("9. Search attendee");
            System.out.println("10. Register attendee for session");
            System.out.println("11. List attendees in a session");
            System.out.println("12. Personal schedule");
            System.out.println("13. Full sessions");
            System.out.println("14. Available sessions of an event");
            System.out.println("0. Save and exit");
            String choice = readText("Choice: ");
 
            if (choice.equals("1")) organizerLogin(manager);
            else if (choice.equals("2")) addOrganizer(manager);
            else if (choice.equals("3")) listEvents(manager);
            else if (choice.equals("4")) searchEvent(manager);
            else if (choice.equals("5")) listSessionsOfEvent(manager);
            else if (choice.equals("6")) addAttendee(manager);
            else if (choice.equals("7")) addSpeaker(manager);
            else if (choice.equals("8")) listAttendees(manager);
            else if (choice.equals("9")) searchAttendee(manager);
            else if (choice.equals("10")) register(manager);
            else if (choice.equals("11")) listAttendeesInSession(manager);
            else if (choice.equals("12")) personalSchedule(manager);
            else if (choice.equals("13")) fullSessions(manager);
            else if (choice.equals("14")) availableSessions(manager);
            else if (choice.equals("0")) {
                files.saveAll(manager);
                System.out.println("Saved. Goodbye.");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
 
    // ---------- Events and sessions (Member 2) ----------
    static void createEvent(EventManager m) {
        String name = readText("Event name: ");
        String date = readText("Date (e.g. 2026-05-10): ");
        String location = readText("Location: ");
        Event e = m.addEvent(name, date, location);
        if (e != null) System.out.println("Created: " + e);
        else System.out.println("Could not create event.");
    }
 
    static void addSession(EventManager m) {
        listEvents(m);
        int eventId = readNumber("Event ID: ");
        String title = readText("Session title: ");
        for (Person p : m.getPeople()) {
            if (p instanceof Speaker) System.out.println(p);
        }
        int speakerId = readNumber("Speaker ID: ");
        String timeSlot = readText("Time slot (e.g. Day1-10:00-11:00): ");
        int capacity = readNumber("Capacity: ");
        Session s = m.addSession(eventId, title, speakerId, timeSlot, capacity);
        if (s != null) System.out.println("Added: " + s);
        else System.out.println("Could not add session (check the event ID).");
    }
 
    static void listEvents(EventManager m) {
        if (m.getEvents().isEmpty()) System.out.println("No events yet.");
        for (Event e : m.getEvents()) System.out.println(e);
    }
 
    static void searchEvent(EventManager m) {
        String text = readText("Event ID or name: ");
        Integer id = toInt(text);
        Event e = (id == null) ? null : m.findEventById(id);
        if (e != null) {
            System.out.println(e);
            return;
        }
        ArrayList<Event> found = m.searchEventsByName(text);
        if (found.isEmpty()) System.out.println("No event found.");
        for (Event x : found) System.out.println(x);
    }
 
    static void listSessionsOfEvent(EventManager m) {
        Event e = m.findEventById(readNumber("Event ID: "));
        if (e == null) {
            System.out.println("Event not found.");
            return;
        }
        if (e.getSessions().isEmpty()) System.out.println("No sessions yet.");
        for (Session s : e.getSessions()) System.out.println(s);
    }
 
    // ---------- People (Member 1) ----------
    static void addAttendee(EventManager m) {
        String name = readText("Name: ");
        String email = readText("Email: ");
        Attendee a = m.addAttendee(name, email);
        if (a != null) System.out.println("Added: " + a);
        else System.out.println("Could not add attendee.");
    }
 
    static void addSpeaker(EventManager m) {
        String name = readText("Name: ");
        String email = readText("Email: ");
        String bio = readText("Bio: ");
        String affiliation = readText("Affiliation: ");
        Speaker s = m.addSpeaker(name, email, bio, affiliation);
        if (s != null) System.out.println("Added: " + s);
        else System.out.println("Could not add speaker.");
    }
 
    static void listAttendees(EventManager m) {
        for (Person p : m.getPeople()) {
            if (p instanceof Attendee) System.out.println(p);
        }
    }
 
    static void searchAttendee(EventManager m) {
        String text = readText("Attendee ID or name: ");
        Integer id = toInt(text);
        Person p = (id == null) ? null : m.findPersonById(id);
        if (p instanceof Attendee) {
            System.out.println(p);
            return;
        }
        ArrayList<Attendee> found = m.searchAttendeesByName(text);
        if (found.isEmpty()) System.out.println("No attendee found.");
        for (Attendee a : found) System.out.println(a);
    }
        // ---------- Organizer (Member 1) ----------
    static void addOrganizer(EventManager m) {
        String name = readText("Name: ");
        String email = readText("Email: ");
        System.out.println("Added: " + m.addOrganizer(name, email));
    }

    static void organizerLogin(EventManager m) {
        Person p = m.findPersonById(readNumber("Organizer ID: "));
        if (!(p instanceof Organizer)) {
            System.out.println("No organizer with that ID.");
            return;
        }
        Organizer organizer = (Organizer) p;
        while (true) {
            System.out.println(organizer.getMenu());
            String choice = readText("Choice: ");
            if (choice.equals("1")) createEvent(m);
            else if (choice.equals("2")) addSession(m);
            else if (choice.equals("3")) registrationSummary(m);
            else if (choice.equals("0")) return;
            else System.out.println("Invalid choice.");
        }
    }

    static void registrationSummary(EventManager m) {
        ArrayList<String> summary = m.getRegistrationSummary();
        if (summary.isEmpty()) System.out.println("No sessions yet.");
        for (String line : summary) System.out.println(line);
    }
 
    // ---------- Registration and reports (Members 2 and 3) ----------
    static void register(EventManager m) {
        listAttendees(m);
        int attendeeId = readNumber("Attendee ID: ");
        listAllSessions(m);
        int sessionId = readNumber("Session ID: ");
        // EventManager does all the checks (full, duplicate) and keeps a message
        m.registerAttendee(attendeeId, sessionId);
        System.out.println(m.getLastMessage());
    }
 
    static void listAttendeesInSession(EventManager m) {
        listAllSessions(m);
        int sessionId = readNumber("Session ID: ");
        ArrayList<Attendee> list = m.getAttendeesInSession(sessionId);
        if (list.isEmpty()) System.out.println("No attendees registered.");
        for (Attendee a : list) System.out.println(a);
    }
 
    static void personalSchedule(EventManager m) {
        listAttendees(m);
        int attendeeId = readNumber("Attendee ID: ");
        ArrayList<String> schedule = m.getPersonalSchedule(attendeeId);   // each line: title | event | time
        if (schedule.isEmpty()) System.out.println("No sessions found.");
        for (String line : schedule) {
            System.out.println(line);
        }
    }
 
    static void fullSessions(EventManager m) {
        ArrayList<Session> list = m.getFullSessions();
        if (list.isEmpty()) System.out.println("No full sessions.");
        for (Session s : list) System.out.println(s);
    }
 
    static void availableSessions(EventManager m) {
        listEvents(m);
        int eventId = readNumber("Event ID: ");
        ArrayList<Session> list = m.getAvailableSessions(eventId);
        if (list.isEmpty()) System.out.println("No available sessions.");
        for (Session s : list) System.out.println(s);
    }
 
    static void listAllSessions(EventManager m) {
        for (Event e : m.getEvents()) {
            for (Session s : e.getSessions()) System.out.println(s);
        }
    }
 
    // ---------- Input helpers ----------
    /** Asks until the user types something that is not empty and has no '|'. */
    static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim();
            if (s.isEmpty()) System.out.println("Cannot be empty.");
            else if (s.contains("|")) System.out.println("The '|' character is not allowed.");
            else return s;
        }
    }
 
    /** Turns text into an Integer, or returns null if it is not a number. */
    static Integer toInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Asks until the user types a positive whole number. */
    static int readNumber(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int n = Integer.parseInt(in.nextLine().trim());
                if (n > 0) return n;
                System.out.println("Must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}