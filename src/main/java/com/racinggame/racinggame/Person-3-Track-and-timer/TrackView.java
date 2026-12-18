package com.racinggame.racinggame;

import java.util.Random;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Scale;

final class TrackView extends Pane {
    private static final Color LIME = Color.web("#dfff62");
    private static final Color LAVENDER = Color.web("#bd9bff");
    private static final Color CORAL = Color.web("#ff795b");

    private final Pane track = new Pane();
    private final Group world = new Group(track);
    private final Scale zoom = new Scale(1, 1, 0, 0);

    TrackView() {
        Canvas surface = new Canvas(Circuit.WIDTH, Circuit.HEIGHT);
        drawTrack(surface.getGraphicsContext2D());
        track.getChildren().add(surface);
        world.setManaged(false);
        world.getTransforms().add(zoom);
        getChildren().add(world);
        setMinSize(0, 0);
        setPrefSize(Circuit.WIDTH, Circuit.HEIGHT);
        setMouseTransparent(true);
    }

    void addCar(CarArt car) {
        track.getChildren().add(car);
    }

    @Override
    protected void layoutChildren() {
        double scale = Math.min(getWidth() / Circuit.WIDTH, getHeight() / Circuit.HEIGHT);
        zoom.setX(scale);
        zoom.setY(scale);
        world.setLayoutX((getWidth() - Circuit.WIDTH * scale) / 2);
        world.setLayoutY((getHeight() - Circuit.HEIGHT * scale) / 2);
    }

    private static void drawTrack(GraphicsContext g) {
        g.setFill(gradient("#1b132c", "#0b1020"));
        g.fillRoundRect(1, 1, 958, 488, 28, 28);
        g.setStroke(Color.web("#392d55"));
        g.strokeRoundRect(1, 1, 958, 488, 28, 28);
        drawGrandstands(g);

        RoundedBox outer = Circuit.OUTER;
        RoundedBox inner = Circuit.INNER;
        fillBox(g, outer, gradient("#303147", "#1d2436"));
        drawAsphalt(g);
        fillBox(g, inner, gradient("#20172e", "#121c30"));
        kerb(g, outer);
        kerb(g, inner);

        g.setStroke(Color.web("#8390b4", .42));
        g.setLineDashes(9, 15);
        g.setLineWidth(1.2);
        g.strokeRoundRect(127.5, 93, 705, 304, 164, 164);
        g.setLineDashes();

        drawInfield(g);
        drawGates(g);
        for (TrackZone zone : Circuit.ZONES) {
            drawZone(g, zone);
        }
    }

