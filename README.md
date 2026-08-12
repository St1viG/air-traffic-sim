# air-traffic-sim

A desktop air-traffic simulator built with **pure Java AWT** and a strict **layered architecture**. Register airports, schedule flights, watch planes fly across a live map in real time — with CSV persistence, per-airport departure slot queuing, and dynamic in-flight rerouting. **Zero external dependencies.**

> Built as the OOP2 (*Objektno orijentisano programiranje 2*) coursework project at the University of Belgrade, School of Electrical Engineering. All three graded phases (A, B, C) are implemented — see [Project Specification](#project-specification).

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-22%2B-orange?logo=openjdk&logoColor=white">
  <img alt="GUI" src="https://img.shields.io/badge/GUI-AWT-blue">
  <img alt="Dependencies" src="https://img.shields.io/badge/dependencies-zero-brightgreen">
  <img alt="Threads" src="https://img.shields.io/badge/concurrency-Thread%20%2B%20Timer-purple">
  <img alt="Build" src="https://img.shields.io/badge/build-javac-lightgrey">
</p>

---

## Table of Contents

- [Why AWT?](#why-awt)
- [Project Specification](#project-specification)
- [Features](#features)
- [Quick Start](#quick-start)
- [Architecture](#architecture)
  - [Layered Overview](#layered-overview)
  - [Class Diagram](#class-diagram)
  - [The Simulation Loop](#the-simulation-loop)
  - [Departure Slot Queuing](#departure-slot-queuing)
  - [Inactivity Watchdog](#inactivity-watchdog)
  - [Exception Hierarchy](#exception-hierarchy)
  - [GUI Composition](#gui-composition)
- [Domain Model Deep Dive](#domain-model-deep-dive)
- [CSV Format](#csv-format)
- [Validation Rules](#validation-rules)
- [Project Structure](#project-structure)
- [Known Issues](#known-issues)
- [Contributing](#contributing)

---

## Why AWT?

Most Java desktop tutorials reach straight for Swing or JavaFX. This project deliberately stays on **AWT** — the original 1995 windowing toolkit that ships in every JDK. That constraint is the point:

- **Zero dependencies.** No Maven, no Gradle, no JAR downloads. `javac` and `java` are the entire toolchain.
- **Heavyweight components.** Every `Button`, `TextField`, and `Choice` maps to a native OS peer, so the app looks like the platform it runs on.
- **Manual rendering.** The map is a raw `Canvas` with a hand-written `paint(Graphics)` — coordinate transforms, hit-testing, and animation are all implemented from scratch rather than inherited from a scene graph.
- **Explicit concurrency.** No `SwingWorker`, no built-in animation timeline. The simulation runs on a bare `Thread` with `wait()`/`notify()`, and blinking runs on a `java.util.Timer`.

---

## Project Specification

The assignment is graded in three cumulative phases. Points do **not** accumulate — only the highest *fully completed* level counts.

| Phase | Scope | Max points | Status |
| :---: | --- | :---: | :---: |
| **A** | Data entry & tabular display, CSV persistence, 60s inactivity shutdown | 30 | ✅ Implemented |
| **B** | Visual airport map, click-to-select with blink, checkbox filtering | 50 | ✅ Implemented |
| **C** | Flight simulation with timers, threads & animation | 65 | ✅ Implemented |

**Documents:**

- 📄 [`docs/OOP2_2025_projekat.pdf`](./docs/OOP2_2025_projekat.pdf) — the original assignment (Serbian, Cyrillic)
- 📝 [`docs/OOP2_2025_projekat.md`](./docs/OOP2_2025_projekat.md) — Latin-script transliteration in Markdown

### Requirement coverage

```mermaid
flowchart TD
    subgraph A["Faza A — Unos i prikaz · 30 pts"]
        A1["Airport entry<br/>name · unique IATA · X/Y in [-90, 90]"]
        A2["Flight entry<br/>from · to · HH:MM · duration"]
        A3["Tabular display"]
        A4["CSV import / export"]
        A5["60s inactivity exit<br/>+ 5s countdown dialog"]
    end

    subgraph B["Faza B — Mapa · 50 pts"]
        B1["Grey squares by coordinate"]
        B2["IATA label beside each"]
        B3["Click → blink red @300ms<br/>click again to deselect"]
        B4["Checkbox map filtering"]
        B5["Inactivity pauses<br/>while selected"]
    end

    subgraph C["Faza C — Simulacija · 65 pts"]
        C1["Clock from 00:00<br/>1 real sec = 10 sim min"]
        C2["Max 1 departure per airport<br/>per 10-min slot"]
        C3["Blue circles, straight-line<br/>constant speed"]
        C4["Start · Pause · Reset"]
        C5["Inactivity pauses<br/>during simulation"]
    end

    subgraph X["Beyond spec"]
        X1["Airport blocking +<br/>reroute to nearest open airport"]
    end

    A ==> B ==> C -.-> X

    classDef pa fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef pb fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef pc fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef px fill:#e0e7ff,stroke:#4f46e5,color:#1e1b4b

    class A1,A2,A3,A4,A5 pa
    class B1,B2,B3,B4,B5 pb
    class C1,C2,C3,C4,C5 pc
    class X1 px
```

Two cross-cutting requirements apply to all three phases: **layered design** (model / logic / display / helpers cleanly separated) and **exception handling as UX** (every failure caught and surfaced as a specific, actionable message, never forcing a restart).

---

## Features

| Feature | Description |
| --- | --- |
| **Airport registry** | Name, unique 3-letter IATA code, and Cartesian X/Y coordinates in `[-90, 90]`. |
| **Duplicate prevention** | A `HashMap<String, Airport>` index rejects any IATA code already registered. |
| **Flight scheduling** | Endpoints picked from dropdowns populated live from the registry — no typo'd codes. |
| **Live map** | A raw `Canvas` renders airports as grey squares positioned by coordinate, labelled with their IATA code. |
| **Click selection** | Click an airport to select it; it blinks red at 300 ms. Click again to deselect. |
| **Visibility filtering** | Each row's checkbox toggles whether that airport appears on the map. |
| **Real-time simulation** | A dedicated `Thread` advances a clock where 1 real second = 10 simulated minutes. |
| **Departure slot queuing** | Each airport releases at most one flight per 10-minute window; the rest queue in departure order. |
| **Animated flights** | Planes render as blue circles moving in straight lines at constant velocity. |
| **Airport blocking** | A blocked airport turns black; inbound planes reroute mid-flight to the nearest open airport. |
| **CSV persistence** | Separate import/export for airports and flights, with header validation. |
| **Inactivity watchdog** | Exits after 60 s idle, with a 5-second countdown dialog offering to continue. Pauses during simulation and while an airport is selected. |
| **Typed exceptions** | Three exception families that format their own human-readable messages. |

---

## Quick Start

### Prerequisites

- **JDK 22 or newer.** The code uses [unnamed variables](https://openjdk.org/jeps/456) (`_ -> ...`) in lambdas, which are a syntax error on 21 and below. Developed against **JDK 23**.
- A desktop environment — AWT needs a real display and will not run headless.

### Build & Run

```bash
git clone https://github.com/St1viG/air-traffic-sim.git
cd air-traffic-sim

javac -d out $(find src -name "*.java")
java -cp out gui.MainWindow
```

> [!IMPORTANT]
> The entry point is **`gui.MainWindow`**, *not* `Main`. The `Main` class is an empty placeholder — running it exits silently with no window.

### Try it in 30 seconds

1. **File → Import airports from CSV** → pick [`tests/airports.csv`](./tests/airports.csv) (5 airports worldwide).
2. Switch to **Flight View**, pick a departure and arrival from the dropdowns, enter `08:30` and `120`, click **Add Flight**. Add a few more.
3. Click **Start**. The clock runs at 10 simulated minutes per real second; blue circles launch as each flight's departure time arrives.
4. Click an airport on the map — it blinks red, and the inactivity timer pauses while it's selected.

---

## Architecture

### Layered Overview

Dependencies flow **downward**. The domain model has no knowledge of AWT; the simulation engine has no knowledge of rendering. `TrafficController` is the single seam where input, business logic, and display meet.

```mermaid
flowchart TD
    subgraph Entry[" "]
        MW["MainWindow.main()"]
    end

    subgraph View["View — gui / gui.map"]
        Window["MainWindow<br/><i>Frame</i>"]
        IDC["InputDisplayContainer<br/><i>CardLayout · WEST</i>"]
        MAP["MapCanvas<br/><i>Canvas · CENTER</i>"]
        SIMP["SimulationPanel<br/><i>Start · Pause · Reset</i>"]
        WARN["WarningDialog"]
        ERR["ErrorMessage"]
    end

    subgraph Control["Controller — controller"]
        TC["TrafficController"]
        IM["InactivityManager<br/><i>60s watchdog</i>"]
    end

    subgraph Sim["Simulation — simulation"]
        SIM["Simulator<br/><i>lifecycle facade</i>"]
        ST["SimulationTimer<br/><i>extends Thread</i>"]
        DISP["Dispatcher<br/><i>10-min slots</i>"]
        PM["PlaneManager<br/><i>active planes</i>"]
    end

    subgraph Logic["Business — logic"]
        ATM["AirportTrafficManager<br/><i>registry + nearest-airport</i>"]
    end

    subgraph Domain["Domain — model"]
        AP["Airport"]
        FL["Flight"]
        PL["AirPlane"]
        CO["Coordinates"]
    end

    subgraph IO["I/O — csv / utilities"]
        CSV["CSVHandler"]
        IV["InputValidator"]
    end

    MW --> Window & ATM & TC
    Window --> IDC & MAP
    IDC --> SIMP

    TC --> IDC & MAP & SIM & DISP & PM & ATM & IM
    TC --> ERR
    IM --> WARN

    SIM --> ST
    ST -->|"executeSimulationStep()"| TC
    DISP --> FL
    PM --> PL
    PM -->|"getClosest()"| ATM

    ATM --> AP & FL & CO
    ATM --> CSV
    ATM --> IV
    MAP --> AP & PL

    classDef view fill:#dbeafe,stroke:#2563eb,color:#1e3a5f
    classDef ctrl fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef sim fill:#fce7f3,stroke:#db2777,color:#831843
    classDef logic fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef domain fill:#f3e8ff,stroke:#9333ea,color:#3b0764
    classDef io fill:#f1f5f9,stroke:#64748b,color:#1e293b

    class Window,IDC,MAP,SIMP,WARN,ERR view
    class TC,IM ctrl
    class SIM,ST,DISP,PM sim
    class ATM logic
    class AP,FL,PL,CO domain
    class CSV,IV io
```

Note the one deliberate upward call: `SimulationTimer` calls back into `TrafficController.executeSimulationStep()` on every tick. The timer thread owns *when*, the controller owns *what*.

---

### Class Diagram

```mermaid
classDiagram
    direction LR

    class Airport {
        -String name
        -String IATA
        -Coordinates coord
        -boolean isSelected
        -boolean isBlocked
        +getName() String
        +getIATA() String
        +getCoord() Coordinates
        +isSelected() boolean
        +isBlocked() boolean
        +setSelected(boolean) void
        +setBlocked(boolean) void
    }

    class Coordinates {
        -double x
        -double y
        +Coordinates(double, double)
        +Coordinates(String)
        +getDistance(Coordinates) double
        +setCoords(double, double) void
        +toString() String
    }

    class Flight {
        -int nextFlightId$
        -int flightId
        -Airport from
        -Airport to
        -int departureTime
        -int flightLength
        +getDepartureIATA() Airport
        +getArrivalIATA() Airport
        +getDepartureTime() int
        +getFlightDuration() int
    }

    class AirPlane {
        -Coordinates currentCoordinates
        -Flight flight
        -Airport arrivalAirport
        -int elapsedFlightTime
        -int segmentDuration
        -double vX
        -double vY
        -double speed
        +update(int) void
        +hasArrived() boolean
        +redirectFlight(Airport) void
    }

    class AirportTrafficManager {
        -List~Airport~ airportList
        -List~Flight~ flightList
        -Map~String, Airport~ airportMap
        +addAirport(String, String, double, double) void
        +addFlight(String, String, String, int) void
        +getClosest(Airport) Airport
        +exportAirports(String) void
        +exportFlights(String) void
    }

    class Dispatcher {
        -Map~Airport, Long~ nextAvailableSlot
        -List~Flight~ flightQueue
        +enqueueFlight(Flight) void
        +checkAndDispatchFlights(long) List~Flight~
        +reset() void
    }

    class PlaneManager {
        -List~AirPlane~ activePlanes
        +addActiveAirplane(Flight, int) void
        +updateAllPlanes(long) void
        +getActivePlanes() List~AirPlane~
    }

    class SimulationTimer {
        <<Thread>>
        -int min
        -boolean active
        -int tick
        +run() void
        +go() void
        +pause() void
        +stopTimer() void
    }

    class Simulator {
        -SimulationTimer worker
        +startSim() void
        +pauseSim() void
        +resetSim() void
        +getCurrentTime() String
    }

    class InactivityManager {
        -int INACTIVITY_TIMEOUT_SECONDS$
        -int WARNING_DIALOG_SECONDS$
        -boolean isPaused
        +reset() void
        +pause() void
        +resume() void
    }

    Airport "1" *-- "1" Coordinates
    Flight "*" --> "2" Airport : from / to
    AirPlane "1" --> "1" Flight
    AirPlane "1" *-- "1" Coordinates : live position
    AirportTrafficManager o-- Airport
    AirportTrafficManager o-- Flight
    Dispatcher --> Flight : queues
    PlaneManager o-- AirPlane
    PlaneManager --> AirportTrafficManager : nearest lookup
    Simulator --> SimulationTimer : owns
```

---

### The Simulation Loop

`SimulationTimer` is a raw `Thread` that parks on `wait()` when paused and drives one simulated minute per 100 ms tick — giving exactly the spec's **1 real second = 10 simulated minutes**.

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant SP as SimulationPanel
    participant TC as TrafficController
    participant IM as InactivityManager
    participant S as Simulator
    participant ST as SimulationTimer<br/>(Thread)
    participant D as Dispatcher
    participant PM as PlaneManager
    participant MC as MapCanvas

    User->>SP: Click "Start"
    SP-->>TC: ActionEvent
    TC->>IM: pause()
    Note over IM: Watchdog suspended<br/>for the whole run

    TC->>TC: setupSimulationFlights()
    TC->>D: enqueueFlight() per flight
    Note over D: Queue sorted by<br/>departure time

    TC->>S: startSim()
    S->>ST: start() + go()

    loop Every 100 ms while active
        ST->>ST: min += 1
        ST->>TC: executeSimulationStep()

        TC->>D: checkAndDispatchFlights(currentTime)
        Note over D: Release flights whose time<br/>has come AND whose airport<br/>slot is free
        D-->>TC: dispatched flights

        loop each dispatched flight
            TC->>PM: addActiveAirplane(flight, now)
            Note over PM: Skipped if arrival<br/>airport is blocked
        end

        TC->>PM: updateAllPlanes(now)
        Note over PM: Remove arrived · reroute if<br/>destination blocked · advance position

        TC->>MC: setAirplanes() + repaint()
        MC-->>User: Blue circles redrawn
        ST->>TC: updateSimTimeDisplay()
    end

    User->>SP: Click "Pause"
    SP-->>TC: ActionEvent
    TC->>S: pauseSim()
    S->>ST: pause()
    Note over ST: active = false →<br/>blocks on wait()
    TC->>IM: resume()
```

**Reset** stops the thread (`interrupt()` + `join()`), drops the worker reference, and clears both the dispatcher queue and the active-plane list — so a subsequent **Start** rebuilds the queue from scratch.

---

### Departure Slot Queuing

The spec's core simulation rule: *an airport may launch at most one plane per 10 simulated minutes.* `Dispatcher` implements this with a per-airport "next free slot" map.

```mermaid
flowchart TD
    START([Tick: currentTime]) --> SORT["flightQueue sorted by<br/>departure time"]
    SORT --> ITER{"Next flight<br/>in queue"}

    ITER -->|"plannedTime > currentTime"| BREAK["break — queue is sorted,<br/>nothing later can be ready"]
    ITER -->|"plannedTime ≤ currentTime"| SLOT{"currentTime ≥<br/>airport's nextAvailableSlot?"}

    SLOT -->|No| SKIP["Leave queued —<br/>runway still busy"]
    SLOT -->|Yes| DISPATCH["Dispatch flight"]

    DISPATCH --> RESERVE["nextAvailableSlot[airport]<br/>= currentTime + 10"]
    RESERVE --> REMOVE["Remove from queue"]
    REMOVE --> ITER
    SKIP --> ITER

    BREAK --> DONE([Return dispatched list])

    classDef act fill:#dcfce7,stroke:#16a34a,color:#14532d
    classDef dec fill:#fef3c7,stroke:#d97706,color:#78350f
    classDef term fill:#e0e7ff,stroke:#4f46e5,color:#1e1b4b

    class DISPATCH,RESERVE,REMOVE,SORT act
    class ITER,SLOT dec
    class START,DONE,BREAK,SKIP term
```

If three flights all schedule `08:00` departures from `BEG`, they leave at `08:00`, `08:10`, and `08:20` — the queue drains one slot at a time, exactly as the assignment requires.

---

### Inactivity Watchdog

`InactivityManager` schedules a one-shot `TimerTask` 55 seconds out. Any user action cancels and reschedules it. When it does fire, `WarningDialog` counts down the final 5 seconds and calls `System.exit(0)` unless the user intervenes.

```mermaid
stateDiagram-v2
    [*] --> Armed : app start

    Armed --> Armed : user action<br/>(reset — cancel & reschedule)
    Armed --> Warning : 55s elapsed

    Warning --> Armed : "Continue Working"<br/>or dialog closed
    Warning --> [*] : countdown hits 0<br/>System.exit(0)

    Armed --> Suspended : simulation started<br/>or airport selected
    Suspended --> Armed : simulation paused/reset<br/>or airport deselected

    note right of Suspended
        pause() cancels the timer and
        sets isPaused, so reset() becomes
        a no-op until resume() is called
    end note
```

Both suspension triggers are explicit spec requirements: the countdown must not run during simulation, nor while an airport is selected on the map.

---

### Exception Hierarchy

Errors are modeled as types, and each formats its own message in its constructor — the controller only ever calls `e.getMessage()`.

```mermaid
classDiagram
    class Exception {
        <<java.lang>>
    }

    class ModelException {
        malformed data
    }
    class InvalidCoordinatesException {
        msg: must be between [-90,90]
    }
    class InvalidIATAFormatException {
        msg: must be 3 uppercase letters
    }
    class InvalidFormatException {
        msg: Format Exception + detail
    }

    class AirportTrafficManagerException {
        business-rule conflict
    }
    class IATACodeAlreadyExistsException {
        msg: IATA code already exists
    }

    class CSVException {
        file / parse failure
    }
    class CSVImportException {
        msg: expected columns ...
    }

    Exception <|-- ModelException
    Exception <|-- AirportTrafficManagerException
    Exception <|-- CSVException
    ModelException <|-- InvalidCoordinatesException
    ModelException <|-- InvalidIATAFormatException
    ModelException <|-- InvalidFormatException
    AirportTrafficManagerException <|-- IATACodeAlreadyExistsException
    CSVException <|-- CSVImportException
```

The split is meaningful: **`ModelException`** = *"this value is malformed"*, **`AirportTrafficManagerException`** = *"well-formed but conflicts with existing state"*, **`CSVException`** = *"the file itself is the problem"*.

---

### GUI Composition

The frame splits into a fixed-width control column on the left and the map filling the remainder.

```mermaid
flowchart TD
    F["MainWindow<br/><i>extends Frame</i>"]

    F --> MB["MenuBar → File"]
    MB --> M1["Import airports from CSV"]
    MB --> M2["Import flights from CSV"]
    MB --> M3["Export airports as CSV"]
    MB --> M4["Export flights as CSV"]

    F --> WEST["InputDisplayContainer<br/><i>WEST · 400×600</i>"]
    F --> CENTER["MapCanvas<br/><i>CENTER · Canvas 700×700</i>"]

    WEST --> CTRL["controlPanel — NORTH<br/>Airport View · Flight View"]
    WEST --> VIEW["viewPanel — CENTER<br/><i>CardLayout</i>"]
    WEST --> SIMP["SimulationPanel — SOUTH<br/>00:00 · Start · Pause · Reset"]

    VIEW --> CARD1["Card: Airport"]
    VIEW --> CARD2["Card: Flight"]

    CARD1 --> AIP["AirportInputPanel<br/>Name · IATA · X · Y"]
    CARD1 --> ADP["AirportDisplayPanel<br/><i>ScrollPane of rows</i>"]
    ADP --> ARP["AirportRowPanel ×N<br/>Checkbox + data Label"]

    CARD2 --> FIP["FlightInputPanel<br/>Choice · Choice · time · duration"]
    CARD2 --> FDP["FlightDisplayPanel<br/><i>read-only TextArea</i>"]

    CENTER --> DRAW["paint(Graphics)<br/>grey squares · IATA labels · blue circles"]

    classDef frame fill:#1e293b,stroke:#0f172a,color:#f8fafc
    classDef region fill:#dbeafe,stroke:#2563eb,color:#1e3a5f
    classDef leaf fill:#f8fafc,stroke:#94a3b8,color:#1e293b

    class F frame
    class WEST,CENTER,VIEW,CARD1,CARD2 region
    class MB,M1,M2,M3,M4,CTRL,SIMP,AIP,ADP,ARP,FIP,FDP,DRAW leaf
```

The two display panels differ by intent: `AirportDisplayPanel` builds a real component per row because each needs an interactive `Checkbox`, while `FlightDisplayPanel` appends formatted text to one read-only `TextArea`.

---

## Domain Model Deep Dive

### Time is stored as minutes past midnight

`Flight` accepts `"HH:MM"`, splits on `:`, and normalizes to a single integer:

```java
this.departureTime = Integer.parseInt(parsed[0]) * 60 + Integer.parseInt(parsed[1]);
```

`14:30` becomes `870`. Comparisons, sorting, and slot arithmetic all become plain integer math — which is exactly what `Dispatcher` needs.

### Velocity is precomputed once per flight

`AirPlane` derives a constant velocity vector at construction from the straight-line delta divided by flight duration:

```java
this.vX = deltaX / duration;
this.vY = deltaY / duration;
this.speed = sqrt(vX*vX + vY*vY);
```

Each tick advances the position by `v * deltaTime`. Because `speed` is cached as a scalar, rerouting can build a *new* direction vector at the *same* speed — which is what makes mid-flight diversion look natural.

### Rerouting preserves speed, recomputes duration

When a destination is blocked, `redirectFlight` normalizes the new heading and scales it by the retained speed:

```java
double delta = sqrt(newDeltaX*newDeltaX + newDeltaY*newDeltaY);
this.vX = newDeltaX / delta * this.speed;
this.vY = newDeltaY / delta * this.speed;
this.segmentDuration = (int)(delta / this.speed);
this.elapsedFlightTime = 0;
```

`AirportTrafficManager.getClosest()` supplies the target — the nearest airport that isn't itself blocked, by Euclidean distance.

### Coordinate → pixel projection

`MapCanvas.connectToPixel` maps the `[-90, 90]` domain onto the canvas, flipping Y so positive is up:

```java
int px = (int)(((coord.getX() + 90.0) / 180.0) * width);
int py = (int)(height - (((coord.getY() + 90.0) / 180.0) * height));
```

Hit-testing reuses the same projection with a 10-pixel tolerance box, so selection stays correct at any window size.

---

## CSV Format

Airports and flights use **separate files**, each with a mandatory header row.

**Airports** — `NAME,IATA,X,Y`

```csv
NAME,IATA,X,Y
Nikola Tesla,BEG,0,0
London Heathrow,LHR,-45,45
New York JFK,JFK,-85.1,15.23
```

**Flights** — `Departure,Arrival,DepTime,Flight length`

```csv
Departure,Arrival,DepTime,Flight length
BEG,LHR,08:30,120
LHR,JFK,10:00,420
```

A sample airport file ships at [`tests/airports.csv`](./tests/airports.csv). Import airports **before** flights — flight rows referencing unknown IATA codes are skipped.

---

## Validation Rules

| Input | Rule | Enforced by | Failure |
| --- | --- | --- | --- |
| Airport name | Non-null, non-blank after trim | `InputValidator.validateField` | `InvalidFormatException` |
| IATA code | Matches `^[A-Z]{3}$` | `InputValidator.validateIATA` | `InvalidIATAFormatException` |
| IATA code | Must not already be registered | `AirportTrafficManager.addAirport` | `IATACodeAlreadyExistsException` |
| X / Y | `-90.0 ≤ v ≤ 90.0` | `InputValidator.validateCoordinates` | `InvalidCoordinatesException` |
| X / Y raw text | Must parse as `double` | `Double.parseDouble` | `"Coordinates must be of type double"` |
| Flight endpoints | Chosen from dropdowns — unknown codes impossible via GUI | `FlightInputPanel` | — |
| Flight duration | Must parse as `int` | `Integer.parseInt` | caught as generic `Exception` |
| Departure time | Expected `HH:MM` — **not format-checked** | — | see [Known Issues](#known-issues) |
| CSV header | Must match expected columns exactly | `CSVHandler` | `CSVImportException` |

### Example inputs

| Field | Valid | Invalid |
| --- | --- | --- |
| Name | `Nikola Tesla` | *(empty)* |
| IATA | `BEG`, `JFK`, `LHR` | `beg`, `BEGX`, `B3G` |
| X / Y | `44.8`, `-20.28`, `0` | `120`, `-91`, `abc` |
| Departure Time | `14:30` | `2:5:0`, `1430` |
| Duration | `95` | `1h35m` |

---

## Project Structure

```
air-traffic-sim/
├── docs/
│   ├── OOP2_2025_projekat.pdf         # Original assignment (Serbian, Cyrillic)
│   └── OOP2_2025_projekat.md          # Latin-script Markdown transliteration
├── tests/
│   └── airports.csv                   # Sample import file — 5 airports
├── src/
│   ├── Main.java                      # Empty placeholder — NOT the entry point
│   ├── model/                         # Domain layer — framework-free
│   │   ├── Airport.java               # Name, IATA, coords, selected/blocked flags
│   │   ├── Coordinates.java           # Mutable X/Y with range validation + distance
│   │   ├── Flight.java                # Endpoints, minutes-past-midnight, duration
│   │   ├── AirPlane.java              # Live position, velocity vector, rerouting
│   │   └── ModelException.java        # 3 nested validation exception types
│   ├── logic/
│   │   ├── AirportTrafficManager.java # Registry (List + HashMap) + nearest-airport
│   │   ├── AirportTrafficManagerException.java
│   │   └── CoordinateConverter.java   # Functional interface (currently unused)
│   ├── controller/
│   │   ├── TrafficController.java     # Wires listeners, orchestrates sim steps
│   │   └── InactivityManager.java     # 60s watchdog with pause/resume
│   ├── simulation/
│   │   ├── Simulator.java             # Lifecycle facade over the timer thread
│   │   ├── SimulationTimer.java       # Thread — 1 sim minute per 100 ms
│   │   ├── Dispatcher.java            # 10-minute departure slots + queue
│   │   └── PlaneManager.java          # Active planes, updates, rerouting
│   ├── gui/
│   │   ├── MainWindow.java            # Frame + menu + main()
│   │   ├── InputDisplayContainer.java # Left column: CardLayout + sim controls
│   │   ├── AirportInputPanel.java
│   │   ├── AirportDisplayPanel.java
│   │   ├── AirportRowPanel.java       # Checkbox + data label per airport
│   │   ├── FlightInputPanel.java      # Choice dropdowns fed from the registry
│   │   ├── FlightDisplayPanel.java
│   │   ├── SimulationPanel.java       # Clock + Start/Pause/Reset
│   │   ├── WarningDialog.java         # 5-second inactivity countdown
│   │   ├── ErrorMessage.java          # Modal error dialog
│   │   └── map/
│   │       └── MapCanvas.java         # Canvas: projection, paint, hit-testing
│   └── utilities/
│       └── InputValidator.java        # Static validation guards
└── AirportSim.iml                     # IntelliJ module descriptor
```

---

## Known Issues

Documented honestly — these are the working edges, and most are small.

- [ ] **Flight CSV export writes object hashes, breaking round-trip.** `saveFlights` and `saveData` pass `f.getDepartureIATA()` (an `Airport`, despite the name) straight into `String.format("%s", ...)`. `Airport` has no `toString()` override, so exported rows come out as:

  ```csv
  Departure,Arrival,DepTime,Flight length
  model.Airport@4617c264,model.Airport@36baf30c,08:30,120
  ```

  Because `loadFlights` resolves endpoints by IATA lookup, an exported flight file can never be re-imported — every row is discarded as unknown. Airport export is unaffected. **Fix:** call `.getIATA()` on both endpoints, or override `Airport.toString()`.
- [ ] **`getDepartureIATA()` / `getArrivalIATA()` return `Airport`, not a code.** The names date from when they returned `String`. Renaming to `getDeparture()` / `getArrival()` would prevent exactly the bug above.
- [ ] **CSV row errors are silently swallowed.** `loadAirports` counts malformed rows, throws `CSVImportException` — then catches it in an empty `catch` block. `loadFlights` catches a bad header and only prints to stdout. The spec explicitly requires telling the user which rows failed and why.
- [ ] **Departure time isn't format-validated.** A string that isn't `HH:MM` fails inside `Integer.parseInt` or on array indexing rather than in a validator, and hours/minutes have no upper bound.
- [ ] **`Coordinates.setCoords` swallows out-of-range updates.** Its `catch` block is empty, so a plane that flies past ±90 silently freezes at the boundary instead of surfacing anything.
- [ ] **Airport blocking has no UI.** `blockedCheckbox` is constructed and wired in `AirportRowPanel`, but the `add(blockedCheckbox)` call is commented out — so the rerouting logic in `PlaneManager` and `getClosest()` can't be triggered from the running app.
- [ ] **`validateCoordinates(String)` is an empty shell.** Its regex check is commented out, so `Coordinates(String)` accepts anything roughly shaped like `(x, y)`.
- [ ] **`FlightDisplayPanel` header is misaligned.** It uses `%-3s` widths for long labels like `"Departure"`, so the header doesn't line up with data rows.
- [ ] **`Main.java` is a dead entry point.** Either delete it or move `main()` into it from `MainWindow`.
- [ ] **`CoordinateConverter` is unused.** `MapCanvas.connectToPixel` does the job directly. Either wire the interface in or drop it.
- [ ] **Minor dead code.** `SimulationTimer.label`, `SimulationPanel.mins`, and an unused `java.lang.reflect.Array` import in `Flight`.

---

## Contributing

The layering is the thing worth protecting:

1. **`model` imports nothing from `gui`, `controller`, `logic`, or `simulation`.** Domain classes stay framework-free.
2. **Validation lives in `utilities.InputValidator`.** Add a guard method and throw a typed exception rather than inlining `if` checks in the controller.
3. **New errors get a type.** `ModelException` for malformed data, `AirportTrafficManagerException` for business-rule conflicts, `CSVException` for file problems. Format the message in the constructor.
4. **The controller never renders.** It reads input, calls into logic/simulation, and hands results to display components.
5. **Mutable simulation state stays `synchronized`.** `Dispatcher` and `PlaneManager` are touched from both the AWT event thread and the timer thread — keep their methods synchronized and keep returning defensive copies from getters.

```bash
javac -d out $(find src -name "*.java") && echo "Build OK"
```

---

## License

No license file is currently present. All rights reserved by default — add a `LICENSE` file if you intend for others to reuse this code.
