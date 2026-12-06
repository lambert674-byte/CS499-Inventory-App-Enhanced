# CS 499 — Android Inventory App

**Matthew Lambert | Southern New Hampshire University**
Software Design and Engineering enhancement

## Overview

Originally developed for CS 360: Mobile Architecture and Programming, this Java Android application supports account registration and login, SQLite inventory management, and optional low-inventory SMS alerts. The capstone enhancement focuses on authentication security and reliable application behavior.

## Repository structure

- [Original artifact](Original_Artifact/): original CS 360 source and build configuration.
- [Enhanced artifact](Enhanced_Artifact/): capstone source, build configuration, and tests.

## Enhancements

- PBKDF2-HMAC-SHA256 password hashing with a random 16-byte salt, 210,000 iterations, and a 256-bit derived key.
- Timing-resistant password comparison and legacy plaintext password migration after successful login.
- Defensive password and inventory input validation.
- Removal of temporary authentication debug logging.
- Functional verification of inventory CRUD, persistence, and SMS preferences.

## Running the application

1. Install Android Studio and the Android SDK required by the selected project's Gradle configuration (enhanced project: API 36.1; minimum API 26).
2. Open either `Original_Artifact` or `Enhanced_Artifact` as a separate Android Studio project.
3. Allow Gradle synchronization and install any requested SDK components.
4. Run on an Android emulator. Use synthetic account and inventory data.
5. Run the enhanced `PasswordUtilsTest` instrumentation tests using Android Studio or `gradlew.bat connectedDebugAndroidTest` on Windows with an emulator connected.

## Testing and limitations

The milestone narrative reports six passing password utility tests and manual verification of inventory persistence and SMS behavior. These tests were not rerun when preparing this repository package. The original artifact is retained for comparison and uses legacy password storage; it is not intended for production. The SMS destination is a hardcoded emulator test number in the enhanced source. Test SMS only in an isolated emulator; do not send messages to real numbers. Additional automated database migration, inventory, and authentication edge-case tests are recommended for future work.

Local SDK configuration, generated build outputs, IDE caches, and local database files are excluded. Android Studio can regenerate local configuration.
