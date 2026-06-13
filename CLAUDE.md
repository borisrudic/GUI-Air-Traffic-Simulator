# OOP2 Project – Aviation Traffic Simulation

## Workflow

Always tell the user when it is a good moment to commit (e.g. after completing a feature, fixing a bug, or reaching a stable state). After every commit, also remind the user to push (`git push`).

Do not recommend a commit when the only change since the last commit is to documentation (e.g. `documentation.txt` or other docs). Wait until there is a code change worth committing.

After every major change (new feature, significant bug fix, architectural change), update `documentation.txt` with the relevant details.

## Comments

Every code change must include descriptive comments:
- New classes get a Javadoc class comment explaining their role.
- New or modified methods get a one-line comment explaining what they do (and why, if non-obvious).
- Tricky inline logic gets a short inline comment.
- If existing comments become inaccurate due to a change, update them in the same edit.

**Course:** 13S112OO2 / 13E112OO2 – Object-Oriented Programming 2  
**Institution:** University of Belgrade, Faculty of Electrical Engineering  
**Year:** 2025/2026

## Project Goal

Build a Java GUI application that simulates aviation traffic. Emphasis is on proper OOP architecture, modularity, and clear separation between model, logic, and view layers. Code must be clean, readable, consistent, and commented.

## Architecture Requirements

Code must be layered:
- **Model** – data classes (Airport, Flight)
- **Logic** – business rules, simulation engine
- **View** – GUI panels and components
- **Utilities** – file I/O, converters, timers

Layers must be clearly separated with minimal cross-dependencies. All exceptions must be caught and presented to the user as clear, descriptive, actionable messages (never generic errors). The user must never need to restart the program after an error.

## Project Structure

Java organizes classes into **packages** (folders under `src/`). Every class lives in its own `.java` file (except nested types). The package name must match the folder path.

```
OOP2_projekat/
├── .project          ← Eclipse project descriptor
├── .classpath        ← Eclipse build config (Java 1.8, src → bin)
├── .gitignore        ← excludes bin/
├── src/
│   ├── main/
│   │   └── Main.java      (package main — entry point)
│   ├── model/
│   │   ├── Airport.java
│   │   └── Flight.java
│   ├── logic/
│   │   ├── FlightManager.java
│   │   ├── FileManager.java
│   │   └── SimulationEngine.java
│   ├── view/
│   │   ├── MainWindow.java
│   │   ├── AirportPanel.java
│   │   ├── FlightPanel.java
│   │   ├── MapPanel.java
│   │   └── AirportListPanel.java
│   └── util/
│       └── TimeoutManager.java
└── bin/              ← compiled .class output (Eclipse writes here; not in git)
```

- Source files go in `src/`; Eclipse compiles them to `bin/` automatically.
- Do not manually create or commit `.class` files.
- Target/source compatibility: **Java 1.8**. Use newer only if a specific feature strictly requires it.
- The project can be opened in Eclipse via *File → Open Projects from File System*, pointing at the `OOP2_projekat` folder.

## Data Model

### Airport
- `name` – airport name
- `code` – unique 3-letter code (uppercase only)
- `x` – coordinate [-180, 180]
- `y` – coordinate [-90, 90]

### Flight
- `from` – departure airport code
- `to` – arrival airport code
- `departure` – departure time (HH:MM)
- `duration` – flight duration in minutes

## Phase A – Data Input and Display (up to 20 pts)

**Airport input:** name, unique 3-letter code (uppercase only), x/y coordinates.  
**Flight input:** departure airport, arrival airport, departure time (HH:MM), duration (minutes).  
**Display:** tabular view of airports and flights after entry.

**File I/O:**
- Save/load in both CSV and JSON formats (see test data below)
- Handle all file errors: file not found, wrong format, parse errors — display specific helpful messages
- Input validation with specific messages: invalid coordinates, duplicate airport code, wrong time format

**Auto-close timer:**
- App closes automatically after **60 seconds of inactivity**
- In the last **5 seconds**, show a dialog with countdown and option to continue
- Timer resets on any user action

## Phase B – Airport Map Visualization (up to 30 pts)

- Airports rendered as **grey squares** on a 2D map, positioned by their coordinates
- **3-letter code label** displayed next to each square
- **Click to select** an airport → it blinks **red**; click again to deselect
- Only one airport selected at a time
- Inactivity timer is **paused** while an airport is selected
- **Sidebar list** of airports showing name, code, and coordinates with a **Checkbox** to toggle visibility on the map
- All interaction errors must be caught and displayed as informative messages

## Phase C – Flight Simulation (up to 40 pts)

