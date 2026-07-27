package audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;

public class AudioManager {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    // Audio file names must match the resources in src/main/resources/sounds.
    private static final boolean AUDIO_ENABLED = true;
    private static final String MENU_MUSIC_FILE = "number 1.mp3";
    private static final String GAMEPLAY_MUSIC_FILE = "number 2.mp3";

    private final MediaPlayer menuMusicPlayer;
    private final MediaPlayer gameplayMusicPlayer;

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // Audio is controlled by screen-state methods in GamePane.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    // Loads the menu and gameplay music players.
    public AudioManager() {
        menuMusicPlayer = createSoundPlayer(MENU_MUSIC_FILE, true);
        gameplayMusicPlayer = createSoundPlayer(GAMEPLAY_MUSIC_FILE, true);
    }

    // Starts the menu music loop and stops gameplay music.
    public void playMenuMusic() {
        if (!AUDIO_ENABLED) {
            return;
        }

        playExclusiveLoop(menuMusicPlayer, gameplayMusicPlayer);
    }

    // Starts the gameplay music loop and stops menu music.
    public void playGameplayMusic() {
        if (!AUDIO_ENABLED) {
            return;
        }

        playExclusiveLoop(gameplayMusicPlayer, menuMusicPlayer);
    }

    // Stops every active sound player.
    public void stopAllSounds() {
        if (!AUDIO_ENABLED) {
            return;
        }

        stopMenuMusic();
        stopGameplayMusic();
    }

    // Creates a media player for one sound file.
    private MediaPlayer createSoundPlayer(String fileName, boolean loop) {
        String source = getSoundSource(fileName);
        if (source == null) {
            return null;
        }

        try {
            MediaPlayer player = new MediaPlayer(new Media(source));
            if (loop) {
                player.setCycleCount(MediaPlayer.INDEFINITE);
            }
            return player;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    // Finds a sound file from resources or the development folder.
    private String getSoundSource(String fileName) {
        URL resource = getClass().getResource("/sounds/" + fileName);
        if (resource != null) {
            return resource.toExternalForm();
        }

        String[] possiblePaths = {
                "src/main/resources/sounds/" + fileName
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                return file.toURI().toString();
            }
        }

        return null;
    }

    // Plays a looping media player from the beginning.
    private void playLoop(MediaPlayer player) {
        if (player == null || player.getStatus() == MediaPlayer.Status.PLAYING) {
            return;
        }

        player.seek(Duration.ZERO);
        player.play();
    }

    // Plays one loop while stopping the other loop.
    private void playExclusiveLoop(MediaPlayer playerToPlay, MediaPlayer playerToStop) {
        stopPlayer(playerToStop);
        playLoop(playerToPlay);
    }

    // Stops and rewinds the menu music.
    private void stopMenuMusic() {
        stopPlayer(menuMusicPlayer);
    }

    // Stops and rewinds the gameplay music.
    private void stopGameplayMusic() {
        stopPlayer(gameplayMusicPlayer);
    }

    // Stops and rewinds a media player when it exists.
    private void stopPlayer(MediaPlayer player) {
        if (player != null) {
            player.stop();
            player.seek(Duration.ZERO);
        }
    }
}
