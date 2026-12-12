import java.util.ArrayList;

public class Session {

    private int sessionId;
    private String title;
    private int speakerId;   
    private String timeSlot;    
    private int capacity;      
    private ArrayList<Registration> registrations; 

    // Constructor
    public Session( int sessionId, String title, int speakerId,
                   String timeSlot, int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.sessionId = sessionId;
        this.title = title;
        this.speakerId = speakerId;
        this.timeSlot = timeSlot;
        this.capacity = capacity;
        this.registrations = new ArrayList<Registration>(); // starts empty
    }

    //Getters 
    public int getSessionId() {
        return sessionId;
    }

    public String getTitle() {
        return title;
    }

    public int getSpeakerId() {
        return speakerId;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public int getCapacity() {
        return capacity;
    }

    //Setters 
    public void setTitle(String title) {
        this.title = title;
    }

    public void setSpeakerId(int speakerId) {
        this.speakerId = speakerId;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    //  Updates the capacity only if it is positive and not smaller than the number of registered people, 
    // returning true on success and false otherwise.
    public boolean setCapacity(int newCapacity) {
        if (newCapacity <= 0 || newCapacity < registrations.size()) {
            return false;
        }
        this.capacity = newCapacity;
        return true;
    }

    //Capacity logic

    // How many people are registered now?
    public int getRegisteredCount() {
        return registrations.size();
    }

    // How many seats are still free?
    public int getAvailableSeats() {
        return capacity - registrations.size();
    }

    // true when there are no free seats
    public boolean isFull() {
        return registrations.size() >= capacity;
    }

    // Check if an attendee is already registered in this session
    public boolean isAttendeeRegistered(int attendeeId) {
    for (int i = 0; i < registrations.size(); i++) {
        if (registrations.get(i).getAttendeeId() == attendeeId) {
                return true;
            }
        }
        return false;
    }

    // Add a registration to this session.
    // Returns false if the session is full or the attendee is already exists.
    public boolean addRegistration(Registration r) {
        if (r == null) {
            return false;
        }
        if (isFull()) {
            return false;
        }
        if (isAttendeeRegistered(r.getAttendeeId())) {
            return false;
        }
        registrations.add(r);
        return true;
    }

    public ArrayList<Registration> getRegistrations() {
        return new ArrayList<Registration>(registrations);
    }

    //Display and file helpers 
    public String toFileLine() {
        return sessionId + "|" + title + "|" + speakerId + "|" + timeSlot + "|" + capacity;
    }

    @Override
    public String toString() {
        return "Session " + sessionId + ": " + title
                + " | Speaker: " + speakerId
                + " | Time: " + timeSlot
                + " | Seats: " + getRegisteredCount() + "/" + capacity
                + (isFull() ? " (FULL)" : "");
    }
}