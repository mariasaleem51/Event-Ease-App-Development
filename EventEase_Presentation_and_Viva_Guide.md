# 🎓 EventEase — Complete Presentation, Code Map & Viva Guide

---

## 📌 EXECUTIVE OVERVIEW & ELEVATOR PITCH FOR INSTRUCTOR

> *"Sir, **EventEase** is a full-stack, production-grade Android Event Management Application powered by an **on-device TensorFlow Lite (TFLite) Machine Learning Engine**, **Firebase Realtime Database Cloud Sync**, **Biometric Security**, **QR Code Digital Invitations**, **Multi-Currency Conversion**, **Camera & Gallery Profile Customization**, and **Native A4 PDF Invoice Printing**. We have automated every single phase of event planning and execution with 0ms latency."*

---

## 📱 PART 1: LIVE APP DEMO WALKTHROUGH (STEP-BY-STEP PRESENTATION)

### 🟢 STEP 1: App Launch & Login Screen
* **Live Action:** Open App (`Splash Screen`) -> Navigates to `LoginActivity`.
* **Demo Steps:**
  * Perform **Fingerprint / Biometric Login** using device sensor.
  * Alternatively, demonstrate Email (`maria@example.com`) and Password login.
* **Sir's Question:** *"How is Fingerprint login implemented?"*
* **Answer:** *"Sir, we use `androidx.biometric.BiometricPrompt` API. It interfaces directly with the device hardware fingerprint/face sensor to perform secure cryptographic authentication."*

---

### 🟢 STEP 2: Main Dashboard (Home Tab)
* **Live Action:** Landing on Home Screen after login.
* **Demo Steps:**
  1. Top Header: Show greeting *"Hello, Maria"* and Top Profile Avatar.
  2. **Live Countdown Clock:** Show the ticking clock for the next upcoming event (*e.g., "⏳ 12 Days · 05 Hours Left"*).
  3. **Event Categories Bar:** Scroll horizontally to show **`📷 Vendors`**, Birthday, Wedding, Engagement categories.
  4. **Featured Vendor Marketplace Banner:** Show the purple banner for Vendor Marketplace on the main dashboard.
* **Sir's Question:** *"How does the Countdown timer calculate remaining time?"*
* **Answer:** *"Sir, `updateCountdownTimer()` in `MainActivity.java` calculates the time difference between current system time and the event date, formatting remaining days, hours, and minutes dynamically."*

---

### 🟢 STEP 3: Profile Photo, Camera, Gallery & Full-Screen Zoom
* **Live Action:** Tap the 5th Tab **Profile** in Bottom Navigation.
* **Demo Steps:**
  1. Tap Profile Photo -> Opens **Full-Screen Photo Zoom Viewer**.
  2. Tap **`🔍+ Zoom In`**, **`🔍- Zoom Out`**, and **`↺ Reset`** controls to adjust photo scale.
  3. Tap camera badge (`📷`) -> Opens Camera/Gallery selection dialog.
  4. Capture photo via Camera or select from Gallery to update profile picture.
  5. Select **"Remove Photo"** -> Show that the picture resets to a clean blank avatar.
* **Sir's Question:** *"Where is the photo saved and how does zoom work?"*
* **Answer:** *"Sir, `setupPhotoLaunchers()` in `MainActivity.java` handles camera/gallery result launchers and saves image to internal storage (`user_profile_avatar.jpg`). Zooming is handled via `ScaleX` and `ScaleY` matrix transformation in `dialog_full_screen_photo.xml`."*

---

### 🟢 STEP 4: Event Details, QR Code E-Pass & WhatsApp Share
* **Live Action:** Go to 2nd Tab **Events** -> Tap **"View Details"** on an Event card.
* **Demo Steps:**
  1. **2D QR Code E-Pass:** Display the generated 2D barcode pass.
  2. **Share via WhatsApp:** Tap share button -> Show WhatsApp opening with E-Pass image attached.
  3. **Weather Forecast Banner:** Display venue weather report (*"🌤️ Partly Cloudy & 21°C expected"*).
  4. **Guest Management:** Add guest and mark RSVP status as *Attending*.
  5. **Generate Invoice (PDF):** Tap button -> Show generated A4 PDF receipt preview.
* **Sir's Question:** *"How are QR Code and PDF generated without heavy external libraries?"*
* **Answer:** *"Sir, `QrCodeHelper.java` uses native Android `Canvas` and `Paint` drawing. `ReceiptPdfHelper.java` uses `android.graphics.pdf.PdfDocument` API to render vector graphics on an A4 canvas and sends it to system `PrintManager`."*

