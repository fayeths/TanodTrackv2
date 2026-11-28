# TanodTrack

**A BLE Beacon Check-In Mobile App for Verifying Barangay Tanod Patrol Rounds**

TanodTrack is a mobile application that records and verifies barangay tanod patrol rounds. Small Bluetooth Low Energy (BLE) beacons are placed at fixed checkpoints in the barangay. When a tanod arrives, the app detects the beacon and automatically logs the checkpoint, date, and time. Barangay officials can then review patrol records instead of relying on paper logbooks.

> Final project for **CS 312: Mobile Computing** (Group 9, CS 3101), Computer Science Department, 1st Semester AY 2026-2027.

---

## The Problem

Barangay tanods in Batangas City record their patrols on paper logbooks or by verbal report. These records depend on the tanod's honesty, carry no reliable timestamps, and are easy to falsify or fill in afterward. Officials cannot confirm whether a patrol was completed or which checkpoints were skipped, which weakens accountability and the barangay's ability to maintain peace and order.

## How It Works

1. A BLE beacon at each checkpoint broadcasts its unique ID every second.
2. When a patrolling tanod comes within range (about 5-10 meters), the phone detects the signal and logs the check-in with a timestamp.
3. With no internet, the check-in is saved in local storage on the phone (offline caching).
4. Once Wi-Fi or 4G/LTE is available, the app uploads the cached records to Firebase over HTTPS, making them visible to barangay officials.

## Features

- Automatic BLE check-in at checkpoints (checkpoint ID, date, and time)
- RSSI filtering to reject signals from distant beacons
- Offline-first logging with automatic sync when connectivity returns
- Patrol schedules and route assignment
- Patrol history
- Missed-checkpoint alerts and summary reports
- Official mode inside the same app
- Secure login with Firebase Authentication and HTTPS uploads

## Objectives

- Detect checkpoint beacons and log the check-in within 5 seconds in at least 90% of test trials
- Store check-ins on the phone while offline and upload them after the connection returns
- Generate a patrol history and a missed-checkpoint report for officials after each patrol

## Tech Stack

| Layer | Technology |
|---|---|
| Mobile client / UI | Kotlin, Jetpack Compose (Android Studio) |
| Proximity detection | Android BLE scanner API with RSSI filtering |
| Offline storage and sync | Cloud Firestore offline persistence |
| Backend and cloud database | Firebase Authentication, Cloud Firestore |
| Beacon (demo) | Second Android phone advertising BLE (`BluetoothLeAdvertiser`) |

## Architecture

TanodTrack uses a client-server architecture with delay-tolerant edge nodes:

1. **Physical checkpoints:** stationary BLE beacons mounted on posts
2. **Mobile client (tanod):** the Android app that detects beacons, stores check-ins, and syncs them later
3. **Cloud server and dashboard:** Firebase backend and the barangay hall's view of patrol records

## Scope and Limitations

- Android only, because iOS restricts background BLE scanning
- Requires a phone with Bluetooth 4.0 or higher
- For the demo, beacons are simulated using a second Android phone and tested on a mock patrol route with at least three checkpoints
- Does not include live GPS tracking, CCTV integration, or incident reporting

## Getting Started

> This section will be updated as the prototype develops.

**Requirements**
- Android Studio
- An Android phone with Bluetooth 4.0 or higher (a second Android phone to act as a beacon)
- A Firebase project with Authentication and Cloud Firestore enabled

**Setup**
1. Clone the repository:
   ```bash
   git clone https://github.com/fayeths/TanodTrack.git
   ```
2. Open the project in Android Studio.
3. Add your Firebase `google-services.json` file to the `app/` folder.
4. Build and run on an Android device.

## Evaluation Targets

| Metric | Target |
|---|---|
| BLE beacon detection accuracy | At least 90% successful detections |
| Check-in recording accuracy | 100% correct checkpoint, date, and time |
| Offline storage and sync | 100% of offline check-ins synchronized after reconnecting |
| System usability | At least 80% of participants rate the app easy to use |

## Team (Group 9)

| Member | Role |
|---|---|
| Baruel, Anica Kim D. | Backend and Documentation Lead; supports UI |
| Canatuan, Tremonti | BLE lead; support testing |
| Gonzales, Faith C. | UI/UX Lead; supports backend |

## References

- Android Developers. (2026, October 23). *Bluetooth Low Energy*. https://developer.android.com/develop/connectivity/bluetooth/ble/ble-overview
- Arellano, S. V. E., de Mesa, K. R., & Desuasido, L. A. P. (2018). Child detector Android application using Bluetooth Low Energy (BLE) beacon technology. *International Journal of Engineering and Advanced Technology, 8*(2), 7-12.
