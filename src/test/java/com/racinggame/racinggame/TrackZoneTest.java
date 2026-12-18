package com.racinggame.racinggame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrackZoneTest {
    @Test
    void turboPadAddsSpeedAndThenExpires() {
        Driver driver = new Driver(Vehicle.SPORTS_CAR, 622, 73, 0, 180);
        Driver other = new Driver(Vehicle.SPORTS_CAR, 622, 115);

        driver.update(.016, .016, true, false, 0);
        assertEquals(Driver.Effect.TURBO, driver.effect());
        assertTrue(driver.getSpeed() > 240);
        assertEquals(Driver.Effect.NONE, other.effect());

        // Brake after triggering the pad and let the effect expire without re-entering it.
        for (int frame = 1; frame <= 50 && driver.getSpeed() > 0; frame++) {
            driver.update(.016, frame * .016, false, true, 0);
        }
        for (int frame = 1; frame <= 110; frame++) {
            driver.update(.016, frame * .016, false, false, 0);
        }
        assertEquals(Driver.Effect.NONE, driver.effect());
        assertEquals(0, driver.getSpeed());
    }

    @Test
    void turboOnlyWorksInTheDirectionOfTheArrows() {
        Driver driver = new Driver(Vehicle.TRUCK, 702, 73, Math.PI, 120);
        driver.update(.03, .03, true, false, 0);

        assertTrue(driver.getX() < 701);
        assertEquals(Driver.Effect.NONE, driver.effect());
    }

    @Test
    void crossingATireCutsSpeedAndCapsAccelerationBriefly() {
        Driver driver = new Driver(Vehicle.SPORTS_CAR, 560, 118, 0, 160);

        driver.update(.016, .016, true, false, 0);
        assertEquals(Driver.Effect.SLOW, driver.effect());
        assertTrue(driver.getSpeed() < 80);

        for (int frame = 1; frame <= 30; frame++) {
            driver.update(.016, frame * .016, true, false, 0);
        }
        assertEquals(Driver.Effect.SLOW, driver.effect());
        assertTrue(driver.getSpeed() <= Vehicle.SPORTS_CAR.getMaxSpeed() * 1.32 * .48);
    }

    @Test
    void fuelSpillReducesGripAndNormalDrivingReturnsAfterItExpires() {
        Driver driver = new Driver(Vehicle.SPORTS_CAR, 711, 112, 0, 160);

        driver.update(.016, .016, true, false, 0);
        assertEquals(Driver.Effect.SLIP, driver.effect());
        assertTrue(driver.getSpeed() < 150);

        Driver clean = new Driver(Vehicle.SPORTS_CAR, 711, 73, 0, driver.getSpeed());
        clean.update(.016, .032, false, false, -1);
        driver.update(.016, .032, false, false, -1);
        assertTrue(Math.abs(driver.getHeading()) < Math.abs(clean.getHeading()));
        assertTrue(Math.abs(driver.getY() - 112) < Math.abs(clean.getY() - 73));

        for (int frame = 1; frame <= 100; frame++) {
            driver.update(.016, frame * .016, false, false, 0);
        }
        assertEquals(Driver.Effect.NONE, driver.effect());
    }
}
