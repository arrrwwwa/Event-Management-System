public class Attendee extends Person {
    public Attendee(int id, String name, String email) {
        super(id, name, email);
    }

    @Override
    public String toString() {
        return "Attendee | " + super.toString();
    }
}
