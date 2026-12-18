package com.racinggame.racinggame;

import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Scale;

final class CarArt extends Group {
    static final Color PLAYER_ONE = Color.web("#74e8ff");
    static final Color PLAYER_TWO = Color.web("#ff805e");

    private static final double SPRITE_DENSITY = 4;
    private static final Color RUBBER = Color.web("#080911");
    private static final Color GLASS = Color.web("#202644");
    private static final Color LIGHT = Color.web("#f6fbff");
    private final Rotate direction = new Rotate(0, 0, 0);
    private final Canvas trail = new Canvas(94, 44);
    private Effect effect = Effect.NONE;

    CarArt(Vehicle vehicle, Color color) {
        Canvas sprite = new Canvas(70 * SPRITE_DENSITY, 40 * SPRITE_DENSITY);
        sprite.getTransforms().add(new Scale(1 / SPRITE_DENSITY, 1 / SPRITE_DENSITY, 0, 0));
        sprite.relocate(-35, -20);
        GraphicsContext g = sprite.getGraphicsContext2D();
        g.scale(SPRITE_DENSITY, SPRITE_DENSITY);
        g.translate(35, 20);

        g.setFill(Color.web("#06050d", .72));
        g.fillOval(-vehicle.getHalfLength() - 2, -vehicle.getHalfWidth() + 2,
                vehicle.getHalfLength() * 2 + 5, vehicle.getHalfWidth() * 2 + 2);

        vehicle.draw(g, color);
        trail.relocate(-64, -22);
        trail.setVisible(false);
        getChildren().addAll(trail, sprite);
        getTransforms().add(direction);
    }

    void position(double x, double y, double degrees) {
        setLayoutX(x);
        setLayoutY(y);
        direction.setAngle(degrees);
    }

