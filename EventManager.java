import java.util.ArrayList;

public class EventManager {

    private ArrayList<Event> events = new ArrayList<>();
    private ArrayList<Person> people = new ArrayList<>();
    private ArrayList<Registration> registrations = new ArrayList<>();

    private int nextRegistrationId = 1;
    private int nextEventId = 1;
    private int nextPersonId = 1;     // attendees and speakers share one counter
    private int nextSessionId = 1;
    private String lastMessage = "";      // explains why the last registration was rejected

    public void addEvent(Event event) {
        events.add(event); //add is built in to ArrayList
    }

    public void addPerson(Person person) {
        people.add(person);
    }

    // Creates an event with a new id (App uses this)
    public Event addEvent(String name, String date, String location) {
        Event e = new Event(nextEventId, name, date, location);
        nextEventId++;
        events.add(e);
        return e;
    }

    // Creates a session inside an event. Returns null if the event or the speaker does not exist.
    public Session addSession(int eventId, String title, int speakerId, String timeSlot, int capacity) {
        Event e = findEventById(eventId);
        Person speaker = findPersonById(speakerId);
        if (e == null || !(speaker instanceof Speaker)) {
            return null;
        }
        Session s = new Session(nextSessionId, title, speakerId, timeSlot, capacity);
        nextSessionId++;
        e.addSession(s);
        return s;
    }

    public Attendee addAttendee(String name, String email) {
        Attendee a = new Attendee(nextPersonId, name, email);
        nextPersonId++;
        people.add(a);
        return a;
    }

    public Speaker addSpeaker(String name, String email, String bio, String affiliation) {
        Speaker s = new Speaker(nextPersonId, name, email, bio, affiliation);
        nextPersonId++;
        people.add(s);
        return s;
    }
    public Organizer addOrganizer(String name, String email) {
        Organizer o = new Organizer(nextPersonId, name, email);
        nextPersonId++;
        people.add(o);
        return o;
    }

    public ArrayList<Event> searchEventsByName(String text) {
        ArrayList<Event> result = new ArrayList<>();
        for (Event e : events) {
            if (e.getName().toLowerCase().contains(text.toLowerCase())) {
                result.add(e);
            }
        }
        return result;
    }

    public ArrayList<Attendee> searchAttendeesByName(String text) {
        ArrayList<Attendee> result = new ArrayList<>();
        for (Person p : people) {
            if (p instanceof Attendee && p.getName().toLowerCase().contains(text.toLowerCase())) {
                result.add((Attendee) p);
            }
        }
        return result;
    }

    // After loading from files, set every counter to (biggest id + 1)
    public void resetCounters() {
        nextEventId = 1;
        nextPersonId = 1;
        nextSessionId = 1;
        nextRegistrationId = 1;
        for (Event e : events) {
            if (e.getEventId() >= nextEventId) nextEventId = e.getEventId() + 1;
            for (Session s : e.getSessions()) {
                if (s.getSessionId() >= nextSessionId) nextSessionId = s.getSessionId() + 1;
            }
        }
        for (Person p : people) {
            if (p.getId() >= nextPersonId) nextPersonId = p.getId() + 1;
        }
        for (Registration r : registrations) {
            if (r.getRegistrationId() >= nextRegistrationId) nextRegistrationId = r.getRegistrationId() + 1;
        }
    }

