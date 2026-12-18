package com.racinggame.racinggame;

import javafx.scene.canvas.GraphicsContext;

final class TurboPad extends TrackZone {
    TurboPad(double x, double y, double angle) {
        super(x, y, 39, 16, angle);
    }

    @Override
    void draw(GraphicsContext graphics) {
        TrackView.drawTurboPad(graphics);
    }

    @Override
    boolean touches(double px, double py, double clearance) {
        return Math.abs(px - getX()) <= getHalfWidth() && Math.abs(py - getY()) <= getHalfHeight();
    }

    @Override
    public void applyTo(Driver driver) {
        double difference = driver.getHeading() - Math.toRadians(getAngle());
        if (driver.getSpeed() > 0 && Math.cos(difference) > .55) {
            driver.activateTurbo();
        }
    }
}
