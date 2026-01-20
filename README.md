# Turnaplast – Izmeno Vodija (Android App)

This is an Android application developed in **Kotlin** for managing production shift data.
The app is designed for shift supervisors (*izmenovodija*) to record, manage, and export downtime information during production shifts.

---

## 📱 Features

- User login system (Room database)
- Dynamic data entry for:
  - Downtime reasons (*Vzrok zastoja*)
  - Notes (*Opomba*)
  - Time intervals (*Od / Do*)
  - Responsible person (*Podpis*)
- Admin panel for managing spinner values
- Local data storage using **Room**
- Export data to **Excel (.xlsx)** using **Apache POI**
- Uses Android Storage Access Framework (SAF)
- Dynamic UI elements (TextViews, Spinners created at runtime)

---

## 🛠 Technologies Used

- **Kotlin**
- **Android SDK**
- **Room Database**
- **Apache POI** (Excel export)
- **SharedPreferences**
- **Material Design**
- **Storage Access Framework (SAF)**

---

## 📂 Project Structure

- `MainActivity` – Main data entry screen
- `AdminActivity` – Admin management of spinner values
- `UsersActivity` – User management (Room database)
- `UserDao` – Database access layer
- Dynamic UI generation (no static table rows)

---

## 🚀 How to Run

1. Open the project in **Android Studio**
2. Sync Gradle
3. Run on an emulator or physical Android device (Android 8+ recommended)

---

## 🎯 Purpose of the Project

This project was created as a **real-world production app** and is presented as part of a **job interview portfolio**.
It demonstrates:
- Clean Kotlin code
- Practical Android architecture
- Database usage
- File handling and Excel export
- Problem-solving in real production scenarios
