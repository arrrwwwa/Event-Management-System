import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;

/**
 * Simple Swing GUI for the Event Management System.
 * It only shows forms, buttons and text areas. All the real work is done by
 * EventManager (logic) and FileManager (files), exactly like the console App.
 * Run this class instead of App to get the window.
 *
 * Note: java.awt.* is NOT imported on purpose, because java.awt.Event
 * would clash with our own Event class.
 */
public class EventGUI extends JPanel {

    // Purple theme colors
    private static final Color PURPLE = new Color(124, 58, 237);
    private static final Color DARK_PURPLE = new Color(76, 29, 149);
    private static final Color MID_PURPLE = new Color(221, 214, 254);
    private static final Color LIGHT_PURPLE = new Color(245, 240, 255);

    private EventManager manager;

    // Events tab
    private JTextField eventName = new JTextField();
    private JTextField eventDate = new JTextField();
    private JTextField eventLocation = new JTextField();
    private JComboBox<Event> eventBox = new JComboBox<>();
    private JComboBox<Person> speakerBox = new JComboBox<>();
    private JTextField sessionTitle = new JTextField();
    private JTextField sessionTime = new JTextField();
    private JSpinner capacity = new JSpinner(new SpinnerNumberModel(10, 1, 1000, 1));
    private JTextArea eventsArea = new JTextArea();

    // People tab
    private JTextField attName = new JTextField();
    private JTextField attEmail = new JTextField();
    private JTextField spkName = new JTextField();
    private JTextField spkEmail = new JTextField();
    private JTextField spkBio = new JTextField();
    private JTextField spkAffiliation = new JTextField();
    private JTextField orgName = new JTextField();
    private JTextField orgEmail = new JTextField();
    private JComboBox<Person> organizerBox = new JComboBox<>();
    private JTextArea peopleArea = new JTextArea();

    // Registration tab
    private JComboBox<Person> attendeeBox = new JComboBox<>();
    private JComboBox<Session> sessionBox = new JComboBox<>();
    private JLabel messageLabel = new JLabel(" ");
    private JTextArea registrationArea = new JTextArea();

    // Reports tab
    private JComboBox<Event> reportEventBox = new JComboBox<>();
    private JTextArea reportArea = new JTextArea();

    public EventGUI(EventManager manager) {
        super(new BorderLayout());
        this.manager = manager;

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Events & Sessions", eventsTab());
        tabs.addTab("People", peopleTab());
        tabs.addTab("Registration", registrationTab());
        tabs.addTab("Reports", reportsTab());
        add(tabs, BorderLayout.CENTER);

        refresh();
        style(this);   // purple theme
    }

