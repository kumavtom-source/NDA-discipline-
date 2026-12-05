# NDA Discipline Tracker — Native Android Application

- **App Name:** NDA Discipline Tracker
- **Package Name:** `com.ndadiscipline.tracker`
- **Version:** `1.0` (`versionCode = 1`)
- **Platform:** Android 8.0+ (`minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`)
- **Stack:** Kotlin 2.0 · Jetpack Compose (Material 3) · MVVM · Room (with migrations) · DataStore Preferences · Coroutines & Flow · Vico Charts · Native `PdfDocument` & CSV Export · AlarmManager Reminders
- **Mode:** 100% Offline-first · No account/login · No ads · No telemetry

> **Disclaimer:** Independent personal discipline tracking application. Not affiliated with or endorsed by the Indian Army, National Defence Academy, or any official defence institution.

---

## Architecture Overview

- `data/local/`: Room `AppDatabase` (version 2 with explicit `MIGRATION_1_2`), `RuleEntity`, `DailyInspectionEntity` (`UNIQUE(dateEpochDay)`), `InspectionEntryEntity` (snapshot-preserving), `CorrectionHistoryEntity`, DAOs, and `DefaultRulesSeed` (all 34 rules across 4 categories).
- `data/preferences/`: `UserPreferencesRepository` backed by Jetpack DataStore for theme selection, notification schedules, longest streak backup, and anti-tamper clock anchors.
- `domain/util/`: `ScoreCalculator` (`Completed / Applicable × 100`, excluding N/A), `StreakCalculator`, `ClockIntegrityGuard` (prevents artificial streaks via device date rollback/jump detection using `SystemClock.elapsedRealtime()`), and `DateUtils`.
- `domain/export/`: Offline `PdfReportExporter` (native Android `PdfDocument`) and `CsvReportExporter` (RFC-4180) shared via `FileProvider`.
- `notifications/`: `ReminderScheduler`, `ReminderReceiver`, `BootCompletedReceiver`, and `NotificationHelper` for optional Morning, Evening, and Missed-Inspection reminders.
- `ui/`: Jetpack Compose Material 3 screens (`HomeScreen`, `InspectScreen`, `DailyReportScreen`, `CalendarScreen`, `ReportsScreen`, `SettingsScreen`), 5-tab `NdaNavHost`, Vico score graphs, and MVVM `ViewModel`s.

---

## Exact Instructions to Build an Installable `.apk`

### Prerequisites
- **Android Studio Ladybug (2024.2.1) or newer** (includes JDK 17 & Android SDK Manager).
- **Android SDK Platform 35** and **Android SDK Build-Tools 35.0.0** installed via Android Studio SDK Manager.
- Internet connection **once** during Gradle sync to download Maven dependencies (the compiled app runs 100% offline).

---

### Step 1: Open the Project in Android Studio
1. Extract the `android-project` folder to a local directory with no special characters in the path (e.g., `C:\Projects\NDADisciplineTracker` or `~/Projects/NDADisciplineTracker`).
2. Launch **Android Studio**.
3. Click **Open** and select the root `NDADisciplineTracker` (`android-project`) folder containing `settings.gradle.kts`.
4. If prompted to trust the Gradle project, click **Trust Project**.

---

### Step 2: Sync Gradle & Configure JDK 17
1. Verify JDK 17 is selected: **Settings / Preferences → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK → jbr-17 (JetBrains Runtime 17)**.
2. Android Studio automatically starts Gradle Sync using `gradle/wrapper/gradle-wrapper.properties` (Gradle 8.9).
   - If you prefer running from a terminal and `gradlew` has not yet been bootstrapped, open Android Studio's **Terminal** tab and run:
     ```bash
     gradle wrapper --gradle-version 8.9
     ```
   - Alternatively, click **File → Sync Project with Gradle Files**.

---

### Step 3: Resolve Dependencies
1. Wait for Gradle to download dependencies declared in `gradle/libs.versions.toml` from Google Maven (`google()`) and Maven Central (`mavenCentral()`), including Compose BOM, Room + KSP, DataStore, Navigation Compose, and Vico `1.15.0`.
2. If SDK Platform 35 is missing, click the prompt in the Build window (**Install missing platform(s) and sync project**) or install **Android 15.0 (API 35)** under **Tools → SDK Manager**.
3. Confirm the **Build** tool window reports **CONFIGURE SUCCESSFUL**.

---

### Step 4: Build & Test the Application
1. Run unit tests (score formula, N/A exclusion, streak resets) from the Android Studio terminal:
   ```bash
   ./gradlew testDebugUnitTest
   ```
2. Build a debug APK to test on an emulator or physical phone:
   ```bash
   ./gradlew assembleDebug
   ```
   Output: `app/build/outputs/apk/debug/app-debug.apk`
3. Or select an Android emulator / USB-connected phone (Android 8.0+ / API 26+) and click **Run (Shift+F10)**.

---

### Step 5: Generate a Signed Release `.apk`

#### Option A — Using Android Studio GUI (Recommended)
1. In Android Studio, select **Build → Generate Signed App Bundle or APK...**
2. Select **APK** (do **not** select Android App Bundle / `.aab`) and click **Next**.
3. Under **Key store path**, click **Create new...** to create a private `.jks` signing keystore:
   - Choose a secure path (e.g., `nda-release-key.jks`), set a keystore password, key alias (e.g., `nda_key`), key password, and validity (25 years).
   - Keep this keystore file backed up securely—you will need it for future app updates.
4. Click **Next**, select build variant **release**, and click **Create** (or **Finish**).
5. When the build completes, click **locate** in the notification toast. Your genuine signed Android `.apk` is located at:
   ```
   app/release/app-release.apk
   ```

#### Option B — Command Line Signing
1. Generate a keystore once using `keytool` (included with JDK 17):
   ```bash
   keytool -genkeypair -v -keystore nda-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias nda_key
   ```
2. Build the unsigned release APK:
   ```bash
   ./gradlew assembleRelease
   ```
3. Align and sign with Android Build-Tools `zipalign` and `apksigner`:
   ```bash
   zipalign -p -f -v 4 app/build/outputs/apk/release/app-release-unsigned.apk app-release-aligned.apk
   apksigner sign --ks nda-release.jks --ks-key-alias nda_key --out NDA-Discipline-Tracker-v1.0.apk app-release-aligned.apk
   apksigner verify NDA-Discipline-Tracker-v1.0.apk
   ```

---

### Step 6: Install the `.apk` on an Android Phone

#### Method A — Direct File Transfer (No PC Tools Required)
1. Copy `app-release.apk` (or `NDA-Discipline-Tracker-v1.0.apk`) to your Android phone via USB cable or local transfer.
2. Open the phone's **Files** app and tap the `.apk` file.
3. If prompted, tap **Settings → Allow from this source** for your file manager.
4. Tap **Install**, then **Open** to launch **NDA Discipline Tracker**.

#### Method B — Install via USB with ADB
1. On your Android phone, enable **Settings → About Phone → tap Build Number 7 times** to unlock **Developer Options**, then enable **USB Debugging**.
2. Connect the phone to your computer via USB and accept the RSA debugging prompt.
3. Run:
   ```bash
   adb install -r app/release/app-release.apk
   ```
4. Launch **NDA Discipline Tracker** from your Android app drawer.