    public Person findPersonById(int id) {
        for (Person p : people) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public Attendee findAttendeeById(int id) {
        Person p = findPersonById(id);
        if (p instanceof Attendee) {
            return (Attendee) p;   /* cast 3shan func return type is Attendee not Person. fa 7ata lw we know it's attendee mn if, 
            we cast it for compiler bec we declared it as person 3shan we're looking in person for attendee */
        }
        return null;
    }

    public Event findEventById(int eventId) {
        for (Event e : events) {
            if (e.getEventId() == eventId) {
                return e;
            }
        }
        return null;
    }

    //Looks through every event's sessions for this session id. 
    public Session findSessionById(int sessionId) {
        for (Event e : events) {
            for (Session s : e.getSessions()) {
                if (s.getSessionId() == sessionId) {
                    return s;
                }
            }
        }
        return null;
    }

    // Finds which event a session belongs to (needed for personal schedules)
    public Event findEventOfSession(int sessionId) {
        for (Event e : events) {
            for (Session s : e.getSessions()) {
                if (s.getSessionId() == sessionId) {
                    return e;
                }
            }
        }
        return null;
    }

    // Registration logic

    public boolean isAlreadyRegistered(int attendeeId, int sessionId) {
        for (Registration r : registrations) {
            if (r.getAttendeeId() == attendeeId && r.getSessionId() == sessionId) {
                return true;
            }
        }
        return false;
    }

    public int getRegisteredCount(int sessionId) {
        int count = 0;
        for (Registration r : registrations) {
            if (r.getSessionId() == sessionId) {
                count++;
            }
        }
        return count;
    }

    public boolean isSessionFull(Session session) {
        return session.isFull();
    }

    // Registers an attendee for a session
    public boolean registerAttendee(int attendeeId, int sessionId) {
        if (findAttendeeById(attendeeId) == null) {
            lastMessage = "No attendee found with id " + attendeeId + ".";
            return false;
        }
        Session session = findSessionById(sessionId);
        if (session == null) {
            lastMessage = "No session found with id " + sessionId + ".";
            return false;
        }
        if (isAlreadyRegistered(attendeeId, sessionId)) {
            lastMessage = "This attendee is already registered for this session.";
            return false;
        }
        if (isSessionFull(session)) {
            lastMessage = "This session is full.";
            return false;
        }
        Registration reg = new Registration(nextRegistrationId, attendeeId, sessionId);
        session.addRegistration(reg);   // keeps the session list in sync
        registrations.add(reg);
        nextRegistrationId++;
        lastMessage = "Registration successful.";
        return true;
    }

    // Explains the result of the most recent registerAttendee call
    public String getLastMessage() {
        return lastMessage;
    }

    // reports

    // All attendees registered in a session
    public ArrayList<Attendee> getAttendeesInSession(int sessionId) {
        ArrayList<Attendee> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getSessionId() == sessionId) {
                Attendee a = findAttendeeById(r.getAttendeeId());
                if (a != null) {
                    result.add(a);
                }
            }
        }
        return result;
    }

    // Personal schedule returns one line per registered session with session title, event name, and time slot.
    public ArrayList<String> getPersonalSchedule(int attendeeId) {
        ArrayList<String> schedule = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getAttendeeId() == attendeeId) {
                Session s = findSessionById(r.getSessionId());
                Event e = findEventOfSession(r.getSessionId());
                if (s != null && e != null) {
                    schedule.add(s.getTitle() + " | " + e.getName() + " | " + s.getTimeSlot());
                }
            }
        }
        return schedule;
    }

    // every full session (in all events)
    public ArrayList<Session> getFullSessions() {
        ArrayList<Session> result = new ArrayList<>();
        for (Event e : events) {
            for (Session s : e.getSessions()) {
                if (isSessionFull(s)) {
                    result.add(s);
                }
            }
        }
        return result;
    }

    // sessions of one specific event that still have seats available
    public ArrayList<Session> getAvailableSessions(int eventId) {
        ArrayList<Session> result = new ArrayList<>();
        Event e = findEventById(eventId);
        if (e != null) {
            for (Session s : e.getSessions()) {
                if (!isSessionFull(s)) {
                    result.add(s);
                }
            }
        }
        return result;
    }
        // One line per session: event, session title, number of registrations
    public ArrayList<String> getRegistrationSummary() {
        ArrayList<String> summary = new ArrayList<>();
        for (Event e : events) {
            for (Session s : e.getSessions()) {
                summary.add(e.getName() + " | " + s.getTitle() + " | "
                        + s.getRegisteredCount() + "/" + s.getCapacity() + " registered");
            }
        }
        return summary;
    }

    // Access for FileManager

    public ArrayList<Event> getEvents() {
        return events;
    }

    public ArrayList<Person> getPeople() {
        return people;
    }

    public ArrayList<Registration> getRegistrations() {
        return registrations;
    }

    //Used when loading from a file, adds an existing registration without re-running validation
    public void addLoadedRegistration(Registration r) {
        registrations.add(r);
        Session s = findSessionById(r.getSessionId());
        if (s != null) {
            s.addRegistration(r);
        }
        if (r.getRegistrationId() >= nextRegistrationId) {
            nextRegistrationId = r.getRegistrationId() + 1;
            /* id counter doesnt save a5er id if the program is closed and reopened, bs ids r stored in the txt file
            fa we check if the loaded registration id is greater yb2a it's a new run and we set counter l a5er id saved in txt file */
        }
    }
}