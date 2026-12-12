public class Attendee extends Person {
    public Attendee(int id, String name, String email) {
        super(id, name, email);
    }

       @Override
    public String getRole() {
        return "Attendee";
    }

    @Override
    public String toString() {
        return super.toString();
    }
}