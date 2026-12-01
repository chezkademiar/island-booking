DROP DATABASE IF EXISTS island_booking;
CREATE DATABASE island_booking;
USE island_booking;

-- 1. Island destinations
CREATE TABLE island_destination (
  island_code      VARCHAR(10)  PRIMARY KEY,
  destination_name VARCHAR(100) NOT NULL,
  location         VARCHAR(100) NOT NULL,
  entrance_fee     DECIMAL(10,2) NOT NULL,
  status           ENUM('Open','Closed') NOT NULL
);

-- 2. Transport
CREATE TABLE transport (
  transport_id   INT AUTO_INCREMENT PRIMARY KEY,
  transport_type ENUM('Boat','Speedboat','Ferry') NOT NULL,
  capacity       INT NOT NULL,
  driver_name    VARCHAR(100) NOT NULL,
  status         ENUM('Available','Maintenance','In-Transit') NOT NULL
);

-- 3. Routes
CREATE TABLE route (
  route_code       VARCHAR(10) PRIMARY KEY,
  origin_code      VARCHAR(10) NOT NULL,
  destination_code VARCHAR(10) NOT NULL,
  transport_type   ENUM('Boat','Speedboat','Ferry') NOT NULL,
  travel_duration  INT NOT NULL,
  base_fare        DECIMAL(10,2) NOT NULL,
  status           ENUM('Active','Inactive') NOT NULL,
  FOREIGN KEY (origin_code)      REFERENCES island_destination(island_code),
  FOREIGN KEY (destination_code) REFERENCES island_destination(island_code)
);

-- 4. Bookings (remarks is the only optional column, so it allows NULL)
CREATE TABLE booking (
  booking_id     INT AUTO_INCREMENT PRIMARY KEY,
  route_code     VARCHAR(10) NOT NULL,
  transport_id   INT NOT NULL,
  travel_date    DATE NOT NULL,
  departure_time TIME NOT NULL,
  number_of_pax  INT NOT NULL,
  total_fare     DECIMAL(10,2) NOT NULL,
  status         ENUM('Booked','Completed','Cancelled') NOT NULL,
  remarks        VARCHAR(200) NULL,
  FOREIGN KEY (route_code)   REFERENCES route(route_code),
  FOREIGN KEY (transport_id) REFERENCES transport(transport_id)
);

-- Limited user for the app (the app no longer connects as root)
CREATE USER IF NOT EXISTS 'island_app'@'localhost' IDENTIFIED BY 'p@ssword';
GRANT SELECT, INSERT, UPDATE, DELETE ON island_booking.* TO 'island_app'@'localhost';
FLUSH PRIVILEGES;
