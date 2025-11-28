# 🚖 Geofence Event Processing Service

A high-performance, real-time vehicle tracking service built with **Java + Spring Boot**.  
This system ingests GPS telemetry, detects zone entry/exit/movement, and maintains live vehicle state in memory.

---

## 🚀 Features
- **Real-time Event Processing** — Ingests GPS coordinates through REST.
- **Geofence Detection** — Detects `ENTER`, `EXIT`, `MOVE`, and `STAY` events.
- **Live Vehicle State** — Query last seen location & zone.
- **Thread-Safe Processing** — Uses `ConcurrentHashMap` + atomic operations.
- **Haversine Formula** — Accurate distance-based zone detection.

---

## 🛠️ Tech Stack
- **Java 17**
- **Spring Boot 3.x**
- **Maven**
- **SLF4J Logging**
- **ConcurrentHashMap** for in-memory state

---

## ⚙️ Setup & Execution

### ✔ Prerequisites
- Java 17+
- Maven

### ✔ Run the Application
```bash
mvn spring-boot:run
```

Server starts at:

```
http://localhost:8080
```

---

## 📡 API Documentation

---

## **1️⃣ Ingest Vehicle Location**
Updates the vehicle's position and triggers geofence detection.

### **Endpoint**
```
POST /api/geofence/location
```

### **Request Body (JSON)**
```json
{
  "vehicleId": "taxi-001",
  "latitude": 12.9716,
  "longitude": 77.5946,
  "timestamp": 1701234567890
}
```

### **Response (200 OK)**
```
Vehicle is in city
```

### 🔍 **Event logs (console):**
```
INFO: Vehicle taxi-001 ENTERED zone city
```

---

## **2️⃣ Get Vehicle Status**
Retrieve the last known location & zone of any vehicle.

### **Endpoint**
```
GET /api/geofence/vehicle/{vehicleId}
```

### **Response Example**
```json
{
  "vehicleId": "taxi-001",
  "latitude": 12.9716,
  "longitude": 77.5946,
  "lastSeen": 1701234567890,
  "currentZone": "city"
}
```

---

## **3️⃣ List All Zones**
Returns the full list of configured geofences.

### **Endpoint**
```
GET /api/geofence/zones
```

### **Response Example**
```json
[
  {
    "name": "city",
    "latitude": 12.9716,
    "longitude": 77.5946,
    "radius": 5000.0
  },
  {
    "name": "airport",
    "latitude": 13.1986,
    "longitude": 77.7066,
    "radius": 4000.0
  }
]
```

---

## 🧠 Engineering Design Decisions & Trade-offs

### **1. Circular Geofencing (Haversine Distance)**
For a 2-hour tech assignment, circular zones provide:
- ✔ Fast computation (single distance check)
- ✔ No dependencies
- ✔ Good accuracy for city-level geofences

**Trade-off:**
- Real zones are polygons.

**Production Plan:**
- Use **PostGIS** or **JTS Topology Suite** for polygon geofencing.

---

### **2. Concurrency Safety**
Vehicle updates can arrive simultaneously → race conditions possible.

#### ✔ Solution: `ConcurrentHashMap` + `compute()`
This ensures:

```
Read State → Apply Logic → Update State
```
happens atomically.

#### ❌ Why not HashMap?
- Not thread-safe
- Would corrupt state under concurrent load

---

### **3. In-Memory Storage**
Used due to strict time constraints.

#### ✔ Pros:
- Fastest possible lookup
- Ideal for real-time telemetry

#### ❌ Cons:
- Data is lost on restart
- No cross-instance synchronization

**Production Plan**
- Redis for live state
- PostgreSQL for historical movement logs

---

## 🔮 Future Roadmap (If More Time Was Available)

### 1️⃣ Store Data in a Database

- Persist vehicle states (PostgreSQL / MongoDB)

- Support restarts without losing data

### 2️⃣ Add Endpoints to Create / Update Zones

- `POST /api/geofence/zones`

- Admin can define new zones on the fly

### 3️⃣ Reduce GPS Noise Near Boundaries

- Add “buffer zone” to avoid rapid ENTER/EXIT toggling

- Apply smoothing or minimum dwell time

### 4️⃣ Vehicle Movement History

- Store each vehicle’s zone transitions

- Useful for analytics & trip reconstruction



---



## 👨‍💻 Author

**Kartikeya Aryam**

Real-time Tracking & Geofence Logic Implementation

---

Feel free to explore, modify, and extend! 🚀
