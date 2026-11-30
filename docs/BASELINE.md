# ViaNode Baseline Documentation

## 1. Project Background

ViaNode (originally developed as the Paris Metro & RER Pathfinder) is a Java-based public transit routing engine designed to compute optimal paths across rail networks using directed weighted graphs. The project has been extended to support both the original Paris Metro/RER dataset (`Paris_RER_Metro_v2.csv`) and a converted Istanbul Rail GTFS dataset (`datasets/istanbul/processed/Istanbul_Rail_v1.csv`).

---

## 2. Current Architecture

* **`src/Main.java`**: CLI entry point, CSV loader (`Scanner` with `UTF-8` and `String.split(",")`), graph builder (`toFillGraph()`), Paris `Test100.csv` runner, and interactive query loop.
* **`src/DirectedGraph.java`**: Core graph structure indexed by `stopID` (`HashMap<Integer, Vertex>`) with a secondary `stopName -> List<Vertex>` index (`verticesByStopName`), transfer edge builder (`addTransferEdges()`), and routing algorithms.
* **`src/Vertex.java`**: Station/line node storing `stopIDs`, `stopName`, `arrivalTime`, `stopSequence`, `directionID`, `routeShortName`, `routeLongName`, `routeType`, and outgoing `Edge` list.
* **`src/Edge.java`**: Directed edge with `source`, `destination`, `weight` (seconds), and `EdgeType` (`METRO` or `TRANSFER`).
* **`scripts/convert_istanbul_gtfs.py`**: Python 3 standard-library converter that transforms raw Istanbul GTFS CSV files into the 8-column Paris CSV format with Turkish character normalization (`normalize_turkish_text()`).

---

## 3. Supported Algorithms

1. **Dijkstra (`DirectedGraph.minimumTimeAlgorithm`)**:
   * Multi-source, multi-target shortest-time search using local `distances` and `parents` maps and immutable `DijkstraNode` entries in a `PriorityQueue`.
   * Accounts for `METRO` edge weights (travel time in seconds) and `TRANSFER` edge weights (`180` seconds).
   * Returns `void` and prints output when `Main.testFlag == false`.
2. **0-1 BFS (`DirectedGraph.fewerStopsAlgorithm`)**:
   * Multi-source, multi-target `ArrayDeque`-based 0-1 BFS minimizing the number of `METRO` edges (`weight = 1`) while treating `TRANSFER` edges as `0` cost.
   * Returns `List<Vertex>` (or `null` when unreachable).
3. **Yen's K-Shortest Paths (`DirectedGraph.findKShortestPaths`)**:
   * Runs per-start-vertex Yen's algorithm (`k = 5`) using `SearchState(vertex, lastWasTransfer)` to forbid consecutive `TRANSFER` edges and artificial initial `TRANSFER` edges, plus `bannedStopNames` and `hasPhysicalStationLoop()` to prevent physical station loops.
   * Deduplicates routes by `PathResult.getSignature()` (`stopID` + `EdgeType`) and returns up to `k` routes sorted by total duration.

---

## 4. Istanbul GTFS Integration

* **Source:** `datasets/istanbul/raw/` (8 GTFS CSV files with UTF-8 BOM and `_id` column).
* **Converter:** `scripts/convert_istanbul_gtfs.py` filters rail `route_type`s (`0`, `1`, `6`, `7` — 23 routes, 45 route-direction pairs), validates foreign keys and `stop_sequence`, converts `HH:MM:SS` to seconds, assigns deterministic positive integer `stop_id`s per `(orig_stop_id, route_id)`, and fixes `cp1254`-as-`latin1` Turkish mojibake.
* **CLI Selection:** `Main.java` accepts an optional CSV path via `args[0]` (defaulting to `Paris_RER_Metro_v2.csv`) and skips `Test100.csv` when running non-Paris datasets.

---

## 5. Graph Statistics

*Reported from prior experimental runs (not re-verified via source-code-only inspection in this document):*

| Dataset | Vertices | METRO Edges | Potential / Reported TRANSFER Edges |
|---|---:|---:|---:|
| Paris | 531 | 1054 | 412 |
| Istanbul | 262 | 468 | 140 |

---

## 6. Benchmark Methodology

*Reported experimental setup (not independently re-executed for this document; temporary benchmark code was deleted after execution):*

* **Hardware:** MacBook Air M1, 16 GB RAM.
* **Query Generation:** 100 unique `(origin, destination)` pairs per city (`origin != destination`) generated with fixed random seed `42`.
* **Execution Protocol:** 100-query JVM warm-up (excluded from timing), followed by 5 measured repetitions using `System.nanoTime()` per query (`3000` timed measurements in total).
* **Isolation:** Graph construction (`toFillGraph` + `addTransferEdges`) excluded from query timing; console output suppressed via `Main.testFlag = true`.

---

## 7. Benchmark Results

*Reported experimental results (milliseconds). Because the Paris and Istanbul graphs differ in size and connectivity (including 10 disconnected Istanbul queries), direct cross-city performance comparisons are limited:*

| Dataset | Algorithm | Mean | Median | P95 | Min | Max | Total |
|---|---|---:|---:|---:|---:|---:|---:|
| Paris | Dijkstra | 0.0990 | 0.0949 | 0.1636 | 0.0167 | 1.2919 | 49.48 |
| Istanbul | Dijkstra | 0.0362 | 0.0335 | 0.0602 | 0.0078 | 0.1914 | 18.10 |
| Paris | 0-1 BFS | 0.0663 | 0.0660 | 0.1125 | 0.0013 | 0.3072 | 33.16 |
| Istanbul | 0-1 BFS | 0.0263 | 0.0250 | 0.0482 | 0.0008 | 0.1170 | 13.16 |
| Paris | Yen K=5 | 5.7945 | 4.8838 | 16.8043 | 0.1545 | 37.8982 | 2897.24 |
| Istanbul | Yen K=5 | 1.6647 | 1.2437 | 4.3653 | 0.0009 | 9.8641 | 832.36 |

