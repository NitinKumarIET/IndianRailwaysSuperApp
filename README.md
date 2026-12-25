# 🚆 Indian Railways SuperApp (RailPulse Enterprise)
### CRIS Unified National Operations, Passenger Intelligence & Infrastructure Suite

A unified, high-performance **Java 21/24 + JavaFX 23** desktop application combining all the analytical, scheduling, passenger telemetry, vacant berth, and platform management features of five enterprise railway tools into a single integrated system.

---

## 🌟 Executive Summary: 5 Apps in 1 SuperApp

The **Indian Railways SuperApp** integrates the following 5 previously separate systems into a seamless, interconnected architecture:

| Component | Source Application | Unified Capability in SuperApp |
|---|---|---|
| **Module 1 & 2** | `IndianRailwaysTrainDetailsFetcher` | **National Timetables & Station-to-Station Routing**: 3,745+ official trains, instant auto-complete, route reverse (⇄), day/category filters, halt timetables, scheduled platforms, and CSV/ASCII exports. |
| **Module 3** | `TrainBoardingMonitor` | **Commercial Stoppage Boarding & Deboarding Monitor**: Stoppage-by-stoppage passenger loads, boarding spikes, net load changes ($\Delta = B_i - D_i$), interactive route occupancy curves (`LineChart`), coach composition breakdowns (`1A, 2A, 3A, 3E, SL, CC`), and multi-source chart failover. |
| **Module 4** | `RailwaysVacantBerthAnalser` | **Vacant Berth & Coach Seat Intelligence**: Station-to-station vacant berth finder, smart 2-leg seat-hopping combinations, seat emptying timeline tracker, deboarding station boards, interactive AC Chair Car 3×2 visual seat map, and IRCTC `vbd` JSON parser. |
| **Module 5** | `IndianRailwaysFootfallMonitor` | **CRIS Passenger Footfall & Congestion Telemetry**: UTS & PRS passenger telemetry, station holding capacity stress ratios (NSG-1 to SG-3), 24-hour diurnal passenger curves, festival rush simulations (Chhath Puja, Diwali, Monsoon, Weekend), real-time transaction ticker (50–200 tx/sec), crowd surge injector, and RPF safety alarms with actionable SOPs. |
| **Module 6** | `IndianRailwaysAllStationsData` | **National Stations & Platforms Master Directory**: Master catalog of all **8,477 official stations**, embedded SQLite persistence (`stations.db`), multi-level cascading filters (Zone ➔ Division, Category, State, Platforms), real-time `+` / `–` platform count steppers, station CRUD, and network infrastructure analytics. |
| **Module 7** | *Unified System Diagnostics* | **Engine Diagnostics & Telemetry**: Heap memory telemetry with garbage collection trigger, dark/light theme coordinator, dataset health, and operational settings. |

---

## 🚀 Key Modules & System Architecture

### 1. 🚆 Trains Between Stations (Module 1)
- **Intelligent Autocomplete**: Search by station code (e.g. `NDLS`, `HWH`, `MMCT`, `BSB`, `CNB`) or city/station name.
- **Reverse Route (⇄)**: 1-click journey reversal.
- **Multi-Factor Filters**: Filter by day-of-week and train category (*Vande Bharat, Rajdhani, Shatabdi, Duronto, Superfast, Express*).
- **Popular Route Quick Chips**: 1-click exploration of high-density corridors like `New Delhi ⇄ Varanasi`, `Mumbai ⇄ New Delhi`, `Howrah ⇄ New Delhi`, `Chennai ⇄ Bengaluru`, etc.
- **Cross-Module Action Buttons**:
  - `⏱ Timetable`: Instantly loads full route schedule in Module 2.
  - `📈 Load`: Jumps to Module 3 to analyze stoppage boarding and coach load.
  - `💺 Berths`: Jumps to Module 4 to inspect vacant berths for this train.

### 2. ⏱ Train Schedule & Halts Timetable (Module 2)
- Search any 5-digit train number (e.g., `12419`, `12952`, `22435`, `12301`) or train name with live suggestions.
- **Hero Overview Card**: Train badge, category pill, route banner, total distance (km), journey duration, halts count, average speed (km/h), catering pantry status, running days, and booking classes.
- **Route Halts Timetable Table**: Stop #, station code & name, arrival & departure, halt minutes, cumulative distance, day, and scheduled platform number.
- **Direct Cross-Links**: Click any station code to immediately view its platforms and details in the National Station Directory!
- **Exports**: Export schedule to CSV or copy formatted ASCII timetable to clipboard.

