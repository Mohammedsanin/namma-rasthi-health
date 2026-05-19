# Namma Raste Health: Smart Infrastructure Monitor 🛣️

[![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-orange.svg)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-blue.svg)](https://developer.android.com/jetpack/compose)

**Namma Raste Health** is an ultra-premium, AI-driven infrastructure monitoring platform designed to transform rural road maintenance into a data-led "Digital Twin" ecosystem. It bridges the gap between field-level anomaly detection and high-level governance.

---

## ✨ Vision & Impact
In many regions, infrastructure decay goes unnoticed until it reaches structural failure. **Namma Raste** provides a "Command Center" aesthetic for real-time monitoring:
- **For Field Workers:** A high-tech "Audit" tool to log potholes, cracks, and drainage issues with precision.
- **For Government Bodies:** A unified dashboard to track asset health scores and contractor accountability.
- **For Citizens:** A transparency bridge ensuring public funds are spent where they matter most.

---

## 🚀 Key Features

### 1. Ultra-Premium Command Center
A futuristic home screen featuring a **"Living Mesh" background** with hardware-accelerated orbiting glows and glassmorphic telemetry cards.

### 2. Neural Anomaly Auditing
- **Context-Aware Reporting:** Automatically skips redundant geolocation steps when auditing an existing asset.
- **Engineering HUD:** A custom-drawn "Head-Up Display" overlay on the map for high-precision site identification.
- **Visual Evidence:** Integrated CameraX flow to capture and store high-resolution damage data.

### 3. Predictive Infrastructure Intelligence
- **Health Quotient Index (HQI):** Relational algorithms that calculate road health (0-100%) based on damage density and severity.
- **Deterioration Curves:** Rule-based AI that predicts maintenance windows (e.g., "Resurfacing required in 8 months").

### 4. Governance & Transparency
- **Contractor Accountability:** Every road is linked to its government-appointed contractor, showing warranty milestones and license IDs.
- **Offline-First Sync:** Data is queued locally in a robust SQL database (Room) and synced using a "Neural Sync" protocol when connectivity is restored.

---

## 🛠️ Technology Stack

| Layer | Technology |
|---|---|
| **UI Framework** | Jetpack Compose (100% Declarative) |
| **Architecture** | Clean Architecture + MVVM + UDF (Unidirectional Data Flow) |
| **Dependency Injection** | Dagger Hilt |
| **Local Database** | Room (SQLite Abstraction) |
| **Image Loading** | Coil (Kotlin-first) |
| **Maps & Location** | Google Maps Compose + Play Services Location |
| **Asynchronous Logic** | Kotlin Coroutines & Flow |

---

## 🏗️ Architecture: The "Digital Twin" Structure
The project follows strict **Clean Architecture** principles to ensure scalability:
- **`data/`**: Handles the relational database (Room), DTOs, and Repository implementations.
- **`domain/`**: The "Brain" containing pure Kotlin Business Logic and Use Cases (e.g., `CalculateHealthScoreUseCase`).
- **`ui/`**: State-hoisted Compose screens and ViewModels for a reactive user experience.

---

## 📸 Screenshots & UX
- **Skeleton Shimmering:** Dynamic loading states that eliminate layout jumps.
- **Thumb-Zone Optimization:** All primary actions are anchored at the bottom 25% of the screen for one-handed field use.
- **Exponential Motion:** Smooth transitions using `EaseOutExpo` and spring physics for a high-end feel.

---

## 🏁 Getting Started
1. Clone the repository: `git clone https://github.com/Mohammedsanin/namma-rasthi-health.git`
2. Add your `MAPS_API_KEY` to `local.properties`.
3. Build using Android Studio (Iguana or newer).

---

*Developed as a next-generation solution for smart infrastructure management.*
