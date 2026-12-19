# FuelMaster — Petrol Station Management App

**Course:** CS02310 — Mobile Application Development  
**Institution:** The University of Lahore  
**Developers:** Dawood Razzaq (SAP ID: `70147376`), Huzaifa Mushtaq (SAP ID: `70147403`), M. Awais (SAP ID: `70146288`)  
**Business Context:** Dawood Filling Station, Warburton, Pakistan

FuelMaster is a native Android application built in Java and XML for managing daily fuel sales, live fuel rates, staff attendance, and station announcements with role-based access for **Owner**, **Manager**, and **Employee** accounts.

## Key Features

- **Role-Based Authentication & Protected Sign Up**
    - Firebase Authentication with persistent login sessions and **Remember Email** preference via `PrefsManager`.
    - Role-gated registration using station access codes (`MGR-2026` for Manager, `OWN-2026` for Owner), while Employee registration requires no code.
    - Owner-only access code management in **Profile & Settings**.
- **Home Dashboard & Live Fuel Rates**
    - Real-time daily KPIs (**Whole-Day Sale**, **Liters Sold Today**, and **Fuel Type Breakdown**) keyed by today's date (`YYYY-MM-DD`).
    - Live fuel rate display and editing for **Petrol RON-92** and **High-Speed Diesel** (Owner/Manager only).
    - Role-aware quick actions (`View Attendance` for Owner/Manager, `Mark Attendance` for Employee).
- **Fuel Sales CRUD & Historical Rate Snapshotting**
    - Create, read, update, delete, search, and filter records by fuel type (**All**, **Petrol**, **Diesel**) with status badges (**Pending**, **Approved**, **Completed**).
    - Live `TextWatcher` calculation of total amount as liters are entered; rate and total fields are read-only.
    - Historical rate snapshot: updating fuel rates only affects new records and never mutates totals of past sales.
    - Compact Card View toggle in Profile settings.
- **Attendance Tracking & Station Notices (Realtime Database)**
    - Employee one-tap **Check In Now** with automatic **On Time** / **Late** classification (8:00 AM cutoff), disabled repeat check-in state, and personal attendance history.
    - Owner/Manager dashboard with live KPI balance (`Total Staff = On Time + Late + Absent`), filter chips, and **Mark Absent** confirmation workflow.
    - Dedicated **Notices** module separated from attendance logs; Owner/Manager can post and delete announcements, while Employees have read-only access.

## Role Permissions

| Feature | Owner | Manager | Employee |
| :--- | :---: | :---: | :---: |
| View Home KPIs & Fuel Rates | Yes | Yes | Yes |
| Edit Fuel Rates | Yes | Yes | No |
| Add Fuel Record | Yes | Yes | Yes |
| Edit / Delete Others' Records | Yes | Yes | No |
| Employee Check-In & History | No | No | Yes |
| View Staff Attendance & Mark Absent | Yes | Yes | No |
| Post / Delete Station Notices | Yes | Yes | No |
| Manage Station Access Codes | Yes | No | No |

## Tech Stack & Architecture

- **Language & UI:** Native Android, Java, XML Layouts, `findViewById()`, Material Components (forced Light theme), Glide
- **Package & SDK:** `com.uol.fuelmaster` (`minSdk 24`)
- **Backend & Storage:**
    - **Firebase Authentication** — Email/password login and signup
    - **Cloud Firestore** — User profiles, live fuel rates, fuel sales records, station access codes
    - **Firebase Realtime Database** — Staff attendance check-ins and station notices (authenticated access: `auth != null`)
    - **SharedPreferences (`PrefsManager`)** — Session cache, remember email, compact card preference

## Setup Instructions

1. Clone this repository and open the root folder in **Android Studio**.
2. Create a Firebase project and enable:
    - **Authentication** (Email/Password sign-in method)
    - **Cloud Firestore**
    - **Realtime Database** (with rules set to require `auth != null`)
3. Register an Android app in Firebase Console with package name **`com.uol.fuelmaster`**, download **`google-services.json`**, and place it inside **`app/google-services.json`**.
4. Sync Gradle and run on an emulator or Android device running Android 7.0 (API 24) or higher.
5. Backup copies of the evaluation security rules are stored in `firebase/firestore.rules` and `firebase/database.rules.json` (no secrets included).

## Verification & Fuel Math Audit

| Fuel Type | Liters | Rate / L | Expected Total | Status |
| :--- | :---: | :---: | :---: | :--- |
| Petrol RON-92 | 850 L | Rs. 301 | Rs. 255,850 | Approved |
| High-Speed Diesel | 1,100 L | Rs. 314 | Rs. 345,400 | Approved |
| Petrol RON-92 | 617 L | Rs. 301 | Rs. 185,717 | Pending |
| High-Speed Diesel | 500 L | Rs. 314 | Rs. 157,000 | Completed |
| **Combined Total** | **3,067 L** | — | **Rs. 943,967** | Verified |

## Screenshots

| Splash & Login | Home (Owner) | Records |
| :---: | :---: | :---: |
| ![Login](screenshots/02_login.jpeg) | ![Home Owner](screenshots/04_home_owner.jpeg) | ![Records](screenshots/05_records_list.jpeg) |

| Add / Edit Record | Attendance (Owner) | Notices |
| :---: | :---: | :---: |
| ![Add Record](screenshots/06_add_edit_record.jpeg) | ![Attendance](screenshots/08_attendance_owner.jpeg) | ![Notices](screenshots/09_notices_owner.jpeg) |

| Attendance (Employee) | Profile & Access Codes |
| :---: | :---: |
| ![Employee Attendance](screenshots/12_attendance_employee.jpeg) | ![Profile](screenshots/10_profile_owner.jpeg) |