### 3. 📈 Train Boarding & Stoppage Load (Module 3)
- Analyzes reservation charts from **IRCTC Online Charts Live**, **ChartMitra Live**, **Offline Simulated Mode**, or **Saved Browser JSON Files**.
- **Real-Time KPIs**: Total Boarded vs Total Capacity, Peak Occupancy Stoppage, Active Data Source, and Chart Preparation status.
- **Stoppages Table**: Boarding (+), Deboarding (-), Net Load Change, Onboard Passenger Occupancy (count and %), and Available Vacant Berths.
- **Interactive Route Occupancy Curve**: Visual `LineChart` plotting onboard passenger occupancy, boarding spikes, and vacant berths along the entire journey.
- **Coach Composition Breakdown**: Full breakdown of every coach in the rake (`1A`, `2A`, `3A`, `3E`, `SL`, `CC`) with capacity, booked berths, vacant berths, occupancy %, and visual load indicators.

### 4. 💺 Vacant Berth & Coach Seat Map (Module 4)
- **Journey Vacant Berth Finder**: Select `From` and `To` stations; instantly filters vacant berths with exact leg and extended route match badges.
- **Smart Seat-Hopping / Split Options**: If no single seat is vacant all the way, the system automatically finds viable 2-leg split combinations (e.g., Seat C1-9 from LKO to CNB, then Seat C1-78 from ETW to ALJN).
- **Seat Empty Tracker**:
  - *Mode A (Specific Seat Lookup)*: Visual horizontal train track timeline displaying vacant segments, green markers where passengers deboard, and red markers where seats get re-occupied.
  - *Mode B (Deboarding Station Board)*: Lists all seats that get emptied as passengers deboard at any selected station.
- **Interactive AC Chair Car (CC) Seat Map**: Realistic 3×2 layout (78 seats: Window, Middle, Aisle | Gangway | Aisle, Window) with color coding (Green = journey vacant, Orange = other segments, Slate = occupied) and click-to-inspect.
- **Open Any Custom JSON**: Load and parse any IRCTC `vbd` JSON file on the fly.

### 5. 🏢 Passenger Footfall & Congestion Telemetry (Module 5)
- **Executive Concourse Dashboard**: Total network footfall, UTS unreserved commuters, PRS reserved passengers, platform pass holders, zone-wise bar chart, ticketing breakdown pie chart, and top 10 stations capacity stress leaderboard.
- **Diurnal Curves & Station Explorer**: Inspect any station with 24-hour passenger traffic area chart (morning rush, evening departure, superfast arrivals) and arriving train manifests.
- **Rush Scenario Modeling**: Simulate Standard Weekday, Weekend Travel Peak (+15%), Chhath Puja / Diwali Rush (+45%), and Monsoon Delay Congestion (+25%).
- **Live Telemetry Stream**: Real-time transaction ticker generating live UTS & PRS ticketing transactions.
- **Instant Crowd Surge Injector**: Inject +30% or +50% passenger surges into major stations to test safety protocols.
- **RPF Congestion Alarms & SOPs**: Automated alarms when concourses approach crush load (>90% capacity), prescribing immediate Standard Operating Procedures.
- **CRIS Daily Operations Briefing**: 1-click clipboard copy of executive briefing.

### 6. 🏛 National Stations & Platforms Directory (Module 6)
- Catalogs all **8,477 official Indian Railways passenger stations** from the Railway Board's official classification document.
- **Platform Count Enrichment**: Curated platform counts for all major junctions and terminals (Howrah: 23, Sealdah: 21, CSMT: 18, Chennai Central: 17, New Delhi: 16, Ahmedabad: 12, Kanpur: 10, etc.).
- **Live Platform Steppers**: Click `+` / `–` buttons to adjust platform counts on the fly with immediate persistence to SQLite (`stations.db`).
- **Dynamic Multi-Level Filters**: Cascading Zone ➔ Division filter, Category filter (NSG 1–6, SG 1–3, HG 1–3), State filter, and Platform Count ranges (1, 2, 3–5, 6–9, 10+).
- **Complete CRUD**: Add new stations, edit existing stations, or delete stations.
- **Infrastructure Analytics**: Zone distributions, category split, platform capacity distribution, and top 20 mega terminals ranking.

