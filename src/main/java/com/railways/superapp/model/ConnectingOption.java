package com.railways.superapp.model;

/**
 * Smart 2-leg split / seat-hopping journey option when no single direct seat is vacant throughout.
 */
public class ConnectingOption {

    private final BerthRecord firstLeg;
    private final BerthRecord secondLeg;
    private final String transferStation;

    public ConnectingOption(BerthRecord firstLeg, BerthRecord secondLeg, String transferStation) {
        this.firstLeg = firstLeg;
        this.secondLeg = secondLeg;
        this.transferStation = transferStation;
    }

    public BerthRecord getFirstLeg() { return firstLeg; }
    public BerthRecord getSecondLeg() { return secondLeg; }
    public String getTransferStation() { return transferStation; }

    public String getDisplayDescription() {
        return String.format("Leg 1: Seat %s from %s to %s ➔ Transfer at %s ➔ Leg 2: Seat %s from %s to %s",
                firstLeg.getSeatIdentifier(), firstLeg.getFrom(), transferStation,
                transferStation,
                secondLeg.getSeatIdentifier(), transferStation, secondLeg.getTo());
    }

    @Override
    public String toString() {
        return getDisplayDescription();
    }
}
