package com.racinggame.racinggame;

import javafx.scene.canvas.GraphicsContext;

final class Tire extends TrackZone {
    Tire(double x, double y) {
        super(x, y, 14, 13, 0);
    }

    @Override
    void draw(GraphicsContext graphics) {
        TrackView.drawTire(graphics);
    }

    @Override
    public void applyTo(Driver driver) {
        driver.hitTire();
    }
}
