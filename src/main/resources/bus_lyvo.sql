-- MySQL dump 10.13  Distrib 9.3.0, for Linux (x86_64)
--
-- Host: 127.0.0.1    Database: bus_lyvo
-- ------------------------------------------------------
-- Server version	9.3.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `fare_rules`
--

DROP TABLE IF EXISTS fare_rules;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE fare_rules (
  id int NOT NULL AUTO_INCREMENT,
  travel_type enum('city','inter_city') NOT NULL,
  ticket_type enum('one_trip','daily_pass','weekly_pass','monthly_pass') NOT NULL,
  base_fare decimal(6,2) NOT NULL,
  user_category enum('regular','student','senior') DEFAULT 'regular',
  user_discount_percent int DEFAULT '0',
  evening_discount_percent int DEFAULT '0',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fare_rules`
--

LOCK TABLES fare_rules WRITE;
/*!40000 ALTER TABLE fare_rules DISABLE KEYS */;
/*!40000 ALTER TABLE fare_rules ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ticket_purchases`
--

DROP TABLE IF EXISTS ticket_purchases;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE ticket_purchases (
  purchase_id int NOT NULL AUTO_INCREMENT,
  user_id int NOT NULL,
  trip_id int NOT NULL,
  ticket_type enum('ONE_TRIP','DAILY_PASS','WEEKLY_PASS','MONTHLY_PASS') NOT NULL,
  base_fare decimal(6,2) NOT NULL,
  total_fare decimal(6,2) NOT NULL,
  purchase_date timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (purchase_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ticket_purchases`
--

LOCK TABLES ticket_purchases WRITE;
/*!40000 ALTER TABLE ticket_purchases DISABLE KEYS */;
/*!40000 ALTER TABLE ticket_purchases ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tickets`
--

DROP TABLE IF EXISTS tickets;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE tickets (
  ticket_id int NOT NULL AUTO_INCREMENT,
  user_id int NOT NULL,
  trip_id int NOT NULL,
  ticket_type enum('One-Trip','Daily Pass','Weekly Pass','Monthly Pass') NOT NULL,
  travel_type enum('City','Inter-City') NOT NULL,
  price decimal(10,2) NOT NULL,
  purchase_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (ticket_id),
  KEY user_id (user_id),
  KEY trip_id (trip_id),
  CONSTRAINT tickets_ibfk_1 FOREIGN KEY (user_id) REFERENCES users (id),
  CONSTRAINT tickets_ibfk_2 FOREIGN KEY (trip_id) REFERENCES trips (trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tickets`
--

LOCK TABLES tickets WRITE;
/*!40000 ALTER TABLE tickets DISABLE KEYS */;
/*!40000 ALTER TABLE tickets ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `trips`
--

DROP TABLE IF EXISTS trips;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE trips (
  trip_id int NOT NULL AUTO_INCREMENT,
  origin varchar(100) NOT NULL,
  destination varchar(100) NOT NULL,
  travel_type enum('City','Inter-City') NOT NULL,
  departure_time datetime NOT NULL,
  arrival_time datetime NOT NULL,
  total_seats int NOT NULL,
  booked_seats int DEFAULT '0',
  reserved_seats int DEFAULT '0',
  PRIMARY KEY (trip_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `trips`
--

LOCK TABLES trips WRITE;
/*!40000 ALTER TABLE trips DISABLE KEYS */;
/*!40000 ALTER TABLE trips ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS users;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE users (
  id int NOT NULL AUTO_INCREMENT,
  username varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  full_name varchar(100) NOT NULL,
  email varchar(100) NOT NULL,
  `role` enum('passenger','admin') NOT NULL,
  user_category enum('regular','student','senior') DEFAULT 'regular',
  PRIMARY KEY (id),
  UNIQUE KEY username (username),
  UNIQUE KEY email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES users WRITE;
/*!40000 ALTER TABLE users DISABLE KEYS */;
/*!40000 ALTER TABLE users ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-05-22  3:16:41
