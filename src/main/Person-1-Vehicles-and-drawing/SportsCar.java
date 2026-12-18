package com.racinggame.racinggame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

final class SportsCar extends Vehicle {
    SportsCar() {
        super(220, 9, 7, 23, 11);
    }

    @Override
    public String getName() {
        return "Sports Car";
    }

    @Override
    void draw(GraphicsContext graphics, Color color) {
        CarArt.sportsCar(graphics, color);
    }
}
