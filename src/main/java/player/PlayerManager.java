package player;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PlayerManager {

    // =====================================================
    // PLAYER STORAGE
    // =====================================================

    private final Path playersFile;
    private final ArrayList<Player> players = new ArrayList<>();

    // =====================================================
    // PLAYER INITIALIZATION
    // =====================================================

    public PlayerManager(Path playersFile) {
        this.playersFile = playersFile;
    }

    // =====================================================
    // SAVE / LOAD SCORE
    // =====================================================

    public void loadPlayers() {
        players.clear();

        try {
            if (Files.exists(playersFile)) {
                List<String> lines = Files.readAllLines(playersFile);
                for (String line : lines) {
                    Player player = Player.fromLine(line);
                    if (player != null) {
                        players.add(player);
                    }
                }
            }
        } catch (Exception exception) {
            System.out.println("Could not load players file.");
        }
    }

    public void savePlayers() {
        try {
            ArrayList<String> lines = new ArrayList<>();
            for (Player player : players) {
                lines.add(player.toLine());
            }
            Files.write(playersFile, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception exception) {
            System.out.println("Could not save players file.");
        }
    }

    // =====================================================
    // PLAYER DATA
    // =====================================================

    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    // =====================================================
    // PLAYER LOGIN
    // =====================================================

    public Player createPlayer(String name, String idNumber, String password) {
        if (findByName(name) != null) {
            return null;
        }
        if (findByIdNumber(idNumber) != null) {
            return null;
        }

        Player player = new Player(name, idNumber, password);
        players.add(player);
        savePlayers();
        return player;
    }

    public Player login(String name, String password) {
        Player player = findByName(name);
        if (player != null && player.getPassword().equals(password)) {
            return player;
        }
        return null;
    }

    // =====================================================
    // PLAYER VALIDATION
    // =====================================================

    public Player findByName(String name) {
        for (Player player : players) {
            if (player.getName().equalsIgnoreCase(Player.clean(name))) {
                return player;
            }
        }
        return null;
    }

    public Player findByIdNumber(String idNumber) {
        for (Player player : players) {
            if (player.getIdNumber().equalsIgnoreCase(Player.clean(idNumber))) {
                return player;
            }
        }
        return null;
    }

    // =====================================================
    // LEADERBOARD
    // =====================================================

    public List<Player> getTopPlayers() {
        ArrayList<Player> sorted = new ArrayList<>(players);
        sorted.sort(Comparator.comparingInt(Player::getHighestScore).reversed());
        return sorted;
    }
}
