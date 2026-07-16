package player;

import java.util.ArrayList;
import java.util.List;

public class Player {

    // =====================================================
    // PLAYER DATA
    // =====================================================

    private final String name;
    private final String idNumber;
    private final String password;
    private int highestScore;
    private int gamesPlayed;
    private int wins;
    private int losses;
    private final ArrayList<Integer> scoreHistory;

    // =====================================================
    // PLAYER INITIALIZATION
    // =====================================================

    public Player(String name, String idNumber, String password) {
        this(name, idNumber, password, 0, 0, 0, 0, new ArrayList<>());
    }

    public Player(String name, String idNumber, String password, int highestScore,
                  int gamesPlayed, int wins, int losses, List<Integer> scoreHistory) {
        this.name = clean(name);
        this.idNumber = clean(idNumber);
        this.password = clean(password);
        this.highestScore = highestScore;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
        this.losses = losses;
        this.scoreHistory = new ArrayList<>(scoreHistory);
    }

    // =====================================================
    // PLAYER DATA ACCESS
    // =====================================================

    public String getName() {
        return name;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getPassword() {
        return password;
    }

    public int getHighestScore() {
        return highestScore;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public List<Integer> getScoreHistory() {
        return new ArrayList<>(scoreHistory);
    }

    // =====================================================
    // SCORE UPDATE
    // =====================================================

    public void recordGame(int score, boolean won) {
        gamesPlayed++;
        highestScore = Math.max(highestScore, score);
        scoreHistory.add(score);
        if (won) {
            wins++;
        } else {
            losses++;
        }
    }

    // =====================================================
    // SAVE / LOAD SCORE
    // =====================================================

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
                String.valueOf(wins),
                String.valueOf(losses),
                history.toString()
        );
    }

    public static Player fromLine(String line) {
        String[] parts = line.split("\\|", -1);

        try {
            if (parts.length >= 8) {
                return new Player(
                        parts[0],
                        parts[1],
                        parts[2],
                        Integer.parseInt(parts[3]),
                        Integer.parseInt(parts[4]),
                        Integer.parseInt(parts[5]),
                        Integer.parseInt(parts[6]),
                        parseHistory(parts[7])
                );
            }

            // Backward compatibility with older saved formats:
            // name|id|highest|games|history
            if (parts.length >= 5) {
                int highestScore = Integer.parseInt(parts[2]);
                int gamesPlayed = Integer.parseInt(parts[3]);
                List<Integer> history = parseHistory(parts[4]);
                int wins = countWins(history);
                int losses = Math.max(0, gamesPlayed - wins);
                return new Player(parts[0], parts[1], parts[1], highestScore, gamesPlayed, wins, losses, history);
            }
        } catch (NumberFormatException exception) {
            return null;
        }

        return null;
    }

    // =====================================================
    // PLAYER VALIDATION
    // =====================================================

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

    private static int countWins(List<Integer> history) {
        int wins = 0;
        for (int score : history) {
            if (score > 0) {
                wins++;
            }
        }
        return wins;
    }

    public static String clean(String text) {
        return text == null ? "" : text.replace("|", "").replace(",", "").trim();
    }
}
