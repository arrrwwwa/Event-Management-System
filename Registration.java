public class Registration {

    private int registrationId;
    private int attendeeId;
    private int sessionId;

    public Registration(int registrationId, int attendeeId, int sessionId) {
        this.registrationId = registrationId;
        this.attendeeId = attendeeId;
        this.sessionId = sessionId;
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public int getAttendeeId() {
        return attendeeId;
    }

    public int getSessionId() {
        return sessionId;
    }

    // overriding the built-in toString, because it would print Registration@somehashcode
    @Override
    public String toString() {
        return "Registration number : " + registrationId +
               " (attendee " + attendeeId + ", session " + sessionId + ")";
    }
}
