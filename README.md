# ReceiptEase

An Android expense tracker that records your spending from receipts, so you don't have to type in each purchase. Pick a receipt image from your gallery, and ReceiptEase extracts the text on the device with Google ML Kit, separates the items from the summary, and saves it to your expense history.

## Features

- **Scan receipts:** choose an image from the gallery and extract its text
- **On-device recognition:** text recognition uses ML Kit's bundled model, so there is no server to set up
- **Item and summary split:** lines are sorted into purchased items and a closing summary
- **Expense history:** each receipt is saved with the date and time it was scanned and listed in the Receipts tab

## How it works

```
Gallery image → ML Kit text recognition → Line parsing → Room database → Receipts list
```

1. `ScanFragment` opens the gallery and loads the selected image as a bitmap.
2. ML Kit returns the recognized text.
3. The text is cleaned and split by position: the last three lines become the summary, and the earlier lines become the items.
4. The date, items and summary are saved as a `ReceiptEntity`.
5. `ReceiptsFragment` loads the saved receipts into a `RecyclerView`.

## Tech stack

| Area | Technology |
| --- | --- |
| Language | Java 11 |
| UI | Fragments, XML layouts, Material 3 |
| Text recognition | ML Kit Text Recognition 16.0.1 |
| Storage | Room 2.7.2 |
| Build | Gradle 8.11.1 (Kotlin DSL), Android Gradle Plugin 8.10.1 |
| Android versions | Min SDK 24 (Android 7.0), target SDK 35 (Android 15) |

## Getting started

### Requirements

- A version of Android Studio that supports Android Gradle Plugin 8.10
- JDK 17 or later
- Android SDK 35
- A device or emulator running Android 7.0 or later

### Run the app

```bash
git clone https://github.com/DishaSrinivasa/alphawaves.git
```

Open the `alphawaves` folder in Android Studio, let Gradle sync, then select a device and press **Run**.

To build and install from the command line, with the Android SDK configured and a device connected:

```bash
cd alphawaves
./gradlew installDebug
```

On Windows, use `gradlew.bat installDebug`.

## Usage

1. Open the **Scan** tab and tap **Select Image**.
2. Choose a clear, upright photo of a receipt.
3. Review the extracted text. The scan is saved automatically.
4. Open the **Receipts** tab to look back over your recorded expenses.

## Project structure

```
app/src/main/
├── java/srinivasa/disha/alphawaves/
│   ├── MainActivity.java          # Hosts the bottom navigation
│   ├── HomeFragment.java          # Home tab (placeholder)
│   ├── ScanFragment.java          # Image selection, text recognition, parsing
│   ├── ReceiptsFragment.java      # Saved receipts list
│   ├── ReceiptAdapter.java        # Binds receipts to the list
│   ├── SettingsFragment.java      # Settings tab (placeholder)
│   └── data/
│       ├── ReceiptEntity.java     # Receipt table
│       ├── ReceiptDao.java        # Insert and read queries
│       ├── ReceiptDatabase.java   # Room database
│       └── ItemListConverter.java # List/string converter
└── res/                           # Layouts, menus, icons, themes
```

## Current limitations

- Expenses are stored as receipt text; spending totals, categories and budgets are not yet available.
- Parsing depends on line position, so results vary with receipt layout.
- Images come from the gallery only; there is no in-app camera capture.
- Saved receipts can't yet be edited, deleted or searched.
- The Home and Settings screens are placeholders.
