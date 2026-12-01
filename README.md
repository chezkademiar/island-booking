# Island Tourism & Transport Booking System (CCINFOM)

## Members and Modules
1. **Jacqui De Gueno** — `DestinationPanel`, `DestinationController`, `DestinationDAO`, `DestinationReportPanel`
2. **Patrick Geronimo** — `TransportPanel`, `TransportController`, `TransportDAO`, `TransportReportPanel`
3. **Anthony Chio Reyes** — `RoutePanel`, `RouteController`, `RouteDAO`, `RouteReportPanel`
4. **Chezka Demiar** — `BookingPanel`, `BookingController`, `BookingDAO`, `BookingStatusReportPanel`

---

## How to Run
1. Set your local MySQL `root` password to the group password: `p@ssword`
2. Run `sql/database.sql`, then `sql/sampledata.sql` in **MySQL Workbench** *(creates the `island_booking` database and the limited `island_app` user used by the app)*
3. Open the project in **NetBeans** and verify that the MySQL Connector `.jar` inside `lib/` is added under **Libraries**
4. Run `app/Main.java` (right-click → **Run File**)

---

## Git & Coding Rules
- **Only edit your own files** (shared files in `app/`, `view/Ui.java`, `view/Theme.java`, and `view/ReportStyle.java` require group coordination before editing).
- **Write Swing panels in code.** Do not use the NetBeans drag-and-drop GUI builder (it generates `.form` files that cause Git merge conflicts).
- **Never push straight to `main`.** Create your own branch (`git checkout -b feature/your-name`) and open a Pull Request to merge into `main`.

---

## Domain Values & Business Rules
- **Destination status:** `Open`, `Closed`
- **Transport status:** `Available`, `Maintenance`, `In-Transit`
- **Route status:** `Active`, `Inactive`
- **Booking status:** `Booked`, `Completed`, `Cancelled`
- **Transport types:** `Boat`, `Speedboat`, `Ferry`
- **Schema naming (per instructor feedback):** `island_destination.island_code`, `route.origin_code`
- **Total fare:** `base_fare × number_of_pax` (locked at booking time so later route fare edits do not alter past bookings)
- **Capacity & conflict check:** Checked per `transport_id`, `travel_date`, and `departure_time`, counting **only `Booked`** bookings. A vehicle cannot be assigned to two different routes at the same date and time.
- **Booking lifecycle:**
  - `Booked` trips cannot be created or rescheduled into the past, and require an `Active` route, `Open` origin/destination islands, and a non-`Maintenance` transport of matching type.
  - `Completed` bookings cannot be recorded for future dates/times.
  - `Completed` and `Cancelled` bookings are final and cannot be modified.

---

## Report Definitions
- **Island Destination Report (`DestinationReportPanel`):** Sums `number_of_pax` grouped by destination island (`route.destination_code`) for the selected month and year, counting **`Completed` bookings only** (actual tourists who arrived at the destination).
- **Transport Utilization Report (`TransportReportPanel`):** Counts total **`Completed`** bookings and total `number_of_pax` per transport unit/type for the selected date range.
- **Route Performance Report (`RouteReportPanel`):** Counts non-cancelled bookings (`Booked` + `Completed`) and sums `total_fare` revenue per route for the selected month and year (**excludes `Cancelled` bookings**).
- **Booking Status Report (`BookingStatusReportPanel`):** Counts all bookings grouped by `status` (`Booked`, `Completed`, `Cancelled`) and `route_code` for the selected month and year, listing associated `booking_id`s for cross-verification.
