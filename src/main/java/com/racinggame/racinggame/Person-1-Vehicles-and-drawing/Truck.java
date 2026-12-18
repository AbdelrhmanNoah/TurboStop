package com.racinggame.racinggame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

final class Truck extends Vehicle {
    Truck() {
        super(140, 5, 4, 26, 14);
    }

    @Override
    public String getName() {
        return "Truck";
    }

    @Override
    void draw(GraphicsContext graphics, Color color) {
        CarArt.truck(graphics, color);
    }
}
