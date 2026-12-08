# Make a Square — Multi-Threaded Puzzle Solver!

This project uses Java multi-threading to solve the **4×4 Make a Square** puzzle in parallel by assigning unique piece rotations to separate worker threads, visualizing each thread's board search in real time through a Java Swing GUI.

# Requirements & Setup Guide

## Prerequisites

| Tool | Required Version | Notes |
| :--- | :--- | :--- |
| **Java JDK** | **21 (LTS)** or newer | Must be a full **JDK** (includes `javac`), not just a JRE. |
| **Apache Maven** | **3.9+** *(3.8.6+ minimum)* | Configured via [`pom.xml`](pom.xml) (manages build, execution, and JUnit 5). |
| **Git** | **2.x+** | For cloning and version control. |

---

## 1. Installing on Linux

**Fedora:**
```bash
sudo dnf install java-21-openjdk-devel maven git
```

**Ubuntu / Debian:**
```bash
sudo apt update
sudo apt install openjdk-21-jdk maven git
```

**Arch Linux:**
```bash
sudo pacman -S jdk21-openjdk maven git
```

---

## 2. Installing on Windows

### Option A: Using `winget` in PowerShell (Recommended)
Open **PowerShell** and run:
```powershell
winget install Microsoft.OpenJDK.21
winget install Apache.Maven
```
> **Note:** Close and reopen PowerShell/CMD after installing. If `mvn` is not recognized when installing manually from a `.zip`, add Maven's `bin` folder (e.g., `C:\Program Files\Apache\Maven\bin`) to your System `Path` environment variable and set `JAVA_HOME` to your JDK 21 folder.

### Option B: Using IntelliJ IDEA (No CLI setup needed)
IntelliJ IDEA bundles Maven automatically:
1. Open the project folder in IntelliJ IDEA.
2. Go to **File → Project Structure → Project → SDK** → select **Download JDK (Version 21)**.

---

## 3. Verify Installation (Linux & Windows)

Run these commands in your terminal / PowerShell to confirm everything is linked properly:
```bash
java -version
javac -version
mvn -version
```
All three commands should succeed and show **Java 21+** and **Maven 3.8.6+ / 3.9+**.

---

## 4. Build, Test & Run Commands

Run all commands from the root directory of the repository (where [`pom.xml`](pom.xml) is located):

```bash
# Compile the project
mvn compile

# Run JUnit 5 tests
mvn test

# Launch the Make a Square GUI application
mvn compile exec:java

# Clean compiled files (target/ directory)
mvn clean
```
