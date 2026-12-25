package com.railways.superapp.service.boarding;

import com.railways.superapp.model.*;
import com.railways.superapp.service.timetable.TimetableService;

import java.time.LocalDate;
import java.util.*;

/**
 * High-fidelity offline simulation provider generating realistic passenger boarding distributions
 * and coach allocations for any Indian Railways train.
 */
public class SimulatedChartProvider implements ChartDataProvider {

    private final Map<String, TrainSchedule> presetSchedules = new HashMap<>();

    public SimulatedChartProvider() {
        initPresets();
    }

    private void initPresets() {
        // 12952: New Delhi Tejas Rajdhani Express (MMCT -> NDLS)
        List<Station> mmctNdlsStops = List.of(
                createStop("MMCT", "Mumbai Central", 1, "--:--", "17:00", 0),
                createStop("BVI", "Borivali", 2, "17:33", "17:35", 30),
                createStop("ST", "Surat", 3, "19:42", "19:47", 263),
                createStop("BRC", "Vadodara Jn", 4, "21:14", "21:24", 392),
                createStop("RTM", "Ratlam Jn", 5, "00:55", "01:00", 653),
                createStop("KOTA", "Kota Jn", 6, "03:45", "03:55", 920),
                createStop("NDLS", "New Delhi", 7, "08:35", "--:--", 1386)
        );
        presetSchedules.put("12952", new TrainSchedule("12952", "New Delhi Tejas Rajdhani Express", mmctNdlsStops));

        // 12301: Howrah - New Delhi Rajdhani Express
        List<Station> hwhNdlsStops = List.of(
                createStop("HWH", "Howrah Jn", 1, "--:--", "16:50", 0),
                createStop("ASN", "Asansol Jn", 2, "18:57", "19:00", 200),
                createStop("DHN", "Dhanbad Jn", 3, "19:55", "20:00", 259),
                createStop("PNBE", "Patna Jn", 4, "22:10", "22:20", 532),
                createStop("DDU", "Pt DD Upadhyaya Jn", 5, "00:45", "00:55", 664),
                createStop("PRYJ", "Prayagraj Jn", 6, "02:43", "02:45", 816),
                createStop("CNB", "Kanpur Central", 7, "04:40", "04:45", 1011),
                createStop("NDLS", "New Delhi", 8, "10:05", "--:--", 1451)
        );
        presetSchedules.put("12301", new TrainSchedule("12301", "Howrah Rajdhani Express", hwhNdlsStops));

        // 12009: Mumbai Central - Ahmedabad Shatabdi Express
        List<Station> mmctAdiStops = List.of(
                createStop("MMCT", "Mumbai Central", 1, "--:--", "06:20", 0),
                createStop("BVI", "Borivali", 2, "06:43", "06:45", 30),
                createStop("VAPI", "Vapi", 3, "08:04", "08:06", 168),
                createStop("ST", "Surat", 4, "09:15", "09:18", 263),
                createStop("BH", "Bharuch Jn", 5, "09:56", "09:58", 322),
                createStop("BRC", "Vadodara Jn", 6, "10:48", "10:53", 392),
                createStop("ANND", "Anand Jn", 7, "11:24", "11:26", 427),
                createStop("ND", "Nadiad Jn", 8, "11:40", "11:42", 446),
                createStop("ADI", "Ahmedabad Jn", 9, "12:45", "--:--", 493)
        );
        presetSchedules.put("12009", new TrainSchedule("12009", "Mumbai Central - Ahmedabad Shatabdi Express", mmctAdiStops));

        // 12419: Gomti Express (LKO -> NDLS)
        List<Station> lkoNdlsStops = List.of(
                createStop("LKO", "Lucknow Charbagh", 1, "--:--", "05:45", 0),
                createStop("ON", "Unnao Jn", 2, "06:45", "06:47", 54),
                createStop("CNB", "Kanpur Central", 3, "07:25", "07:35", 72),
                createStop("PNKD", "Panki Dham", 4, "07:55", "07:56", 83),
                createStop("RURA", "Rura", 5, "08:19", "08:20", 116),
                createStop("JJK", "Jhinjhak", 6, "08:34", "08:35", 135),
                createStop("PHD", "Phaphund", 7, "08:49", "08:50", 155),
                createStop("BNT", "Bharthana", 8, "09:14", "09:15", 191),
                createStop("ETW", "Etawah Jn", 9, "09:43", "09:45", 211),
                createStop("SKB", "Shikohabad Jn", 10, "10:25", "10:27", 267),
                createStop("FZD", "Firozabad", 11, "10:45", "10:47", 287),
                createStop("TDL", "Tundla Jn", 12, "11:13", "11:15", 303),
                createStop("HRS", "Hathras Jn", 13, "11:53", "11:55", 351),
                createStop("ALJN", "Aligarh Jn", 14, "12:18", "12:20", 381),
                createStop("KRJ", "Khurja Jn", 15, "12:54", "12:56", 425),
                createStop("GZB", "Ghaziabad Jn", 16, "14:13", "14:15", 487),
                createStop("NDLS", "New Delhi", 17, "15:00", "--:--", 512)
        );
        presetSchedules.put("12419", new TrainSchedule("12419", "Gomti Express", lkoNdlsStops));
    }

