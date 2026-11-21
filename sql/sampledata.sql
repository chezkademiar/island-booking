USE island_booking;

INSERT INTO island_destination VALUES
('CEB','Cebu Port','Cebu',0.00,'Open'),
('BOR','Boracay','Aklan',150.00,'Open'),
('PAL','Palawan Island','Palawan',200.00,'Open'),
('SIA','Siargao','Surigao del Norte',100.00,'Open'),
('CAM','Camiguin','Misamis Oriental',80.00,'Closed');

INSERT INTO transport (transport_id, transport_type, capacity, driver_name, status) VALUES
(1,'Boat',20,'Juan Dela Cruz','Available'),
(2,'Boat',30,'Maria Santos','Available'),
(3,'Speedboat',12,'Pedro Reyes','Maintenance'),
(4,'Ferry',100,'Ana Lim','In-Transit');

INSERT INTO route VALUES
('R001','CEB','BOR','Boat',120,1500.00,'Active'),
('R002','CEB','PAL','Ferry',240,2500.00,'Active'),
('R003','CEB','SIA','Speedboat',90,1800.00,'Active'),
('R004','CEB','CAM','Boat',150,1200.00,'Inactive');

INSERT INTO booking (route_code, transport_id, travel_date, departure_time, number_of_pax, total_fare, status) VALUES
('R001',1,'2026-10-05','08:00:00',10,15000.00,'Completed'),
('R001',1,'2026-10-12','08:00:00', 8,12000.00,'Completed'),
('R002',4,'2026-10-10','09:00:00',50,125000.00,'Completed'),
('R003',2,'2026-11-02','07:30:00', 6,10800.00,'Booked'),
('R001',2,'2026-11-15','08:00:00', 5, 7500.00,'Cancelled'),
('R002',4,'2026-11-20','09:00:00',30,75000.00,'Booked');