# 🌟 EventEase — Intelligent AI-Powered Android Event Management System

[![Android SDK](https://img.shields.io/badge/Android_SDK-34-blue.svg?style=for-the-badge&logo=android)](https://developer.android.com)
[![Java 11](https://img.shields.io/badge/Language-Java_11-orange.svg?style=for-the-badge&logo=java)](https://www.oracle.com/java/)
[![TensorFlow Lite](https://img.shields.io/badge/AI_Engine-TensorFlow_Lite_2.14.0-FF6F00.svg?style=for-the-badge&logo=tensorflow)](https://www.tensorflow.org/lite)
[![Firebase RTDB](https://img.shields.io/badge/Cloud_Sync-Firebase_Realtime_DB-FFCA28.svg?style=for-the-badge&logo=firebase)](https://firebase.google.com)
[![License](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

**EventEase** is a full-stack, production-grade Android application designed to transform event planning into an intelligent, seamless, and automated experience. Powered by an **on-device TensorFlow Lite (TFLite) Machine Learning model**, **Firebase Realtime Database cloud synchronization**, **hybrid offline persistence**, **QR Code digital invitations**, **camera/gallery profile customization**, and **native A4 PDF printing**, EventEase handles every phase of event execution with zero latency.

---

## 📱 Comprehensive Feature Suite

### 🤖 1. On-Device AI Plan Recommendation Engine (TensorFlow Lite)
- **100% Offline Inference:** Runs an on-device neural network model (`eventease_model.tflite`) directly on the device processor in **< 15 milliseconds**.
- **12-Element One-Hot Vector:** Encodes user inputs across **6 Event Categories** (*Birthday, Wedding, Engagement, Graduation, Corporate, Anniversary*), **4 Themes** (*Elegant, Floral, Minimal, Luxury*), and **2 Venues** (*Outdoor, Indoor*).
- **Softmax Q-Value Exponential Scaling:** Predicts top 3 customized plans (*Best Match*, *Good Match*, *Fair Match*) complete with itemized budget splits, food menus, decor checklists, and cost per guest.
- **Safe Heuristic Fallback Engine:** Guarantees zero-crash execution by dynamically engaging a rule-based scorer if runtime initialization is interrupted.

### 🛍️ 2. Vendor Marketplace Directory (Photographers, Caterers, DJs, Decorators)
- **Home Screen Quick Access:** Directly accessible via the **Vendors Category** item and featured **Vendor Marketplace Card** on the main dashboard.
- **4 Core Vendor Categories:** Dedicated directory featuring top local Photographers, Caterers, Decorators, and DJs & Sound providers.
- **Direct Contact Triggers:** One-tap **"📞 Direct Call"** (`Intent.ACTION_DIAL`) and **"💬 WhatsApp Book"** (`Intent.ACTION_VIEW`) buttons.
- **Clean Photo Placeholder System:** Clean, scalable photo placeholder frames for effortless customization and photo additions.
- **Real-Time Cloud Sync:** Vendor listings synchronize dynamically with Firebase Realtime Database under the `/vendors` node.

### 👤 3. Profile Photo Customization & Full-Screen Zoom Viewer
- **Camera & Gallery Selection:** Upload or update profile photos seamlessly using mobile Camera (`MediaStore.ACTION_IMAGE_CAPTURE`) or Gallery (`Intent.ACTION_PICK`).
- **Interactive Full-Screen Zoom Viewer:** Tap on any profile photo to view it in full screen with interactive **Zoom In (`🔍+`)**, **Zoom Out (`🔍-`)**, **Reset (`↺`)**, and **Edit (`📷`)** controls.
- **Blank Avatar Mode:** Option to remove profile photo and display a clean, blank avatar.
- **App-Wide Profile Sync:** Synchronizes avatar photos instantly across the Profile screen and Home screen top header.

### 🏛️ 4. Venues Directory & Detailed View (30+ Islamabad Venues)
- **Real Islamabad Venues:** Directory of 30 top Islamabad venues with capacity, price ranges, and detailed descriptions.
- **Search & Interactive Filters:** Sort by **Capacity**, **Price**, or filter by **Favorites**.
- **Heart Favorite Toggle:** Interactive heart button (`♥ / ♡`) to save favorite venues locally.
- **Venue Details Activity:** Dedicated detail view showing full venue breakdown, pricing, and guest capacity.

### 🎟️ 5. QR Code Digital Invitations & RSVP Check-in
- **2D Barcode E-Pass Generation:** Generates sharp 2D QR Code invitation passes natively using Android graphics canvas without heavy external dependencies.
- **WhatsApp Invitation Sharing:** One-tap digital E-Pass distribution via WhatsApp (`Intent.ACTION_SEND`).
- **1-Tap Entrance Check-in:** Real-time guest attendance scanner marking RSVP status as **Attending** and instantly recalculating event headcount stats.

### 💱 6. Multi-Currency Conversion Engine (PKR, USD, AED, SAR)
- **Real-Time Currency Switcher:** Instant app-wide currency conversion supporting **PKR** (🇵🇰), **USD** (🇺🇸 $), **AED** (🇦🇪), and **SAR** (🇸🇦).
- **0ms UI Re-rendering:** Instantly recalculates all venue prices, package costs, and budget splits across the entire application without needing app restarts.

### ⏳ 7. Interactive Live Countdown Timer & Weather Forecast
- **Real-Time Event Clock:** Displays an interactive live countdown widget (*"⏳ 12 Days · 05 Hours · 30 Mins Left"*) on the main dashboard for the user's next upcoming event.
- **Weather Prediction Banners:** Displays real-time weather prediction alerts (*"🌤️ Partly Cloudy & 21°C expected"*) for outdoor event setups.

### 📄 8. Native A4 PDF Invoice Generation & Wireless Printing
- **Vector Graphics Canvas Engine:** Renders formatted A4 PDF invoices natively using `android.graphics.pdf.PdfDocument`.
- **Android PrintManager Integration:** Connects directly with system wireless Wi-Fi/Bluetooth printers.
- **Secure FileProvider:** Shares generated documents via `androidx.core.content.FileProvider` (`content://` URIs).

### 🔊 9. Universal Audio Touch Feedback & Sound Controller
- **Custom Audio Chime:** Plays EventEase's pleasant custom audio chime tone (`TONE_PROP_BEEP2` on `STREAM_MUSIC`).
- **Universal Screen Dispatch:** Global `EventEaseBaseActivity` touch listener intercepts taps on 100% of buttons, cards, chips, and tabs across all screens (toggleable in Settings).

---

## 🛠️ Architecture & Technical Stack

```
+------------------------------------------------------------------+
|                           PRESENTATION LAYER                     |
|  - XML Layouts (Material 3 Widgets, ViewPager2, Custom Cards)    |
|  - Activities (Splash, Login, Main, AiRecommendedPlans, Details) |
|  - Full Screen Photo Viewer Dialog (Zoom In / Zoom Out)          |
|  - ViewBinding Engine (Null-Safe UI Binding)                     |
+------------------------------------------------------------------+
                                  |
+------------------------------------------------------------------+
|                     DOMAIN & BUSINESS LOGIC LAYER                |
|  - EventEaseAiRepository.java (TFLite Inference & Fallback)      |
|  - FirebaseEventsHelper.java (Auto-Status & Cloud Operations)    |
|  - QrCodeHelper.java (2D Barcode Canvas Engine)                  |
|  - ReceiptPdfHelper.java (Vector PDF Graphics Engine)            |
+------------------------------------------------------------------+
                                  |
+------------------------------------------------------------------+
|                             DATA LAYER                           |
|   +--------------------------+    +--------------------------+   |
|   |   Firebase Realtime DB   |    |    SharedPreferences     |   |
|   |    (Nodes: /events)      |    |  (0ms Disk Caching Keys) |   |
|   +--------------------------+    +--------------------------+   |
+------------------------------------------------------------------+
```

| Component | Technology / Library | Purpose |
|---|---|---|
| **Target SDK** | Android SDK 34 (Android 14) | Modern OS Compliance |
| **Language** | Java 11 & Kotlin Gradle DSL | Core Programming Stack |
| **AI Inference** | TensorFlow Lite 2.14.0 | On-Device Neural Network Inference |
| **Cloud Database** | Firebase Realtime Database 33.5.1 | Real-time Data Backup & Multi-device Sync |
| **Local Cache** | SharedPreferences (GSON) | Sub-millisecond UI First-frame Rendering |
| **Document Export** | Android `PdfDocument` & `FileProvider` | A4 Invoice Generation & PDF Sharing |
| **Camera & Gallery** | AndroidX Activity Result Launchers | Profile Photo Capture & Selection |
| **Security** | AndroidX Biometric 1.1.0 | Fingerprint & Face Unlock Security |

---

## 📂 Project Repository Structure

```
EventEase/
├── build.gradle.kts                          # Project-Level Build Configuration
├── settings.gradle.kts                       # Repository & Subproject Settings
├── gradle.properties                         # JVM & Build Environment Flags
├── gradlew / gradlew.bat                     # Gradle Wrapper Scripts
├── README.md                                 # Official Documentation
├── EventEase_v2.0_App.apk                    # Compiled Release Application Binary
├── gradle/                                   # Gradle Engine Files
└── app/
    ├── build.gradle.kts                      # App Dependencies & TFLite Config
    ├── google-services.json                  # Firebase Project Certificate
    └── src/main/
        ├── AndroidManifest.xml               # App Manifest, Permissions & FileProvider
        ├── assets/                           # Machine Learning Models & Metadata
        │   ├── eventease_model.tflite       # Quantized TFLite Neural Network Model
        │   ├── labels.json                   # 48 Output Target Plan Labels
        │   ├── plans.json                    # Plan Budget Splits & Checklists
        │   └── preprocess.json               # One-Hot Encoding Input Feature Mappings
        ├── java/com/example/eventease/       # Java Source Packages
        │   ├── MainActivity.java             # Main ViewPager & Photo Picker Controller
        │   ├── VendorMarketplaceActivity.java# Photographers, Caterers, DJs & Decorators
        │   ├── EventEaseBaseActivity.java    # Universal Touch Sound Dispatcher
        │   ├── EventEaseAiRepository.java    # Singleton ML Model Engine & Fallback
        │   ├── FirebaseEventsHelper.java     # Cloud Realtime DB Sync & Date Calculator
        │   ├── EventsListStore.java          # SharedPreferences Local Disk Cache
        │   ├── QrCodeHelper.java             # 2D Barcode QR E-Pass Renderer
        │   ├── VendorStore.java              # Marketplace Directory Repository
        │   ├── VenueStore.java               # 30 Islamabad Venues Directory
        │   ├── ReceiptPdfHelper.java         # A4 PDF Canvas Graphics Generator
        │   ├── EventEaseCurrencyHelper.java  # Multi-Currency Conversion Engine
        │   ├── EventEaseLanguageHelper.java  # 7-Language Localization Engine
        │   └── ... (25+ Activities & Store Helpers)
        └── res/                              # Layouts, Custom Drawables & Themes
            ├── drawable/                     # Gradients, Badges, Icons & Photos
            ├── layout/                       # 26 Activity & Dialog XML Layout Templates
            │   ├── dialog_full_screen_photo.xml # Full Screen Photo Viewer with Zoom Controls
            │   ├── layout_page_home.xml      # Dashboard Layout with Category Items
            │   └── ...
            ├── values/                       # Colors, Strings, Styles & Themes
            └── xml/file_paths.xml            # Secure FileProvider Provider Paths
```

---

## 🚀 Setup & Installation

### Prerequisites
* **Android Studio:** Ladybug (2024.2.1) or newer.
* **JDK:** Java 11 or higher.
* **Device / Emulator:** Android 7.0 (API Level 24) or above.

### Step-by-Step Setup
1. **Clone the GitHub Repository:**
   ```bash
   git clone https://github.com/mariasaleem51/Event-Ease-App-Development.git
   cd Event-Ease-App-Development
   ```
2. **Open in Android Studio:**
   - Launch Android Studio and click **Open an Existing Project**.
   - Select the `EventEase` root directory.
3. **Gradle Synchronization:**
   - Allow Android Studio to automatically sync Gradle dependencies.
4. **Deploy Application:**
   - Connect your Android smartphone via USB Debugging or start an Android Virtual Device (AVD).
   - Press **Run `app`** (`Shift + F10`) or execute:
     ```bash
     ./gradlew installDebug
     ```

---

<br/>

<div align="center">

### 💻 **Developed by Maria Saleem**  
*GitHub Repository:* [Event-Ease-App-Development](https://github.com/mariasaleem51/Event-Ease-App-Development)

</div>
