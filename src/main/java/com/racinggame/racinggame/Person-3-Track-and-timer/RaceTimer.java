package com.racinggame.racinggame;

import java.util.function.DoubleConsumer;
import javafx.animation.AnimationTimer;

final class RaceTimer extends AnimationTimer {
    private final DoubleConsumer step;
    private long previousFrame;

    RaceTimer(DoubleConsumer step) {
        this.step = step;
    }

    @Override
    public void start() {
        previousFrame = 0;
        super.start();
    }

    @Override
    public void handle(long now) {
        if (previousFrame == 0) {
            previousFrame = now;
            return;
        }
        double dt = Math.min((now - previousFrame) / 1_000_000_000.0, .04);
        previousFrame = now;
        step.accept(dt);
    }
}
