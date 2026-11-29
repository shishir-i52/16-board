package com.sixteenboard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Position {
    
    public static final int COUNT = 37;

    private final int id;
    private final double x;
    private final double y;
    private final List<Position> connected = new ArrayList<>();

    public Position(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int id() { return id; }

    public double x() { return x; }

    public double y() { return y; }

    public List<Position> connections() { return Collections.unmodifiableList(connected); }

    public void addConnection(Position other) {
        if (other != this && !connected.contains(other)) {
            connected.add(other);
        }
    }

    public boolean isConnectedTo(int otherId) {
        for (Position p : connected) {
            if (p.id == otherId) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Position#" + id + "(" + x + "," + y + ")";
    }
}
