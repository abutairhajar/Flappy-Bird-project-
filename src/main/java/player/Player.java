package player;

import java.util.ArrayList;
import java.util.List;

public class Player {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    // This data class has no visual UI code.

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // This data class has no direct input handlers.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    private final String name;
    private final String idNumber;
    private final String password;
    private int highestScore;
    private int gamesPlayed;
    private final ArrayList<Integer> scoreHistory;

    // Creates a new player with no saved scores yet.
    public Player(String name, String idNumber, String password) {
        this(name, idNumber, password, 0, 0, new ArrayList<>());
    }

    // Creates a player from saved account and score data.
    public Player(String name, String idNumber, String password, int highestScore,
                  int gamesPlayed, List<Integer> scoreHistory) {
        this.name = clean(name);
        this.idNumber = clean(idNumber);
        this.password = clean(password);
        this.highestScore = highestScore;
        this.gamesPlayed = gamesPlayed;
        this.scoreHistory = new ArrayList<>(scoreHistory);
    }

    // Returns the player's display name.
    public String getName() {
        return name;
    }

    // Returns the player's ID number.
    public String getIdNumber() {
        return idNumber;
    }

    // Returns the player's password.
    public String getPassword() {
        return password;
    }

    // Returns the player's best score.
    public int getHighestScore() {
        return highestScore;
    }

    // Returns how many games the player has finished.
    public int getGamesPlayed() {
        return gamesPlayed;
    }

    // Returns a copy of the player's score history.
    public List<Integer> getScoreHistory() {
        return new ArrayList<>(scoreHistory);
    }

    // Records a finished game and updates the best score.
    public void recordGame(int score) {
        gamesPlayed++;
        highestScore = Math.max(highestScore, score);
        scoreHistory.add(score);
    }

    // Converts the player into one saved line.
    public String toLine() {
        StringBuilder history = new StringBuilder();
        for (int i = 0; i < scoreHistory.size(); i++) {
            if (i > 0) {
                history.append(",");
            }
            history.append(scoreHistory.get(i));
        }

        return String.join("|",
                name,
                idNumber,
                password,
                String.valueOf(highestScore),
                String.valueOf(gamesPlayed),
                history.toString()
        );
    }

    // Creates a player from one saved line.
    public static Player fromLine(String line) {
        String[] parts = line.split("\\|", -1);

        try {
            if (parts.length >= 6) {
                return new Player(
                        parts[0],
                        parts[1],
                        parts[2],
                        Integer.parseInt(parts[3]),
                        Integer.parseInt(parts[4]),
                        parseHistory(parts[5])
                );
            }
        } catch (NumberFormatException exception) {
            return null;
        }

        return null;
    }

    // Parses the saved score history list.
    private static List<Integer> parseHistory(String text) {
        ArrayList<Integer> history = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return history;
        }

        String[] scores = text.split(",");
        for (String score : scores) {
            if (!score.isBlank()) {
                history.add(Integer.parseInt(score.trim()));
            }
        }
        return history;
    }

    // Cleans text before it is stored in the players file.
    public static String clean(String text) {
        return text == null ? "" : text.replace("|", "").replace(",", "").trim();
    }
}
