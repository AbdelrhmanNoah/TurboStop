package com.racinggame.racinggame;

import javafx.scene.canvas.GraphicsContext;

final class FuelSpill extends TrackZone {
    FuelSpill(double x, double y, double halfWidth, double halfHeight) {
        super(x, y, halfWidth, halfHeight, 0);
    }

    @Override
    void draw(GraphicsContext graphics) {
        TrackView.drawFuelSpill(graphics, getHalfWidth(), getHalfHeight());
    }

    @Override
    public void applyTo(Driver driver) {
        driver.hitFuelSpill();
    }
}
