package virtuallab;

import java.io.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Central data persistence via Java serialization.
 * Thread-safe Singleton + no duplication logic.
 */
public class DataStore implements Serializable {
    private static final long serialVersionUID = 3L;

    private static DataStore instance;
    private static final String FILE = "data.ser";

    public Map<String, User> users = new HashMap<>();
    public Map<String, StudentRecord> records = new HashMap<>();

    private DataStore() {
        // default seed values
        users.putIfAbsent("admin", new User("admin", "admin", Role.ADMIN));
        users.putIfAbsent("student", new User("student", "student", Role.STUDENT));
        records.putIfAbsent("student", new StudentRecord("student"));
    }

    /**
     * Singleton accessor
     */
    public static synchronized DataStore getInstance() {
        if (instance == null) {
            load();    // load first time
        }
        return instance;
    }

    /**
     * Load datastore from file, or create new if not exists.
     */
    public static synchronized void load() {
        File f = new File(FILE);
        if (!f.exists()) {
            instance = new DataStore();
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE))) {
            instance = (DataStore) ois.readObject();
            System.out.println("DataStore loaded.");
        } catch (Exception e) {
            System.out.println("Failed to load, creating new datastore");
            instance = new DataStore();
        }
    }

    /**
     * Save the datastore state.
     */
    public synchronized void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {
            oos.writeObject(this);
            System.out.println("DataStore saved.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Create user if not exists.
     */
    public synchronized User createUser(String username, String password, Role role) {
        if (users.containsKey(username))
            return null;

        User u = new User(username, password, role);
        users.put(username, u);

        if (role == Role.STUDENT)
            records.putIfAbsent(username, new StudentRecord(username));

        save();
        return u;
    }

    /**
     * Central place to add quiz score (avoids duplicates)
     */
    public synchronized void addScore(String username, ScoreEntry entry) {
        records.putIfAbsent(username, new StudentRecord(username));
        StudentRecord rec = records.get(username);
        rec.addEntry(entry);
        save();
    }
}