### 7. ⚙ Engine Diagnostics & Settings (Module 7)
- Real-time JVM memory gauge with 1-click Garbage Collector trigger.
- Dataset verification: 8,477 Stations, 3,745 Trains, 18 Railway Zones.
- Light Mode and Dark Operations Mode toggle.

---

## 🛠️ Technology Stack

- **Java**: Java 21 / 24 (compiled with `--release 21`)
- **GUI Framework**: OpenJFX (JavaFX 23.0.2) Controls, Graphics, and Charts
- **Database**: Embedded SQLite with JDBC (`sqlite-jdbc` 3.48.0.0)
- **JSON Engines**: Google Gson 2.11.0 & Jackson 2.18.2
- **Build System**: Apache Maven 3.9+
- **Styling**: High-contrast Indian Railways CSS theme supporting Day Mode and Dark Operations Mode

---

## 🚀 How to Run

### Method 1: Double-Click Launcher (Windows)
Double-click `run.bat` in the project root:
```bat
run.bat
```

### Method 2: Maven JavaFX Run
```powershell
mvn javafx:run
```

### Method 3: Standalone Shaded Executable JAR
```powershell
mvn clean package -DskipTests
java -jar target/IndianRailwaysSuperApp-1.0.0.jar
```
Or double-click `run-jar.bat`.

### Running Automated Test Suite
```powershell
mvn test
```

---

## 📂 Project Structure

