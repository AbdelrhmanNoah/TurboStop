package com.racinggame.racinggame;

import javafx.scene.canvas.GraphicsContext;

abstract class TrackZone implements TrackEffect {
    private final double x;
    private final double y;
    private final double halfWidth;
    private final double halfHeight;
    private final double angle;

    protected TrackZone(double x, double y, double halfWidth, double halfHeight, double angle) {
        this.x = x;
        this.y = y;
        this.halfWidth = halfWidth;
        this.halfHeight = halfHeight;
        this.angle = angle;
    }

    abstract void draw(GraphicsContext graphics);

    double getX() {
        return x;
    }

    double getY() {
        return y;
    }

    double getHalfWidth() {
        return halfWidth;
    }

    double getHalfHeight() {
        return halfHeight;
    }

    double getAngle() {
        return angle;
    }

    boolean touches(double px, double py, double clearance) {
        double dx = (px - x) / (halfWidth + clearance);
        double dy = (py - y) / (halfHeight + clearance);
        return dx * dx + dy * dy <= 1;
    }
}
