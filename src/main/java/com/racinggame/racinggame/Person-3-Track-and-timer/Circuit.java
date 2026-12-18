package com.racinggame.racinggame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** World coordinates are shared by the track drawing, walls and timing gates. */
final class Circuit {
    static final double WIDTH = 960;
    static final double HEIGHT = 490;
    static final double FINISH_X = 480;
    static final double MIDDLE_Y = 245;

    static final RoundedBox OUTER = new RoundedBox(65, 38, 830, 414, 108);
    static final RoundedBox INNER = new RoundedBox(190, 148, 580, 194, 57);
    private static final Gate[] GATES = {
        new Gate(false, MIDDLE_Y, INNER.right(), OUTER.right(), 1),
        new Gate(true, FINISH_X, INNER.bottom(), OUTER.bottom(), -1),
        new Gate(false, MIDDLE_Y, OUTER.x(), INNER.x(), -1),
        new Gate(true, FINISH_X, OUTER.y(), INNER.y(), 1)
    };

    static final List<TrackZone> ZONES = createZones();

    private static List<TrackZone> createZones() {
        ArrayList<TrackZone> zones = new ArrayList<TrackZone>();
        zones.add(new TurboPad(662, 73, 0));
        zones.add(new Tire(581, 118));
        zones.add(new FuelSpill(737, 112, 19, 15));
        zones.add(new Tire(855, 276));
        zones.add(new FuelSpill(555, 381, 20, 15));
        zones.add(new TurboPad(370, 416, 180));
        zones.add(new Tire(272, 371));
        zones.add(new FuelSpill(110, 287, 17, 23));
        zones.add(new Tire(159, 201));
        return Collections.unmodifiableList(zones);
    }

    private Circuit() {
    }

    static Gate getGate(int index) {
        return GATES[index];
    }

    static int getGateCount() {
        return GATES.length;
    }

    static boolean onRoad(double x, double y) {
        return OUTER.contains(x, y) && !INNER.contains(x, y);
    }
}
