package player;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PlayerManager {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    // This manager has no visual UI code.

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // Login input is collected by GamePane and checked here.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    private final Path playersFile;
    private final ArrayList<Player> players = new ArrayList<>();

    // Stores the file path used for player data.
    public PlayerManager(Path playersFile) {
        this.playersFile = playersFile;
    }

    // Loads all saved players from the file.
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

    // Saves all players to the file.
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

    // Returns a copy of all loaded players.
    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    // Creates and saves a player when the name and ID are unused.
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

    // Finds a player with matching login details.
    public Player login(String name, String password) {
        Player player = findByName(name);
        if (player != null && player.getPassword().equals(password)) {
            return player;
        }
        return null;
    }

    // Finds a player by name.
    public Player findByName(String name) {
        for (Player player : players) {
            if (player.getName().equalsIgnoreCase(Player.clean(name))) {
                return player;
            }
        }
        return null;
    }

    // Finds a player by ID number.
    public Player findByIdNumber(String idNumber) {
        for (Player player : players) {
            if (player.getIdNumber().equalsIgnoreCase(Player.clean(idNumber))) {
                return player;
            }
        }
        return null;
    }

    // Returns players sorted by highest score.
    public List<Player> getTopPlayers() {
        ArrayList<Player> sorted = new ArrayList<>(players);
        sorted.sort(Comparator.comparingInt(Player::getHighestScore).reversed());
        return sorted;
    }
}
