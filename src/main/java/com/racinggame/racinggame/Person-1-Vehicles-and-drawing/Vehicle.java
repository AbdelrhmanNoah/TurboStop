package com.racinggame.racinggame;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

abstract class Vehicle {
    static final Vehicle SPORTS_CAR = new SportsCar();
    static final Vehicle TRUCK = new Truck();
    static final Vehicle BIKE = new Bike();

    private final int maxSpeed;
    private final int acceleration;
    private final int handling;
    private final double halfLength;
    private final double halfWidth;

    protected Vehicle(int maxSpeed, int acceleration, int handling, double halfLength, double halfWidth) {
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.halfLength = halfLength;
        this.halfWidth = halfWidth;
    }

    public abstract String getName();

    abstract void draw(GraphicsContext graphics, Color color);

    public int getMaxSpeed() {
        return maxSpeed;
    }

    public int getAcceleration() {
        return acceleration;
    }

    public int getHandling() {
        return handling;
    }

    public double getHalfLength() {
        return halfLength;
    }

    public double getHalfWidth() {
        return halfWidth;
    }

    static Vehicle[] availableVehicles() {
        return new Vehicle[]{SPORTS_CAR, TRUCK, BIKE};
    }

    @Override
    public String toString() {
        return getName();
    }
}
