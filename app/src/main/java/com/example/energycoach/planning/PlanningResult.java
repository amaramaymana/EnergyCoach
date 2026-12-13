package com.example.energycoach.planning;

import java.util.List;

public class PlanningResult {

    private final long dayStart;
    private final EnergyState state;
    private final List<PlannedSlot> placed;
    private final List<UnplacedTask> unplaced;

    public PlanningResult(long dayStart, EnergyState state,
                          List<PlannedSlot> placed, List<UnplacedTask> unplaced) {
        this.dayStart = dayStart;
        this.state = state;
        this.placed = placed;
        this.unplaced = unplaced;
    }

    public long getDayStart() {
        return dayStart;
    }

    public EnergyState getState() {
        return state;
    }

    public List<PlannedSlot> getPlaced() {
        return placed;
    }

    public List<UnplacedTask> getUnplaced() {
        return unplaced;
    }
}