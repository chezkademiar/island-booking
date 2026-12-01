CREATE DATABASE IF NOT EXISTS island_booking;
USE island_booking;

CREATE TABLE IF NOT EXISTS island_destination (
  island_code      VARCHAR(10)  PRIMARY KEY,
  destination_name VARCHAR(100) NOT NULL,
  location         VARCHAR(100) NOT NULL,
  entrance_fee     DECIMAL(10,2) NOT NULL,
  status           ENUM('Open','Closed') NOT NULL
);

CREATE TABLE IF NOT EXISTS transport (
  transport_id   INT AUTO_INCREMENT PRIMARY KEY,
  transport_type ENUM('Boat','Speedboat','Ferry') NOT NULL,
  capacity       INT NOT NULL,
  driver_name    VARCHAR(100) NOT NULL,
  status         ENUM('Available','Maintenance','In-Transit') NOT NULL
);

CREATE TABLE IF NOT EXISTS route (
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

CREATE TABLE IF NOT EXISTS booking (
  booking_id     INT AUTO_INCREMENT PRIMARY KEY,
  route_code     VARCHAR(10) NOT NULL,
  transport_id   INT NOT NULL,
  travel_date    DATE NOT NULL,
  departure_time TIME NOT NULL,
  number_of_pax  INT NOT NULL,
  total_fare     DECIMAL(10,2) NOT NULL,
  status         ENUM('Booked','Completed','Cancelled') NOT NULL,
  FOREIGN KEY (route_code)   REFERENCES route(route_code),
  FOREIGN KEY (transport_id) REFERENCES transport(transport_id)
);

-- Limited user for the app (the app does not connect as root)
DROP USER IF EXISTS 'island_app'@'localhost';
CREATE USER 'island_app'@'localhost' IDENTIFIED BY 'p@ssword';
GRANT SELECT, INSERT, UPDATE, DELETE ON island_booking.* TO 'island_app'@'localhost';
FLUSH PRIVILEGES;
