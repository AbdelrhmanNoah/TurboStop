package com.racinggame.racinggame;

final class RoundedBox {
    private final double x;
    private final double y;
    private final double width;
    private final double height;
    private final double radius;

    RoundedBox(double x, double y, double width, double height, double radius) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.radius = radius;
    }

    double x() {
        return x;
    }

    double y() {
        return y;
    }

    double width() {
        return width;
    }

    double height() {
        return height;
    }

    double radius() {
        return radius;
    }

    double right() {
        return x + width;
    }

    double bottom() {
        return y + height;
    }

    boolean contains(double px, double py) {
        double cx = Math.clamp(px, x + radius, right() - radius);
        double cy = Math.clamp(py, y + radius, bottom() - radius);
        return Math.hypot(px - cx, py - cy) <= radius;
    }
}
