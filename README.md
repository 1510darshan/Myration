<div align="center">

<img src="app/src/main/ic_launcher-playstore.png" width="120" height="120" alt="MyRation Logo" />

# MyRation

### Smart Ration Shop Management — Offline, Fast & Paper-Free

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)](https://android.com)
[![API Level](https://img.shields.io/badge/Min%20SDK-API%2024-blue?style=flat-square)](https://developer.android.com/about/versions/nougat)
[![Language](https://img.shields.io/badge/Language-Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.java.com)
[![Database](https://img.shields.io/badge/Database-SQLite-003B57?style=flat-square&logo=sqlite&logoColor=white)](https://sqlite.org)
[![Build](https://img.shields.io/badge/Build-Gradle%208.x-02303A?style=flat-square&logo=gradle)](https://gradle.org)
[![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)](#license)

**MyRation** is a fully offline Android application designed for ration shop operators to manage beneficiary registrations, monthly ration stock, and distribution tracking — without any server, internet, or paper records.

[Features](#-features) · [Screenshots](#-app-screens) · [Tech Stack](#-tech-stack) · [Database Schema](#-database-schema) · [Getting Started](#-getting-started) · [Project Structure](#-project-structure) · [Contributing](#-contributing)

</div>

---

## 📖 Overview

Public Distribution System (PDS) ration shops in India manage dozens to hundreds of registered families every month. Tracking who received what, how much stock is available, and generating reports is still largely paper-based in many shops.

**MyRation** digitizes this entire workflow on a single Android device — no internet required, no server costs, no subscription fees. Every record is stored locally using SQLite and can be exported as a PDF report at any time.

### Who Is This For?

| Role | Use Case |
|------|----------|
| 🏪 Ration Shop Owner / Operator | Manage daily distributions, track stock, generate reports |
| 🏛 Field Officers | Verify distribution records per beneficiary |
| 📊 Auditors | Download PDF reports for monthly reconciliation |

---

## ✨ Features

### 👥 Beneficiary Management
- Register beneficiaries with **Ration Card (RC) Number**, name, family size, and category
- Support for all four PDS categories: **APL, BPL, PHH, and AY (Antyodaya)**
- Search beneficiaries by name or RC number in real time
- Filter and sort by: distribution status (Pending/Distributed), name (A–Z / Z–A), or date
- Edit or delete beneficiary records at any time
- View full beneficiary profile with complete distribution history

### 📦 Inventory & Stock Management
- Add unlimited ration item types (Rice, Wheat, Sugar, Oil, Kerosene, etc.)
- Configure unit of measurement (kg, litre, etc.) and price per unit for each item
- Track per-item stock with four states: **Opening Stock → Received → Sold → Available**
- Monthly stock ledger — each month gets its own stock snapshot
- Low stock and out-of-stock visual indicators
- Search and filter inventory items instantly

### 🚚 Ration Distribution
- Create a new distribution for any beneficiary in a few taps
- Operator name and optional remarks captured per transaction
- Stock is **automatically decremented** on confirmation — atomic SQLite transaction ensures data integrity
- One-distribution-per-month enforcement per beneficiary to prevent duplicate issuance
- Confirmation screen before finalising any distribution

### 📊 Dashboard
- At-a-glance summary: **Total Beneficiaries**, **Pending Collection**, **Total Stock Items**
- Live inventory card showing current stock status for each item
- Pull-to-refresh for instant data reload

### 📄 Reports & PDF Export
- Generate PDF reports for multiple time ranges: Last 7 Days, 30 Days, 3 Months, 6 Months, 1 Year, All Time, or Custom Range
- Reports include: distribution summary, top distributed items, beneficiaries served, stock received vs. distributed
- PDF saved directly to device storage using **MediaStore API** (no storage permission needed on Android 10+)
- Share exported PDF via any installed app (WhatsApp, Email, Drive, etc.)
- Fully async PDF generation — UI never blocks

### 🔒 Fully Offline & Private
- Zero internet permissions — all data stays on device
- No account, no login, no cloud sync required
- Compliant with Google Play Store policies

---

## 📱 App Screens

| Screen | Description |
|--------|-------------|
| **Splash** | 3-second branded launch screen |
| **Dashboard** | Summary cards + inventory snapshot |
| **Beneficiaries** | Searchable, filterable beneficiary list |
| **Beneficiary Profile** | RC details, entitlement, distribution history |
| **Add / Edit Beneficiary** | Form with validation for all fields |
| **New Distribution** | Item selection + quantity confirmation |
| **Distribution Confirmation** | Final review before committing to DB |
| **Inventory** | Stock item list with low/out-of-stock badges |
| **Update Stock** | Add new ration item or update opening/received stock |
| **Add Ration Item** | Configure new item name, unit, and price |
| **Reports** | Analytics + PDF export with date range selector |

> **Navigation:** Bottom navigation bar with four tabs — Dashboard, Beneficiaries, Inventory, Reports.

---

## 🛠 Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Java (Android) |
| Min SDK | API 24 (Android 7.0 Nougat) |
| Target SDK | API 36 |
| UI | XML Layouts + Material Design 3 |
| Navigation | Bottom Navigation + Fragment Manager |
| Database | SQLite via `SQLiteOpenHelper` |
| PDF Generation | Android `PdfDocument` + MediaStore API |
| View Binding | Enabled (`viewBinding = true`) |
| Build System | Gradle (Kotlin DSL) with Version Catalog |
| Architecture | Activity/Fragment + direct DB layer |

### Dependencies

```toml
# gradle/libs.versions.toml
androidx.appcompat       = "1.6.1"
com.google.android.material = "1.10.0"
androidx.activity        = "1.8.0"
androidx.constraintlayout = "2.1.4"
androidx.cardview        = "1.0.0"
androidx.room.common.jvm = "2.8.4"   # (included, not yet migrated to Room DAO)
```

---

## 🗄 Database Schema

MyRation uses a local SQLite database (`MyRation.db`) with five relational tables.

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          DATABASE: MyRation.db                          │
└─────────────────────────────────────────────────────────────────────────┘

 Customer                          Ration
 ─────────────────────             ─────────────────────
 customer_id  PK AUTOINCREMENT     ration_id   PK AUTOINCREMENT
 RC_NUMBER    TEXT UNIQUE NOT NULL  ration_name TEXT UNIQUE NOT NULL
 CUSTOMER_NAME TEXT NOT NULL        ration_unit TEXT NOT NULL
 FAMILY_COUNT INTEGER NOT NULL      ration_price REAL DEFAULT 0
 CATEGORY     TEXT NOT NULL
 MOBILE_NUMBER TEXT
 CREATED_AT   TEXT NOT NULL
 UPDATED_AT   TEXT NOT NULL

 Transaction  (backtick-escaped; reserved SQL keyword)
 ─────────────────────────────────
 transaction_id  PK AUTOINCREMENT
 customer_id     FK → Customer
 transaction_date TEXT NOT NULL
 transaction_month TEXT NOT NULL
 transaction_year  TEXT NOT NULL
 Operator_name   TEXT NOT NULL
 Remarks         TEXT

 Transaction_Item                       Stock
 ─────────────────────────────          ─────────────────────────────────
 transaction_item_id PK AUTOINCREMENT   stock_id       PK AUTOINCREMENT
 transaction_id  FK → Transaction       ration_id      FK → Ration
 ration_id       FK → Ration            opening_stock  REAL DEFAULT 0
 quantity        REAL NOT NULL          received_stock REAL DEFAULT 0
 price           REAL NOT NULL          sold_stock     REAL DEFAULT 0
 total           REAL NOT NULL          available_stock REAL DEFAULT 0
                                        month          TEXT NOT NULL
                                        year           TEXT NOT NULL
                                        UNIQUE(ration_id, month, year)
```

### Key Design Decisions

- **Atomic distribution transactions** — `addTransactionWithStockUpdate()` wraps the full distribution flow (create Transaction, add Transaction_Items, update Stock) inside a single SQLite `beginTransaction()` block. If any step fails, all changes are rolled back.
- **Monthly stock ledger** — Stock is tracked per `(ration_id, month, year)` to give a clean monthly snapshot without overwriting history.
- **Duplicate prevention** — `getTransactionStatus()` checks whether a beneficiary already has a transaction in the current month before allowing a new distribution.

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or later
- **JDK 11** or higher
- Android device or emulator running **API 24+**

### Clone & Build

```bash
# 1. Clone the repository
git clone https://github.com/1510darshan/Myration.git
cd Myration

# 2. Open in Android Studio
# File → Open → select the Myration/ directory

# 3. Sync Gradle
# Android Studio will prompt to sync — click "Sync Now"

# 4. Run
# Connect an Android device or start an emulator, then click ▶ Run
```

### Build via Command Line

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (unsigned)
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device)
./gradlew connectedAndroidTest
```

The output APK is located at:
```
app/build/outputs/apk/debug/app-debug.apk
```

### Required Permissions

| Permission | Purpose | Required API |
|------------|---------|-------------|
| `WRITE_EXTERNAL_STORAGE` | Legacy PDF export (API ≤ 28) | maxSdkVersion 28 |
| *(none)* | PDF export via MediaStore (API 29+) | Android 10+ |

> No internet, camera, contacts, or location permissions are used.

---

## 📁 Project Structure

```
Myration/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/RKTech/myration/
│   │       │   ├── Adapter/                      # RecyclerView adapters
│   │       │   │   ├── BeneficiaryRecyclerViewAdapter.java
│   │       │   │   ├── DashboardInventroyItemRecyclerViewAdapter.java
│   │       │   │   ├── DistributedRationItemAdapter.java
│   │       │   │   ├── DistributionHistoryAdapter.java
│   │       │   │   ├── InventoryRecyclerViewAdapter.java
│   │       │   │   └── TopDistributedAdapter.java
│   │       │   ├── Data/
│   │       │   │   └── ReportDataProvider.java   # Report aggregation logic
│   │       │   ├── Database/
│   │       │   │   └── DBHandler.java            # Full SQLite CRUD + queries
│   │       │   ├── Models/                       # POJO data models
│   │       │   │   ├── Beneficiary.java
│   │       │   │   ├── DashboardInventory.java
│   │       │   │   ├── DistributionHistoryItem.java
│   │       │   │   ├── Inventory.java
│   │       │   │   ├── ItemDistributionHistoryModel.java
│   │       │   │   ├── TopDistributedItem.java
│   │       │   │   └── TransactionHelperModel.java
│   │       │   ├── Utils/
│   │       │   │   └── PDFGeneratorHelper.java   # MediaStore-based PDF export
│   │       │   ├── MainActivity.java             # Splash screen (3s delay)
│   │       │   ├── BottomNavigation.java         # Main nav host
│   │       │   ├── DashboardFragment.java
│   │       │   ├── BeneficiaryFragment.java
│   │       │   ├── InventoryFragment.java
│   │       │   ├── ReportFragment.java
│   │       │   ├── AddCustomer.java
│   │       │   ├── EditCustomer.java
│   │       │   ├── customer_profile.java
│   │       │   ├── NewDistribution.java
│   │       │   ├── DistributionConfirmation.java
│   │       │   ├── UpdateStock.java
│   │       │   └── AddRationItem.java
│   │       ├── res/
│   │       │   ├── layout/                       # XML UI layouts (18 files)
│   │       │   ├── drawable/                     # Icons & backgrounds (70+ files)
│   │       │   ├── values/
│   │       │   │   ├── strings.xml               # All UI text
│   │       │   │   ├── colors.xml
│   │       │   │   ├── themes.xml
│   │       │   │   └── array.xml                 # Spinner/filter options
│   │       │   └── menu/
│   │       │       └── nav_tabs.xml              # Bottom nav menu
│   │       └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
│   ├── libs.versions.toml                        # Version catalog
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 🔄 Core Workflows

### 1. Register a Beneficiary
```
BeneficiaryFragment (FAB) 
  → AddCustomer.java
    → Form: RC Number, Name, Family Count, Category, Mobile (optional)
    → DBHandler.addCustomer()
  → Returns to BeneficiaryFragment (list refreshes)
```

### 2. Distribute Ration
```
BeneficiaryFragment (long press / bottom sheet)
  → customer_profile.java
    → "Distribute Ration" button
    → NewDistribution.java
      → Select items & quantities from current stock
      → DistributionConfirmation.java
        → DBHandler.addTransactionWithStockUpdate()  ← atomic transaction
          ├── INSERT into `Transaction`
          ├── INSERT into Transaction_Item (per item)
          └── UPDATE Stock (decrement available, increment sold)
```

### 3. Update Monthly Stock
```
InventoryFragment (FAB)
  → UpdateStock.java
    → View current stock overview
    → Select ration item, enter opening/received quantity
    → DBHandler.addOrUpdateStock()
    → Stock entry created/updated for current (month, year)
```

### 4. Generate PDF Report
```
ReportFragment
  → Select date range (spinner)
  → "Generate PDF" button
  → ExecutorService (background thread)
    → ReportDataProvider.java (aggregates DB data)
    → PDFGeneratorHelper.java
      → PdfDocument (Android native)
      → Saved via MediaStore.Downloads (no permission needed on API 29+)
  → Toast / share intent on completion
```

---

## 🤝 Contributing

Contributions are welcome! Here's how to get started:

1. **Fork** the repository
2. **Create** a feature branch
   ```bash
   git checkout -b feature/your-feature-name
   ```
3. **Commit** your changes
   ```bash
   git commit -m "feat: add your feature description"
   ```
4. **Push** to your fork
   ```bash
   git push origin feature/your-feature-name
   ```
5. **Open a Pull Request** with a clear description of your changes

### Suggested Enhancements

- [ ] Migrate `DBHandler` to **Room** with LiveData / ViewModel (MVVM)
- [ ] Add **MPAndroidChart** for visual distribution trend graphs in Reports
- [ ] **Quota calculator** — auto-suggest quantity based on family size and category
- [ ] **Backup & Restore** — export/import full database as JSON or CSV
- [ ] **Biometric / PIN lock** for app security
- [ ] Multi-language support (Hindi, Marathi, Tamil, Telugu, etc.)
- [ ] Dark mode support (night theme XML already partially present)
- [ ] Firebase Crashlytics integration for crash reporting

---

## 🐛 Known Issues & Notes

- The `Transaction` table uses backtick escaping (`Transaction`) because `TRANSACTION` is a reserved SQL keyword — ensure any raw queries preserve this.
- `ws.max_row` returns `None` for some stock entries in read-only mode — always iterate to count.
- PDF generation uses a background `ExecutorService`; ensure the Fragment is still attached before posting UI updates.

---

## 📄 License

```
MIT License

Copyright (c) 2025 RKTech / Darshan

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
```

---

## 👨‍💻 Author

**Darshan** · [github.com/1510darshan](https://github.com/1510darshan)

---

<div align="center">

Made with ❤️ for ration shop operators across India

⭐ **Star this repo** if you found it useful!

</div>
