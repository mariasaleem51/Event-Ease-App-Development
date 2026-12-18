# 🌟 EventEase — Intelligent Android Event Management & AI Recommender System

[![Android Gradle Plugin](https://img.shields.io/badge/Android_Gradle_Plugin-8.9.0-brightgreen.svg)](https://developer.android.com)
[![Compile SDK](https://img.shields.io/badge/Compile_SDK-34-blue.svg)](https://developer.android.com)
[![Firebase Realtime DB](https://img.shields.io/badge/Firebase-Realtime_Database-FFCA28.svg)](https://firebase.google.com)
[![TensorFlow Lite](https://img.shields.io/badge/TensorFlow_Lite-2.14.0-FF6F00.svg)](https://www.tensorflow.org/lite)

**EventEase** is a modern, feature-rich Android event management application designed to make event planning seamless, intelligent, and effortless. Powered by an **on-device trained TensorFlow Lite Machine Learning model**, **Firebase Realtime Database synchronization**, and **local offline persistence**, EventEase offers end-to-end event organization, budget management, venue discovery, and instant PDF invoice generation.

---

## 📱 Key Features & Modules

### 🤖 1. On-Device AI Plan Recommender (TensorFlow Lite)
- **Machine Learning Integration**: Runs an on-device trained `.tflite` neural network model (`eventease_model.tflite`) without needing an internet connection.
- **Dynamic Feature Vector**: Processes a 12-element input vector mapping user selections across **6 Event Categories** (*Birthday, Wedding, Engagement, Graduation, Corporate, Anniversary*), **4 Design Themes** (*Elegant, Floral, Minimal, Luxury*), and **2 Venue Types** (*Outdoor, Indoor*).
- **Intelligent 6-Step Selection Algorithm**: Uses power scaling ($q = p^{0.7}$) and weighted random sampling without replacement to recommend the top 3 customized event plans (*Best match*, *Good match*, *Fair match*) complete with itemized budget distributions, color palettes, menus, and preparation checklists.
- **One-Tap Event Creation**: Allows users to convert any AI-recommended plan into a live event prefilled in `CreateEventActivity`.

### 🏛️ 2. Real Islamabad Venues Showcase & Direct Prefill
- Includes **30 real venues in Islamabad** (*Serena Hotel, Monal Marquee, Marriott, Islamabad Club, Aura Grand, Centaurus Ballroom, Ramada, Pearl Continental, etc.*) with real pricing, guest capacities, facilities, and photo previews.
- Interactive venue search and filters (*Favorites, Capacity, Price*).
- **`Use This Venue` Action**: Tapping "Use This Venue" directly opens event creation prefilled with that venue's name, full address, guest capacity, and rental price.

### 📊 3. Event-Specific Budget Tracker
- Category-wise expense breakdown (*Venue, Food, Decoration, Other*).
- Real-time total spent, advance paid (60%), and balance due calculation.
- Offline `SharedPreferences` persistence seamlessly synced with Firebase.

### 👥 4. Dynamic Guest Management & RSVP Tracking
- Automatic guest list generation for events with initial guest seeding.
- Interactive RSVP status tracking (*Attending, Invited, Not Attending*) with total headcount updates.
- Real-time synchronization to Firebase node `/guest_lists`.

### 📄 5. Real A4 PDF Receipt Generation & WhatsApp Sharing
- Generates official, downloadable **A4 PDF invoices** natively using Android `PdfDocument` API.
- Direct **WhatsApp Sharing** integration (`Intent.ACTION_SEND`) attached with generated PDF receipts.

### 📅 6. Automated Calendar-Based Status Computation
- Automatically computes whether an event is **Upcoming** or **Completed** by comparing the event date against system calendar (`java.util.Calendar`).

### 🌓 7. Light / Dark Theme Customization
- Defaults to **Light Mode** on launch with persistent toggle in User Profile.

---

## 🛠️ Technology Stack & Architecture

- **Language & Framework**: Java, AndroidX, Material Design 3 (MD3)
- **Architecture Pattern**: Repository Pattern (Local SharedPreferences + Firebase RTDB + TFLite Engine)
- **Machine Learning Engine**: TensorFlow Lite 2.14.0 (`org.tensorflow:tensorflow-lite-api`)
- **Database & Cloud**: Firebase Realtime Database with Disk Persistence (`setPersistenceEnabled(true)`)
- **PDF & Sharing**: Native `android.graphics.pdf.PdfDocument`, Android `FileProvider`
- **UI Components**: ViewPager2, ConstraintLayout, Material Buttons, Custom Vector Drawables

---

## 📂 Project Structure

```
EventEase/
├── app/
│   ├── src/main/assets/
│   │   ├── eventease_model.tflite     # Trained TensorFlow Lite Model
│   │   ├── labels.json                # 48 Plan Names mapping
│   │   ├── preprocess.json            # Events, Themes, Venues config
│   │   └── plans.json                 # Detailed plan metadata & splits
│   ├── src/main/java/com/example/eventease/
│   │   ├── EventEaseAiRepository.java  # TFLite Singleton Engine & Algorithm
│   │   ├── EventEaseAiModelHelper.java # Legacy AI Wrapper
│   │   ├── FirebaseEventsHelper.java   # Firebase RTDB Sync & Auto-Status
│   │   ├── EventsListStore.java        # Local Event Store (JSON Prefs)
│   │   ├── GuestStore.java             # Guest List Persistence & Sync
│   │   ├── BudgetStore.java            # Event Budget Parser & Sync
│   │   ├── VenueStore.java             # 30 Islamabad Venues Repository
│   │   ├── ReceiptPdfHelper.java       # Native A4 PDF Generator & WhatsApp Share
│   │   ├── SoundEffectsHelper.java     # Audio Feedback Helper
│   │   └── ... (Activities & Adapters)
│   └── src/main/res/                   # Layouts, Vector Drawables, Themes
└── README.md
```

---

## ⚡ Setup & Installation

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/mariasaleem51/Event-Ease-App-Development.git
   cd Event-Ease-App-Development
   ```
2. **Open in Android Studio**:
   - Open Android Studio (Ladybug or newer).
   - Select **Open an existing project** and choose the `EventEase` folder.
3. **Build & Run**:
   - Let Gradle sync dependencies.
   - Connect an Android device or start an emulator (Android 7.0 / API 24+).
   - Click **Run `app`** or execute `./gradlew assembleDebug`.

---

<br/>

<div align="center">

### 💻 **Developed by Maria Saleem**

</div>
