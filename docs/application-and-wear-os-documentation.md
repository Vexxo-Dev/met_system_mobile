# M.E.T — Application & Wear OS Documentation

| | |
|---|---|
| **Product** | M.E.T (“Your University Companion”), in-product portal name **UniMate** |
| **Platforms** | Android phone/tablet app + Wear OS companion |
| **Document status** | Current implementation reference |
| **Last updated** | 5 December 2026 |
| **Source of truth** | This document describes the code in `app/` and `wear/`; where the code and this document disagree, the code wins |

---

## Contents

1. [Product overview](#1-product-overview)
2. [Demo login data](#2-demo-login-data)
3. [Build, install and run](#3-build-install-and-run)
4. [Architecture](#4-architecture)
5. [Phone app: authentication](#5-phone-app-authentication)
6. [Phone app: student portal](#6-phone-app-student-portal)
7. [Phone app: instructor and doctor portals](#7-phone-app-instructor-and-doctor-portals)
8. [Demo data reference](#8-demo-data-reference)
9. [Wear OS companion](#9-wear-os-companion)
10. [Design system](#10-design-system)
11. [Permissions and platform integration](#11-permissions-and-platform-integration)
12. [Demo walkthrough](#12-demo-walkthrough)
13. [Known limitations and next steps](#13-known-limitations-and-next-steps)
14. [Project file map](#14-project-file-map)

---

## 1. Product overview

M.E.T is a local, backend-free Android demo of a university portal. It presents two distinct experiences from a single sign-in screen:

- **Student portal** — dashboard, weekly schedule, academic services, learning centre, course materials, grades, attendance, fees, electronic exams and a live lecture classroom.
- **Staff portal** — an instructor dashboard and a doctor dashboard, focused on attendance capture (including QR scanning), course services, schedule and performance.

The UI is built entirely with Jetpack Compose. All content is static demo data held in Kotlin and `strings.xml`; nothing is fetched from a server. The only persisted values are the demo role chosen at sign-up and the list of student IDs scanned by an instructor.

A **Wear OS companion** shows the signed-in student’s ID QR code on the wrist and an attendance receipt area. It receives its data from the phone over the Wearable Data Layer.

**What it is not:** a production student information system, an authentication system, or a payment/exam-proctoring platform. Buttons that would normally call a backend show “Coming soon”, “This … action is not available yet”, or a snackbar.

### Roles

| Role | Portal | Default landing route |
|---|---|---|
| Student | UniMate student portal | `home` |
| Instructor | Staff portal (Arabic, RTL) | `instructor` |
| Doctor | Staff portal (Arabic, RTL) | `doctor` |
| Admin | No dedicated portal — uses the student portal | `home` |

---

## 2. Demo login data

Authentication is deliberately local. **No password is validated** beyond a minimum length; the identifier decides the role.

### 2.1 Ready-to-use accounts

| Role | Identifier | Password | Result |
|---|---|---|---|
| **Student** | `20210489` | `MetDemo123` (any 6+ characters) | Student Home: Youssef Ahmed, GPA 3.78, attendance 94% |
| **Student** | any other ID or email, e.g. `STU-1001` | any 6+ characters | Student Home (default role for unknown identifiers) |
| **Teaching Assistant** | `INS-2048` (case-insensitive) | any 6+ characters | Teaching assistant dashboard: شروق مصطفى تويج |
| **Doctor** | `DOC-1094` (case-insensitive) | any 6+ characters | Doctor dashboard: أ.د. عمرو خالد |
| **Admin** | any ID, **registered through Sign Up with the Admin role** | any 6+ characters | Student Home (Admin has no separate portal) |

> `MetDemo123` is only an example. The Login button enables whenever the identifier is non-blank and the password is at least 6 characters. There is no credential store to compare against.

### 2.2 How the role is resolved

`DemoAccountRoleStore.roleFor(identifier)` resolves in this order:

1. **Saved role** — a role stored on this device by Sign Up, keyed by the lowercased ID and by the lowercased email (`met_demo_accounts` SharedPreferences).
2. **Demo ID** — `INS-2048` → Instructor, `DOC-1094` → Doctor (upper-cased comparison).
3. **Fallback** — anything else → Student.

Sign Up stores `role:<id>` and `role:<email>` for the selected role, so a newly registered instructor/doctor/admin account can be signed into later using either the ID or the email. It also navigates straight to the matching portal after registration.

### 2.3 Adding a demo account by hand

1. On the login screen tap **Sign Up**.
2. Choose one of **Student / Teaching Assistant / Doctor / Admin**.
3. Fill in full name, ID, a valid-looking email, and a password of 6+ characters.
4. Submit. The role is saved to the device, and the matching portal opens.

### 2.4 Resetting demo data

- **Roles and scanned attendance:** Android Settings → Apps → M.E.T → Storage → **Clear storage**. This removes saved demo roles and the instructor’s scanned-ID list.
- **Wear data:** uninstalling either app, or sending a delete for the data items, clears the watch. Opening the student dashboard re-publishes the profile.
- Static portal content (grades, fees, courses, news) always resets with the app because it is compiled in.

---

## 3. Build, install and run

### 3.1 Requirements

| Item | Version / value |
|---|---|
| Gradle wrapper | 9.6.0 |
| Android Gradle Plugin | 9.4.1 |
| Kotlin | 2.2.10 |
| Compose BOM | 2026.09.00 |
| Wear Compose | 1.7.1 |
| Java source/target compatibility | 11 (CI uses JDK 25) |
| `compileSdk` / `targetSdk` | 37 (both modules) |
| `minSdk` | 24 (app), 30 (wear) |
| App ID | `com.met.mainsystem` (both modules) |
| Versions | `1.0` / versionCode `1` |
| Tooling | Android Studio, Git Bash or any shell |

### 3.2 Build commands

```bash
./gradlew :app:assembleDebug      # phone APK
./gradlew :wear:assembleDebug     # Wear OS APK
./gradlew testDebugUnitTest       # unit tests (also what CI runs)
```

Artifacts:

- `app/build/outputs/apk/debug/app-debug.apk`
- `wear/build/outputs/apk/debug/wear-debug.apk`

Install:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb -s <wear-device-serial> install -r wear/build/outputs/apk/debug/wear-debug.apk
```

### 3.3 CI

`.github/workflows/android-build.yml` runs on every push, on pull requests to `main`, and on manual dispatch. It sets up JDK 25 and Gradle with caching, runs `testDebugUnitTest`, builds the debug APK, renames it with the branch and short SHA, uploads it as `MET-debug-apk`, and attaches it to a GitHub Release for `v*` tags.

The workflow currently builds **only the app module** — the Wear OS APK is not produced by CI.

### 3.4 Running the Wear OS demo

1. Start a **Wear OS emulator with Google Play services** (the Data Layer and the code scanner both need Play services).
2. Install `wear-debug.apk` on the watch (or use the Wear OS pairing flow from a phone emulator).
3. Install and open the phone app. Sign in as a student and open the dashboard at least once.
4. The watch shows the connection state until the phone publishes `/student/profile`; then it renders the name, QR and student ID.

Both modules use the same application ID, and the wear manifest declares `com.google.android.wearable.standalone=false`, so this is an **embedded** companion, not a standalone watch app.

---

## 4. Architecture

### 4.1 Modules

| Module | Namespace | Responsibility |
|---|---|---|
| `:app` | `com.met.mainsystem` | Login, sign-up, student portal, staff portal, QR generation, Wear data publishing, notifications |
| `:wear` | `com.met.mainsystem.wear` | Watch UI, Data Layer listener, student QR rendering, attendance receipt display |

### 4.2 UI approach

- **100% Jetpack Compose**, Material 3, light theme only.
- **No Navigation component.** `UniMatePortal` keeps the current route in `rememberSaveable` and renders a `when` branch over route strings. Feature activities are thin wrappers that open that shell at a fixed route.
- **No ViewModel / repository / DI.** Screen state lives in `rememberSaveable`; demo content comes from `strings.xml` and local lists.
- **Portal activities:** most screens have a public `Activity` (e.g. `WeeklyScheduleActivity`, `FeePaymentActivity`) that extends `PortalComposeActivity` and sets `portalStartRoute`. They are all `exported=false`, so the real entry points are the shell routes and the login/dashboard flow.
- **Persistence:** only `met_demo_accounts` (roles) and `local_qr_attendance` (`cs301_student_ids`), both `SharedPreferences`.
- **QR:** ZXing (`com.google.zxing:core:3.5.4`) generates the phone and watch QR bitmaps. Scanning uses Google Code Scanner (`play-services-code-scanner`), which runs in Google Play services rather than in-app CameraX.

### 4.3 Navigation model

```
LoginActivity (launcher)
├── SignUpActivity ──► saves role ──► DashboardActivity (role landing route)
└── DashboardActivity (EXTRA_START_DESTINATION)
    └── UniMatePortal(startDestination)
        ├── student shell: bottom bar [Home, Schedule, Services, Learning, Account]
        └── staff shell:   bottom bar [Dashboard, Services]  (Arabic labels, RTL)
```

`DashboardActivity` also:

- publishes the Wear profile when the landing route is **not** `instructor` or `doctor`;
- requests `POST_NOTIFICATIONS` on Android 13+ for student/admin accounts.

### 4.4 Phone route table

| Route | Composable | Entered from |
|---|---|---|
| `home` | `HomePage` | student bottom nav |
| `schedule` | `SchedulePage` | student nav / dashboard cards |
| `services` | `UniversityServicesScreen` | student nav |
| `learning` | `LearningCenterScreen` | student nav |
| `account` | `AccountPage` | student nav |
| `lectures` | `LecturesSectionsScreen` | home/services/learning |
| `grades` | `GradesScreen` | home/services |
| `attendance` | `AttendanceScreen` | home/services |
| `exams` | `ExamsScreen` | home/services/learning |
| `fees` | `FeesScreen` | services |
| `library` | `LibraryScreen` | services/learning |
| `active_exam` | `ActiveExamScreen` | exams/learning |
| `reader` | `ReaderScreen` | lectures/library/learning/exams |
| `live_lecture` | `LiveLectureScreen` | learning |
| `instructor` | `InstructorDashboardScreen` | instructor landing |
| `doctor` | `DoctorDashboardScreen` | doctor landing |
| `instructor_services` / `doctor_services` | `StaffServicesScreen` | staff bottom nav |
| `faculty` | `InstructorDashboardScreen` | legacy alias, not reachable from the UI |

---

## 5. Phone app: authentication

### 5.1 Login screen

- Brand header with campus image, M.E.T logo and tagline.
- Fields: **“Student or Staff ID or Email”** and **Password** (show/hide toggle).
- **Remember Me** checkbox — visual state only; nothing is persisted.
- **Forgot Password?**, **Google** and **Microsoft** — show a “Coming soon” toast.
- **Login** — validates only that the identifier is non-blank and the password has 6+ characters, then opens `DashboardActivity` with the role’s landing route.
- Inline validation: “This field is required” and “Password must be at least 6 characters”.
- **Sign Up** link at the bottom.

### 5.2 Sign-up screen

- Role selector: Student, Teaching Assistant, Doctor, Admin.
- Full name, role-specific ID label (Student ID / Staff ID / Admin ID), email, password.
- Validation on submit: name non-blank, ID non-blank, email matches the platform pattern, password 6+ characters. Errors appear inline under the field.
- On success the role is saved under the ID and email, and the user is taken directly to that role’s portal.
- Social sign-up buttons show “Coming soon”.

### 5.3 Session behaviour

There is no session, token, logout or account switching. Every login recreates the dashboard with the chosen role. “Sign out” appears as a service entry and reports that it is unavailable.

---

## 6. Phone app: student portal

Bottom navigation (Arabic labels): **الرئيسية** (Home), **الجدول** (Schedule), **الخدمات** (Services), **التعليم** (Learning), **حسابي** (Account).

### 6.1 Home

- Header “UniMate” / “Home” with a notifications icon (“3 unread notifications” snackbar).
- Welcome block for Youssef Ahmed and a Fall Semester 2024 chip.
- **Student identity card** — name, programme (“Computer Science & AI • Year 3”), ID 20210489 • Section 2, and an **ID QR** button. The QR payload is the student ID (`20210489`); the dialog explains “Show this code to identify your student account.”
- **GPA** card (3.78, “Excellent”) and **Attendance** card (94%, “Good”).
- **Midterm Tomorrow** card — 10:00 AM, Data Structures (CS301), Building C • Hall 3B (Seat #142).
- **Academic Services** grid — Weekly Timetable, Midterm Grades, Attendance Tracker, E-Exams Portal.
- **Today’s Schedule** — Operating Systems (CS302), 09:00–11:00 AM, Hall 4A • Lecture 8, “Live Now”.

### 6.2 Schedule

Week 8, “جدول اليوم (الإثنين)”, local time GMT+3. Four sessions:

| Time | Course | Detail |
|---|---|---|
| 08:30–10:00 | Algorithms & Complexities (CS301) | Dr. Amr Khaled, Hall 1 |
| 10:15–11:45 | Computer Networks (IT204) | Dr. Nabila Sherif, room changed to Room 302 |
| 12:15–14:00 | Networks Practical Lab (IT204L) | Eng. Tamer Yassin, Lab 5, laptop required |
| 14:30–16:00 | Technical Writing & Ethics (HU102) | Dr. Hoda Mansour, online (“Join lecture”) |

Tapping any session opens **Lectures & Sections**.

### 6.3 Lectures & Sections

- Faculty header, semester “Fall 2024/25”.
- Filters: All / CS / IT / Math & Sci.
- Five enrolled courses: CS301 Algorithms, CS302 Operating Systems, CS305 Machine Learning, IT204 Computer Networks, HU102 Technical Writing. Each card opens the selected course in the reader. The local slide preview is available for Operating Systems. Other courses show that an offline preview is unavailable.
- Next lecture card: “Lecture 04: Graph Traversal & BFS/DFS”, Sun Oct 27, 08:30, Hall 1C, 1h 45m, Slides PDF 4.2 MB.
- Teaching-assistant card and course archive card: reminder/download actions are placeholders.

### 6.4 Midterm grades

- Term chips: Fall 2024 (data), Spring 2024, Fall 2023 (empty state: term unavailable).
- Metrics: midterm average **18.6 / 20**, projected GPA **3.82**.
- Status: “Official”, top-percentile distribution note.
- Course rows: CS301 **A+**, CS302 **A**, CS305 **A+**, IT204 **B+**, HU102 **A**.
- “Request review” and “Download transcript” are placeholders.

### 6.5 Attendance tracker

- Overall **93.8%**, “Good Academic Standing”, progress bar at 93.8%.
- Totals: **45 attended / 48 sessions**.
- Course rates: CS301 100%, CS302 90%, IT204 87.5%, CS305 88.8%, HU102 100%, with status notes (safe / excused / warning / next session / perfect record).
- History cards: clinic report (accepted), dean’s office (activity delegation).
- “New request” is a placeholder.

### 6.6 Services

- Search field, category chips **All / Academic / Exams / Admin / Community**, programme summary.
- 21 entries, including: study materials → library, lectures → lectures, weekly schedule → schedule, midterm grades → grades, electronic exams → exams, attendance system → attendance, profile → account, fee payment → fees, and community items (mail, activities, news, assignments, website, Facebook group, support, logout).
- Entries without a real destination show “This service is not available yet.”
- Empty search state: “No results”.

### 6.7 Learning centre

- Hero: current term learning centre.
- **Live lecture** card and “Join now” button open the live classroom.
- Recent materials: Algorithms (library), Database (reader), Networks (library).
- Quick quiz card opens the active exam.
- Weekly progress “+14%”.

### 6.8 Electronic exams

- The upcoming CS301 midterm shows its schedule and opening status. “Enter Secure Exam Browser” on the live CS302 card opens the Operating Systems quiz.
- History: Software Architecture Quiz 2 — SE401, **19 / 20**; Relational Database Lab Test — DB201, **17 / 20**; Discrete Mathematics Quiz 1 — MA102, **10 / 10**. All “verified”.
- A solved past exam opens the reader.

### 6.9 Active exam (CS302 • Midterm Quiz 3)

- 25-question MCQ session with a **28:42** countdown that ticks down each second and opens the submit dialog at zero.
- Proctoring notice: switching apps flags a violation (visual copy only).
- Question navigator (answered = blue, flagged = amber, current = navy); Q14 is the fully rendered sample (Belady’s anomaly, options A–D). Other questions show “This question is not included in the local preview.”
- Mark/remove review flag, clear selection, previous/next, scratchpad dialog, submit confirmation with answered/flagged counts.
- Submitting shows “Exam submitted.” and disables the submit button. Nothing is sent anywhere; leaving the screen resets the session.

### 6.10 Slide/PDF reader

- “Lecture 07: Virtual Memory” has two local preview slides with a page number and completion percentage.
- Tools: Pan, Pen, Highlight, Add Note, Text, Erase.
- Chapter/slide content, diagram placeholder, positive note and caution note.
- Page navigation, in-slide search (placeholder message), voice-note play/pause toggle (no audio playback), personal note saved in the screen state only.
- Export PDF and search actions report that they are unavailable.

### 6.11 Live lecture classroom

- Simulated “LIVE” class for CS301 Advanced Algorithms with Prof. Amr Khaled, 84 enrolled.
- Screen-share panel and four controls: mic, camera, raise hand, speaker.
- Live poll with three options (correct answer marked in the copy).
- Tabs: Chat 34, Q&A 5, People 84. Sending a message appends a local “You • …” line and shows “Message sent.”
- Leaving asks for confirmation and returns to the Learning tab.

### 6.12 Fees

- Remaining balance **6,000 EGP**, paid **12,500 EGP (54%)** of **23,000 EGP**, due in 8 days (Nov 15, 2024).
- Installments: 12,500 (paid Oct 02), 6,000 (active, due badge “Nov 15, 2024 · 8 days left”), 4,500 (exam clearance).
- Payment channels rendered: Fawry university service code **9840212** (tapping the displayed code copies it to the clipboard) and Cards (Visa/MC) with the Meeza subtitle. Kiosk and bank-deposit strings exist but are not shown on this screen.
- Support, cart and payment actions are placeholders.

### 6.13 Course materials library

- Search across material title/detail, semester and type filters: All / Lecture Slides / Lab Sheets / Past Exams.
- Required reading shelf: *Operating System Concepts* (Silberschatz, 10th ed.), *Introduction to Algorithms* (CLRS).
- Materials: Lecture 07 virtual memory (PDF 8.4 MB), Lab 05 kernel threading (ZIP), midterm revision guide (PDF), Spring 2023 solved midterm (PDF). Each opens the corresponding material. The virtual memory lecture has a local slide preview.
- Offline storage: 142 MB cached of 2 GB; batch archive action is unavailable.
- Empty state: “No materials found”.

### 6.14 Account

- Identity card and two inert rows (name/student ID, grades/programme).
- No settings, logout, or profile editing.

---

## 7. Phone app: instructor and doctor portals

### 7.1 Shared shell

- Arabic, **RTL** composition (`LocalLayoutDirection = Rtl`) and Arabic bottom navigation: **لوحة التحكم** (Dashboard) and **الخدمات** (Services).
- Top bar: menu (drawer), M.E.T mark, portal title, notifications (unavailable message).
- Drawer: profile header, portal-specific items, account row.
- The dashboard, drawer, and Services tab open the corresponding staff screens. Attendance has a dedicated view of the roster and scanner. Leaving a service returns to its originating tab.

### 7.2 Instructor dashboard (`INS-2048`)

- Profile: شروق مصطفى تويج, “معيدة • كلية الحاسبات والذكاء الاصطناعي”, INS-2048, “متاح الآن”.
- Metrics: 4 courses, 342 students, 6 lectures, 94% performance.
- **Attendance card** — CS301 • Data Structures, مدرج 1ج, 10:00–12:00, Sunday 22 November 2026. Five students listed, initial state present/present/present/absent/absent.
  - **Scan student QR** opens Google Code Scanner. Values must match `[A-Za-z0-9_-]{4,32}`; valid new IDs are stored locally, duplicates and invalid codes show dedicated messages. The scanner itself must be available in Google Play services.
  - Scanned IDs appear under “الحضور المسجل بالمسح”.
  - **Save attendance** shows a snackbar with the present/total count; nothing is written to a backend.
- Services: attendance, teaching schedule, electronic exams, lectures, tasks, materials, invigilation, and graduation projects. Review, preparation, registration, and follow-up flags are saved on the device.
- Daily schedule card (CS402, Hall 204, 01:00–03:00 PM), performance 94%, and a news card about midterm invigilation registration.

### 7.3 Doctor dashboard (`DOC-1094`)

- Profile: أ.د. عمرو خالد, “أستاذ دكتور • كلية الحاسبات والذكاء الاصطناعي”, DOC-1094.
- Metrics: 3 courses, 4 lectures, 93.6% performance.
- Same attendance card and scanner behaviour.
- Six services: student attendance, lecture management, exams, schedule, live lecture, and grade review. Live lecture opens the classroom from the dashboard, Services tab, or drawer.

### 7.4 Staff services tab

Lists the same service cards for the current staff role. Cards without a mapped destination report “هذه الخدمة غير متاحة حاليًا. اختر خدمة أخرى.”

---

## 8. Demo data reference

All values are compiled into `strings.xml` / Kotlin lists and are identical for every account.

### Student profile

| Field | Value |
|---|---|
| Name | Youssef Ahmed |
| Student ID | `20210489` |
| Programme | Computer Science & AI • Year 3 |
| Section | 2 |
| Semester | Fall Semester 2024 |
| GPA | 3.78 (“Excellent”) |
| Attendance | 94% (“Good”) |

### Courses and grades

| Code | Course | Grade | Attendance |
|---|---|---|---|
| CS301 | Algorithms & Complexities | A+ | 100% |
| CS302 | Operating Systems | A | 90.0% |
| CS305 | Machine Learning | A+ | 88.8% |
| IT204 | Computer Networks | B+ | 87.5% |
| HU102 | Technical Writing & Ethics | A | 100% |

### Staff profiles

| Role | Name | ID | Courses | Students | Lectures | Performance |
|---|---|---|---|---|---|---|
| Teaching Assistant | شروق مصطفى تويج | INS-2048 | 4 | 342 | 6 | 94% |
| Doctor | أ.د. عمرو خالد | DOC-1094 | 3 | — | 4 | 93.6% |

### Fees

Remaining 6,000 EGP; paid 12,500 of 23,000 EGP (54%); installment dates Oct 02 2024 (paid), Nov 15 2024 (due), Dec 20 2024/Jan 05 2025 (upcoming).

### Exam

CS302 Midterm Quiz 3, 25 MCQs, 2.0 marks shown for the sample question, 28:42 remaining at open, proctored. Sample question: which page-replacement algorithm suffers Belady’s anomaly → **FIFO**.

---

## 9. Wear OS companion

### 9.1 Manifest and packaging

| Item | Value |
|---|---|
| App label | M.E.T Student ID |
| Application ID | `com.met.mainsystem` |
| Required feature | `android.hardware.type.watch` |
| Embedded | `com.google.android.wearable.standalone = false` |
| Library | `com.google.android.wearable` (optional) |
| Launcher categories | `android.intent.category.LAUNCHER`, `com.google.android.wearable.app` |
| Min SDK | 30 |

The watch app has no sign-in and no standalone data. It is a companion display for the phone.

### 9.2 UI states

| State | Trigger | What the user sees |
|---|---|---|
| **Connect your phone** | No `/student/profile` item, or QR generation failed | “Connect your phone” + “Open M.E.T on your Android phone to sync your student ID and QR.” |
| **Student ID** | Profile received, QR encoded | Student name, “Student ID” label, white QR card, student ID |
| **Attendance — empty** | No receipt, or receipt belongs to a different student | “Attendance” + “No new attendance record yet.” |
| **Attendance — confirmed** | Receipt for this student, newer than any shown | “Attendance recorded”, course name, local time |

The QR is generated at 360×360 px with ZXing (margin 4) and displayed at 58% of screen width, clamped to 112–172 dp. The brand “M.E.T” is orange (`#FF9800`); supporting text uses `#B9C5D8`; the confirmation uses `#84D7A1`.

### 9.3 Data Layer contract

The phone (`app/.../wear/StudentWearSync.kt`) and watch (`wear/.../MainActivity.kt`) agree on these paths and keys:

| Path | Key | Type | Written by | Meaning |
|---|---|---|---|---|
| `/student/profile` | `student_id` | string | phone | Student ID (also the QR payload) |
| `/student/profile` | `student_name` | string | phone | Display name |
| `/student/profile` | `qr_payload` | string | phone | QR payload; currently equal to `student_id` |
| `/attendance/latest` | `student_id` | string | phone | Student the receipt belongs to |
| `/attendance/latest` | `course` | string | phone | Course name |
| `/attendance/latest` | `recorded_at` | long | phone | Epoch milliseconds |

Rules:

- The phone uses `PutDataMapRequest(...).asPutDataRequest().setUrgent()` and logs success/failure. Data Layer failures are caught and logged, not surfaced to the user.
- The watch registers a `DataClient.OnDataChangedListener` on start, removes it on stop, and reads all existing items with `getDataItems()` on start.
- A profile item is accepted only when both `student_id` and `qr_payload` are non-blank.
- An attendance item is accepted only when `student_id` and `course` are non-blank **and** `recorded_at` is newer than the currently displayed receipt.
- `TYPE_DELETED` for either path clears the corresponding state.
- When the phone publishes the profile, it uses the fixed demo values (`dashboard_student_id_value` = `20210489`, `dashboard_student_name` = `Youssef Ahmed`), not the identifier typed at login.
- Publishing happens in `DashboardActivity.onCreate` for any non-staff landing route, so student and admin logins both publish.

### 9.4 Attendance on the wrist — current status

`StudentWearSync.onAttendanceRecorded(context, studentId, courseName)` is implemented: it writes `/attendance/latest` and posts an “Attendance successful / Your attendance was recorded for …” notification (channel `attendance_updates`, runtime notification permission checked on Android 13+).

However, **nothing in the current app calls it**. The instructor QR scan writes to `LocalQrAttendanceStore` only. Consequently, after the initial sync the watch normally shows “No new attendance record yet.” This is the main unwired integration in the project.

To complete the loop, after a successful scan or attendance save the staff flow should call:

```kotlin
StudentWearSync.onAttendanceRecorded(context, studentId, "CS301 • Data Structures")
```

and the phone must have notification permission. A timestamp or an attendance revision should also be added to the profile map if re-publishing unchanged profile data must force a re-sync, because Data Layer de-duplicates identical item data.

### 9.5 Watch behaviour and constraints

- No network, no local database, no sign-in, no settings.
- Only portrait-friendly, single-column `TransformingLazyColumn` content.
- The watch does not request notification permission itself; only the phone posts notifications.
- Data Layer requires Google Play services on both devices and a paired connection; otherwise the app logs “Wear Data Layer is unavailable” and stays in the connect state.

---

## 10. Design system

Two palettes coexist: the **M.E.T** palette used by authentication and legacy drawables, and the **Academic Clarity** palette used by the portal shell and feature screens.

### 10.1 Colour roles

| Token | Value | Usage |
|---|---|---|
| `met_navy` | `#0B2D6B` | Login header, primary buttons, brand |
| `met_royal` | `#1E63D6` | Links, selected states, secondary actions |
| `met_orange` | `#F57C00` | Accents, focus cursor, watch brand |
| `met_background` | `#F5F8FF` | Authentication background |
| `met_field_fill` | `#EEF3FF` | Input fill |
| `met_field_stroke` | `#DCE4F5` | Input border |
| `met_error` | `#D93025` | Validation errors |
| `academic_navy` | `#112D4E` | Portal text and hero surfaces |
| `academic_blue` | `#3F72AF` | Primary actions, icons, progress |
| `academic_canvas` | `#F9F7F7` | Portal background |
| `academic_tonal` | `#DBE2EF` | Chips, table headers, muted surfaces |
| `academic_blue_light` | `#D4E3FF` | Icon backgrounds, selected indicator |
| `academic_muted` | `#64748B` | Secondary text |
| `academic_success` | `#2E7D32` | Positive status |
| `academic_amber` | `#FF9800` | Warnings, midterm accents, flagged questions |
| `academic_outline` | `#C4C6CF` | Outlines |

The portal `MaterialTheme` is a `lightColorScheme(primary = academic_blue, secondary = academic_navy, background = academic_canvas, surface = white)`.

### 10.2 Spacing, shape and type

- `dimens.xml`: 4 / 8 / 12 / 16 / 24 / 32 dp spacing scale; 24 dp screen padding; 28 dp pill radius; 16 dp card radius; 54 dp button height.
- Actual screens mostly use rounded cards of 16–22 dp, circular icon buttons, and 46–62 dp primary buttons.
- Type is written inline in Compose: 30 sp brand, 23 sp screen titles, 20–22 sp hero numbers/headings, 14–16 sp body, 10–12 sp labels and metadata. Staff portal includes 8–10 sp labels.
- Icons are Material Icons Extended plus local drawables (`met_logo.png`, `met_campus.jpg`, QR/attendance icons).

### 10.3 Layout and language

- Student portal: mostly English copy with Arabic navigation labels and Arabic content in schedule, services, grades and attendance.
- Staff portal: Arabic with RTL layout direction; bottom bar has only two destinations.
- Light theme only; no dynamic colour, dark theme, or large-screen layout.

---

## 11. Permissions and platform integration

| Concern | Implementation |
|---|---|
| Notifications | `POST_NOTIFICATIONS` in the app manifest; requested at runtime on Android 13+ for student/admin dashboards; channel `attendance_updates`; icon `ic_attendance_notification` |
| QR generation | ZXing core in both modules |
| QR scanning | Google Code Scanner (`GmsBarcodeScanning`), ML Kit `barcode_ui` dependency metadata in the app manifest; requires Google Play services |
| Wear transport | `play-services-wearable` Data Client on both modules |
| Network | No app network calls, no API keys, no backend |
| Backup | `allowBackup=true` with `backup_rules.xml` / `data_extraction_rules.xml` in the app; disabled on the watch |
| Edge-to-edge | `enableEdgeToEdge()` in every phone activity |
| Exported components | Only `LoginActivity` (launcher) and the watch `MainActivity`; all other activities are internal |

---

## 12. Demo walkthrough

### A. Student (2 minutes)

1. Launch M.E.T → enter `20210489` / `MetDemo123` → **Login**.
2. Home: check the identity card, tap **ID QR** (payload `20210489`), GPA and attendance cards.
3. **الجدول**: review the four Monday sessions; open one → Lectures.
4. Home → **Midterm Grades** → switch terms to see the empty state.
5. **الخدمات** → search “fee”, clear the search, open **Fee Payment**; note the Fawry code and the placeholder payment actions.
6. **التعليم** → Join live lecture → toggle mic/camera/hand, select a poll option, send a chat message, leave.
7. Library → open a PDF → change pages, add a note. Exams → open the active exam → flag Q14, use the scratchpad, submit.
8. Fees → note the 6,000 EGP balance and the Fawry code; Library → search and filter materials.

### B. Instructor (1 minute)

1. Log out conceptually by relaunching the app (there is no logout); sign in with `INS-2048` / `MetDemo123`.
2. The RTL staff dashboard opens with the attendance card.
3. **مسح QR الطالب** → scan a student QR shown on a second device (the paired watch is ideal), or any QR encoding a 4–32 character ID → the ID is added and a success message appears. Scan again to see the duplicate message. A phone cannot scan its own on-screen code.
4. **حفظ واعتماد رصد الغياب** → snackbar reports present/total.
5. Open **الخدمات**, register for a sample invigilation shift, and reopen the service to verify that the registration is saved on the device.

### C. Doctor (30 seconds)

Sign in with `DOC-1094` → doctor dashboard and the six doctor services.

### D. Admin (1 minute)

Sign in screen → **Sign Up** → choose **Admin** → any name, e.g. `ADM-5001`, `admin@met.edu.eg`, password 6+ → submit → student Home opens. Relaunch and sign in with either the ID or the email to confirm the saved role.

### E. Wear OS (1 minute)

1. Pair a Play-services Wear OS emulator with the phone emulator.
2. Install the wear APK, open it → “Connect your phone”.
3. Open the phone student dashboard → the watch shows Youssef Ahmed, the QR and `20210489`.
4. Attendance remains “No new attendance record yet.” because the receipt writer is not called by the UI.

---

## 13. Known limitations and next steps

### Authentication and data

1. **No real authentication.** Any 6+ character password is accepted; roles are decided by identifier and local storage.
2. **No backend or database.** Grades, fees, exams, materials and schedules are static demo strings shared by every account.
3. **Admin has no portal.** The role lands on the student Home.
4. **No session, logout or account management.** “Remember Me” does not persist, and the Account tab is read-only.
5. **Registration is local only** and disappears when app storage is cleared.

### Feature placeholders

6. Social sign-in, password recovery, transcript download, grade review, attendance requests, Fawry/Visa payments, PDF export, audio playback, video streaming, downloads and sharing all show unavailable/coming-soon messages.
7. The exam timer and proctoring warning are client-side only; submitting discards the session.
8. Reader notes, exam scratchpads and live-lecture chat live only in screen state.

### Staff portal

9. The staff portal has Dashboard and Services tabs. The doctor can also open the local classroom with a code preview, chat, a poll, and a local board.
10. Staff services use sample university data. Changes are stored locally by role.
11. Saved attendance and scanned IDs are device-local and do not change any attendance percentage.

### Wear OS

12. **The attendance receipt path is not called from the UI**, so the watch never shows “Attendance recorded” during normal use.
13. The watch shows fixed demo identity data, not the account used to sign in.
14. Profile data items have no timestamp/revision, so identical re-publishes may not re-sync.
15. The watch app requires a paired phone with Play services; it cannot work standalone.

### Engineering

16. No navigation library or back-stack handling: system Back finishes the activity, and in-shell routes do not push history.
17. No ViewModel/state restoration for demo content across process death beyond `rememberSaveable`.
18. Tests are the generated `ExampleUnitTest` and `ExampleInstrumentedTest`; CI builds only the app module and does not build or lint the wear module.
19. Mixed English/Arabic copy and very small staff-portal labels (8–10 sp) are accessibility risks; there is no dark theme, dynamic type check, or screen-reader pass.
20. A Paparazzi plugin is declared in the app module, but there are no screenshot tests.

### Suggested next steps

- Wire `StudentWearSync.onAttendanceRecorded(...)` into the successful QR-scan/save flow, and add a revision/timestamp to the profile item.
- Replace the role store with a real identity provider and a session, then load per-account data.
- Add Navigation Compose (or a typed route state holder) with back-stack support.
- Introduce a repository layer so demo fixtures can be swapped for API data without rewriting screens.
- Give Admin a real portal or remove the role from sign-up.
- Add wear-module CI and screenshot/UI tests for the critical student and staff flows.

---

## 14. Project file map

```
MET/
├── app/
│   ├── build.gradle.kts                     # app config, Compose, ZXing, Wearable, scanner, Paparazzi
│   └── src/main/
│       ├── AndroidManifest.xml              # launcher + all portal activities, permissions
│       ├── java/com/met/mainsystem/
│       │   ├── ui/auth/                     # LoginActivity, SignUpActivity, AuthCompose, DemoAccountRoleStore
│       │   ├── ui/dashboard/                # DashboardActivity, DashboardCompose (shell), PortalFeatureScreens,
│       │   │                                # InstructorDashboardScreen, PortalComposeActivity
│       │   ├── ui/schedule|services|...     # thin route activities
│       │   ├── ui/attendance/               # LocalQrAttendanceStore (scanned IDs)
│       │   └── wear/StudentWearSync.kt      # phone → watch Data Layer publisher + notification
│       └── res/
│           ├── values/                      # strings (demo copy), colors, dimens, themes
│           ├── drawable/                    # wave/background/icon drawables
│           ├── drawable-nodpi/              # met_logo.png, met_campus.jpg
│           └── xml/                         # backup rules
├── wear/
│   ├── build.gradle.kts                     # Wear Compose, ZXing, Wearable
│   └── src/main/
│       ├── AndroidManifest.xml              # watch feature, embedded companion
│       ├── java/com/met/mainsystem/wear/MainActivity.kt
│       └── res/values/strings.xml
├── docs/
│   ├── application-and-wear-os-documentation.md   # this document
│   ├── design-brief.md | design-tokens.md | ux-vocabulary.md | interaction-system.md
│   ├── flow-doc-convention.md
│   ├── codex-vscode-handoff.md
│   └── stitch/uni-mate/                     # 14 design exports (HTML + PNG) for the portal screens
├── .github/workflows/android-build.yml      # JDK 25, tests, debug APK, release on tags
├── gradle/libs.versions.toml                # version catalog
├── settings.gradle.kts                      # includes :app and :wear
└── gradlew / gradle/wrapper/                 # Gradle 9.6.0
```

### Related documents

- `docs/design-brief.md` — product, users, voice, constraints (template still to be completed).
- `docs/design-tokens.md` — token audit (template still to be completed; values in section 10 above are transcribed from `colors.xml` and `dimens.xml`).
- `docs/ux-vocabulary.md` — action/state/surface vocabulary (template still to be completed).
- `docs/interaction-system.md` — validation, loading, destructive-action rules (template still to be completed).
- `docs/flow-doc-convention.md` — the required brainstorm → flow doc → review → spec process.
- `docs/stitch/uni-mate/README.md` — index of the 14 Stitch screen exports.
- `docs/codex-vscode-handoff.md` — migration handoff notes.
