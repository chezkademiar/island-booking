# Island Tourism & Transport Booking System (CCINFOM)

## Members and modules
1. Jacqui De Gueno - DestinationPanel, DestinationDAO, DestinationReportPanel
2. Patrick Geronimo - TransportPanel, TransportDAO, TransportReportPanel
3. Anthony Chio Reyes - RoutePanel, RouteDAO, RouteReportPanel
4. Chezka Demiar - BookingPanel, BookingDAO, BookingStatusReportPanel 

## How to run
1. Set your local MySQL root password to the group password: p@ssword
2. Run sql/database.sql, then sql/sampledata.sql in MySQL Workbench
3. Open the project in NetBeans and check that the jar in lib/ is under Libraries
4. Run app/Main.java (right-click, Run File)

## Rules
- Only edit your own files
- Write panels in code. Do not use the NetBeans drag-and-drop designer (it creates .form files that break Git merges)
- Never push straight to main. Use your own branch and a pull request


## Values
- Destination status: Open, Closed
- Transport status: Available, Maintenance, In-Transit
- Route status: Active, Inactive
- Booking status: Booked, Completed, Cancelled
- Transport types: Boat, Speedboat, Ferry
- Column names (per instructor feedback): island_destination.island_code, route.origin_code
- Total fare = base_fare x number_of_pax
- Capacity check: per transport, date and departure time, counting only Booked bookings
- Tourist count (destination report): [decide]
- Revenue (route report): [decide]
