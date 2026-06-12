-- ============================================================
--  EventBook Pro – MySQL Schema
--  Run this once before starting the application
-- ============================================================

CREATE DATABASE IF NOT EXISTS eventbook;
USE eventbook;

-- ── Events table ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS events (
    event_id      VARCHAR(10)    PRIMARY KEY,
    name          VARCHAR(150)   NOT NULL,
    category      VARCHAR(50)    NOT NULL,
    venue         VARCHAR(200)   NOT NULL,
    date          VARCHAR(20)    NOT NULL,
    time          VARCHAR(20)    NOT NULL,
    total_seats   INT            NOT NULL,
    booked_seats  INT            NOT NULL DEFAULT 0,
    ticket_price  DECIMAL(10,2)  NOT NULL
);

-- ── Bookings table ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS bookings (
    booking_id     VARCHAR(10)    PRIMARY KEY,
    customer_name  VARCHAR(100)   NOT NULL,
    customer_email VARCHAR(150)   NOT NULL,
    event_id       VARCHAR(10)    NOT NULL,
    tickets        INT            NOT NULL,
    total_amount   DECIMAL(10,2)  NOT NULL,
    booked_at      DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled      TINYINT(1)     NOT NULL DEFAULT 0,
    FOREIGN KEY (event_id) REFERENCES events(event_id)
);

-- ── Seed events ───────────────────────────────────────────────
INSERT IGNORE INTO events VALUES
('EVT101','Arijit Singh Live Concert',   'Music',      'NSCI Dome, Mumbai',         '15 May 2025','07:00 PM',200,0,1500.00),
('EVT102','India Tech Summit 2025',      'Conference', 'Pragati Maidan, Delhi',     '20 May 2025','09:00 AM',150,0,2000.00),
('EVT103','IPL Final - MI vs CSK',       'Sports',     'Wankhede Stadium, Mumbai',  '25 May 2025','07:30 PM',300,0,3000.00),
('EVT104','Hamlet - Shakespeare Special','Theatre',    'Prithvi Theatre, Mumbai',   '18 May 2025','06:00 PM', 80,0, 800.00),
('EVT105','Zakir Khan Stand-Up Night',   'Comedy',     'Canvas Laugh Club, Pune',   '22 May 2025','08:00 PM',120,0, 600.00),
('EVT106','Classical Music Evening',     'Music',      'Siri Fort Auditorium, Delhi','28 May 2025','05:00 PM',100,0, 500.00),
('EVT107','Startup Pitch Day 2025',      'Conference', '91springboard, Bangalore',  '30 May 2025','10:00 AM', 60,0, 999.00),
('EVT108','Pro Kabaddi League Finals',   'Sports',     'EKA Arena, Ahmedabad',      '02 Jun 2025','06:30 PM',250,0, 400.00);
