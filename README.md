# AtaCampusSafety (Smart Campus Health & Safety App)

A mobile application developed for **Atatürk University Computer Engineering Department** (2025-2026
Fall Term Mobile Programming Project).

This project aims to provide a centralized digital platform for reporting, tracking, and managing
campus incidents such as health emergencies, security issues, and technical failures.

---

## Project Overview

**AtaCampusSafety** allows students and staff to report incidents quickly via a mobile interface.
Administrators can manage these reports, update their status, and broadcast emergency alerts to all
users.

### Key Features

* **User & Admin Roles:** Role-based access control (RBAC) automatically assigned upon login.
* **Incident Reporting:** Users can report issues with categories: Health, Security, Environment,
  etc.
* **Interactive Map:** View incidents on a Google Map interface with pin details.
* **Real-time Notifications:** Users receive push notifications when the status of their reported
  issue changes (Open -> In Review -> Resolved or Closed).
* **Admin Dashboard:** Dedicated panel for administrators to manage incidents and send emergency
  broadcasts.

---

## Tech Stack & Architecture

The project follows modern Android development standards, utilizing **MVVM (Model-View-ViewModel)**
architecture and **Jetpack Compose** for UI.

* **Language:** [Kotlin](https://kotlinlang.org/)
* **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose)
* **Architecture:** MVVM + Clean Architecture Principles
* **Dependency Injection:** [Hilt](https://dagger.dev/hilt/)
* **Asynchronous Programming:** Coroutines & Flow
* **Backend & Cloud:** Firebase (Auth, Firestore, Storage, Cloud Messaging)
* **Maps:** Google Maps SDK for Android

### Project Structure

The codebase is organized by features and layers to ensure scalability and testability:

```text
io.github.ztrahmet.AtaCampusSafety
├── data                # Data Layer (Repositories & Models)
│   ├── model           # Data classes (User, Notification)
│   └── repository      # Firebase implementation
├── di                  # Dependency Injection Modules (Hilt)
├── ui                  # UI Layer (Screens & ViewModels)
│   ├── auth            # Login & Register screens
│   ├── home            # Feed & List functionality
│   ├── map             # Map integration
│   ├── detail          # Incident details
│   ├── admin           # Admin panel implementation
│   └── theme           # Design system (Colors, Type)
└── utils               # Helper classes (Constants, Resource Wrapper)
```

---

## Getting Started

### Prerequisites

* Android Studio
* JDK 17+
* Android SDK API 26 (Oreo) or higher

### Installation

1. **Clone the repository:**

   ```bash
   git clone https://github.com/ztrahmet/AtaCampusSafety.git
   ```

2. **Firebase Configuration (Important)**

3. **Map API Key**

4. **Build & Run:**

    * Open the project in Android Studio.
    * Sync Gradle files.
    * Run on an emulator or physical device.

---

## Screenshots

| Login Screen | Home Feed | Map View  | Admin Panel |
|:------------:|:---------:|:---------:|:-----------:|
|  *(Image)*   | *(Image)* | *(Image)* |  *(Image)*  |

---

## Contributors

* **Ahmet Ozturk**
* **Haci Dinc Celik**

---

## License

This project is developed for educational purposes within the scope of the Mobile Programming
course.

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
