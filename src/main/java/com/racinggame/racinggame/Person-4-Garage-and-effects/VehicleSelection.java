package com.racinggame.racinggame;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import static com.racinggame.racinggame.HelloApplication.*;

public class VehicleSelection {
    private final Stage stage;
    private final Vehicle first;
    private final Vehicle second;
    private final int laps;

    public VehicleSelection(Stage stage) {
        this(stage, Vehicle.SPORTS_CAR, Vehicle.SPORTS_CAR, 3);
    }

    VehicleSelection(Stage stage, Vehicle first, Vehicle second, int laps) {
        this.stage = stage;
        this.first = first;
        this.second = second;
        this.laps = laps;
    }

    public void show() {
        ComboBox<Vehicle> playerOne = vehicleBox(first, "Player 1 vehicle");
        ComboBox<Vehicle> playerTwo = vehicleBox(second, "Player 2 vehicle");
        ComboBox<Integer> lapCount = new ComboBox<>(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        lapCount.setValue(laps);
        lapCount.setAccessibleText("Number of laps");

        VBox p1 = playerPanel(playerOne, "PLAYER 1", "W A S D", "player-one", CarArt.PLAYER_ONE);
        VBox p2 = playerPanel(playerTwo, "PLAYER 2", "ARROW KEYS", "player-two", CarArt.PLAYER_TWO);
        HBox.setHgrow(p1, Priority.ALWAYS);
        HBox.setHgrow(p2, Priority.ALWAYS);

        HBox players = new HBox(22, p1, p2);
        players.setMaxWidth(870);
        players.setAlignment(Pos.CENTER);

        HBox options = new HBox(13, label("LAPS", "eyebrow"), lapCount, spacer(),
                button("Start race  →", "button-primary", () ->
                        startRace(playerOne.getValue(), playerTwo.getValue(), lapCount.getValue())));
        options.setAlignment(Pos.CENTER_LEFT);
        options.setMaxWidth(870);

        VBox setup = new VBox(18, label("Choose your vehicles", "page-title"), players, options);
        setup.setAlignment(Pos.CENTER);
        setup.setPadding(new Insets(16, 40, 30, 40));

        HBox header = new HBox(button("←  Home", "button-secondary", () -> showMenu(stage)),
                spacer(), label("TURBO STOP", "brand"));
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");

        BorderPane root = new BorderPane(setup, header, null, null, null);
        setScreen(stage, "Turbo Stop | Garage", root);
    }

    private void startRace(Vehicle playerOne, Vehicle playerTwo, Integer lapCount) {
        RaceScreen race;
        try {
            race = new RaceScreen(stage, playerOne, playerTwo, lapCount);
        } catch (IllegalArgumentException exception) {
            Alert alert = new Alert(Alert.AlertType.WARNING, exception.getMessage());
            alert.initOwner(stage);
            alert.setHeaderText("Check your race settings");
            alert.showAndWait();
            return;
        }
        race.show();
    }

    private VBox playerPanel(ComboBox<Vehicle> choice, String name, String keys,
                             String playerStyle, Color color) {
        HBox heading = new HBox(label(name, playerStyle), spacer(), label(keys, "muted"));
        heading.setAlignment(Pos.CENTER_LEFT);

        StackPane preview = new StackPane();
        preview.getStyleClass().addAll("vehicle-preview", playerStyle + "-preview");
        preview.setMinHeight(125);
        preview.setPrefHeight(125);

        Label speedValue = label("", "stat-value");
        Label accelerationValue = label("", "stat-value");
        Label handlingValue = label("", "stat-value");
        ProgressBar speed = new ProgressBar();
        ProgressBar acceleration = new ProgressBar();
        ProgressBar handling = new ProgressBar();

        Runnable update = () -> {
            Vehicle vehicle = choice.getValue();
            if (vehicle == null) {
                return;
            }
            CarArt car = new CarArt(vehicle, color);
            car.position(0, 0, -12);
            car.setScaleX(3.8);
            car.setScaleY(3.8);
            preview.getChildren().setAll(new Group(car));
            speedValue.setText(vehicle.getMaxSpeed() + " km/h");
            accelerationValue.setText(vehicle.getAcceleration() + " / 10");
            handlingValue.setText(vehicle.getHandling() + " / 10");
            speed.setProgress(vehicle.getMaxSpeed() / 220.0);
            acceleration.setProgress(vehicle.getAcceleration() / 10.0);
            handling.setProgress(vehicle.getHandling() / 10.0);
        };
        choice.valueProperty().addListener((observable, oldValue, newValue) -> update.run());
        update.run();

        VBox stats = new VBox(7, stat("Top speed", speedValue, speed), stat("Acceleration", accelerationValue, acceleration),
                stat("Handling", handlingValue, handling));
        VBox panel = new VBox(12, heading, preview, choice, stats);
        panel.getStyleClass().add("panel");
        return panel;
    }

    private HBox stat(String name, Label value, ProgressBar bar) {
        Label title = label(name, "muted");
        title.setMinWidth(102);
        value.setMinWidth(74);
        value.setAlignment(Pos.CENTER_RIGHT);
        bar.setAccessibleText(name);
        bar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(bar, Priority.ALWAYS);
        HBox row = new HBox(8, title, bar, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private ComboBox<Vehicle> vehicleBox(Vehicle defaultVehicle, String accessibleText) {
        ComboBox<Vehicle> box = new ComboBox<>(FXCollections.observableArrayList(Vehicle.availableVehicles()));
        box.setValue(defaultVehicle);
        box.setAccessibleText(accessibleText);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }
}
