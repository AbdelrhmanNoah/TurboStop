package com.racinggame.racinggame;

final class Driver {
    private final Vehicle vehicle;
    private double x;
    private double y;
    private double heading;
    private double speed;
    private int laps;
    private int nextGate;
    private double lastLap;
    private double bestLap = Double.POSITIVE_INFINITY;
    private double lapStartedAt;
    private Effect currentEffect = Effect.NONE;
    private double effectTime;
    private double rollingHeading;

    Driver(Vehicle vehicle, double x, double y) {
        this(vehicle, x, y, 0, 0);
    }

    Driver(Vehicle vehicle, double x, double y, double heading, double speed) {
        this.vehicle = vehicle;
        this.x = x;
        this.y = y;
        this.heading = heading;
        this.rollingHeading = heading;
        this.speed = speed;
    }

    Vehicle getVehicle() {
        return vehicle;
    }

    double getX() {
        return x;
    }

    double getY() {
        return y;
    }

    double getHeading() {
        return heading;
    }

    double getSpeed() {
        return speed;
    }

    int getLaps() {
        return laps;
    }

    int getNextGate() {
        return nextGate;
    }

    double getLastLap() {
        return lastLap;
    }

    double getBestLap() {
        return bestLap;
    }

    void update(double dt, double elapsed, boolean accelerate, boolean brake, int steer) {
        updateEffect(dt);
        updateSpeed(dt, accelerate, brake);
        double previousHeading = heading;
        turn(dt, steer);

        double nextX = x + Math.cos(rollingHeading) * speed * dt;
        double nextY = y + Math.sin(rollingHeading) * speed * dt;

        if (!fits(nextX, nextY, heading)) {
            // Allow enough clearance to reverse and steer away from a barrier.
            if (fits(x, y, heading)) {
                speed *= 0.30;
            } else {
                heading = previousHeading;
                speed = 0;
            }
            return;
        }

        checkGate(x, y, nextX, nextY, elapsed);
        checkZones(nextX, nextY);
        x = nextX;
        y = nextY;
    }

    private void updateEffect(double dt) {
        effectTime = Math.max(0, effectTime - dt);
        if (effectTime == 0) {
            currentEffect = Effect.NONE;
        }
    }

    private void updateSpeed(double dt, boolean accelerate, boolean brake) {
        if (brake) {
            if (speed > 0) {
                speed = Math.max(0, speed - 310 * dt);
            } else {
                speed = Math.max(-66, speed - 105 * dt);
            }
        } else if (accelerate) {
            accelerateForward(dt);
        } else {
            double remaining = Math.max(0, Math.abs(speed) - 55 * dt);
            speed = Math.copySign(remaining, speed);
        }
    }

    private void accelerateForward(double dt) {
        double limit = vehicle.getMaxSpeed() * 1.32;
        double power = vehicle.getAcceleration() * 27;
        if (currentEffect == Effect.SLOW) {
            limit *= .48;
        } else if (currentEffect == Effect.TURBO) {
            limit *= 1.30;
            power = vehicle.getAcceleration() * 38;
        }

        if (speed > limit) {
            speed = Math.max(limit, speed - 160 * dt);
        } else {
            speed = Math.min(limit, speed + power * dt);
        }
    }

    private void turn(double dt, int steer) {
        double grip = Math.min(Math.abs(speed) / 58, 1);
        if (currentEffect == Effect.SLIP) {
            grip *= .45;
        }
        double turnRate = 1.30 + vehicle.getHandling() * .14;
        heading += steer * Math.signum(speed) * grip * turnRate * dt;

        if (currentEffect == Effect.SLIP) {
            double difference = Math.IEEEremainder(heading - rollingHeading, 2 * Math.PI);
            rollingHeading += difference * Math.min(1, dt * 2.5);
        } else {
            rollingHeading = heading;
        }
    }

    private void checkZones(double nextX, double nextY) {
        double clearance = vehicle.getHalfWidth() * .6;
        for (TrackZone zone : Circuit.ZONES) {
            if (zone.touches(x, y, clearance) || !zone.touches(nextX, nextY, clearance)) {
                continue;
            }
            zone.applyTo(this);
        }
    }

    void hitTire() {
        speed *= .40;
        currentEffect = Effect.SLOW;
        effectTime = 1.0;
    }

    void hitFuelSpill() {
        speed *= .78;
        currentEffect = Effect.SLIP;
        effectTime = 1.4;
    }

    void activateTurbo() {
        currentEffect = Effect.TURBO;
        effectTime = 1.65;
        double normalTop = vehicle.getMaxSpeed() * 1.32;
        speed = Math.clamp(speed + 45, normalTop * .90, normalTop * 1.30);
    }

    Effect effect() {
        return currentEffect;
    }

    void checkGate(double oldX, double oldY, double nextX, double nextY, double elapsed) {
        if (!Circuit.getGate(nextGate).crossed(oldX, oldY, nextX, nextY)) {
            return;
        }

        nextGate++;
        if (nextGate == Circuit.getGateCount()) {
            laps++;
            nextGate = 0;
            lastLap = elapsed - lapStartedAt;
            bestLap = Math.min(bestLap, lastLap);
            lapStartedAt = elapsed;
        }
    }

    private boolean fits(double cx, double cy, double angle) {
        double lengthX = Math.cos(angle) * vehicle.getHalfLength();
        double lengthY = Math.sin(angle) * vehicle.getHalfLength();
        double widthX = -Math.sin(angle) * vehicle.getHalfWidth();
        double widthY = Math.cos(angle) * vehicle.getHalfWidth();
        return Circuit.onRoad(cx + lengthX + widthX, cy + lengthY + widthY)
                && Circuit.onRoad(cx + lengthX - widthX, cy + lengthY - widthY)
                && Circuit.onRoad(cx - lengthX + widthX, cy - lengthY + widthY)
                && Circuit.onRoad(cx - lengthX - widthX, cy - lengthY - widthY)
                && Circuit.onRoad(cx, cy);
    }
}
