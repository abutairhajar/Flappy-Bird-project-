# Flappy Bird - Angry Bird JavaFX Project

This is a beginner-friendly JavaFX game project. The graphics are drawn with simple JavaFX shapes, so there are no copied game assets.

## Files

- `main/src/Main.java` starts the JavaFX application.
- `main/src/GamePane.java` contains the game loop, keyboard input, score, collision checks, drawing, and sounds.
- `main/src/Bird.java` draws and moves the original red angry-style bird character.
- `main/src/Pipe.java` creates and moves the green pipe obstacles.

## IntelliJ IDEA Setup

1. Install a JDK, for example JDK 17 or newer.
2. Download JavaFX SDK from Gluon: https://gluonhq.com/products/javafx/
3. Open this folder in IntelliJ IDEA.
4. Go to `File > Project Structure > Libraries`.
5. Click `+`, choose `Java`, then select the JavaFX SDK `lib` folder.
6. Apply the changes.
7. Open `main/src/Main.java`.
8. Run `Main`.

If IntelliJ asks for VM options, add this, changing the path to your JavaFX SDK:

```text
--module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls,javafx.media
```

The `javafx.media` module is needed for sound.

## Sound Files

Create this folder if it does not exist:

```text
src/main/resources/sounds/
```

Put these files inside it:

```text
background.mp3
jump.wav
death.wav
```

The game also checks `main/src/main/resources/sounds/` as a fallback. If any sound file is missing, the game prints a message and continues running.

## Controls

- Press `SPACE` to start.
- Press `SPACE` to jump.
- Avoid the pipes, ground, and top of the screen.
- Press `R` after game over to restart.

## Required Features Included

- JavaFX `Application`, `Stage`, `Scene`, and `Pane`
- `AnimationTimer` game loop
- `ArrayList<Pipe>` obstacles
- `Bounds` collision detection
- Random pipe gaps
- Score increases after passing pipes
- Game over and restart screen
- Background music, jump sound, and death sound with safe missing-file handling
