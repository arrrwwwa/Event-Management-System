import java.util.ArrayList;

public class EventManager {

    private ArrayList<Event> events = new ArrayList<>();
    private ArrayList<Person> people = new ArrayList<>();
    private ArrayList<Registration> registrations = new ArrayList<>();

    private int nextRegistrationId = 1;
    private String lastMessage = "";      // explains why the last registration was rejected

    public void addEvent(Event event) {
        events.add(event); //add is built in to ArrayList
    }

    public void addPerson(Person person) {
        people.add(person);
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
        return getRegisteredCount(session.getSessionId()) >= session.getCapacity();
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
        registrations.add(new Registration(nextRegistrationId, attendeeId, sessionId));
        nextRegistrationId++;
        lastMessage = "Registration successful.";
        return true;
    }

    // Explains the result of the most recent registerAttendee call
    public String getLastMessage() {
        return lastMessage;
    }


}