package com.racinggame.racinggame;

final class Gate {
    private final boolean vertical;
    private final double line;
    private final double min;
    private final double max;
    private final int direction;

    Gate(boolean vertical, double line, double min, double max, int direction) {
        this.vertical = vertical;
        this.line = line;
        this.min = min;
        this.max = max;
        this.direction = direction;
    }

    boolean vertical() {
        return vertical;
    }

    double line() {
        return line;
    }

    double min() {
        return min;
    }

    double max() {
        return max;
    }

    boolean crossed(double oldX, double oldY, double x, double y) {
        double before = vertical ? oldX : oldY;
        double after = vertical ? x : y;

        if ((before - line) * direction >= 0 || (after - line) * direction < 0) {
            return false;
        }

        double fraction = (line - before) / (after - before);
        double from = vertical ? oldY : oldX;
        double to = vertical ? y : x;
        double across = from + (to - from) * fraction;
        return across >= min && across <= max;
    }
}
