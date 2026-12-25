package com.railways.superapp.service.boarding;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.railways.superapp.model.*;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses raw JSON chart responses saved directly from browser DevTools (IRCTC Online Charts or ChartMitra).
 */
public class LocalFileChartProvider implements ChartDataProvider {

    private final ObjectMapper mapper = new ObjectMapper();
    private File activeFile;

    public LocalFileChartProvider() {}

    public LocalFileChartProvider(File file) {
        this.activeFile = file;
    }

    public void setActiveFile(File file) {
        this.activeFile = file;
    }

    @Override
    public String getProviderName() {
        return "Local Saved JSON File";
    }

    @Override
    public boolean isAvailable() {
        return activeFile != null && activeFile.exists() && activeFile.canRead();
    }

    @Override
    public TrainSchedule fetchSchedule(String trainNumber, LocalDate travelDate, String boardingStation) throws Exception {
        if (!isAvailable()) {
            throw new IllegalStateException("No local JSON chart file loaded");
        }

        JsonNode root = mapper.readTree(activeFile);
        List<Station> stoppages = new ArrayList<>();

        // ChartMitra or IRCTC response formats
        JsonNode trainScheduleNode = root.has("trainSchedule") ? root.get("trainSchedule") : root.get("stationList");
        if (trainScheduleNode != null && trainScheduleNode.isArray()) {
            for (JsonNode st : trainScheduleNode) {
                String code = st.has("stationCode") ? st.get("stationCode").asText() : st.get("code").asText();
                String name = st.has("stationName") ? st.get("stationName").asText() : code;
                stoppages.add(new Station(code, name));
            }
        }

        if (stoppages.isEmpty()) {
            // Fall back to Simulated preset
            return new SimulatedChartProvider().fetchSchedule(trainNumber, travelDate, boardingStation);
        }

        String name = root.has("trainName") ? root.get("trainName").asText() : "Train " + trainNumber;
        return new TrainSchedule(trainNumber, name, stoppages);
    }

    @Override
    public List<CoachComposition> fetchCoachComposition(String trainNumber, LocalDate travelDate, String boardingStation) throws Exception {
        if (!isAvailable()) {
            throw new IllegalStateException("No local JSON chart file loaded");
        }

        JsonNode root = mapper.readTree(activeFile);
        List<CoachComposition> coaches = new ArrayList<>();

        JsonNode coachListNode = root.has("coachDetails") ? root.get("coachDetails") : root.get("coaches");
        if (coachListNode != null && coachListNode.isArray()) {
            int pos = 1;
            for (JsonNode c : coachListNode) {
                String coachId = c.has("coachId") ? c.get("coachId").asText() : "C" + pos;
                String typeStr = c.has("coachType") ? c.get("coachType").asText() : "SL";
                CoachType coachType = CoachType.fromCode(typeStr);
                int capacity = c.has("totalBerths") ? c.get("totalBerths").asInt() : coachType.getDefaultCapacity();

                CoachComposition comp = new CoachComposition(pos++, coachId, coachType, capacity);
                List<BerthAllocation> allocs = new ArrayList<>();

                JsonNode allocNode = c.has("allocations") ? c.get("allocations") : c.get("berths");
                if (allocNode != null && allocNode.isArray()) {
                    for (JsonNode b : allocNode) {
                        int bNum = b.has("berthNumber") ? b.get("berthNumber").asInt() : 1;
                        boolean booked = b.has("booked") && b.get("booked").asBoolean();
                        String from = b.has("from") ? b.get("from").asText() : "";
                        String to = b.has("to") ? b.get("to").asText() : "";
                        allocs.add(new BerthAllocation(coachId, coachType, bNum, BerthType.LOWER_BERTH, booked, booked ? "CNF" : "VACANT", from, to));
                    }
                }
                comp.setAllocations(allocs);
                coaches.add(comp);
            }
        }

        if (coaches.isEmpty()) {
            return new SimulatedChartProvider().fetchCoachComposition(trainNumber, travelDate, boardingStation);
        }

        return coaches;
    }

    @Override
    public String getChartStatus(String trainNumber, LocalDate travelDate, String boardingStation) {
        return "CHART_PREPARED (Local File: " + (activeFile != null ? activeFile.getName() : "None") + ")";
    }
}
