public class Organizer extends Person {
    public Organizer(int id, String name, String email) {
        super(id, name, email);
    }

    @Override
    public String getRole() {
        return "Organizer";
    }

    // The menu that only an organizer sees
    public String getMenu() {
        return "=== Organizer Menu (" + getName() + ") ===\n"
                + "1. Create event\n"
                + "2. Add session to event\n"
                + "3. Registration summary\n"
                + "0. Back";
    }
}
