# Itemz

An Android inventory tracker for small shops and personal stock. Add items quickly, watch quantities, and see analytics.

<!-- Add screenshots here -->

## Features
- **Dashboard** of items with categories, quantities and flags.
- **Smart Paste:** paste an order message and the `OrderParser` extracts the items.
- **Analytics** screen and per-item history.
- **Courier tracking** lookup for parcels through a tracking API (optional).
- Fully local storage with Room.

## Tech
Kotlin, Jetpack Compose (Material 3), Room, Retrofit + Gson, Coil, MVVM with a repository layer. Min SDK 24.

## Install (no coding needed)
Download the latest APK from the **Releases** page of this repository, open it on your Android phone and allow "Install unknown apps" when asked. Only install APKs from sources you trust.

## Build it yourself (for developers)
1. Install [Android Studio](https://developer.android.com/studio) and open this folder.
2. Let Gradle sync, then press **Run** on a device or emulator.
3. Or from a terminal: `./gradlew assembleDebug` (APK ends up in `app/build/outputs/apk/debug/`).

### Optional: courier tracking
Get an API key from [trackcourier.io](https://trackcourier.io), copy `local.properties.example` to `local.properties` and set `TRACKING_API_KEY`. Without it the app works and tracking is simply unavailable.

## About
Built by **Ansh**, founder of [Ansh Infotech](https://anshinfotech.odoo.com), a laptop and PC repair shop in Ghaziabad. I design the product, test it on real devices and make the decisions; AI coding tools help me write the code.

<!-- CHECK: draft text, edit so it is true for you -->
## Why I built it
I run a repair shop and keep parts and parcels on the move. A spreadsheet was too slow on a phone.

## Disclaimer
This project is provided "as is", without warranty of any kind. It is made by an individual for learning and personal use. If anything goes wrong, including bugs, data loss, device or account problems, or misuse, the author is not responsible. Use it at your own risk and keep backups of anything important.