---

### 🟢 STEP 5: On-Device AI Plan Recommender (TensorFlow Lite)
* **Live Action:** Tap 3rd Tab **AI Plan** in Bottom Navigation.
* **Demo Steps:**
  1. Select Category: *Birthday*, Theme: *Floral*, Venue: *Outdoor*.
  2. Tap **"Recommend Plans"**.
  3. Display **3 AI Recommended Plans** (*Best Match 95%*, *Good Match 88%*, *Fair Match 78%*).
  4. Open Plan Details to show Budget Split, Food Menu, and Decor Checklist.
* **Sir's Question:** *"Where does the AI model run? On cloud or device?"*
* **Answer:** *"Sir, this is **100% On-Device Machine Learning**. The model file `assets/eventease_model.tflite` runs locally via TensorFlow Lite 2.14.0 in **< 15ms** without needing active internet connection."*

---

### 🟢 STEP 6: Venues Directory (30 Islamabad Venues)
* **Live Action:** Tap 4th Tab **Venues** in Bottom Navigation.
* **Demo Steps:**
  1. Scroll through 30 real Islamabad venues (Serena, Monal, Marriot, Aura Grand, etc.).
  2. Filter by **Capacity** and **Price** sorting.
  3. Toggle Favorite Heart (`♥/♡`) button to save favorite venues.
  4. Tap venue card to view Venue Details activity.
* **Sir's Question:** *"Where is venue data coming from?"*
* **Answer:** *"Sir, `VenueStore.java` maintains local offline dataset and synchronizes dynamically with Firebase Realtime Database node `/venues`."*

---

### 🟢 STEP 7: Vendor Marketplace (Photographers, Caterers, DJs, Decorators)
* **Live Action:** Tap **`📷 Vendors`** Category on Home Screen.
* **Demo Steps:**
  1. Open Vendor Marketplace activity.
  2. Filter by Photographers, Caterers, Decorators, DJs chips.
  3. Show clean **Blank Photo Placeholder Boxes** ready for custom photos.
  4. Test **"📞 Direct Call"** and **"💬 WhatsApp Book"** buttons.
* **Sir's Question:** *"How is WhatsApp booking triggered?"*
* **Answer:** *"Sir, `VendorMarketplaceActivity.java` invokes `Intent.ACTION_VIEW` targeting WhatsApp API URI (`https://api.whatsapp.com/send?phone=...&text=...`)."*

---

### 🟢 STEP 8: Settings Center (Dark Mode, Currency, Language)
* **Live Action:** Tap **⚙️ Settings Gear** on Profile Screen.
* **Demo Steps:**
  1. **Dark Mode Switch:** Toggle -> Entire app instantly switches between Light and Dark mode.
  2. **Currency Switcher:** Switch PKR to USD or AED -> All figures recalculate instantly across app.
  3. **Universal Touch Sound:** Tap any UI element -> Custom audio chime plays.
* **Sir's Question:** *"How does multi-currency conversion recalculate figures?"*
* **Answer:** *"Sir, `EventEaseCurrencyHelper.java` maps exchange rates (PKR, USD, AED, SAR). Updating currency recalculates figures in 0ms using `formatAmount()` without app restarts."*

---

## 🏛️ PART 2: COMPLETE 26 SCREENS (ACTIVITIES) DIRECTORY

