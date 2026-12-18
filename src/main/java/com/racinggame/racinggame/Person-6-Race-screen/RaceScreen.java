package com.racinggame.racinggame;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import static com.racinggame.racinggame.HelloApplication.*;

public class RaceScreen {
    private static final Set<KeyCode> DRIVING_KEYS = EnumSet.of(
            KeyCode.W, KeyCode.A, KeyCode.S, KeyCode.D,
            KeyCode.UP, KeyCode.LEFT, KeyCode.DOWN, KeyCode.RIGHT);
    private final Set<KeyCode> heldKeys = EnumSet.noneOf(KeyCode.class);

    private final Stage stage;
    private final int totalLaps;
    private final Driver first;
    private final Driver second;

    private final EventHandler<KeyEvent> pressed = this::keyPressed;
    private final EventHandler<KeyEvent> released = this::keyReleased;
    private final ChangeListener<Boolean> focusChanged = (observable, before, focused) -> {
        if (!focused) {
            releaseInputOnBlur();
        }
    };
    private final ChangeListener<Boolean> showingChanged = (observable, before, showing) -> {
        if (!showing) {
            detach();
        }
    };

    private Scene scene;
    private CarArt firstArt;
    private CarArt secondArt;
    private Label firstStatus;
    private Label secondStatus;
    private Label firstSpeed;
    private Label secondSpeed;
    private Label firstEffect;
    private Label secondEffect;
    private Label clock;
    private Label count;
    private StackPane overlay;
    private Button pauseButton;
    private boolean paused;
    private boolean finished;
    private boolean escapeDown;
    private double countdown = 3;
    private double elapsed;
    private final RaceTimer timer = new RaceTimer(this::step);

    public RaceScreen(Stage stage, String player1Vehicle, String player2Vehicle, int totalLaps) {
        this(stage, parseVehicle(player1Vehicle), parseVehicle(player2Vehicle), Math.clamp(totalLaps, 1, 5));
    }

    RaceScreen(Stage stage, Vehicle player1Vehicle, Vehicle player2Vehicle, Integer totalLaps) {
        if (player1Vehicle == null || player2Vehicle == null) {
            throw new IllegalArgumentException("Choose a vehicle for both players.");
        }
        if (totalLaps == null || totalLaps < 1 || totalLaps > 5) {
            throw new IllegalArgumentException("Choose between 1 and 5 laps.");
        }
        this.stage = stage;
        this.totalLaps = totalLaps;
        first = new Driver(player1Vehicle, 415, 69);
        second = new Driver(player2Vehicle, 415, 115);
    }