- Simulation starts at **00:00**; **1 real second = 10 simulated minutes**
- Planes rendered as **blue circles** moving linearly between airports
- Plane positions updated every **200 ms** based on elapsed simulation time
- All planes move at constant speed
- **Takeoff queuing rule:** max **1 plane per airport per 10-minute slot** — if multiple flights are scheduled from the same airport at the same time, they queue and take off in successive 10-minute slots
- Controls: **Start**, **Pause**, **Reset**
- Inactivity timer is **paused** during simulation
- All errors during simulation must be caught and displayed with cause and recovery guidance
- Implementation requires **timers and threads**; animation must be smooth and precisely synchronized

## Scoring Rules

Phases are **not additive** — only the highest fully completed phase counts:
- Phase A complete: **20 pts**
- Phase B complete: **30 pts**
- Phase C complete: **40 pts**

A phase only counts if all previous phases are fully and correctly implemented. Partial phase B with incomplete phase A = 0 pts for phase B.

## Curriculum Scope

The course covers exactly these Java topics — no more, no less:

- Basics of OOP (classes and objects)
- Inheritance
- Interfaces
- Lambda expressions
- Exceptions
- Nested types
- Threads
- GUI

**All code written for this project must stay within these concepts.** Do not use the Java Streams API (`java.util.stream`), generics, reflection, annotations, records, pattern matching, or any other Java feature not in this list. I/O streams (`java.io`) are fine — they are required by the file I/O specification. A student is expected to solve the entire project knowing only the above topics.

## GUI

Any GUI library available in the faculty computer labs may be used (Swing, JavaFX, etc.). Compilation and execution are the student's responsibility during the defense.

## File Formats

### CSV Format

```
# AIRPORTS
CODE,NAME,X,Y
LHR,London Heathrow,0,51
...

# FLIGHTS
FROM,TO,DEPARTURE,DURATION
LHR,JFK,08:30,420
...
```

### JSON Format

```json
{
  "airports": [
    {"code": "LHR", "name": "London Heathrow", "x": 0, "y": 51},
    ...
  ],
  "flights": [
    {"from": "LHR", "to": "JFK", "departure": "08:30", "duration": 420},
    ...
  ]
}
```

## Test Data

### Airports

| Code | Name                         |  X  |  Y  |
|------|------------------------------|-----|-----|
| LHR  | London Heathrow              |   0 |  51 |
| JFK  | John F Kennedy International | -37 |  41 |
| CDG  | Charles de Gaulle            |   1 |  49 |
| HND  | Tokyo Haneda                 |  70 |  36 |
| DXB  | Dubai International          |  28 |  25 |
| SIN  | Singapore Changi             |  52 |   1 |
| LAX  | Los Angeles International    | -59 |  34 |
| FRA  | Frankfurt Airport            |   4 |  50 |
| AMS  | Amsterdam Schiphol           |   3 |  52 |
| IST  | Istanbul Airport             |  15 |  41 |
| ATL  | Hartsfield Jackson Atlanta   | -42 |  33 |
| PEK  | Beijing Capital              |  58 |  40 |
| SYD  | Sydney Kingsford Smith       |  76 | -34 |
| GRU  | Sao Paulo Guarulhos          | -23 | -23 |
| YYZ  | Toronto Pearson              | -40 |  44 |
| BEG  | Belgrade Nikola Tesla        |  10 |  45 |

### Flights

| From | To  | Departure | Duration (min) |
|------|-----|-----------|----------------|
| LHR  | JFK | 08:30     | 420 |
| JFK  | LAX | 14:15     | 360 |
| LAX  | HND | 22:00     | 720 |
| HND  | SIN | 09:45     | 420 |
| SIN  | DXB | 13:30     | 420 |
| DXB  | IST | 18:20     | 300 |
| IST  | FRA | 09:10     | 180 |
| FRA  | AMS | 12:00     |  90 |
| AMS  | CDG | 15:15     |  80 |
| CDG  | LHR | 18:40     |  75 |
| ATL  | JFK | 07:00     | 150 |
| PEK  | HND | 11:30     | 240 |
| SYD  | SIN | 20:45     | 480 |
| GRU  | ATL | 23:10     | 600 |
| YYZ  | LHR | 21:30     | 420 |
| DXB  | SYD | 02:15     | 840 |
| LHR  | DXB | 10:00     | 420 |
| SIN  | PEK | 16:50     | 360 |
| AMS  | IST | 13:20     | 210 |
| JFK  | YYZ | 09:00     |  90 |
| BEG  | IST | 06:45     |  95 |
| BEG  | FRA | 13:20     | 120 |
| BEG  | LHR | 17:10     | 170 |
| DXB  | BEG | 11:30     | 330 |
| BEG  | JFK | 00:30     | 420 |
| BEG  | FRA | 00:30     | 120 |
| BEG  | LHR | 00:35     | 170 |

> Note: BEG has three flights departing between 00:30–00:35, demonstrating the takeoff queuing rule for Phase C.
