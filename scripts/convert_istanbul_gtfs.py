#!/usr/bin/env python3
"""Convert Istanbul GTFS rail data to Paris Metro Pathfinder 8-column CSV format."""

import argparse
import csv
import math
import sys
from collections import defaultdict
from pathlib import Path

RAIL_ROUTE_TYPES = {"0", "1", "6", "7"}
OUTPUT_COLUMNS = [
    "stop_id",
    "stop_name",
    "arrival_time",
    "stop_sequence",
    "direction_id",
    "route_short_name",
    "route_long_name",
    "route_type",
]


TURKISH_FIX_TABLE = str.maketrans({
    "Ý": "İ",
    "ý": "ı",
    "Þ": "Ş",
    "þ": "ş",
    "Ð": "Ğ",
    "ð": "ğ",
})


def normalize_turkish_text(text: str) -> str:
    """Fix cp1254-as-latin1 mojibake characters idempotently without altering valid Turkish text."""
    return text.translate(TURKISH_FIX_TABLE)


def parse_gtfs_time(hms: str) -> int:
    """Convert GTFS HH:MM:SS (including >= 24:00:00) to integer seconds."""
    parts = hms.strip().split(":")
    if len(parts) != 3:
        raise ValueError(f"Invalid time format: {hms!r}")
    hours, minutes, seconds = int(parts[0]), int(parts[1]), int(parts[2])
    if hours < 0 or not (0 <= minutes < 60) or not (0 <= seconds < 60):
        raise ValueError(f"Out-of-range time: {hms!r}")
    return hours * 3600 + minutes * 60 + seconds