    public void show() {
        TrackView track = new TrackView();
        firstArt = new CarArt(first.getVehicle(), CarArt.PLAYER_ONE);
        secondArt = new CarArt(second.getVehicle(), CarArt.PLAYER_TWO);
        track.addCar(firstArt);
        track.addCar(secondArt);

        count = label("3", "countdown");
        count.setMouseTransparent(true);
        overlay = new StackPane();
        overlay.setVisible(false);

        StackPane raceArea = new StackPane(track, count, overlay);
        raceArea.setPadding(new Insets(0, 28, 0, 28));
        raceArea.setFocusTraversable(true);

        firstStatus = label("", "hud-status");
        secondStatus = label("", "hud-status");
        firstSpeed = label("", "hud-speed", "player-one");
        secondSpeed = label("", "hud-speed", "player-two");
        firstEffect = label("", "effect-tag");
        secondEffect = label("", "effect-tag");
        firstEffect.setVisible(false);
        secondEffect.setVisible(false);
        clock = label("00:00.0", "race-clock");

        HBox firstLine = new HBox(9, firstSpeed, firstEffect);
        HBox secondLine = new HBox(9, secondEffect, secondSpeed);
        firstLine.setAlignment(Pos.CENTER_LEFT);
        secondLine.setAlignment(Pos.CENTER_RIGHT);
        VBox p1 = new VBox(2, label("P1  /  " + first.getVehicle(), "player-one"), firstLine, firstStatus);
        VBox p2 = new VBox(2, label("P2  /  " + second.getVehicle(), "player-two"), secondLine, secondStatus);
        p1.getStyleClass().addAll("driver-hud", "driver-one");
        p2.getStyleClass().addAll("driver-hud", "driver-two");
        p2.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(p1, Priority.ALWAYS);
        HBox.setHgrow(p2, Priority.ALWAYS);
        p1.setMaxWidth(Double.MAX_VALUE);
        p2.setMaxWidth(Double.MAX_VALUE);
        p1.setPrefWidth(340);
        p2.setPrefWidth(340);
        VBox timeBox = new VBox(5, label("RACE TIME", "eyebrow"), clock);
        timeBox.setAlignment(Pos.CENTER);
        timeBox.setMinWidth(180);
        HBox hud = new HBox(12, p1, timeBox, p2);
        hud.setAlignment(Pos.CENTER);
        hud.getStyleClass().add("header");

        pauseButton = button("Pause  /  Esc", "button-secondary", this::pause);
        HBox footer = new HBox(12, label("PIT DISTRICT", "eyebrow"), spacer(), courseLegend(),
                spacer(), pauseButton);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("footer");

        BorderPane root = new BorderPane(raceArea, hud, null, footer, null);
        setScreen(stage, "Turbo Stop | Race", root);
        scene = stage.getScene();
        scene.addEventFilter(KeyEvent.KEY_PRESSED, pressed);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, released);
        stage.focusedProperty().addListener(focusChanged);
        stage.showingProperty().addListener(showingChanged);
        if (!stage.isShowing()) {
            stage.show();
        }
        raceArea.requestFocus();
        refresh();
        timer.start();
    }

    private void step(double dt) {
        if (countdown > 0) {
            countdown = Math.max(0, countdown - dt);
            count.setText(countdown > 0 ? Integer.toString((int) Math.ceil(countdown)) : "GO!");
            return;
        }

        elapsed += dt;
        count.setVisible(elapsed < .68);
        drive(first, dt, KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D);
        drive(second, dt, KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT);
        refresh();

        if (first.getLaps() == totalLaps || second.getLaps() == totalLaps) {
            finishRace();
        }
    }

    private void drive(Driver driver, double dt, KeyCode accelerate, KeyCode brake,
                       KeyCode left, KeyCode right) {
        int steer = 0;
        if (heldKeys.contains(right)) {
            steer++;
        }
        if (heldKeys.contains(left)) {
            steer--;
        }
        driver.update(dt, elapsed, heldKeys.contains(accelerate), heldKeys.contains(brake), steer);
    }

    private void refresh() {
        firstArt.position(first.getX(), first.getY(), Math.toDegrees(first.getHeading()));
        secondArt.position(second.getX(), second.getY(), Math.toDegrees(second.getHeading()));
        firstStatus.setText(status(first));
        secondStatus.setText(status(second));
        firstSpeed.setText(speedText(first));
        secondSpeed.setText(speedText(second));
        updateEffect(first, firstArt, firstEffect);
        updateEffect(second, secondArt, secondEffect);
        clock.setText(formatTime(elapsed));
    }

    private String status(Driver driver) {
        if (driver.getLaps() == totalLaps) {
            return "Laps " + totalLaps + "/" + totalLaps + "   ·   Finished";
        }
        String gate = "Checkpoint " + (driver.getNextGate() + 1);
        if (driver.getNextGate() == Circuit.getGateCount() - 1) {
            gate = "Finish line";
        }
        return "Laps " + driver.getLaps() + "/" + totalLaps + "   ·   " + gate;
    }

    private static String speedText(Driver driver) {
        return Math.round(Math.abs(driver.getSpeed()) / 1.32) + " km/h";
    }

    private static void updateEffect(Driver driver, CarArt sprite, Label badge) {
        Effect effect = driver.effect();
        sprite.showEffect(effect);
        String text = "";
        if (effect == Effect.TURBO) {
            text = "TURBO";
        } else if (effect == Effect.SLOW) {
            text = "TIRE HIT";
        } else if (effect == Effect.SLIP) {
            text = "SLIPPING";
        }
        if (!text.equals(badge.getText())) {
            badge.getStyleClass().setAll("label", "effect-tag", "effect-" + effect.name().toLowerCase(Locale.ROOT));
            badge.setText(text);
            badge.setVisible(effect != Effect.NONE);
        }
    }

    private void keyPressed(KeyEvent event) {
        KeyCode key = event.getCode();
        if (key == KeyCode.ESCAPE && !finished) {
            if (!escapeDown) {
                escapeDown = true;
                if (paused) {
                    resume();
                } else {
                    pause();
                }
            }
            event.consume();
        } else if (DRIVING_KEYS.contains(key) && !paused && !finished) {
            heldKeys.add(key);
            event.consume();
        }
    }

    private void keyReleased(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            escapeDown = false;
        }
        heldKeys.remove(event.getCode());
    }

    private void releaseInputOnBlur() {
        heldKeys.clear();
        escapeDown = false;
        pause();
    }

    private void pause() {
        if (paused || finished || overlay == null) {
            return;
        }

        paused = true;
        timer.stop();
        heldKeys.clear();
        if (countdown == 0) {
            count.setVisible(false);
        }
        Button resume = button("Resume race", "button-primary", this::resume);
        HBox actions = new HBox(10, resume, button("Garage", "button-secondary", this::backToGarage));
        showOverlay("Race paused", "Resume when both players are ready.", actions);
        resume.requestFocus();
    }

    private void resume() {
        paused = false;
        overlay.setVisible(false);
        pauseButton.setDisable(false);
        count.setVisible(countdown > 0);
        overlay.getParent().requestFocus();
        timer.start();
    }

    private void finishRace() {
        finished = true;
        timer.stop();
        heldKeys.clear();
        count.setVisible(false);
        String title;
        if (first.getLaps() == totalLaps && second.getLaps() == totalLaps) {
            title = "Dead heat!";
        } else {
            title = first.getLaps() == totalLaps ? "Player 1 wins!" : "Player 2 wins!";
        }

        Button rematch = button("Rematch", "button-primary", () -> {
            detach();
            new RaceScreen(stage, first.getVehicle(), second.getVehicle(), totalLaps).show();
        });
        String detail = "Race time  " + formatTime(elapsed) + "\n"
                + "P1 best lap  " + best(first) + "     •     P2 best lap  " + best(second);
        HBox actions = new HBox(10, rematch, button("Garage", "button-secondary", this::backToGarage),
                button("Home", "button-secondary", () -> {
                    detach();
                    showMenu(stage);
                }));
        showOverlay(title, detail, actions);
        rematch.requestFocus();
    }

    private void showOverlay(String title, String detail, HBox actions) {
        VBox panel = new VBox(16, label(title, "page-title"), label(detail, "overlay-detail"), actions);
        panel.setAlignment(Pos.CENTER);
        panel.setMaxSize(470, VBox.USE_PREF_SIZE);
        panel.getStyleClass().add("overlay-panel");
        actions.setAlignment(Pos.CENTER);
        overlay.getChildren().setAll(panel);
        overlay.getStyleClass().setAll("race-overlay");
        overlay.setVisible(true);
        pauseButton.setDisable(true);
    }

    private void backToGarage() {
        detach();
        new VehicleSelection(stage, first.getVehicle(), second.getVehicle(), totalLaps).show();
    }

    private void detach() {
        timer.stop();
        heldKeys.clear();
        if (scene != null) {
            scene.removeEventFilter(KeyEvent.KEY_PRESSED, pressed);
            scene.removeEventFilter(KeyEvent.KEY_RELEASED, released);
        }
        stage.focusedProperty().removeListener(focusChanged);
        stage.showingProperty().removeListener(showingChanged);
    }

    private static String best(Driver driver) {
        return Double.isFinite(driver.getBestLap()) ? formatTime(driver.getBestLap()) : "—";
    }

    private static String formatTime(double seconds) {
        int tenths = (int) (seconds * 10);
        return String.format(Locale.ROOT, "%02d:%02d.%d", tenths / 600, (tenths / 10) % 60, tenths % 10);
    }

    private static Vehicle parseVehicle(String name) {
        for (Vehicle vehicle : Vehicle.availableVehicles()) {
            if (vehicle.toString().equals(name)) {
                return vehicle;
            }
        }
        return Vehicle.SPORTS_CAR;
    }
}
