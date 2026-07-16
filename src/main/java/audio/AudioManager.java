package audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;

public class AudioManager {

    // =====================================================
    // AUDIO CONTROL
    // =====================================================

    private static final boolean AUDIO_ENABLED = true;
    private static final String MENU_MUSIC_FILE = "number 1.mp3";
    private static final String GAMEPLAY_MUSIC_FILE = "number 2.mp3";

    // =====================================================
    // MENU MUSIC
    // =====================================================

    private final MediaPlayer menuMusicPlayer;

    // =====================================================
    // GAMEPLAY MUSIC
    // =====================================================

    private final MediaPlayer gameplayMusicPlayer;

    // =====================================================
    // AUDIO FILE PATHS
    // =====================================================

    public AudioManager() {
        menuMusicPlayer = createSoundPlayer(MENU_MUSIC_FILE, true);
        gameplayMusicPlayer = createSoundPlayer(GAMEPLAY_MUSIC_FILE, true);
    }

    // =====================================================
    // MENU MUSIC
    // =====================================================

    public void playMenuMusic() {
        if (!AUDIO_ENABLED) {
            return;
        }

        playExclusiveLoop(menuMusicPlayer, gameplayMusicPlayer);
    }

    // =====================================================
    // GAMEPLAY MUSIC
    // =====================================================

    public void playGameplayMusic() {
        if (!AUDIO_ENABLED) {
            return;
        }

        playExclusiveLoop(gameplayMusicPlayer, menuMusicPlayer);
    }

    // =====================================================
    // SCORE SOUND
    // =====================================================

    // No score sound is currently used by the game.

    // =====================================================
    // JUMP SOUND
    // =====================================================

    // No jump sound is currently used by the game.

    // =====================================================
    // COLLISION SOUND
    // =====================================================

    // No collision sound is currently used by the game.

    // =====================================================
    // AUDIO CONTROL
    // =====================================================

    public void stopAllSounds() {
        if (!AUDIO_ENABLED) {
            return;
        }

        stopMenuMusic();
        stopGameplayMusic();
    }

    // =====================================================
    // AUDIO FILE PATHS
    // =====================================================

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

    // =====================================================
    // AUDIO CONTROL
    // =====================================================

    private void playLoop(MediaPlayer player) {
        if (player == null || player.getStatus() == MediaPlayer.Status.PLAYING) {
            return;
        }

        player.seek(Duration.ZERO);
        player.play();
    }

    private void playExclusiveLoop(MediaPlayer playerToPlay, MediaPlayer playerToStop) {
        stopPlayer(playerToStop);
        playLoop(playerToPlay);
    }

    private void stopMenuMusic() {
        stopPlayer(menuMusicPlayer);
    }

    private void stopGameplayMusic() {
        stopPlayer(gameplayMusicPlayer);
    }

    private void stopPlayer(MediaPlayer player) {
        if (player != null) {
            player.stop();
            player.seek(Duration.ZERO);
        }
    }
}