---

## 8. Functional Test Results

* **Reachability (Benchmark):**
  * Paris 0-1 BFS and Yen (`K=5`): `100/100` queries connected.
  * Istanbul 0-1 BFS and Yen (`K=5`): `90/100` queries connected (`10/100` disconnected).
  * Dijkstra reachability cannot be verified through its current `void`-returning API when `Main.testFlag = true`.
* **Verified CLI & Execution Scenarios:**
  * `Paris` (`Châtelet -> Nation`, `Nation -> Châtelet`, `Châtelet -> Châtelet`, `Bolivar -> Poissonnière`) executed cleanly.
  * `Istanbul` (`Kadıköy -> Taksim`) executed cleanly without crashing, though route correctness is **not** guaranteed due to station-name-based transfer issues:
    * Incorrect transfer between `M4` and `Marmaray` at `Göztepe`.
    * Missing connection between `Ayrılık Çeşmesi` and `Ayrılıkçeşme`.
    * Artificial transfers between `Marmaray` service variants.
    * Duplicate physical itineraries in alternative routes.
  * Observed route behaviors are reported separately from independent physical station-matching verification.

---

## 9. Known Bugs and Technical Debt

* **Incorrect station-name-based transfers:** `addTransferEdges()` connects any vertices sharing an exact `stop_name`, even when physically distant (`50m` threshold used for analysis only; physically close stations are not automatically valid transfer points).
* **Missing valid transfer connections:** Physically close stations with different `stop_name`s (`250m` threshold used for analysis only) are not connected.
* **Artificial transfers between service variants:** Multiple service variants or `stopID`s under the same station name can still create artificial transfer edges.
* **Duplicate physical itineraries:** `PathResult.getSignature()` includes `stopID`, allowing distinct `stopID` combinations of the same physical route to appear as separate alternatives.
* **CLI EOF exceptions:** `Main.java` lines `134`, `150`, and `163` call `inputScanner.nextLine()` / `next()` without checking `hasNextLine()` / `hasNext()`, throwing `NoSuchElementException` on EOF.
* **Ten disconnected Istanbul benchmark queries:** Missing transfer connections are a suspected cause, but the root cause remains unverified.
* **Fixed 180-second transfer penalty:** Hardcoded `TRANSFER_TIME_SECONDS = 180` in `DirectedGraph.java` regardless of station layout.
* **Naive Java CSV parsing:** `Main.java` uses `line.split(",")`, which breaks if any field contains a comma.
* **Global `testFlag` dependency:** `DirectedGraph` relies on `Main.testFlag` to suppress console output.
* **Missing permanent automated regression and benchmark infrastructure:** No JUnit/automated test suite or persistent benchmark harness exists in the repository.

---

## 10. Dataset Limitations

* **Expired GTFS calendar:** Istanbul `calendar.csv` covers `20180801 .. 20241231`.
* **Loss of timetable and coordinate information during conversion:** The 8-column Paris CSV format drops `stop_lat`, `stop_lon`, `frequencies.csv`, and multi-trip schedules.
* **Overly strict `stop_sequence` validation:** `convert_istanbul_gtfs.py` skips trips with `stop_sequence` gaps and aborts conversion if multiple patterns exist per `(route_id, direction_id)`.
* **Incomplete data-loss reporting:** Converter reports pattern-level loss (`0`) but does not quantify dropped timetable/frequency/coordinate metadata.

---

## 11. Baseline Acceptance Criteria

*Note: Meeting these criteria confirms baseline build and execution stability only; it does not imply production readiness or verified route correctness.*

1. `javac -d bin src/*.java` compiles with `0` errors.
2. Default Paris run (`java -cp bin Main`) executes `Test100.csv` (`100` valid queries) and interactive routing cleanly.
3. Istanbul run (`java -cp bin Main datasets/istanbul/processed/Istanbul_Rail_v1.csv`) skips `Test100.csv` and routes with UTF-8 Turkish station names.
4. `scripts/convert_istanbul_gtfs.py --dry-run` exits with `0` and reports `23` routes, `45` route-direction pairs, `262` vertices, `468` `METRO` edges, and `140` potential `TRANSFER` edges.

---

## 12. Local Dataset Setup and Reproducibility

* **Required Raw GTFS Files (`datasets/istanbul/raw/`):**
  `agency.csv`, `calendar.csv`, `frequencies.csv`, `routes.csv`, `shapes.csv`, `stop_times.csv`, `stops.csv`, `trips.csv`.
  *(Note: `convert_istanbul_gtfs.py` directly reads only `routes.csv`, `stops.csv`, `trips.csv`, `stop_times.csv`, and `calendar.csv`.)*
* **Gitignore & Licensing:** Raw and processed Istanbul datasets are excluded via `.gitignore`. Dataset distribution licensing has not yet been verified.
* **Reproducibility Commands (in order):**

```bash
python3 scripts/convert_istanbul_gtfs.py --dry-run
python3 scripts/convert_istanbul_gtfs.py
javac -encoding UTF-8 -d bin src/*.java
java -cp bin Main
java -cp bin Main datasets/istanbul/processed/Istanbul_Rail_v1.csv
```
