# AtaCampusSafety (Smart Campus Health & Safety App)

![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=android&logoColor=white)
![Firebase](https://img.shields.io/badge/firebase-%23039BE5.svg?style=for-the-badge&logo=firebase)
![License](https://img.shields.io/badge/license-MIT-green?style=for-the-badge)

A mobile application developed for **Atatürk University Computer Engineering Department** (2025-2026
Fall Term Mobile Programming Project).

This project aims to provide a centralized digital platform for reporting, tracking, and managing
campus incidents such as health emergencies, security issues, and technical failures.

---

## 📱 Project Overview

**AtaCampusSafety** allows students and staff to report incidents quickly via a mobile interface.
Administrators can manage these reports, update their status, and broadcast emergency alerts to all
users.

### Key Features

* **User & Admin Roles:** Role-based access control (RBAC) automatically assigned upon login.
* **Incident Reporting:** Users can report issues with categories: Health, Security, Environment,
  etc.
* **Interactive Map:** View incidents on a Google Map interface with pin details.
* **Admin Dashboard:** Dedicated panel for administrators to manage incidents and send emergency
  broadcasts.

---

## 🎨 UI/UX Design

The application is built using **Material Design 3** principles, ensuring a modern, accessible, and
cohesive user experience across the app. We leverage dynamic theming and responsive components
provided by Material 3.

---

## 🛠 Tech Stack & Architecture

The project follows modern Android development standards, utilizing **MVVM (Model-View-ViewModel)**
architecture and **Jetpack Compose** for UI.

* **Language:** [Kotlin](https://kotlinlang.org/)
* **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
* **Architecture:** MVVM + Clean Architecture Principles
* **Dependency Injection:** [Hilt](https://dagger.dev/hilt/)
* **Asynchronous Programming:** Coroutines & Flow
* **Backend:** Firebase (Auth, Firestore, Storage)
* **Cloud Messaging:** Firebase Cloud Messaging (FCM) & Cloud Functions
* **Maps:** Google Maps SDK for Android

### Project Structure

The codebase is organized by features and layers to ensure scalability and testability:

```text
io.github.ztrahmet.atacampussafety
├── data                 # Data Layer
│   ├── model            # Data classes (User, Notification)
│   └── repository       # Firebase Firestore & Storage implementation
├── di                   # Dependency Injection Modules (Hilt)
├── service              # Background Services (Such as FCM push notifications)
├── ui                   # UI Layer (Screens & ViewModels)
│   ├── admin            # Admin panel implementation
│   ├── auth             # Login, Register & Forgot screens
│   ├── components       # Reusable UI elements (Cards, Badges)
│   ├── create           # Incident reporting screen
│   ├── detail           # Incident details view
│   ├── home             # Feed & List functionality
│   ├── map              # Map integration logic
│   ├── navigation       # BottomNav handling
│   ├── profile          # User profile & settings
│   ├── theme            # Design system (Colors, Type, Shapes)
│   ├── MainScreen.kt    # Root composable & scaffold
│   └── MainViewModel.kt # Global app state
└── utils                # Helper classes (Constants, Resource Wrapper)

```

---

## ☁️ Cloud Services & Security

### Firebase Cloud Messaging (FCM)

We utilize Firebase Cloud Messaging to broadcast critical safety information to the campus
community.

* **Purpose:** Emergency Alert Broadcasting.
* **Trigger:** An administrator initiates an emergency alert via the Admin Dashboard.
* **Action:** A high-priority payload is pushed to the `emergency` topic, reaching all subscribed
  devices instantly. This is handled by `FirebaseMessagingService`.

### Firestore Security Rules

We implement strict validation rules to ensure data integrity. For example, ensuring that reported
incidents fall within valid geographical coordinates:

```javascript
match /notifications/{notificationId} {
  allow create: if request.auth != null && isValidLocation();

  function isValidLocation() {
    let data = request.resource.data;
    // Ensure location is within campus bounds
    let validLat = data.latitude >= 39.8900 && data.latitude <= 39.9100;
    let validLng = data.longitude >= 41.2200 && data.longitude <= 41.2600;
    return validLat && validLng;
  }
}

```

---

## 📸 Screenshots

### 1. Core Experience (Light Mode)

| Login                                                       | Home Feed                                                  | Map View                                                  | Incident Detail                                              |
|-------------------------------------------------------------|------------------------------------------------------------|-----------------------------------------------------------|--------------------------------------------------------------|
| <img src="assets/screenshots/login_light.png" width="200"/> | <img src="assets/screenshots/home_light.png" width="200"/> | <img src="assets/screenshots/map_light.png" width="200"/> | <img src="assets/screenshots/detail_light.png" width="200"/> |

### 2. Management & Creation (Dark Mode)

| Admin Panel                                                | Create Report                                               | Profile                                                      |
|------------------------------------------------------------|-------------------------------------------------------------|--------------------------------------------------------------|
| <img src="assets/screenshots/admin_dark.png" width="200"/> | <img src="assets/screenshots/create_dark.png" width="200"/> | <img src="assets/screenshots/profile_dark.png" width="200"/> |

---

## 🚀 Getting Started

### Prerequisites

* Android Studio
* JDK 17+
* Android SDK API 26 (Oreo) or higher

### Installation

1. **Clone the repository:**

```bash
git clone https://github.com/ztrahmet/AtaCampusSafety.git
```

2. **Firebase Configuration:**

* Place your `google-services.json` file in the `app/` directory.


3. **Map API Key:**

* Add your Google Maps API key to `local.properties`: `MAPS_API_KEY=your_key_here`


4. **Build & Run:**

* Sync Gradle files.
* Run on an emulator or physical device.

---

## 👥 Contributors

* **Ahmet Ozturk**
* **Haci Dinc Celik**

---

## 📄 License

This project is developed for educational purposes within the scope of the Mobile Programming
course.

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
