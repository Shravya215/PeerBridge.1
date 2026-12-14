# PeerBridge – Peer-to-Peer Resource Sharing App

Mobile Application Development Lab (22CSL54) mini project. Students share notes, books, videos,
lab manuals and question papers, find peer mentors, and book study sessions with alarms.
All six lab programs are built into the app.

## Run it in Android Studio

1. Copy the whole `PeerBridge` folder to the laptop (USB / Drive / zip).
2. Android Studio → **File → Open** → select the `PeerBridge` folder (the one containing `settings.gradle.kts`).
3. Wait for **Gradle Sync** to finish (first time needs internet; it downloads Gradle 8.9 and libraries).
   - If prompted *"Install missing SDK platform 35"* or *"Accept licences"*, click the link and accept.
   - If sync complains about the JDK: **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** → choose *jbr-17* or *jbr-21* (Android Studio's bundled JDK).
4. Start a device:
   - Emulator: **Device Manager → Create Device** (e.g. Pixel 7, API 34) → ▶, or
   - Phone: enable *Developer options → USB debugging* and connect by USB.
5. Select the `app` configuration and press **Run ▶** (Shift+F10).

Command-line alternative (after Android Studio is installed): `./run.sh` on macOS/Linux or
`run.bat` on Windows builds, installs and launches the app on the connected device.

Requirements: Android Studio Ladybug (2024.2) or newer, device/emulator running Android 8.0 (API 26)+.

## Demo flow

1. **Get Started** → Sign Up (try a weak password to show validation) → Sign In.
2. Enter a wrong password twice to show "Login Failed" and then "Failed Login Attempts" with the button disabled
   (restart from Sign Up to continue), or log in correctly to see the **Successful Login** dialog.
3. Home → search, subjects, top peers, recently shared resources.
4. Resources → filter / search / like / request / share; **Share Resource** to add one (stored in SQLite).
5. Find Peers → open a peer → **Send a Request** → Program 6 screen. Turn on *Demo mode* and press
   **INSERT & SET ALARM**; the alarm rings in 10 seconds with the session topic name.
6. **Lab Tools** tab → open each of the six programs.
7. Profile → Visiting card, About & SDGs, Logout.

On Android 13+ allow the notification permission when asked so the alarm notification appears.

## Lab programs inside the app

| # | Program (syllabus) | In PeerBridge | Source |
|---|---|---|---|
| 1 | Dream Job Visiting Card | Profile → *My Peer Visiting Card* | `labs/VisitingCardActivity.java` |
| 2 | Simple Calculator (+ − × ÷) | Lab Tools → *Study Calculator* | `labs/CalculatorActivity.java` |
| 3 | Wallpaper changes every 30 s | Lab Tools → *Motivation Wallpapers* | `labs/WallpaperActivity.java`, `WallpaperGenerator.java` |
| 4 | Counter with START / STOP | Lab Tools → *Focus Counter* | `labs/CounterActivity.java` |
| 5 | Sign-up / Login with password rules, 2 attempts, Bundle | App entry flow | `auth/SignupActivity.java`, `LoginActivity.java`, `PasswordValidator.java` |
| 6 | SQLite insert + alarm by date and time of day | *Request a Session* (Medicine name → Session topic) | `labs/SessionReminderActivity.java`, `AlarmScheduler.java`, `AlarmReceiver.java`, `AlarmRingActivity.java` |

Program 6 times of day: Morning 9 AM, Afternoon 2 PM, Evening 6 PM, Night 9 PM.

## SDG alignment

- **SDG 4 – Quality Education** (targets 4.3, 4.4): free study material and peer mentoring for every student.
- **SDG 10 – Reduced Inequalities** (target 10.2): students who cannot afford coaching or books get the same resources.
- **SDG 12 – Responsible Consumption** (target 12.5): reusing and re-sharing books and notes reduces waste.

## Architecture

```
com.peerbridge.app
├── auth/        Sign-up, login, password rules            (Program 5)
├── labs/        Visiting card, calculator, wallpaper,
│                counter, session reminder + alarm         (Programs 1–4, 6)
├── data/        DatabaseHelper (SQLite: users, resources, sessions),
│                SessionManager (SharedPreferences), PeerRepository
├── model/       Resource, Session, Peer
├── ui/          Welcome, Main (bottom navigation), Peers, Peer detail,
│   │            Add resource, About & SDGs
│   ├── fragments/  Home, Resources, Sessions, Lab Tools, Profile
│   └── adapters/   RecyclerView adapters
└── util/        UI helpers
```

Tech: Java 17, Android SDK 35 (min 26), Material Design 3, SQLite, AlarmManager, WallpaperManager,
notifications. Passwords are stored as SHA-256 hashes.
