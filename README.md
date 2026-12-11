# GUI Air Traffic Simulator

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A Java desktop application for managing airports, scheduling flights, and visualizing air traffic through an interactive graphical simulation.

## Overview

GUI Air Traffic Simulator is a desktop application developed using Java Swing and object-oriented programming principles.

The application allows users to manage airport and flight data, visualize airports on an interactive 2D map, and simulate aircraft movement according to scheduled departure times and flight durations.

The project emphasizes modular software architecture, separation of concerns, multithreading, event-driven programming, input validation, and data persistence.

Developed as part of the Object-Oriented Programming 2 (OOP2) course at the School of Electrical Engineering, University of Belgrade, during the 2025/2026 academic year.

## Features

### Airport Management

- Add airports with unique three-letter codes.
- Define airport names and Cartesian coordinates.
- Display airport information in a structured table.
- Validate user input and prevent duplicate airport codes.

### Flight Management

- Schedule flights between registered airports.
- Specify departure times and flight durations.
- Display scheduled flights in a dedicated table.
- Validate airport references, departure times, and flight durations.

### Interactive Map

- Visualize airports on a dynamic 2D map.
- Automatically scale the map to fit registered airports.
- Select airports using mouse interactions.
- Highlight selected airports with a blinking animation.
- Toggle airport visibility using sidebar checkboxes.

### Flight Simulation

- Animated aircraft movement between airports.
- Accelerated simulation time.
- Airport-specific departure queuing.
- Linear aircraft position interpolation.
- Start, pause, and reset controls.
- Multithreaded simulation engine.
- Thread-safe GUI updates through the Swing Event Dispatch Thread.

### Data Persistence

- Import and export airport and flight data in CSV format.
- Import and export airport and flight data in JSON format.
- Custom file parsing without external libraries.
- Automatic file extension handling.
- Descriptive error messages for invalid or malformed files.

### Additional Features

- Automatic shutdown after 60 seconds of inactivity.
- Confirmation dialog before automatic shutdown.
- Inactivity countdown suspension during airport selection and simulation.
- Context-aware enabling and disabling of application controls.

## Screenshots

### Airport Management

![Airport Management](assets/airports.png)

### Flight Management

![Flight Management](assets/flights.png)

### Map and Simulation

![Map and Simulation](assets/simulation.png)

## Simulation Mechanics

The simulation starts at 00:00 and uses an accelerated time model.

| Parameter | Value |
| --- | --- |
| Initial simulation time | 00:00 |
| Simulation speed | 10 simulated minutes per real second |
| Update interval | 200 ms |
| Time increment per update | 2 simulated minutes |
| Minimum departure separation | 10 simulated minutes |
| Aircraft movement | Linear interpolation |
| Inactivity timeout | 60 seconds |

Each airport can dispatch a maximum of one aircraft every 10 simulated minutes.

Flights departing from the same airport are processed chronologically. When departure times conflict, subsequent flights are delayed until the next available departure slot.

Aircraft are represented by blue circles moving at a constant speed between their departure and arrival airports.

## Software Architecture

The application follows a modular, layered architecture with clearly separated responsibilities.

| Package | Responsibility |
| --- | --- |
| `model` | Airport and flight data models |
| `logic` | Data management, file operations, and simulation logic |
| `view` | Graphical user interface and visualization |
| `util` | Inactivity timer management |
| `main` | Application entry point |

### Threading Model

The simulation engine runs on a dedicated background daemon thread.

Simulation time is updated every 200 milliseconds, while graphical updates are dispatched to the Swing Event Dispatch Thread (EDT) using `SwingUtilities.invokeLater()`.

Swing timers are used for airport selection animations and inactivity monitoring.

## Technologies Used

- Java 8
- Java Swing
- Java AWT
- Object-Oriented Programming (OOP)
- Multithreading
- Event-Driven Programming
- Java Collections Framework
- File I/O
- CSV and JSON
- Git and GitHub

## Project Structure

```text
GUI-Air-Traffic-Simulator/
├── src/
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
│   ├── util/
│   │   └── TimeoutManager.java
│   └── main/
│       └── Main.java
├── assets/
├── test_data/
├── .settings/
├── .vscode/
├── .classpath
├── .project
├── .gitignore
├── documentation.txt
├── OOP2_2026_projekat.pdf
├── CLAUDE.md
├── LICENSE
└── README.md
```

## Requirements

- Java Development Kit (JDK) 8 or a compatible newer version.
- Java compiler (`javac`) available in the system PATH.
- Java runtime (`java`) available in the system PATH.
- A graphical desktop environment.

No external libraries are required.

## Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/borisrudic/GUI-Air-Traffic-Simulator.git
cd GUI-Air-Traffic-Simulator
```

### 2. Compile the source code

```bash
javac -encoding UTF-8 -d out -sourcepath src src/main/Main.java
```

### 3. Run the application

```bash
java -cp out main.Main
```

### Running with Eclipse

1. Open Eclipse IDE.
2. Select File > Import.
3. Select General > Existing Projects into Workspace.
4. Select the repository directory.
5. Open `src/main/Main.java`.
6. Run the file as a Java Application.

The application entry point is `main.Main`.

### Build an executable JAR

After compiling the source code, create and run the JAR:

```bash
jar cfe GUI-Air-Traffic-Simulator.jar main.Main -C out .
java -jar GUI-Air-Traffic-Simulator.jar
```

When compiling with JDK 9 or later, add `--release 8` to the `javac` command to target Java 8.

## How to Use

1. Open the Airports tab and add airports with their names, codes, and coordinates.
2. Open the Flights tab and schedule flights between existing airports.
3. Navigate to the Map & Simulation tab.
4. Select which airports should be visible on the map.
5. Click Start to begin the simulation.
6. Use Pause to temporarily stop the simulation or Reset to return the simulation clock to its initial state.

Alternatively, import an existing CSV or JSON dataset using the File menu.

Sample datasets: [CSV](test_data/airports_flights.csv) and [JSON](test_data/airports_flights.json).

At least two airports and one scheduled flight are required to start the simulation.

## Input Validation

### Airport Data

| Field | Requirement |
| --- | --- |
| Airport code | Exactly three uppercase letters |
| Airport name | Non-empty |
| X coordinate | Integer from -180 to 180 |
| Y coordinate | Integer from -90 to 90 |

### Flight Data

| Field | Requirement |
| --- | --- |
| Departure airport | Existing airport code |
| Arrival airport | Existing and different airport code |
| Departure time | Valid HH:MM format |
| Flight duration | Positive integer in minutes |

## Documentation

- [Technical Documentation](documentation.txt)
- [Sample Datasets](test_data/)
- [Original Project Specification (Serbian)](OOP2_2026_projekat.pdf)

## Academic Context

- University: University of Belgrade
- Faculty: School of Electrical Engineering (ETF)
- Course: Object-Oriented Programming 2 (OOP2)
- Academic Year: 2025/2026

## Author

Developed by [Boris Rudić](https://github.com/borisrudic).

## License

The original software in this repository is licensed under the [MIT License](LICENSE).

Copyright © 2026 Boris Rudić.

The university-provided project specification is included for academic context and is not covered by this software license.
