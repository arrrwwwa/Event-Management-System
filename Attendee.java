public class Attendee extends Person {
    public Attendee(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    public String toString() {
        return "Attendee | " + super.toString();
    }
}
