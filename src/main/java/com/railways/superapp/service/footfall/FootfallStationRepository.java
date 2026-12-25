package com.railways.superapp.service.footfall;

import com.railways.superapp.model.Station;
import com.railways.superapp.service.stations.StationMasterDatabaseService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory repository managing stations for network footfall monitoring, holding capacities,
 * and congestion telemetry.
 */
public class FootfallStationRepository {

    private final Map<String, Station> stationsByCode = new ConcurrentHashMap<>();

    public FootfallStationRepository() {
        loadDefaultStations();
    }

    private void loadDefaultStations() {
        // Northern Railway (NR)
        addStation("NDLS", "New Delhi", "NR", "Delhi", "NSG1", 16, 500_000, "Delhi", 28.6415, 77.2207);
        addStation("DLI", "Old Delhi", "NR", "Delhi", "NSG1", 16, 380_000, "Delhi", 28.6606, 77.2285);
        addStation("ANVT", "Anand Vihar Terminal", "NR", "Delhi", "NSG1", 7, 220_000, "Delhi", 28.6508, 77.3153);
        addStation("LKO", "Lucknow Charbagh", "NR", "Lucknow", "NSG1", 9, 270_000, "Uttar Pradesh", 26.8322, 80.9234);
        addStation("BSB", "Varanasi Junction", "NR", "Lucknow", "NSG1", 9, 260_000, "Uttar Pradesh", 25.3284, 82.9868);
        addStation("JAT", "Jammu Tawi", "NR", "Firozpur", "NSG2", 3, 90_000, "Jammu & Kashmir", 32.7061, 74.8797);

        // Eastern Railway (ER)
        addStation("HWH", "Howrah Junction", "ER", "Howrah", "NSG1", 23, 1_000_000, "West Bengal", 22.5839, 88.3429);
        addStation("SDAH", "Sealdah", "ER", "Sealdah", "SG1", 21, 1_200_000, "West Bengal", 22.5697, 88.3697);
        addStation("ASN", "Asansol Junction", "ER", "Asansol", "NSG2", 7, 140_000, "West Bengal", 23.6871, 86.9746);
        addStation("MLDT", "Malda Town", "ER", "Malda", "NSG3", 7, 85_000, "West Bengal", 25.0108, 88.1411);

        // Western Railway (WR)
        addStation("MMCT", "Mumbai Central", "WR", "Mumbai WR", "NSG1", 9, 320_000, "Maharashtra", 18.9696, 72.8193);
        addStation("BVI", "Borivali", "WR", "Mumbai WR", "SG1", 8, 850_000, "Maharashtra", 19.2291, 72.8573);
        addStation("ADI", "Ahmedabad Junction", "WR", "Ahmedabad", "NSG1", 12, 320_000, "Gujarat", 23.0238, 72.6011);
        addStation("ST", "Surat", "WR", "Mumbai WR", "NSG1", 4, 210_000, "Gujarat", 21.2049, 72.8406);
        addStation("BRC", "Vadodara Junction", "WR", "Vadodara", "NSG2", 7, 180_000, "Gujarat", 22.3107, 73.1812);

        // Central Railway (CR)
        addStation("CSMT", "Chhatrapati Shivaji Maharaj Terminus", "CR", "Mumbai CR", "SG1", 18, 950_000, "Maharashtra", 18.9401, 72.8354);
        addStation("LTT", "Lokmanya Tilak Terminus", "CR", "Mumbai CR", "NSG2", 5, 180_000, "Maharashtra", 19.0688, 72.8906);
        addStation("PUNE", "Pune Junction", "CR", "Pune", "NSG1", 6, 280_000, "Maharashtra", 18.5284, 73.8744);
        addStation("NGP", "Nagpur Junction", "CR", "Nagpur", "NSG1", 8, 220_000, "Maharashtra", 21.1524, 79.0888);
        addStation("BSL", "Bhusaval Junction", "CR", "Bhusawal", "NSG2", 8, 130_000, "Maharashtra", 21.0455, 75.7885);

        // Southern Railway (SR)
        addStation("MAS", "Chennai Central (Dr. MGR)", "SR", "Chennai", "NSG1", 17, 450_000, "Tamil Nadu", 13.0827, 80.2755);
        addStation("MS", "Chennai Egmore", "SR", "Chennai", "NSG1", 11, 320_000, "Tamil Nadu", 13.0784, 80.2616);
        addStation("CBE", "Coimbatore Junction", "SR", "Salem", "NSG2", 6, 160_000, "Tamil Nadu", 11.0016, 76.9628);
        addStation("TVC", "Thiruvananthapuram Central", "SR", "Thiruvananthapuram", "NSG2", 5, 150_000, "Kerala", 8.4875, 76.9525);
        addStation("ERS", "Ernakulam Junction", "SR", "Thiruvananthapuram", "NSG2", 6, 140_000, "Kerala", 9.9676, 76.2917);

        // South Central Railway (SCR)
        addStation("SC", "Secunderabad Junction", "SCR", "Secunderabad", "NSG1", 10, 310_000, "Telangana", 17.4344, 78.5013);
        addStation("HYB", "Hyderabad Deccan (Nampally)", "SCR", "Secunderabad", "NSG2", 6, 140_000, "Telangana", 17.3916, 78.4688);
        addStation("BZA", "Vijayawada Junction", "SCR", "Vijayawada", "NSG1", 10, 260_000, "Andhra Pradesh", 16.5186, 80.6195);
        addStation("GNT", "Guntur Junction", "SCR", "Guntur", "NSG3", 7, 95_000, "Andhra Pradesh", 16.3067, 80.4365);

        // South Western Railway (SWR)
        addStation("SBC", "KSR Bengaluru City", "SWR", "Bengaluru", "NSG1", 10, 320_000, "Karnataka", 12.9781, 77.5694);
        addStation("YPR", "Yesvantpur Junction", "SWR", "Bengaluru", "NSG2", 6, 160_000, "Karnataka", 13.0238, 77.5503);
        addStation("MYS", "Mysuru Junction", "SWR", "Mysuru", "NSG2", 6, 110_000, "Karnataka", 12.3160, 76.6433);
        addStation("UBL", "SSS Hubballi Junction", "SWR", "Hubballi", "NSG2", 8, 120_000, "Karnataka", 15.3489, 75.1479);

        // East Central Railway (ECR)
        addStation("PNBE", "Patna Junction", "ECR", "Danapur", "NSG1", 10, 360_000, "Bihar", 25.6022, 85.1376);
        addStation("DDU", "Pt. Deen Dayal Upadhyaya Jn", "ECR", "DDU", "NSG1", 8, 250_000, "Uttar Pradesh", 25.2818, 83.1189);
        addStation("GAYA", "Gaya Junction", "ECR", "DDU", "NSG2", 9, 130_000, "Bihar", 24.8055, 84.9994);
        addStation("MFP", "Muzaffarpur Junction", "ECR", "Sonpur", "NSG2", 5, 140_000, "Bihar", 26.1209, 85.3906);

        // North Central Railway (NCR)
        addStation("CNB", "Kanpur Central", "NCR", "Prayagraj", "NSG1", 10, 310_000, "Uttar Pradesh", 26.4547, 80.3507);
        addStation("PRYJ", "Prayagraj Junction", "NCR", "Prayagraj", "NSG1", 10, 280_000, "Uttar Pradesh", 25.4484, 81.8284);
        addStation("AGC", "Agra Cantt", "NCR", "Agra", "NSG1", 6, 170_000, "Uttar Pradesh", 27.1583, 78.0081);
        addStation("GWL", "Gwalior Junction", "NCR", "Jhansi", "NSG2", 4, 120_000, "Madhya Pradesh", 26.2163, 78.1887);

        // North Eastern Railway (NER)
        addStation("GKP", "Gorakhpur Junction", "NER", "Varanasi", "NSG1", 10, 260_000, "Uttar Pradesh", 26.7588, 83.3857);
        addStation("CPR", "Chhapra Junction", "NER", "Varanasi", "NSG2", 5, 110_000, "Bihar", 25.7796, 84.7499);

        // South Eastern Railway (SER)
        addStation("TATA", "Tatanagar Junction", "SER", "Chakradharpur", "NSG2", 5, 140_000, "Jharkhand", 22.7661, 86.2029);
        addStation("KGP", "Kharagpur Junction", "SER", "Kharagpur", "NSG2", 12, 170_000, "West Bengal", 22.3396, 87.3242);
        addStation("RNC", "Ranchi Junction", "SER", "Ranchi", "NSG2", 6, 120_000, "Jharkhand", 23.3512, 85.3400);

        // East Coast Railway (ECoR)
        addStation("BBS", "Bhubaneswar", "ECoR", "Khurda Road", "NSG1", 6, 200_000, "Odisha", 20.2678, 85.8440);
        addStation("PURI", "Puri", "ECoR", "Khurda Road", "NSG2", 8, 140_000, "Odisha", 19.8135, 85.8312);
        addStation("VSKP", "Visakhapatnam", "ECoR", "Waltair", "NSG1", 8, 210_000, "Andhra Pradesh", 17.7215, 83.2906);

        // West Central Railway (WCR)
        addStation("BPL", "Bhopal Junction", "WCR", "Bhopal", "NSG1", 6, 210_000, "Madhya Pradesh", 23.2677, 77.4126);
        addStation("RKMP", "Rani Kamlapati", "WCR", "Bhopal", "NSG1", 5, 130_000, "Madhya Pradesh", 23.2084, 77.4397);
        addStation("JBP", "Jabalpur", "WCR", "Jabalpur", "NSG2", 6, 140_000, "Madhya Pradesh", 23.1678, 79.9574);

        // North Western Railway (NWR)
        addStation("JP", "Jaipur Junction", "NWR", "Jaipur", "NSG1", 8, 260_000, "Rajasthan", 26.9196, 75.7878);
        addStation("JU", "Jodhpur Junction", "NWR", "Jodhpur", "NSG2", 5, 130_000, "Rajasthan", 26.2847, 73.0216);

        // Northeast Frontier Railway (NFR)
        addStation("GHY", "Guwahati", "NFR", "Lumding", "NSG1", 7, 190_000, "Assam", 26.1862, 91.7544);

        // South East Central Railway (SECR)
        addStation("BSP", "Bilaspur Junction", "SECR", "Bilaspur", "NSG1", 8, 170_000, "Chhattisgarh", 22.0797, 82.1648);
        addStation("R", "Raipur Junction", "SECR", "Raipur", "NSG1", 7, 180_000, "Chhattisgarh", 21.2588, 81.6296);
    }

    private void addStation(String code, String name, String zone, String div, String cat,
                            int platforms, int capacity, String state, double lat, double lon) {
        Station s = new Station(0, name, code, cat, div, zone, div, state, platforms);
        s.setHoldingCapacity(capacity);
        s.setLatitude(lat);
        s.setLongitude(lon);
        stationsByCode.put(code.toUpperCase(), s);
    }

    public List<Station> getAllStations() {
        return new ArrayList<>(stationsByCode.values());
    }

    public Station getStation(String code) {
        if (code == null) return null;
        return stationsByCode.get(code.trim().toUpperCase());
    }

    public List<Station> getStationsByZone(String zone) {
        return stationsByCode.values().stream()
                .filter(s -> s.getZone().equalsIgnoreCase(zone))
                .collect(Collectors.toList());
    }
}
