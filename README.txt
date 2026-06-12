================================================
  EventBook Pro - Online Event Booking System
================================================

FILES IN THIS FOLDER:
---------------------

--- DATA MODELS ---
Event.java          → Stores event details (name, venue, seats, price)
Booking.java        → Stores booking details (customer, tickets, amount)

--- DATABASE ---
DBConnection.java   → Connects Java app to MySQL
EventDAO.java       → All SQL operations for events table
BookingDAO.java     → All SQL operations for bookings table
schema.sql          → Run this ONCE in MySQL to create tables + sample data

--- BUSINESS LOGIC ---
EventManager.java   → Core logic: book tickets, cancel, stats

--- UI PANELS ---
DashboardUI.java    → Main window (run this to start the app)
ReservationPanel.java → Tab 1: Book tickets form
TablePanel.java     → Tab 2: All events with availability
BookingPanel.java   → Tab 3: Booking list + cancel
StatsPanel.java     → Tab 4: Revenue and occupancy stats

HOW TO RUN:
-----------
1. Install MySQL and run schema.sql in MySQL Workbench
2. Open DBConnection.java and set your MySQL password
3. Add mysql-connector-j-8.x.jar to your project
4. Compile: javac *.java
5. Run:     java DashboardUI

================================================