```
IndianRailwaysSuperApp/
├── pom.xml                                    # Maven configuration (JavaFX 23, SQLite, Gson, Jackson, JUnit 5)
├── run.bat                                    # 1-Click Windows Maven Launcher
├── run-jar.bat                                # 1-Click Standalone JAR Launcher
├── README.md                                  # Complete System Documentation
├── samples/                                   # Sample datasets (Gomti vbd, IRCTC charts, UTS/PRS CSVs)
├── src/
│   ├── main/
│   │   ├── java/com/railways/superapp/
│   │   │   ├── Launcher.java                  # Standalone JAR launcher bootstrap
│   │   │   ├── SuperApp.java                  # JavaFX Application lifecycle entry point
│   │   │   ├── core/
│   │   │   │   ├── AppContext.java            # Dependency injection container & singleton registry
│   │   │   │   ├── NavigationCoordinator.java # Cross-module event bus & deep-link coordinator
│   │   │   │   └── ThemeManager.java          # Light / Dark Operations theme coordinator
│   │   │   ├── model/
│   │   │   │   ├── Station.java               # Unified Station domain model (POJO + JavaFX properties)
│   │   │   │   ├── Train.java                 # Train domain entity (3,745+ train routes & specs)
│   │   │   │   ├── TrainStop.java             # Timetable stoppage halt model with platform numbers
│   │   │   │   ├── TrainSearchResult.java     # Station-to-station query result model
│   │   │   │   ├── CoachType.java             # Accommodation classes (1A, 2A, 3A, 3E, SL, CC, etc.)
│   │   │   │   ├── BerthType.java             # Berth types (LB, MB, UB, SL, SU, WS, AS, MS)
│   │   │   │   ├── BerthAllocation.java       # Individual seat allocation / vacancy slot
│   │   │   │   ├── CoachComposition.java      # Coach capacity and load composition
│   │   │   │   ├── StationBoardingSummary.java# Commercial stoppage boarding & net load metrics
│   │   │   │   ├── TrainBoardingReport.java   # Aggregated journey boarding curve report
│   │   │   │   ├── TrainSchedule.java         # Ordered commercial stoppage list
│   │   │   │   ├── BerthRecord.java           # IRCTC vbd vacant berth record
│   │   │   │   ├── ConnectingOption.java      # Smart 2-leg seat-hopping option
│   │   │   │   ├── SeatVacancyTimeline.java   # Station-by-station vacancy timeline for specific seat
│   │   │   │   ├── TrainRoute.java            # Topological route ordering & segment checking
│   │   │   │   ├── VacantBerthData.java       # Root IRCTC vbd chart container
│   │   │   │   ├── StationFlowItem.java       # Deboarding vs boarding counts per station
│   │   │   │   ├── StationCategory.java       # Commercial categories (NSG1-6, SG1-3, HG1-3)
│   │   │   │   ├── TicketType.java            # UTS daily, season, PRS, platform visitors
│   │   │   │   ├── PassengerClass.java        # Travel classes for ticket streams
│   │   │   │   ├── TicketRecord.java          # UTS/PRS transaction telemetry record
│   │   │   │   ├── PassengerManifest.java     # Train passenger manifest record
│   │   │   │   ├── FootfallSnapshot.java      # Station daily footfall & capacity stress snapshot
│   │   │   │   ├── CongestionLevel.java       # NORMAL, MODERATE, HIGH, CRITICAL (Crush Load)
│   │   │   │   └── CongestionAlert.java       # Alert model with actionable RPF SOPs
│   │   │   ├── service/
│   │   │   │   ├── timetable/
│   │   │   │   │   └── TimetableService.java  # Offline national timetable search engine
│   │   │   │   ├── stations/
│   │   │   │   │   └── StationMasterDatabaseService.java # SQLite persistence & CRUD manager
│   │   │   │   ├── boarding/
│   │   │   │   │   ├── ChartDataProvider.java# Provider contract
│   │   │   │   │   ├── CompositeChartProvider.java # Auto failover: IRCTC -> ChartMitra -> Simulated
│   │   │   │   │   ├── SimulatedChartProvider.java # Realistic simulation with authentic distributions
│   │   │   │   │   ├── LocalFileChartProvider.java # Browser DevTools JSON chart parser
│   │   │   │   │   ├── IrctcOnlineChartsProvider.java # IRCTC HTTP client
│   │   │   │   │   ├── ChartMitraProvider.java     # ChartMitra HTTP client
│   │   │   │   │   └── TrainBoardingService.java   # Boarding curves & occupancy math
│   │   │   │   ├── vacantberth/
│   │   │   │   │   └── VacantBerthService.java# Vacant berth query, seat hopping & timeline tracker
│   │   │   │   ├── footfall/
│   │   │   │   │   ├── FootfallStationRepository.java # Holding capacities & station coordinates
│   │   │   │   │   ├── FootfallIngestionService.java  # Diurnal curves & synthetic telemetry generator
│   │   │   │   │   └── FootfallAnalyticsService.java  # Rush modeling, ticker & RPF alert engine
│   │   │   │   └── export/
│   │   │   │       ├── AsciiTablePrinter.java # Clean formatted ASCII tables
│   │   │   │       ├── CsvReportExporter.java # CSV report exporter
│   │   │   │       └── JsonReportExporter.java# Structured JSON exporter
│   │   │   └── ui/
│   │   │       ├── SuperAppMainWindow.java    # Grand Executive Window layout
│   │   │       ├── components/
│   │   │       │   ├── AutoCompleteTextField.java # Live suggestion popup dropdown
│   │   │       │   ├── CoachSeatMap.java          # Interactive AC Chair Car 3×2 visualizer
│   │   │       │   ├── TimelineVisualizer.java    # Route track station vacancy visualizer
│   │   │       │   └── StationEditDialog.java     # Add/Edit station modal dialog
│   │   │       └── modules/
│   │   │           ├── TrainEnquiryModule.java    # Module 1: Trains Between Stations
│   │   │           ├── TrainScheduleModule.java   # Module 2: Train Route Schedule & Timetable
│   │   │           ├── TrainBoardingModule.java   # Module 3: Stoppage Boarding & Deboarding Monitor
│   │   │           ├── VacantBerthModule.java     # Module 4: Vacant Berth Analyser & Seat Map
│   │   │           ├── FootfallTelemetryModule.java# Module 5: Passenger Footfall & Congestion
│   │   │           ├── StationsDirectoryModule.java# Module 6: National Stations & Platforms
│   │   │           └── SystemSettingsModule.java  # Module 7: Engine Diagnostics & Settings
│   │   └── resources/
│   │       ├── css/
│   │       │   └── styles.css                 # Master stylesheet (Day & Night themes)
│   │       └── data/
│   │           ├── stations.db                # Master SQLite database (8,477 stations)
│   │           ├── stations.json              # Bundled stations JSON catalog
│   │           ├── trains.json                # 3,745+ official trains & routes
│   │           ├── train_schedules.json       # Train schedules dataset
│   │           └── sample_gomti_vacant_berths.json # Gomti Express IRCTC vbd chart
│   └── test/
│       └── java/com/railways/superapp/
│           └── SuperAppIntegrationTest.java   # Automated unit & integration tests
```
