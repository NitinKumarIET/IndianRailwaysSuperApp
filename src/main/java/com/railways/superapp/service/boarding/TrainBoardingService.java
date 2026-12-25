package com.railways.superapp.service.boarding;

import com.railways.superapp.model.*;

import java.time.LocalDate;
import java.util.*;

/**
 * Core analytical engine computing station-by-station boarding, deboarding,
 * onboard passenger occupancy curves, and coach composition loads.
 */
public class TrainBoardingService {

    private static TrainBoardingService instance;

    private TrainBoardingService() {}

    public static synchronized TrainBoardingService getInstance() {
        if (instance == null) {
            instance = new TrainBoardingService();
        }
        return instance;
    }

    public TrainBoardingReport analyze(TrainSchedule schedule, LocalDate travelDate,
                                       List<CoachComposition> coaches, String chartStatus,
                                       String dataSource) {
        Objects.requireNonNull(schedule, "schedule cannot be null");
        Objects.requireNonNull(coaches, "coaches cannot be null");

        List<Station> stoppages = schedule.getCommercialStoppages();
        int totalCapacity = coaches.stream().mapToInt(CoachComposition::getTotalBerths).sum();

        // Flatten all allocations
        List<BerthAllocation> allAllocations = new ArrayList<>();
        for (CoachComposition coach : coaches) {
            allAllocations.addAll(coach.getAllocations());
        }

        List<StationBoardingSummary> stationSummaries = new ArrayList<>();
        int currentOnboard = 0;
        int totalBoarded = 0;
        int totalDeboarded = 0;

        for (int i = 0; i < stoppages.size(); i++) {
            Station currentStation = stoppages.get(i);
            String code = currentStation.getCode();

            int boardingCount = 0;
            int deboardingCount = 0;
            Map<String, Integer> coachWiseBoarding = new TreeMap<>();
            Map<String, Integer> classWiseBoarding = new TreeMap<>();
            Map<String, Integer> coachWiseDeboarding = new TreeMap<>();

            for (BerthAllocation alloc : allAllocations) {
                if (alloc.isBooked()) {
                    if (code.equalsIgnoreCase(alloc.getBoardingStation())) {
                        boardingCount++;
                        coachWiseBoarding.merge(alloc.getCoachId(), 1, Integer::sum);
                        classWiseBoarding.merge(alloc.getCoachType().getCode(), 1, Integer::sum);
                    }
                    if (code.equalsIgnoreCase(alloc.getDestinationStation())) {
                        deboardingCount++;
                        coachWiseDeboarding.merge(alloc.getCoachId(), 1, Integer::sum);
                    }
                }
            }

            totalBoarded += boardingCount;
            totalDeboarded += deboardingCount;

            currentOnboard += (boardingCount - deboardingCount);
            if (currentOnboard < 0) currentOnboard = 0;
            if (i == stoppages.size() - 1) {
                currentOnboard = 0; // Terminus
            }

            int vacantBerths = Math.max(0, totalCapacity - currentOnboard);

            StationBoardingSummary summary = new StationBoardingSummary(
                    currentStation,
                    boardingCount,
                    deboardingCount,
                    currentOnboard,
                    totalCapacity,
                    vacantBerths,
                    coachWiseBoarding,
                    classWiseBoarding,
                    coachWiseDeboarding
            );
            summary.setHaltOrder(i + 1);
            stationSummaries.add(summary);
        }

        String sourceCode = stoppages.isEmpty() ? "" : stoppages.get(0).getCode();
        String destCode = stoppages.isEmpty() ? "" : stoppages.get(stoppages.size() - 1).getCode();

        return new TrainBoardingReport(
                schedule.getTrainNumber(),
                schedule.getTrainName(),
                travelDate,
                sourceCode,
                destCode,
                chartStatus,
                dataSource,
                totalCapacity,
                totalBoarded,
                totalDeboarded,
                stationSummaries,
                coaches
        );
    }
}
