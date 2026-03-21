# 🚍 Rome Transit Tracker

> Real-time visualization of Rome’s ATAC public transport network using GTFS and GTFS-Realtime data.

**Rome Transit Tracker** is a desktop application that allows users to explore Rome’s public transport system through an interactive map, enriched with real-time data on routes, stops, and delays.

---

## ✨ Features

### 🗺️ Explore the map
- View ATAC transport lines directly on an interactive map
- Smooth navigation with zoom and pan
- Route rendering based on GTFS shape data (`shapes.txt`)

### 🔍 Search stops and routes
- Fast search for:
  - stops
  - routes
- Dynamic suggestions while typing
- Instant access to detailed information

### ⏱️ Real-time updates
- Data automatically refreshed every **30 seconds**
- Display of:
  - delays
  - route status
- Seamless integration of static and real-time data

### 📍 Stop & Route details
- Click on a stop or route to view:
  - detailed information
  - schedules
  - real-time status
- Interactive popups directly on the map

### ⭐ Favorites
- Save favorite stops and routes
- Quick access to frequently used information

### 🔐 User system
- User login support
- Guest mode available

---

## 🖼️ Interface

- Desktop UI built with **Java Swing**
- Custom components (rounded inputs, suggestion popups, etc.)
- Layout focused on:
  - interactive map
  - search panels
  - dynamic information popups

---

## ⚙️ How it works

The application combines two data sources:

### 📦 Static data (GTFS)
Loaded at startup:
- `stops.txt`
- `routes.txt`
- `trips.txt`
- `stop_times.txt`
- `shapes.txt`
- `calendar_dates.txt`
- `agency.txt`

These define the structure of the transport network.

### ⚡ Real-time data (GTFS-Realtime)
Updated periodically:
- vehicle positions
- delays

Real-time data is **merged** with static data to provide up-to-date information without losing structural context.

---

## 🧱 Tech Stack

- **Java 21**
- **Java Swing**
- **Maven**

### Libraries
- OpenCSV → GTFS CSV parsing
- JXMapViewer2 → interactive map rendering
- GTFS Realtime Bindings → real-time feed parsing

---
