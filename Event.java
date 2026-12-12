import java.util.ArrayList;
public class Event {
    private int eventId;
    private String name;
    private String date;    
    private String location;
    private ArrayList<Session> sessions;

    public Event(int eventId, String name, String date, String location) {
        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.location = location;
        this.sessions = new ArrayList<Session>(); 
    }

    //  Getters 
    public int getEventId() {
        return eventId;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    // Adding session to  event and returns false if the session is null or its id already exists in this event.
    public boolean addSession(Session s) {
        if (s == null) {
            return false;
        }
        if (findSessionById(s.getSessionId()) != null) {
            return false; 
        }
        sessions.add(s);
        return true;
    }

    // Search for a session by its id and returns null if not found.
   public Session findSessionById(int sessionId) {
    for (int i = 0; i < sessions.size(); i++) {
        if (sessions.get(i).getSessionId() == sessionId) {
            return sessions.get(i);
        }
    }
    return null;
}
    // Return a copy of the sessions list
    public ArrayList<Session> getSessions() {
        return new ArrayList<Session>(sessions);
    }

    public int getSessionCount() {
        return sessions.size();
    }

    // Print all sessions of this event
    public void listSessions() {
        if (sessions.isEmpty()) {
            System.out.println("No sessions in this event yet.");
            return;
        }
        for (int i = 0; i < sessions.size(); i++) {
            System.out.println(sessions.get(i));
        }
    }

    //Reports
    // Sessions with no free seats (used for the Full Sessions report)
    public ArrayList<Session> getFullSessions() {
        ArrayList<Session> result = new ArrayList<Session>();
        for (int i = 0; i < sessions.size(); i++) {
            if (sessions.get(i).isFull()) {
                result.add(sessions.get(i));
            }
        }
        return result;
    }

    // Sessions that still have free seats (used for the Available Sessions report)
    public ArrayList<Session> getAvailableSessions() {
        ArrayList<Session> result = new ArrayList<Session>();
        for (int i = 0; i < sessions.size(); i++) {
            if (!sessions.get(i).isFull()) {
                result.add(sessions.get(i));
            }
        }
        return result;
    }


    // Display and file helpers 
    public String toFileLine() {
        return eventId + "|" + name + "|" + date + "|" + location;
    }

    @Override
    public String toString() {
        return "Event " + eventId + ": " + name
                + " | Date: " + date
                + " | Location: " + location
                + " | Sessions: " + sessions.size();
    }
}