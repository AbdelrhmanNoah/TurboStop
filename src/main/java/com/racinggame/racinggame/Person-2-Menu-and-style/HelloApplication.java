package com.racinggame.racinggame;

import java.util.Objects;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        stage.setMinWidth(920);
        stage.setMinHeight(655);
        showMenu(stage);
        stage.show();
    }

    static void showMenu(Stage stage) {
        Button garage = button("Garage", "button-secondary",
                () -> new VehicleSelection(stage).show());
        Button help = button("How to play", "button-secondary", () -> showControls(stage));
        HBox header = new HBox(10, label("TS", "brand-mark"), label("TURBO STOP", "brand"),
                spacer(), garage, help);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");

        VBox heroTitle = new VBox(-25, label("TURBO", "hero-title"), label("STOP", "hero-title", "accent"));
        Label summary = label("Race head-to-head. Dodge hazards and hit the turbo pads to pull ahead.", "summary");
        summary.setWrapText(true);
        summary.setMaxWidth(318);
        Button start = button("Set up race  →", "button-primary", () -> new VehicleSelection(stage).show());
        VBox intro = new VBox(20, label("LOCAL MULTIPLAYER  /  2 DRIVERS", "eyebrow"), heroTitle, summary, start);
        intro.setAlignment(Pos.CENTER_LEFT);
        intro.setMinWidth(340);
        intro.setPadding(new Insets(12, 0, 16, 6));

        Pane artwork = createHeroArtwork();
        Rectangle corners = new Rectangle();
        corners.setArcWidth(26);
        corners.setArcHeight(26);
        corners.widthProperty().bind(artwork.widthProperty());
        corners.heightProperty().bind(artwork.heightProperty());
        artwork.setClip(corners);
        StackPane hero = new StackPane(artwork);
        hero.getStyleClass().add("hero-artwork");
        hero.setMinWidth(0);
        hero.setMaxWidth(840);
        hero.setPrefSize(625, 470);
        hero.setMaxHeight(505);
        HBox.setHgrow(hero, Priority.ALWAYS);

        Label pit = label("PIT DISTRICT   /   NIGHT CIRCUIT", "hero-caption");
        StackPane.setAlignment(pit, Pos.BOTTOM_LEFT);
        StackPane.setMargin(pit, new Insets(0, 0, 19, 19));
        hero.getChildren().add(pit);

        HBox content = new HBox(30, intro, hero);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(25, 35, 25, 35));

        HBox controls = new HBox(label("P1   W A S D", "player-one"), spacer(),
                courseLegend(), spacer(), label("P2   ARROW KEYS", "player-two"));
        controls.setAlignment(Pos.CENTER);
        controls.getStyleClass().add("footer");

        BorderPane root = new BorderPane(content, header, null, controls, null);
        setScreen(stage, "Turbo Stop", root);
    }

    private static Pane createHeroArtwork() {
        var resource = HelloApplication.class.getResource("pit-district.png");
        if (resource == null) {
            TrackView preview = new TrackView();
            CarArt car = new CarArt(Vehicle.SPORTS_CAR, CarArt.PLAYER_TWO);
            car.position(571, 74, 0);
            preview.addCar(car);
            return preview;
        }

        return new MenuArtwork(new Image(resource.toExternalForm()));
    }

    static HBox courseLegend() {
        HBox legend = new HBox(15, label("●  TIRE", "legend-tire"),
                label("●  FUEL SPILL", "legend-spill"), label("»  TURBO PAD", "legend-boost"));
        legend.getStyleClass().add("course-legend");
        legend.setAlignment(Pos.CENTER);
        return legend;
    }

    static void setScreen(Stage stage, String title, Parent root) {
        root.getStyleClass().add("app-root");
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1180, 730);
            scene.getStylesheets().add(Objects.requireNonNull(
                    HelloApplication.class.getResource("style.css")).toExternalForm());
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
        stage.setTitle(title);
    }

    static Button button(String text, String style, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        button.setOnAction(event -> action.run());
        return button;
    }

    static Label label(String text, String... styles) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styles);
        return label;
    }

    static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    private static void showControls(Stage stage) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(stage);
        alert.setTitle("Turbo Stop");
        alert.getDialogPane().getStylesheets().addAll(stage.getScene().getStylesheets());
        alert.setHeaderText("How to play");
        alert.setContentText("Player 1: W accelerate, S brake/reverse, A/D steer.\n"
                + "Player 2: ↑ accelerate, ↓ brake/reverse, ←/→ steer.\n\n"
                + "Drive clockwise through the three dashed checkpoints, then cross the checkered line. "
                + "The first driver to complete the selected number of laps wins.\n\n"
                + "Tires slow you down. Fuel spills make the car slide. "
                + "Drive over a green pad in the arrow direction for a temporary turbo boost.\n\n"
                + "Press Esc to pause or resume.");
        alert.showAndWait();
    }

}