    private static void drawGrandstands(GraphicsContext g) {
        for (int y : new int[]{10, 465}) {
            for (int x : new int[]{217, 487, 630}) {
                g.setFill(Color.web("#272042"));
                g.fillRoundRect(x, y, 114, 15, 5, 5);
                for (int seat = 6; seat < 112; seat += 7) {
                    g.setFill(seat % 3 == 0 ? Color.web("#a489ec", .65) : Color.web("#514372"));
                    g.fillRect(x + seat, y + 3, 3, 2);
                    g.fillRect(x + seat, y + 9, 3, 2);
                }
            }
        }
        for (int y : new int[]{58, 430}) {
            for (int x : new int[]{95, 865}) {
                g.setFill(new RadialGradient(0, 0, x, y, 74, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9b5cff", .22)), new Stop(1, Color.TRANSPARENT)));
                g.fillOval(x - 74, y - 52, 148, 104);
                g.setFill(LAVENDER);
                g.fillRoundRect(x - 7, y < 100 ? y - 32 : y + 23, 14, 3, 3, 3);
            }
        }
    }

    private static void drawAsphalt(GraphicsContext g) {
        Random grit = new Random(23);
        for (int i = 0; i < 9200; i++) {
            double x = grit.nextDouble(65, 895);
            double y = grit.nextDouble(38, 452);
            if (Circuit.onRoad(x, y)) {
                g.setFill(i % 4 == 0 ? Color.web("#bfc8ec", .13) : Color.web("#0b0c1a", .22));
                g.fillRect(x, y, 1 + i % 3 * .4, 1);
            }
        }
        g.setLineWidth(2);
        g.setStroke(Color.web("#0d0c17", .34));
        for (int i = 0; i < 6; i++) {
            g.strokeArc(683 + i * 3, 70 + i * 2, 160, 174, 5, 77, ArcType.OPEN);
            g.strokeArc(116 - i * 3, 246, 160, 174 - i * 2, 186, 75, ArcType.OPEN);
        }
    }

    private static void kerb(GraphicsContext g, RoundedBox box) {
        g.setStroke(Color.web("#101220"));
        g.setLineWidth(13);
        trace(g, box);
        g.setStroke(CORAL);
        g.setLineWidth(6);
        trace(g, box);
        g.setLineCap(StrokeLineCap.BUTT);
        g.setLineDashes(9, 9);
        g.setStroke(Color.web("#fff4e2"));
        trace(g, box);
        g.setLineDashes();
        g.setLineCap(StrokeLineCap.SQUARE);
    }

    private static void drawInfield(GraphicsContext g) {
        g.setStroke(Color.web("#4d4873", .47));
        g.setLineWidth(1);
        for (int x = 239; x <= 720; x += 24) {
            g.strokeLine(x, 177, x, 313);
        }
        for (int y = 177; y <= 313; y += 17) {
            g.strokeLine(239, y, 720, y);
        }
        g.setFill(Color.web("#111323"));
        g.fillRoundRect(299, 185, 362, 123, 15, 15);
        g.setStroke(Color.web("#47366b"));
        g.strokeRoundRect(299, 185, 362, 123, 15, 15);

        g.setTextAlign(TextAlignment.CENTER);
        g.setFill(LAVENDER);
        g.setFont(Font.font("Monospaced", FontWeight.BOLD, 11));
        g.fillText("PIT DISTRICT  /  NIGHT CIRCUIT", 480, 213);
        g.setFont(Font.font("SansSerif", FontWeight.EXTRA_BOLD, FontPosture.ITALIC, 44));
        g.setFill(Color.web("#f4f0ff"));
        g.fillText("TURBO", 421, 263);
        g.setFill(LIME);
        g.fillText("STOP", 557, 263);
        for (int i = 0; i < 3; i++) {
            g.fillPolygon(new double[]{460 + i * 14, 465 + i * 14, 473 + i * 14, 468 + i * 14},
                    new double[]{288, 279, 279, 288}, 4);
        }
        g.setTextAlign(TextAlignment.LEFT);
    }

    private static void drawGates(GraphicsContext g) {
        g.setFont(Font.font("Monospaced", FontWeight.BOLD, 10));
        for (int i = 0; i < Circuit.getGateCount() - 1; i++) {
            Gate gate = Circuit.getGate(i);
            g.setStroke(Color.web("#c0a9ff", .56));
            g.setLineWidth(2);
            g.setLineDashes(5, 5);
            if (gate.vertical()) {
                g.strokeLine(gate.line(), gate.min() + 8, gate.line(), gate.max() - 8);
            } else {
                g.strokeLine(gate.min() + 8, gate.line(), gate.max() - 8, gate.line());
            }
            g.setLineDashes();
            g.setFill(LAVENDER);
            if (i == 0) {
                g.fillText("CP 01", 838, 235);
            } else if (i == 1) {
                g.fillText("CP 02", 489, 365);
            } else {
                g.fillText("CP 03", 81, 233);
            }
        }

        int tile = 9;
        for (int row = 0; row < 12; row++) {
            for (int col = 0; col < 2; col++) {
                g.setFill((row + col) % 2 == 0 ? Color.web("#f7f7ff") : Color.web("#101321"));
                g.fillRect(Circuit.FINISH_X - tile + col * tile, 39 + row * tile, tile, tile);
            }
        }
        g.setFill(LAVENDER);
        g.fillText("START / FINISH", 441, 30);
        g.save();
        g.translate(513, 94);
        chevrons(g, LAVENDER, 1);
        g.restore();
    }

    private static void drawZone(GraphicsContext g, TrackZone zone) {
        g.save();
        g.translate(zone.getX(), zone.getY());
        g.rotate(zone.getAngle());
        zone.draw(g);
        g.restore();
    }

    static void drawTire(GraphicsContext g) {
        g.setStroke(CORAL);
        g.setLineWidth(1.4);
        g.setLineDashes(2, 3);
        g.strokeOval(-18, -17, 36, 34);
        g.setLineDashes();
        g.setFill(Color.web("#100d18"));
        g.fillOval(-14, -12, 28, 24);
        g.setLineWidth(2);
        g.setStroke(Color.web("#636277"));
        g.strokeOval(-11, -9, 22, 18);
        g.setStroke(Color.web("#b2a8c9", .52));
        g.strokeOval(-8, -6, 16, 12);
        g.setFill(Color.web("#34354b"));
        g.fillOval(-5, -3, 10, 6);
    }

    static void drawFuelSpill(GraphicsContext g, double w, double h) {
        g.setFill(Color.web("#1c1233", .95));
        g.fillPolygon(new double[]{-w, -.72 * w, -.25 * w, .20 * w, .79 * w, w, .55 * w, .19 * w, -.55 * w},
                new double[]{.12 * h, -.62 * h, -.68 * h, -h, -.41 * h, .28 * h, .51 * h, h, .69 * h}, 9);
        g.setStroke(LAVENDER);
        g.setLineWidth(1.1);
        g.strokeArc(-w * .82, -h * .77, w * 1.55, h * 1.6, 120, 109, ArcType.OPEN);
        g.setStroke(Color.web("#67e4ee"));
        g.strokeArc(-w * .67, -h * .60, w * 1.3, h * 1.35, -60, 122, ArcType.OPEN);
        g.setFill(LAVENDER);
        g.fillOval(1, -3, 4, 3);
    }

    static void drawTurboPad(GraphicsContext g) {
        g.setFill(Color.web("#c6ff53", .16));
        g.fillRoundRect(-46, -21, 92, 42, 12, 12);
        g.setFill(Color.web("#3b531b"));
        g.fillRoundRect(-39, -16, 78, 32, 6, 6);
        g.setStroke(LIME);
        g.setLineWidth(1.5);
        g.strokeRoundRect(-39, -16, 78, 32, 6, 6);
        chevrons(g, LIME, 3);
    }

    private static void chevrons(GraphicsContext g, Color color, int count) {
        g.setFill(color);
        for (int i = 0; i < count; i++) {
            double x = 17.0 * (i - (count - 1) / 2.0);
            g.fillPolygon(new double[]{x - 7, x - 1, x + 7, x - 1, x - 7, x + 1},
                    new double[]{-8, -8, 0, 8, 8, 0}, 6);
        }
    }

    private static LinearGradient gradient(String top, String bottom) {
        return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(top)), new Stop(1, Color.web(bottom)));
    }

    private static void fillBox(GraphicsContext g, RoundedBox box, LinearGradient fill) {
        g.setFill(fill);
        g.fillRoundRect(box.x(), box.y(), box.width(), box.height(), box.radius() * 2, box.radius() * 2);
    }

    private static void trace(GraphicsContext g, RoundedBox box) {
        g.strokeRoundRect(box.x(), box.y(), box.width(), box.height(), box.radius() * 2, box.radius() * 2);
    }
}
