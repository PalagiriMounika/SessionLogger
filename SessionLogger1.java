import java.io.*;
import java.util.*;

public class SessionLogger1 {

    // === Constants ===
    static final int MAX_SESSIONS = 100;
    static final String STORAGE_FILE = "session_log.txt";

    // === Enum ===
    enum Difficulty {
        EASY, MEDIUM, HARD
    }

    // === Session Class ===
    static class Session {
        String topic;
        String language;
        float hours;
        Difficulty difficulty;

        Session(String topic, String language, float hours, Difficulty difficulty) {
            this.topic = topic;
            this.language = language;
            this.hours = hours;
            this.difficulty = difficulty;
        }
    }

    // === Global Storage ===
    static List<Session> sessions = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    // === Main Method ===
    public static void main(String[] args) {
        loadSessionsFromFile();
        int choice;

        do {
            System.out.println("\n==== Coding Practice Session Logger ====");
            System.out.println("1. Log a new session");
            System.out.println("2. View session summary");
            System.out.println("3. View progress analysis");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            choice = sc.nextInt();
            sc.nextLine(); // clear buffer

            switch (choice) {
                case 1 -> logSession();
                case 2 -> aggregateSessions();
                case 3 -> showProgressSummary();
                case 4 -> System.out.println("Exiting... Happy Coding!");
                default -> System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 4);
    }

    // === Log New Session ===
    static void logSession() {
        System.out.println("\n--- Log New Session ---");

        System.out.print("Enter programming topic: ");
        String topic = sc.nextLine();

        System.out.print("Enter programming language: ");
        String language = sc.nextLine();

        System.out.print("Enter number of hours spent: ");
        float hours = sc.nextFloat();
        sc.nextLine();

        Difficulty difficulty = analyzeDifficulty(hours);
        Session s = new Session(topic, language, hours, difficulty);

        sessions.add(s);
        saveSessionToFile(s);
    }

    // === Analyze Difficulty ===
    static Difficulty analyzeDifficulty(float hours) {
        System.out.println("\nSelect Difficulty:");
        System.out.println("1. Easy\n2. Medium\n3. Hard");
        System.out.print("Enter your choice: ");

        int userChoice = sc.nextInt();
        sc.nextLine();

        Difficulty systemDifficulty;
        if (hours < 2)
            systemDifficulty = Difficulty.EASY;
        else if (hours <= 4)
            systemDifficulty = Difficulty.MEDIUM;
        else
            systemDifficulty = Difficulty.HARD;

        Difficulty userDifficulty = getDifficultyFromInput(userChoice);

        if (userDifficulty != systemDifficulty) {
            System.out.println(
                    "System suggests " + systemDifficulty +
                            " based on hours. Your input: " + userDifficulty +
                            ". Please review.");
        }

        return userDifficulty;
    }

    // === Aggregate Sessions ===
    static void aggregateSessions() {
        System.out.println("\n--- Session Summary ---");

        Map<String, Float> topicHours = new HashMap<>();
        float totalHours = 0;

        for (Session s : sessions) {
            topicHours.put(
                    s.topic,
                    topicHours.getOrDefault(s.topic, 0f) + s.hours);
            totalHours += s.hours;
        }

        for (String topic : topicHours.keySet()) {
            System.out.printf("Topic: %s | Total Hours: %.2f%n",
                    topic, topicHours.get(topic));
        }

        System.out.printf("Overall Total Hours: %.2f%n", totalHours);
    }

    // === Progress Summary ===
    static void showProgressSummary() {
        int easy = 0, medium = 0, hard = 0;
        Map<String, Float> topicHours = new HashMap<>();

        for (Session s : sessions) {
            switch (s.difficulty) {
                case EASY -> easy++;
                case MEDIUM -> medium++;
                case HARD -> hard++;
            }

            topicHours.put(
                    s.topic,
                    topicHours.getOrDefault(s.topic, 0f) + s.hours);
        }

        System.out.println("\n===== Coding Progress Summary =====");
        System.out.println("Total Easy Sessions: " + easy);
        System.out.println("Total Medium Sessions: " + medium);
        System.out.println("Total Hard Sessions: " + hard);

        System.out.println("\n--- Hours Spent Per Topic ---");
        for (String topic : topicHours.keySet()) {
            System.out.printf("%s: %.2f hours%n",
                    topic, topicHours.get(topic));
        }
    }

    // === Save to File ===
    static void saveSessionToFile(Session s) {
        try (FileWriter fw = new FileWriter(STORAGE_FILE, true)) {
            fw.write(s.topic + "," + s.language + "," + s.hours + "," + s.difficulty + "\n");
            System.out.println("Session saved to file successfully.");
        } catch (IOException e) {
            System.out.println("Error writing to file!");
        }
    }

    // === Load from File ===
    static void loadSessionsFromFile() {
        File file = new File(STORAGE_FILE);
        if (!file.exists()) {
            System.out.println("No existing session data found.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Session s = new Session(
                        data[0],
                        data[1],
                        Float.parseFloat(data[2]),
                        Difficulty.valueOf(data[3]));
                sessions.add(s);
            }
            System.out.println("Loaded " + sessions.size() + " previous sessions from file.");
        } catch (IOException e) {
            System.out.println("Error reading file!");
        }
    }

    // === Convert User Choice ===
    static Difficulty getDifficultyFromInput(int choice) {
        return switch (choice) {
            case 1 -> Difficulty.EASY;
            case 2 -> Difficulty.MEDIUM;
            case 3 -> Difficulty.HARD;
            default -> {
                System.out.println("Invalid choice. Defaulting to EASY.");
                yield Difficulty.EASY;
            }
        };
    }
}