def haversine_m(lat1: float, lon1: float, lat2: float, lon2: float) -> float:
    """Return great-circle distance in meters."""
    r = 6371000.0
    p1, p2 = math.radians(lat1), math.radians(lat2)
    dp = math.radians(lat2 - lat1)
    dl = math.radians(lon2 - lon1)
    a = math.sin(dp / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(dl / 2) ** 2
    return 2 * r * math.atan2(math.sqrt(a), math.sqrt(1 - a))


def load_csv(path: Path) -> list[dict[str, str]]:
    with path.open("r", encoding="utf-8-sig", newline="") as f:
        return list(csv.DictReader(f))


def main() -> int:
    parser = argparse.ArgumentParser(description="Convert Istanbul GTFS rail data to Paris CSV format.")
    parser.add_argument("--dry-run", action="store_true", help="Validate and report without writing output CSV.")
    args = parser.parse_args()

    repo_root = Path(__file__).resolve().parent.parent
    raw_dir = repo_root / "datasets" / "istanbul" / "raw"
    out_path = repo_root / "datasets" / "istanbul" / "processed" / "Istanbul_Rail_v1.csv"

    routes_rows = load_csv(raw_dir / "routes.csv")
    stops_rows = load_csv(raw_dir / "stops.csv")
    trips_rows = load_csv(raw_dir / "trips.csv")
    stop_times_rows = load_csv(raw_dir / "stop_times.csv")
    calendar_rows = load_csv(raw_dir / "calendar.csv")

    routes = {r["route_id"]: r for r in routes_rows if r.get("route_type") in RAIL_ROUTE_TYPES}
    stops = {s["stop_id"]: s for s in stops_rows}
    cal_ids = {c["service_id"] for c in calendar_rows if c.get("service_id")}

    skipped_trips: list[tuple[str, str]] = []
    valid_trips: dict[str, dict[str, str]] = {}
    for t in trips_rows:
        rid = t.get("route_id", "")
        if rid not in routes:
            continue
        tid = t.get("trip_id", "")
        if t.get("service_id", "") not in cal_ids:
            skipped_trips.append((tid, "missing_service_id"))
            continue
        if t.get("direction_id", "") not in {"0", "1"}:
            skipped_trips.append((tid, f"invalid_direction_id:{t.get('direction_id')}"))
            continue
        valid_trips[tid] = t

    trip_stop_times: dict[str, list[tuple[int, int, str]]] = defaultdict(list)
    skipped_st = 0
    for st in stop_times_rows:
        tid = st.get("trip_id", "")
        if tid not in valid_trips:
            continue
        sid = st.get("stop_id", "")
        seq_str = st.get("stop_sequence", "")
        arr_str = st.get("arrival_time", "")
        if sid not in stops or not seq_str.isdigit():
            skipped_st += 1
            continue
        try:
            arr_sec = parse_gtfs_time(arr_str)
        except ValueError:
            skipped_st += 1
            continue
        trip_stop_times[tid].append((int(seq_str), arr_sec, sid))

    # Validate each trip's sequence and travel times
    rd_groups: dict[tuple[str, str], list[str]] = defaultdict(list)
    for tid, t in valid_trips.items():
        seqs = sorted(trip_stop_times.get(tid, []), key=lambda x: x[0])
        if len(seqs) < 2:
            skipped_trips.append((tid, "fewer_than_2_stops"))
            continue
        bad_trip = False
        for i in range(len(seqs) - 1):
            if seqs[i + 1][0] != seqs[i][0] + 1:
                skipped_trips.append((tid, "stop_sequence_gap"))
                bad_trip = True
                break
            if seqs[i + 1][1] < seqs[i][1]:
                skipped_trips.append((tid, "negative_travel_time"))
                bad_trip = True
                break
        if not bad_trip:
            trip_stop_times[tid] = seqs
            rd_groups[(t["route_id"], t["direction_id"])].append(tid)

    # Check pattern uniqueness per (route_id, direction_id) and pick deterministic representative
    rep_trips: list[tuple[str, str, str]] = []
    for (rid, did), tids in sorted(rd_groups.items()):
        patterns = {tuple(x[2] for x in trip_stop_times[tid]) for tid in tids}
        if len(patterns) > 1:
            print(f"ERROR: Multiple stop patterns for route={rid}, direction={did} ({len(patterns)} patterns).", file=sys.stderr)
            return 1
        rep_tid = sorted(tids)[0]
        rep_trips.append((rid, did, rep_tid))

    # Assign deterministic positive Java int stop_ids per (orig_stop_id, route_id)
    pair_to_new_id: dict[tuple[str, str], int] = {}
    next_id = 1
    orig_stop_ids_used: set[str] = set()
    output_rows: list[list[str]] = []
    text_issues: list[str] = []
    normalized_changes: dict[str, str] = {}

    for rid, did, tid in rep_trips:
        r = routes[rid]
        r_short_raw = r["route_short_name"]
        r_long_raw = r["route_long_name"]
        r_short = normalize_turkish_text(r_short_raw)
        r_long = normalize_turkish_text(r_long_raw)
        if r_short != r_short_raw:
            normalized_changes[r_short_raw] = r_short
        if r_long != r_long_raw:
            normalized_changes[r_long_raw] = r_long
        r_type = r["route_type"]
        for seq_num, arr_sec, orig_sid in trip_stop_times[tid]:
            orig_stop_ids_used.add(orig_sid)
            key = (orig_sid, rid)
            if key not in pair_to_new_id:
                pair_to_new_id[key] = next_id
                next_id += 1
            new_sid = pair_to_new_id[key]
            s_name_raw = stops[orig_sid]["stop_name"]
            s_name = normalize_turkish_text(s_name_raw)
            if s_name != s_name_raw:
                normalized_changes[s_name_raw] = s_name
            for field_name, val in [("stop_name", s_name), ("route_short_name", r_short), ("route_long_name", r_long)]:
                if "," in val or "\n" in val or "\r" in val:
                    text_issues.append(f"{field_name} contains comma/newline: {val!r}")
            output_rows.append([
                str(new_sid),
                s_name,
                str(arr_sec),
                str(seq_num),
                did,
                r_short,
                r_long,
                r_type,
            ])

    # Count expected METRO edges and potential TRANSFER edges
    metro_edges = sum(len(trip_stop_times[tid]) - 1 for _, _, tid in rep_trips)
    name_to_new_ids: dict[str, set[int]] = defaultdict(set)
    for (orig_sid, _), new_sid in pair_to_new_id.items():
        name_to_new_ids[normalize_turkish_text(stops[orig_sid]["stop_name"])].add(new_sid)
    transfer_edges = sum(len(ids) * (len(ids) - 1) for ids in name_to_new_ids.values() if len(ids) > 1)

    # Coordinate proximity & name collision report
    rail_stops = [
        (sid, normalize_turkish_text(stops[sid]["stop_name"]), float(stops[sid]["stop_lat"]), float(stops[sid]["stop_lon"]))
        for sid in orig_stop_ids_used
    ]
    same_name_diff_loc = 0
    diff_name_near_250m = 0
    for i in range(len(rail_stops)):
        for j in range(i + 1, len(rail_stops)):
            d = haversine_m(rail_stops[i][2], rail_stops[i][3], rail_stops[j][2], rail_stops[j][3])
            if rail_stops[i][1] == rail_stops[j][1] and d > 50:
                same_name_diff_loc += 1
            elif rail_stops[i][1] != rail_stops[j][1] and d <= 250:
                diff_name_near_250m += 1

    cal_starts = [c["start_date"] for c in calendar_rows if c.get("start_date")]
    cal_ends = [c["end_date"] for c in calendar_rows if c.get("end_date")]

    print("=== Istanbul GTFS -> Paris CSV Conversion Report ===")
    print(f"Mode: {'DRY-RUN (no file written)' if args.dry_run else f'WRITE -> {out_path}'}")
    print(f"Selected rail routes: {len(routes)}")
    print(f"Route-direction pairs: {len(rd_groups)}")
    print(f"Representative trips: {len(rep_trips)}")
    print(f"Unique original stop_ids: {len(orig_stop_ids_used)}")
    print(f"Unique new stop_ids: {len(pair_to_new_id)}")
    print(f"Expected METRO edges: {metro_edges}")
    print(f"Potential TRANSFER edges: {transfer_edges}")
    print(f"Skipped trips: {len(skipped_trips)}, Skipped stop_times: {skipped_st}")
    print(f"Data loss check: 0 lost patterns (all {len(rd_groups)} route-dir pairs have 1 unique pattern)")
    print(f"Same-name stations >50m apart: {same_name_diff_loc}")
    print(f"Different-name stations <=250m apart: {diff_name_near_250m}")
    print(f"Text compatibility issues (comma/newline): {len(text_issues)}")
    if text_issues:
        for issue in text_issues[:5]:
            print(f"  - {issue}")
    print(f"Calendar validity: {min(cal_starts)} .. {max(cal_ends)} ({len(calendar_rows)} services)")
    print(f"Normalized Turkish strings: {len(normalized_changes)}")
    for old_s, new_s in sorted(normalized_changes.items())[:15]:
        print(f"  {old_s} -> {new_s}")

    if not args.dry_run:
        out_path.parent.mkdir(parents=True, exist_ok=True)
        with out_path.open("w", encoding="utf-8", newline="") as f:
            writer = csv.writer(f)
            writer.writerow(OUTPUT_COLUMNS)
            writer.writerows(output_rows)

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