    void showEffect(Effect nextEffect) {
        if (effect == nextEffect) {
            return;
        }
        effect = nextEffect;
        trail.setVisible(effect == Effect.TURBO || effect == Effect.SLIP);
        GraphicsContext g = trail.getGraphicsContext2D();
        g.clearRect(0, 0, trail.getWidth(), trail.getHeight());
        if (effect == Effect.TURBO) {
            g.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.TRANSPARENT), new Stop(.64, Color.web("#8b54ff")),
                    new Stop(1, Color.web("#f6ffb1"))));
            g.fillPolygon(new double[]{1, 27, 49, 42, 16}, new double[]{22, 15, 18, 27, 29}, 5);
            g.setFill(Color.web("#d9ff78"));
            g.fillPolygon(new double[]{15, 47, 32}, new double[]{22, 20, 24}, 3);
        } else if (effect == Effect.SLIP) {
            g.setFill(Color.web("#9eb4ff", .34));
            g.fillOval(12, 21, 24, 10);
            g.fillOval(23, 13, 19, 13);
        }
    }

    static void sportsCar(GraphicsContext g, Color color) {
        fourTires(g, 21, 11);
        g.setFill(paint(color));
        polygon(g, new double[]{-23,-23,-18,-5,5,13,21,23,23,21,13,5,-5,-18},
                new double[]{8,-8,-11,-10,-9,-11,-8,-4,4,8,11,9,10,11});
        trim(g, -20, -9, 15, -9, color);
        trim(g, -20, 9, 15, 9, color);
        canopy(g, -13, 9, 7.1);
        g.setFill(paint(color.darker()));
        g.fillRoundRect(-9, -5.4, 9.5, 10.8, 3, 3);
        g.setStroke(color.brighter());
        g.setLineWidth(.8);
        g.strokeLine(11, -3.8, 20, -2.2);
        g.strokeLine(11, 3.8, 20, 2.2);
        rearWing(g, -21, 11.2);
        lights(g, 20, -20, 6.1);
    }

    static void truck(GraphicsContext g, Color color) {
        fourTires(g, 24, 14);
        g.setFill(paint(color));
        g.fillRoundRect(-26, -12, 52, 24, 7, 7);
        g.setFill(Color.web("#131625"));
        g.fillRoundRect(-23, -9.6, 23, 19.2, 3, 3);
        g.setFill(Color.web("#2e3248"));
        for (int y = -7; y < 8; y += 3) {
            g.fillRect(-21, y, 17, 1);
        }
        canopy(g, 1, 17, 8.7);
        g.setFill(paint(color));
        g.fillRoundRect(1, -7, 8.5, 14, 2, 2);
        trim(g, 2, -11, 21, -11, color);
        trim(g, 2, 11, 21, 11, color);
        g.setFill(Color.web("#1c2134"));
        g.fillRoundRect(23, -11, 3, 22, 2, 2);
        lights(g, 22, -25, 8.6);
    }

    static void bike(GraphicsContext g, Color color) {
        g.setFill(RUBBER);
        g.fillRoundRect(-20, -3.2, 15, 6.4, 5, 5);
        g.fillRoundRect(6, -2.5, 14, 5, 4, 4);
        g.setFill(paint(color));
        polygon(g, new double[]{-17,-12,2,10,15,14,9,2,-12,-17},
                new double[]{-1,-4,-5.9,-6,-2.5,2.5,6,5.9,4,1});
        g.setFill(GLASS);
        g.fillRoundRect(-11, -2.4, 12, 4.8, 4, 4);
        g.setFill(Color.web("#dce5f8"));
        g.fillOval(-2.5, -3.4, 6.8, 6.8);
        g.setFill(Color.web("#343855"));
        g.fillOval(1.5, -2.7, 2.8, 5.4);
        g.setFill(LIGHT);
        g.fillOval(12.5, -1.8, 3.7, 3.6);
        g.setFill(Color.web("#ff547d"));
        g.fillRoundRect(-15.6, -1.6, 2, 3.2, 1, 1);
    }

    private static void fourTires(GraphicsContext g, double length, double width) {
        double[] axles = {-length + 3, length - 12};
        for (double axle : axles) {
            for (double side : new double[]{-width, width - 5}) {
                g.setFill(RUBBER);
                g.fillRoundRect(axle, side, 10, 5, 3, 3);
                g.setStroke(Color.web("#45465b"));
                g.setLineWidth(.5);
                for (int tread = 2; tread < 9; tread += 2) {
                    g.strokeLine(axle + tread, side + .7, axle + tread + .6, side + 4);
                }
            }
        }
    }

    private static void canopy(GraphicsContext g, double left, double right, double width) {
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#8493c7")), new Stop(.40, GLASS), new Stop(1, Color.web("#101323"))));
        polygon(g, new double[]{left, left + 3, right - 3, right, right - 3, left + 3},
                new double[]{0, -width, -width + .5, 0, width - .5, width});
    }

    private static void rearWing(GraphicsContext g, double x, double width) {
        g.setFill(RUBBER);
        g.fillRoundRect(x, -width, 4.5, width * 2, 2, 2);
        g.setStroke(Color.web("#9997bc"));
        g.setLineWidth(.7);
        g.strokeLine(x + .7, -width + 1.5, x + .7, width - 1.5);
    }

    private static void lights(GraphicsContext g, double front, double rear, double width) {
        for (double y : new double[]{-width, width}) {
            g.setFill(Color.web("#bdeaff", .36));
            g.fillOval(front - 1, y - 2.4, 6.4, 4.8);
            g.setFill(LIGHT);
            g.fillRoundRect(front, y - 1.25, 3.5, 2.5, 1, 1);
            g.setFill(Color.web("#ff587e"));
            g.fillRoundRect(rear, y - 1.7, 2.4, 3.4, 1, 1);
        }
    }

    private static void trim(GraphicsContext g, double start, double y, double end, double y2, Color color) {
        g.setStroke(color.brighter());
        g.setLineWidth(.8);
        g.strokeLine(start, y, end, y2);
    }

    private static LinearGradient paint(Color color) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, color.brighter()), new Stop(.26, color),
                new Stop(.70, color.deriveColor(0, 1, .83, 1)),
                new Stop(1, color.deriveColor(0, 1, .46, 1)));
    }

    private static void polygon(GraphicsContext g, double[] x, double[] y) {
        g.fillPolygon(x, y, x.length);
    }
}
