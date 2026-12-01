USE island_booking;

INSERT INTO island_destination
(island_code, destination_name, location, entrance_fee, status) VALUES
('CEB','Cebu Port','Cebu',0.00,'Open'),
('BOR','Boracay','Aklan',150.00,'Open'),
('PAL','Palawan Island','Palawan',200.00,'Open'),
('SIA','Siargao','Surigao del Norte',100.00,'Open'),
('CAM','Camiguin','Misamis Oriental',80.00,'Closed'),
('BOH','Bohol Island','Bohol',120.00,'Open'),
('DUM','Dumaguete','Negros Oriental',50.00,'Open'),
('COR','Coron','Palawan',250.00,'Open'),
('MAL','Malapascua','Cebu',90.00,'Open'),
('BAN','Bantayan Island','Cebu',60.00,'Open');

INSERT INTO transport
(transport_id, transport_type, capacity, driver_name, status) VALUES
(1,'Boat',20,'Juan Dela Cruz','Available'),
(2,'Boat',30,'Maria Santos','Available'),
(3,'Speedboat',12,'Pedro Reyes','Maintenance'),
(4,'Ferry',100,'Ana Lim','In-Transit'),
(5,'Speedboat',15,'Carlo Mendoza','Available'),
(6,'Ferry',150,'Liza Garcia','Available'),
(7,'Boat',25,'Rico Tan','Available'),
(8,'Speedboat',10,'Nina Cruz','Maintenance'),
(9,'Ferry',120,'Paolo Ramos','In-Transit'),
(10,'Boat',18,'Elena Bautista','Available');

INSERT INTO route
(route_code, origin_code, destination_code, transport_type, travel_duration, base_fare, status) VALUES
('R001','CEB','BOR','Boat',120,1500.00,'Active'),
('R002','CEB','PAL','Ferry',240,2500.00,'Active'),
('R003','CEB','SIA','Speedboat',90,1800.00,'Active'),
('R004','CEB','CAM','Boat',150,1200.00,'Inactive'),
('R005','CEB','BOH','Ferry',110,800.00,'Active'),
('R006','CEB','MAL','Speedboat',60,700.00,'Active'),
('R007','CEB','BAN','Boat',100,600.00,'Active'),
('R008','CEB','DUM','Ferry',180,900.00,'Active'),
('R009','CEB','COR','Ferry',270,2800.00,'Active'),
('R010','BOH','DUM','Boat',130,1000.00,'Active');

INSERT INTO booking
(route_code, transport_id, travel_date, departure_time, number_of_pax, total_fare, status) VALUES
('R001',1,'2026-10-05','08:00:00',10, 15000.00,'Completed'),
('R001',1,'2026-10-12','08:00:00', 8, 12000.00,'Completed'),
('R002',4,'2026-10-10','09:00:00',50,125000.00,'Completed'),
('R003',5,'2026-11-02','07:30:00', 6, 10800.00,'Completed'),
('R001',2,'2026-11-15','08:00:00', 5,  7500.00,'Cancelled'),
('R002',4,'2026-11-20','09:00:00',30, 75000.00,'Completed'),
('R005',6,'2026-11-08','10:00:00',40, 32000.00,'Completed'),
('R006',5,'2026-11-12','06:30:00',10,  7000.00,'Completed'),
('R007',7,'2026-11-18','13:00:00',15,  9000.00,'Completed'),
('R008',6,'2026-12-03','07:00:00',60, 54000.00,'Booked'),
('R009',9,'2026-12-10','06:00:00',80,224000.00,'Booked'),
('R003',5,'2026-11-25','09:00:00',12, 21600.00,'Completed'),
('R010',10,'2026-12-15','14:00:00',10, 10000.00,'Booked'),
('R007',7,'2026-11-22','13:00:00',20, 12000.00,'Cancelled');
