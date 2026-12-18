package com.racinggame.racinggame;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RaceRulesTest {
    @Test
    void finishIsIgnoredUntilAllCheckpointsArePassedClockwise() {
        Driver driver = new Driver(Vehicle.SPORTS_CAR, 415, 69);
        cross(driver, 470, 90, 490, 90, 1);
        cross(driver, 830, 250, 830, 240, 2);
        cross(driver, 520, 395, 450, 395, 3);
        assertEquals(0, driver.getNextGate());
        assertEquals(0, driver.getLaps());

        cross(driver, 830, 240, 830, 250, 4);
        cross(driver, 510, 395, 450, 395, 6);
        cross(driver, 130, 250, 130, 240, 8);
        cross(driver, 490, 90, 470, 90, 9);
        assertEquals(3, driver.getNextGate());
        assertEquals(0, driver.getLaps());

        cross(driver, 470, 90, 490, 90, 10);
        assertEquals(1, driver.getLaps());
        assertEquals(0, driver.getNextGate());
        assertEquals(10, driver.getBestLap());
    }

    @Test
    void gateCrossingOutsideTheRoadDoesNotAdvanceProgress() {
        Driver driver = new Driver(Vehicle.BIKE, 600, 240);
        cross(driver, 600, 240, 600, 250, 3);
        assertEquals(0, driver.getNextGate());
    }

    @Test
    void bestLapTracksTheFastestCompletedLap() {
        Driver driver = new Driver(Vehicle.BIKE, 415, 69);
        for (int finish : new int[]{15, 27, 41}) {
            cross(driver, 830, 240, 830, 250, finish - 3);
            cross(driver, 510, 395, 450, 395, finish - 2);
            cross(driver, 130, 250, 130, 240, finish - 1);
            cross(driver, 470, 90, 490, 90, finish);
        }
        assertEquals(3, driver.getLaps());
        assertEquals(14, driver.getLastLap());
        assertEquals(12, driver.getBestLap());
    }

    @Test
    void vehicleStatsAffectAccelerationAndSteering() {
        Driver car = new Driver(Vehicle.SPORTS_CAR, 415, 69);
        Driver truck = new Driver(Vehicle.TRUCK, 415, 69);
        car.update(.03, .03, true, false, 0);
        truck.update(.03, .03, true, false, 0);
        assertTrue(car.getSpeed() > truck.getSpeed());

        Driver bike = new Driver(Vehicle.BIKE, 415, 69, 0, 100);
        Driver turningTruck = new Driver(Vehicle.TRUCK, 415, 69, 0, 100);
        turningTruck.update(.03, .06, false, false, 1);
        bike.update(.03, .06, false, false, 1);
        assertTrue(bike.getHeading() > turningTruck.getHeading());
    }

    @Test
    void outerWallKeepsVehicleOnTheTrackAndItCanReverse() {
        Driver driver = new Driver(Vehicle.TRUCK, 500, 71, -Math.PI / 2, 150);
        for (int frame = 0; frame < 60; frame++) {
            driver.update(.016, frame * .016, true, false, 0);
        }
        assertTrue(driver.getY() >= Circuit.OUTER.y() + driver.getVehicle().getHalfLength());
        assertTrue(driver.getSpeed() < 10);
        double stoppedAt = driver.getY();

        for (int frame = 0; frame < 60; frame++) {
            driver.update(.016, 1 + frame * .016, false, true, 0);
        }
        assertTrue(driver.getY() > stoppedAt + 15);
        assertTrue(driver.getSpeed() < 0);
    }

    private static void cross(Driver driver, double fromX, double fromY,
                              double toX, double toY, double time) {
        driver.checkGate(fromX, fromY, toX, toY, time);
    }
}