| # | Activity File | Purpose & Functionality |
|---|---|---|
| 1 | `SplashActivity.java` | App launch screen applying theme, language, and checking login session. |
| 2 | `LoginActivity.java` | User authentication via Password & Fingerprint / Biometric unlock. |
| 3 | `SignUpActivity.java` | New account registration storing credentials in SharedPreferences. |
| 4 | `ForgotPasswordActivity.java` | Password recovery initiating reset flow. |
| 5 | `CheckEmailActivity.java` | Confirmation screen indicating password reset link dispatched. |
| 6 | `MainActivity.java` | Central hub managing 5 Sliding Tabs (`ViewPager2` navigation). |
| 7 | `CreateEventActivity.java` | Form to create events with auto-sync to Firebase (`/events`). |
| 8 | `EditEventActivity.java` | Modifies existing event details, status, and dates. |
| 9 | `AllEventsActivity.java` | Full-screen event list with search and status filters. |
| 10 | `EventDetailsActivity.java` | Main event dashboard with QR Code, Weather, Guests, Budget & Invoice actions. |
| 11 | `AiRecommendedPlansActivity.java` | Renders Top 3 AI plans recommended by TensorFlow Lite model. |
| 12 | `AiPlanDetailsActivity.java` | In-depth AI plan view with Food Menu, Decor Checklist & Adopt Plan action. |
| 13 | `VendorMarketplaceActivity.java` | Photographers, Caterers, DJs & Decorators directory with Call & WhatsApp triggers. |
| 14 | `VenueDetailsActivity.java` | Individual venue details, pricing, capacity, and inquiry features. |
| 15 | `GuestManagementActivity.java` | Guest list manager with RSVP tracking (*Attending / Pending / Declined*). |
| 16 | `BudgetDetailsActivity.java` | Expense tracker calculating total budget, spent amount, and balance. |
| 17 | `EventReceiptActivity.java` | Formal payment invoice screen with PDF Print actions. |
| 18 | `PrintPreviewActivity.java` | Renders A4 vector PDF document page preview. |
| 19 | `PrintSuccessActivity.java` | Print job submission confirmation screen. |
| 20 | `SaveReceiptActivity.java` | Photo proof uploader for physical payment receipts. |
| 21 | `ReceiptSavedActivity.java` | Receipt upload success screen. |
| 22 | `ViewReceiptPhotoActivity.java` | Full-screen image viewer for physical payment receipt attachments. |
| 23 | `MoreCategoriesActivity.java` | Category listing screen opened when tapping "More" on home dashboard. |
| 24 | `SettingsActivity.java` | System settings for Dark Mode, Currency, Languages, Touch Sound & Password. |
| 25 | `ChangePasswordActivity.java` | Secure password update form. |
| 26 | `PrivacyPolicyActivity.java` | Privacy policy and data protection documentation. |

---

## 🛠️ PART 3: CORE UTILITIES & HELPER CLASSES

### 1. `EventEaseBaseActivity.java`
* Base activity for all 26 screens. Overrides `dispatchTouchEvent()` to guarantee 100% universal audio touch feedback across all buttons, chips, tabs, and cards.

### 2. `EventEaseAiRepository.java` & `EventEaseAiModelHelper.java`
* Manages `eventease_model.tflite` machine learning inference. Encodes inputs into 12-element One-Hot vectors, runs softmax prediction in < 15ms, and engages rule-based heuristic engine if model fails.

### 3. `QrCodeHelper.java`
* Native 2D QR Code generator drawing high-resolution 512x512 barcode E-Pass bitmaps using Android `Canvas` and `Paint`.

### 4. `ReceiptPdfHelper.java`
* Uses `android.graphics.pdf.PdfDocument` to render vector A4 PDF invoices and interfaces with system `PrintManager`.

### 5. `EventEaseCurrencyHelper.java`
* App-wide currency conversion manager supporting PKR (1.0), USD (1/278), AED (1/75.5), SAR (1/74.0) with 0ms UI re-formatting.

### 6. `EventEaseLanguageHelper.java`
* 7-Language localization engine (Urdu, English, Arabic, Spanish, French, German, Chinese).

### 7. `FirebaseEventsHelper.java`
* Realtime Database synchronization helper (`https://eventease-7c5ef-default-rtdb.firebaseio.com/`) managing cloud event nodes.

---

## ❓ PART 4: TOP 10 VIVA QUESTIONS & ANSWERS FOR INSTRUCTOR

1. **Q: What is the Architecture Pattern of EventEase?**
   * **Ans:** *"Sir, EventEase uses **MVVM / Repository Pattern** with a Hybrid Offline-First architecture combining local `SharedPreferences` cache and `Firebase Realtime Database` cloud synchronization."*

2. **Q: How does the TensorFlow Lite AI Model work?**
   * **Ans:** *"Sir, inputs are encoded into a 12-element One-Hot vector (6 Categories, 4 Themes, 2 Venues). TFLite Interpreter evaluates softmax probabilities locally on-device in < 15ms to predict the top 3 customized event plans."*

3. **Q: Does the application function offline without Internet?**
   * **Ans:** *"Yes Sir! It is 100% Offline-First. Data is cached locally on disk and background threads automatically sync with Firebase once internet becomes available."*

4. **Q: Why was FileProvider implemented for PDF sharing?**
   * **Ans:** *"Sir, Android 10+ security policies prohibit sharing raw `file://` URIs. We declared `androidx.core.content.FileProvider` in `AndroidManifest.xml` to generate secure, temporary `content://` URIs."*

5. **Q: How is universal touch audio feedback implemented?**
   * **Ans:** *"Sir, all activities extend `EventEaseBaseActivity.java`, which overrides `dispatchTouchEvent()` to trigger `SoundEffectsHelper.playTouchSound()` on every touch event."*

---

*Generated for EventEase Project Presentation — Developed by Maria Saleem*
