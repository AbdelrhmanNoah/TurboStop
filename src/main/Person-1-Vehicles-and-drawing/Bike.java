package com.racinggame.racinggame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

final class Bike extends Vehicle {
    Bike() {
        super(180, 8, 9, 20, 7);
    }

    @Override
    public String getName() {
        return "Bike";
    }

    @Override
    void draw(GraphicsContext graphics, Color color) {
        CarArt.bike(graphics, color);
    }
}