    private Station createStop(String code, String name, int order, String arr, String dep, int dist) {
        Station s = new Station(code, name);
        return s;
    }

    @Override
    public String getProviderName() {
        return "Offline Realistic Simulation";
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public TrainSchedule fetchSchedule(String trainNumber, LocalDate travelDate, String boardingStation) {
        String tNo = trainNumber != null ? trainNumber.trim() : "12952";
        if (presetSchedules.containsKey(tNo)) {
            return presetSchedules.get(tNo);
        }

        // Fallback: look up train schedule in TimetableService
        Train train = TimetableService.getInstance().getTrainByNumber(tNo);
        if (train != null && train.getSchedule() != null && !train.getSchedule().isEmpty()) {
            List<Station> stops = new ArrayList<>();
            for (TrainStop ts : train.getSchedule()) {
                stops.add(new Station(ts.getStationCode(), ts.getStationName()));
            }
            return new TrainSchedule(train.getTrainNumber(), train.getTrainName(), stops);
        }

        return presetSchedules.get("12952");
    }

    @Override
    public List<CoachComposition> fetchCoachComposition(String trainNumber, LocalDate travelDate, String boardingStation) {
        TrainSchedule schedule = fetchSchedule(trainNumber, travelDate, boardingStation);
        List<Station> stops = schedule.getCommercialStoppages();
        if (stops.size() < 2) return Collections.emptyList();

        Random rng = new Random(trainNumber.hashCode() + (travelDate != null ? travelDate.toEpochDay() : 0));
        List<CoachComposition> coaches = new ArrayList<>();

        boolean isRajdhani = trainNumber.equals("12952") || trainNumber.equals("12301");
        boolean isShatabdi = trainNumber.equals("12009");
        boolean isChairCar = trainNumber.equals("12419") || isShatabdi;

        if (isChairCar) {
            // AC Chair Car rake
            for (int i = 1; i <= 6; i++) {
                coaches.add(buildSimulatedCoach(i, "C" + i, CoachType.AC_CHAIR_CAR, 78, stops, rng));
            }
            coaches.add(buildSimulatedCoach(7, "E1", CoachType.EXEC_CHAIR_CAR, 56, stops, rng));
        } else if (isRajdhani) {
            // Rajdhani rake (1A, 2A, 3A, 3E)
            coaches.add(buildSimulatedCoach(1, "H1", CoachType.FIRST_AC, 24, stops, rng));
            coaches.add(buildSimulatedCoach(2, "A1", CoachType.SECOND_AC, 48, stops, rng));
            coaches.add(buildSimulatedCoach(3, "A2", CoachType.SECOND_AC, 48, stops, rng));
            for (int i = 1; i <= 8; i++) {
                coaches.add(buildSimulatedCoach(3 + i, "B" + i, CoachType.THIRD_AC, 64, stops, rng));
            }
            coaches.add(buildSimulatedCoach(12, "M1", CoachType.THIRD_AC_ECONOMY, 72, stops, rng));
        } else {
            // Standard Express rake
            coaches.add(buildSimulatedCoach(1, "A1", CoachType.SECOND_AC, 48, stops, rng));
            for (int i = 1; i <= 4; i++) {
                coaches.add(buildSimulatedCoach(1 + i, "B" + i, CoachType.THIRD_AC, 64, stops, rng));
            }
            for (int i = 1; i <= 6; i++) {
                coaches.add(buildSimulatedCoach(5 + i, "S" + i, CoachType.SLEEPER, 72, stops, rng));
            }
        }

        return coaches;
    }

    private CoachComposition buildSimulatedCoach(int pos, String coachId, CoachType type, int capacity,
                                                 List<Station> stops, Random rng) {
        CoachComposition coach = new CoachComposition(pos, coachId, type, capacity);
        List<BerthAllocation> allocations = new ArrayList<>();

        for (int berth = 1; berth <= capacity; berth++) {
            boolean isBooked = rng.nextDouble() < 0.88; // 88% average booking rate

            if (isBooked) {
                int fromIdx = rng.nextInt(Math.max(1, stops.size() / 2));
                int toIdx = fromIdx + 1 + rng.nextInt(stops.size() - fromIdx - 1);
                String from = stops.get(fromIdx).getCode();
                String to = stops.get(toIdx).getCode();

                allocations.add(new BerthAllocation(
                        coachId, type, berth,
                        type == CoachType.AC_CHAIR_CAR ? BerthType.WINDOW_SEAT : BerthType.LOWER_BERTH,
                        true, "CNF", from, to
                ));
            } else {
                allocations.add(new BerthAllocation(
                        coachId, type, berth,
                        type == CoachType.AC_CHAIR_CAR ? BerthType.AISLE_SEAT : BerthType.UPPER_BERTH,
                        false, "VACANT", "", ""
                ));
            }
        }
        coach.setAllocations(allocations);
        return coach;
    }

    @Override
    public String getChartStatus(String trainNumber, LocalDate travelDate, String boardingStation) {
        return "CHART_PREPARED (Simulated)";
    }
}
