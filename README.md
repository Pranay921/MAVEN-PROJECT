# 🛠 DevOps Multi-Tool

A **JavaFX-based multi-utility desktop application** built with **Apache Maven** and containerized using **Docker**. This application provides 7 essential tools through a modern dark-themed GUI.

---

## 📋 Table of Contents

- [Features](#-features)
- [Prerequisites](#-prerequisites)
- [Project Structure](#-project-structure)
- [How to Run (Local)](#-how-to-run-local)
- [How to Build JAR](#-how-to-build-jar)
- [Docker Instructions](#-docker-instructions)
- [Tools Overview](#-tools-overview)
- [Architecture](#-architecture)
- [Screenshots](#-screenshots)

---

## ✨ Features

| Tool | Description |
|------|-------------|
| 🌦 Weather | Real-time weather data from OpenWeatherMap API |
| 💱 Currency Converter | Convert between 22+ currencies with live rates |
| 📝 Notes Manager | Create, save, view, and delete notes locally |
| 📊 System Info | View OS, CPU, memory, and Java runtime details |
| 🔐 Password Generator | Generate secure passwords with customizable options |
| 📁 File Organizer | Auto-sort files into categorized folders |
| ⏱ Task Scheduler | Schedule tasks with time-based reminders |

---

## 📦 Prerequisites

- **JDK 17** or higher ([Download](https://adoptium.net/))
- **Apache Maven 3.8+** ([Download](https://maven.apache.org/download.cgi))
- **Docker** (optional, for containerization) ([Download](https://www.docker.com/products/docker-desktop/))

### Verify Installation

```bash
java -version
mvn -version
docker --version
```

---

## 📁 Project Structure

```
MAVENPROJECTSEM6/
├── pom.xml                          # Maven configuration
├── Dockerfile                       # Multi-stage Docker build
├── .dockerignore                    # Docker build exclusions
├── README.md                        # This file
└── src/main/java/com/devops/multitool/
    ├── App.java                     # JavaFX Application entry
    ├── Launcher.java                # Main class (fat-JAR compat)
    ├── controller/                  # Business logic (MVC)
    │   ├── DashboardController.java
    │   ├── WeatherController.java
    │   ├── CurrencyController.java
    │   ├── NotesController.java
    │   ├── SystemInfoController.java
    │   ├── PasswordController.java
    │   ├── FileOrganizerController.java
    │   └── TaskSchedulerController.java
    ├── model/                       # Data models (MVC)
    │   ├── WeatherData.java
    │   ├── CurrencyData.java
    │   ├── Note.java
    │   ├── SystemData.java
    │   └── ScheduledTask.java
    ├── view/                        # UI views (MVC)
    │   ├── DashboardView.java
    │   ├── WeatherView.java
    │   ├── CurrencyView.java
    │   ├── NotesView.java
    │   ├── SystemInfoView.java
    │   ├── PasswordView.java
    │   ├── FileOrganizerView.java
    │   └── TaskSchedulerView.java
    └── util/                        # Utilities
        ├── HttpUtil.java
        └── JsonUtil.java
```

---

## 🚀 How to Run (Local)

### Option 1: Using Maven JavaFX Plugin (Recommended)

```bash
cd MAVENPROJECTSEM6
mvn clean javafx:run
```

### Option 2: Using the JAR

```bash
mvn clean package
java -jar target/multitool-1.0-SNAPSHOT.jar
```

---

## 🔨 How to Build JAR

```bash
mvn clean package
```

The fat JAR will be created at: `target/multitool-1.0-SNAPSHOT.jar`

---

## 🐳 Docker Instructions

### ⚠ Important Note About GUI in Docker

Since this is a **GUI application**, running it inside Docker requires **X11 forwarding** to display the window on your host machine. Docker is primarily used here for **building and packaging**.

### Step 1: Build the Docker Image

```bash
docker build -t devops-multitool .
```

### Step 2: Run with X11 Forwarding

#### On Linux:

```bash
# Allow Docker to access your display
xhost +local:docker

# Run the container
docker run -it --rm \
    -e DISPLAY=$DISPLAY \
    -v /tmp/.X11-unix:/tmp/.X11-unix \
    devops-multitool

# Revoke access after use
xhost -local:docker
```

#### On Windows (requires VcXsrv):

1. **Install VcXsrv**: Download from [sourceforge.net/projects/vcxsrv](https://sourceforge.net/projects/vcxsrv/)
2. **Launch XLaunch**:
   - Select "Multiple windows"
   - Display number: 0
   - Start no client
   - ✅ Check "Disable access control"
3. **Find your IP**: Run `ipconfig` and note your IPv4 address
4. **Run the container**:

```bash
docker run -it --rm -e DISPLAY=<YOUR_IP>:0.0 devops-multitool
```

Example:
```bash
docker run -it --rm -e DISPLAY=192.168.1.5:0.0 devops-multitool
```

#### On macOS (requires XQuartz):

1. **Install XQuartz**: `brew install --cask xquartz`
2. **Open XQuartz** → Preferences → Security → ✅ "Allow connections from network clients"
3. **Restart XQuartz**, then:

```bash
xhost +localhost
docker run -it --rm -e DISPLAY=host.docker.internal:0 devops-multitool
```

### Alternative: Build Only (No GUI)

If you just want to verify the build works inside Docker:

```bash
docker build -t devops-multitool .
docker run --rm devops-multitool java -version
```

---

## 🔧 Tools Overview

### 🌦 Weather Tool
- Enter any city name and get real-time weather data
- Shows temperature, humidity, wind speed, and conditions
- Uses OpenWeatherMap API

### 💱 Currency Converter
- Convert between 22+ world currencies
- Live exchange rates from ExchangeRate-API
- Swap button for quick reverse conversion

### 📝 Notes Manager
- Write notes with titles
- Save locally (stored in `~/.devops-multitool/notes.json`)
- View, select, and delete saved notes

### 📊 System Info
- Displays OS, Java, hardware, and user information
- Refresh button for real-time memory updates

### 🔐 Password Generator
- Configurable length (4-128 characters)
- Toggle uppercase, numbers, and symbols
- Strength indicator (Weak/Medium/Strong)
- One-click copy to clipboard

### 📁 File Organizer
- Select any directory to organize
- Automatically sorts files into: Images, Documents, Videos, Music, Archives, Code, Executables, Other
- Shows detailed operation log

### ⏱ Task Scheduler
- Add tasks with date and time
- Mark tasks as complete
- Automatic reminder alerts when tasks are due

---

## 🧱 Architecture

The application follows the **MVC (Model-View-Controller)** pattern:

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│    Model      │     │    View       │     │  Controller   │
│  (Data POJOs) │◄────│  (JavaFX UI)  │────►│  (Logic)      │
└──────────────┘     └──────────────┘     └──────────────┘
```

- **Model**: POJOs for data representation
- **View**: JavaFX UI components with CSS styling
- **Controller**: Business logic and API integration

---

## 📸 Screenshots

> Take screenshots of the following to include in your report:
>
> 1. **Dashboard** — Main welcome screen with all tool cards
> 2. **Weather Tool** — After searching a city
> 3. **Currency Converter** — After converting a currency
> 4. **Notes Manager** — With saved notes
> 5. **System Info** — Showing system details
> 6. **Password Generator** — Generated password with strength
> 7. **File Organizer** — After organizing a directory
> 8. **Task Scheduler** — With scheduled tasks
> 9. **Terminal** — `mvn clean package` output
> 10. **Terminal** — `docker build -t devops-multitool .` output
> 11. **Terminal** — `docker run` output

---

## 📝 Technologies Used

| Technology | Purpose |
|-----------|---------|
| Java 17 | Core language |
| JavaFX 21 | GUI framework |
| Maven | Build & dependency management |
| Gson | JSON parsing |
| java.net.http | HTTP client |
| Docker | Containerization |
| CSS | UI Styling |

---

## 👤 Author

DevOps Multi-Tool Project — Semester 6 Maven Project

---

## 📄 License

This project is for educational purposes.