    // Colors a component and everything inside it
    private void style(Component c) {
        if (c instanceof JButton) {
            JButton b = (JButton) c;
            b.setBackground(PURPLE);
            b.setForeground(Color.WHITE);
            b.setOpaque(true);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
        } else if (c instanceof JTabbedPane) {
            c.setBackground(MID_PURPLE);
            c.setForeground(DARK_PURPLE);
        } else if (c instanceof JTextComponent) {
            c.setBackground(Color.WHITE);
            c.setForeground(DARK_PURPLE);
            ((JTextComponent) c).setCaretColor(PURPLE);
        } else if (c instanceof JComboBox) {
            c.setBackground(Color.WHITE);
            c.setForeground(DARK_PURPLE);
        } else if (c instanceof JLabel) {
            if (c != messageLabel) c.setForeground(DARK_PURPLE);
        } else if (c instanceof JPanel) {
            c.setBackground(LIGHT_PURPLE);
        }

        if (c instanceof JScrollPane) {
            ((JScrollPane) c).getViewport().setBackground(Color.WHITE);
        }
        if (c instanceof JComponent
                && ((JComponent) c).getBorder() instanceof TitledBorder) {
            TitledBorder tb = (TitledBorder) ((JComponent) c).getBorder();
            tb.setTitleColor(PURPLE);
        }

        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                style(child);
            }
        }
    }

    // ================= building the tabs =================

    private JPanel eventsTab() {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("New event"));
        form.add(new JLabel("Name:"));     form.add(eventName);
        form.add(new JLabel("Date:"));     form.add(eventDate);
        form.add(new JLabel("Location:")); form.add(eventLocation);
        form.add(button("Add Event", () -> addEvent()));

        JPanel sform = new JPanel(new GridLayout(0, 2, 5, 5));
        sform.setBorder(BorderFactory.createTitledBorder("New session"));
        sform.add(new JLabel("Event:"));     sform.add(eventBox);
        sform.add(new JLabel("Title:"));     sform.add(sessionTitle);
        sform.add(new JLabel("Speaker:"));   sform.add(speakerBox);
        sform.add(new JLabel("Time slot:")); sform.add(sessionTime);
        sform.add(new JLabel("Capacity:"));  sform.add(capacity);
        sform.add(button("Add Session", () -> addSession()));

        JPanel forms = new JPanel(new GridLayout(1, 2, 10, 10));
        forms.add(form);
        forms.add(sform);

        return tab(forms, scroll(eventsArea, "All events and their sessions"));
    }

    private JPanel peopleTab() {
        JPanel a = new JPanel(new GridLayout(0, 2, 5, 5));
        a.setBorder(BorderFactory.createTitledBorder("New attendee"));
        a.add(new JLabel("Name:"));  a.add(attName);
        a.add(new JLabel("Email:")); a.add(attEmail);
        a.add(button("Add Attendee", () -> addAttendee()));

        JPanel s = new JPanel(new GridLayout(0, 2, 5, 5));
        s.setBorder(BorderFactory.createTitledBorder("New speaker"));
        s.add(new JLabel("Name:"));        s.add(spkName);
        s.add(new JLabel("Email:"));       s.add(spkEmail);
        s.add(new JLabel("Bio:"));         s.add(spkBio);
        s.add(new JLabel("Affiliation:")); s.add(spkAffiliation);
        s.add(button("Add Speaker", () -> addSpeaker()));

        JPanel o = new JPanel(new GridLayout(0, 2, 5, 5));
        o.setBorder(BorderFactory.createTitledBorder("New organizer"));
        o.add(new JLabel("Name:"));  o.add(orgName);
        o.add(new JLabel("Email:")); o.add(orgEmail);
        o.add(button("Add Organizer", () -> addOrganizer()));
        o.add(new JLabel());
        o.add(new JLabel("Organizer:")); o.add(organizerBox);
        o.add(button("Show Menu", () -> showOrganizerMenu()));

        JPanel forms = new JPanel(new GridLayout(1, 3, 10, 10));
        forms.add(a);
        forms.add(s);
        forms.add(o);

        return tab(forms, scroll(peopleArea, "All people"));
    }

    private JPanel registrationTab() {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Register an attendee for a session"));
        form.add(new JLabel("Attendee:")); form.add(attendeeBox);
        form.add(new JLabel("Session:"));  form.add(sessionBox);
        form.add(button("Register", () -> register()));
        form.add(messageLabel);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 10));
        buttons.add(button("Attendees of chosen session", () -> showAttendees()));
        buttons.add(button("Schedule of chosen attendee", () -> showSchedule()));

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        return tab(top, scroll(registrationArea, "Result"));
    }

    private JPanel reportsTab() {
        JPanel top = new JPanel(new GridLayout(1, 3, 10, 10));
        top.add(button("Full sessions (all events)", () -> showFullSessions()));
        top.add(button("Available sessions of event:", () -> showAvailableSessions()));
        top.add(reportEventBox);

        return tab(top, scroll(reportArea, "Report"));
    }

    // ================= button actions =================

    private void addEvent() {
        if (!textOk(eventName.getText(), eventDate.getText(), eventLocation.getText())) return;
        Event e = manager.addEvent(eventName.getText().trim(), eventDate.getText().trim(),
                eventLocation.getText().trim());
        if (e == null) {
            showError("Could not create the event.");
            return;
        }
        clear(eventName, eventDate, eventLocation);
        refresh();
    }

    private void addSession() {
        Event event = (Event) eventBox.getSelectedItem();
        Person speaker = (Person) speakerBox.getSelectedItem();
        if (event == null) { showError("Create an event first."); return; }
        if (speaker == null) { showError("Add a speaker first (People tab)."); return; }
        if (!textOk(sessionTitle.getText(), sessionTime.getText())) return;

        Session s = manager.addSession(event.getEventId(), sessionTitle.getText().trim(),
                speaker.getId(), sessionTime.getText().trim(), (Integer) capacity.getValue());
        if (s == null) {
            showError("Could not add the session.");
            return;
        }
        clear(sessionTitle, sessionTime);
        refresh();
    }

    private void addAttendee() {
        if (!textOk(attName.getText(), attEmail.getText())) return;
        if (manager.addAttendee(attName.getText().trim(), attEmail.getText().trim()) == null) {
            showError("Could not add the attendee.");
            return;
        }
        clear(attName, attEmail);
        refresh();
    }

    private void addSpeaker() {
        if (!textOk(spkName.getText(), spkEmail.getText(), spkBio.getText(), spkAffiliation.getText())) return;
        if (manager.addSpeaker(spkName.getText().trim(), spkEmail.getText().trim(),
                spkBio.getText().trim(), spkAffiliation.getText().trim()) == null) {
            showError("Could not add the speaker.");
            return;
        }
        clear(spkName, spkEmail, spkBio, spkAffiliation);
        refresh();
    }

    private void addOrganizer() {
        if (!textOk(orgName.getText(), orgEmail.getText())) return;
        // new id = biggest existing id + 1, so it never clashes with another person
        int id = 1;
        for (Person p : manager.getPeople()) {
            if (p.getId() >= id) id = p.getId() + 1;
        }
        manager.getPeople().add(new Organizer(id, orgName.getText().trim(), orgEmail.getText().trim()));
        clear(orgName, orgEmail);
        refresh();
    }

    private void showOrganizerMenu() {
        Person o = (Person) organizerBox.getSelectedItem();
        if (o == null) { showError("Add an organizer first."); return; }
        JOptionPane.showMessageDialog(this, ((Organizer) o).getMenu(),
                "Organizer menu", JOptionPane.INFORMATION_MESSAGE);
    }

    private void register() {
        Person attendee = (Person) attendeeBox.getSelectedItem();
        Session session = (Session) sessionBox.getSelectedItem();
        if (attendee == null || session == null) {
            showError("You need at least one attendee and one session.");
            return;
        }
        // EventManager does all the checks (full, duplicate) and returns a message
        boolean ok = manager.registerAttendee(attendee.getId(), session.getSessionId());
        messageLabel.setText(manager.getLastMessage());
        messageLabel.setForeground(ok ? new Color(0, 120, 0) : Color.RED);
        refresh();   // seat counts changed
    }

    private void showAttendees() {
        Session session = (Session) sessionBox.getSelectedItem();
        if (session == null) { showError("No session chosen."); return; }
        ArrayList<Attendee> list = manager.getAttendeesInSession(session.getSessionId());
        StringBuilder text = new StringBuilder();
        if (list.isEmpty()) text.append("No attendees registered.");
        for (Attendee a : list) text.append(a).append("\n");
        registrationArea.setText(text.toString());
    }

    private void showSchedule() {
        Person attendee = (Person) attendeeBox.getSelectedItem();
        if (attendee == null) { showError("No attendee chosen."); return; }
        ArrayList<String> list = manager.getPersonalSchedule(attendee.getId());
        StringBuilder text = new StringBuilder();
        if (list.isEmpty()) text.append("No sessions found.");
        for (String line : list) text.append(line).append("\n");
        registrationArea.setText(text.toString());
    }

    private void showFullSessions() {
        showSessions(manager.getFullSessions(), "No full sessions.");
    }

    private void showAvailableSessions() {
        Event event = (Event) reportEventBox.getSelectedItem();
        if (event == null) { showError("Create an event first."); return; }
        showSessions(manager.getAvailableSessions(event.getEventId()), "No available sessions.");
    }

    private void showSessions(ArrayList<Session> list, String emptyText) {
        StringBuilder text = new StringBuilder();
        if (list.isEmpty()) text.append(emptyText);
        for (Session s : list) text.append(s).append("\n");
        reportArea.setText(text.toString());
    }

    // ================= refreshing what is shown =================

    // Reloads every combo box and text area from the EventManager
    private void refresh() {
        int ev = eventBox.getSelectedIndex();
        int sp = speakerBox.getSelectedIndex();
        int at = attendeeBox.getSelectedIndex();
        int se = sessionBox.getSelectedIndex();
        int re = reportEventBox.getSelectedIndex();
        int og = organizerBox.getSelectedIndex();

        eventBox.removeAllItems();
        reportEventBox.removeAllItems();
        speakerBox.removeAllItems();
        attendeeBox.removeAllItems();
        sessionBox.removeAllItems();
        organizerBox.removeAllItems();

        StringBuilder events = new StringBuilder();
        for (Event e : manager.getEvents()) {
            eventBox.addItem(e);
            reportEventBox.addItem(e);
            events.append(e).append("\n");
            for (Session s : e.getSessions()) {
                sessionBox.addItem(s);
                events.append("      ").append(s).append("\n");
            }
        }
        eventsArea.setText(events.toString());

        StringBuilder people = new StringBuilder();
        for (Person p : manager.getPeople()) {
            people.append(p).append("\n");
            if (p instanceof Speaker) speakerBox.addItem(p);
            else if (p instanceof Attendee) attendeeBox.addItem(p);
            else if (p instanceof Organizer) organizerBox.addItem(p);
        }
        peopleArea.setText(people.toString());

        // keep the old choices so they do not jump back to the first item
        keep(eventBox, ev);
        keep(speakerBox, sp);
        keep(attendeeBox, at);
        keep(sessionBox, se);
        keep(reportEventBox, re);
        keep(organizerBox, og);
    }

    private void keep(JComboBox<?> box, int index) {
        if (index >= 0 && index < box.getItemCount()) box.setSelectedIndex(index);
    }

    // ================= small helpers =================

    private JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> action.run());
        return b;
    }

    private JScrollPane scroll(JTextArea area, String title) {
        area.setEditable(false);
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createTitledBorder(title));
        return sp;
    }

    private JPanel tab(JPanel top, JScrollPane center) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(top, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    private void clear(JTextField... fields) {
        for (JTextField f : fields) f.setText("");
    }

    // Same rule as the console App: not empty and no '|' (it is the file separator)
    private boolean textOk(String... texts) {
        for (String t : texts) {
            if (t.trim().isEmpty()) {
                showError("Fields cannot be empty.");
                return false;
            }
            if (t.contains("|")) {
                showError("The '|' character is not allowed.");
                return false;
            }
        }
        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ================= start of the GUI program =================
    public static void main(String[] args) {
        // Metal look and feel respects our colors on every system
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // keep the default look
        }
        UIManager.put("TabbedPane.selected", new Color(196, 181, 253));
        UIManager.put("TabbedPane.contentAreaColor", LIGHT_PURPLE);
        UIManager.put("TabbedPane.focus", PURPLE);
        UIManager.put("OptionPane.background", LIGHT_PURPLE);
        UIManager.put("Panel.background", LIGHT_PURPLE);

        EventManager manager = new EventManager();
        FileManager files = new FileManager("data");
        files.loadAll(manager);   // load the saved data first

        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Event Management System");
            window.add(new EventGUI(manager));
            window.setSize(900, 600);
            window.setLocationRelativeTo(null);
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // save the files when the window is closed
            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    files.saveAll(manager);
                }
            });
            window.setVisible(true);
        });
    }
}