package com.railways.superapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Details of a coach in a train rake with capacity and passenger allocations.
 */
public class CoachComposition {

    private int position;
    private String coachId;
    private CoachType coachType;
    private int totalBerths;
    private List<BerthAllocation> allocations = new ArrayList<>();

    public CoachComposition() {}

    public CoachComposition(int position, String coachId, CoachType coachType, int totalBerths) {
        this.position = position;
        this.coachId = coachId;
        this.coachType = coachType;
        this.totalBerths = totalBerths;
    }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public String getCoachId() { return coachId; }
    public void setCoachId(String coachId) { this.coachId = coachId; }

    public CoachType getCoachType() { return coachType; }
    public void setCoachType(CoachType coachType) { this.coachType = coachType; }

    public int getTotalBerths() { return totalBerths; }
    public void setTotalBerths(int totalBerths) { this.totalBerths = totalBerths; }

    public List<BerthAllocation> getAllocations() { return allocations; }
    public void setAllocations(List<BerthAllocation> allocations) { this.allocations = allocations != null ? allocations : new ArrayList<>(); }

    public int getBookedCount() {
        return (int) allocations.stream().filter(BerthAllocation::isBooked).count();
    }

    public int getVacantCount() {
        return Math.max(0, totalBerths - getBookedCount());
    }

    public double getOccupancyPercent() {
        if (totalBerths == 0) return 0.0;
        return ((double) getBookedCount() / totalBerths) * 100.0;
    }
}
