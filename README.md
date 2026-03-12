# 📦 StockWise — Business Stock Management App

> A professional Android application for managing inventory, tracking stock movements, monitoring profit/loss, and analyzing business performance in real time.

---

## 📱 Screenshots

### Dashboard
![Dashboard](Screenshots/Dashboard.jpeg)

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 📊 **Dashboard** | Live overview of total stock value, products, low stock alerts, categories and transactions with real-time charts |
| 📦 **Product Management** | Add, edit and delete products with SKU, pricing, stock levels and category assignment |
| 🗂️ **Category Management** | Organise products into categories with product count tracking |
| 📥 **Stock IN / OUT** | Record stock received and dispatched with full transaction logging |
| 🔄 **Transaction History** | Complete audit trail with weekly, monthly and all-time profit/loss summary |
| ⚠️ **Low Stock Alerts** | Automatically flags products at or below minimum stock threshold |
| 📈 **Reports** | Financial summary with realized profit/loss from actual sales and potential profit from current stock |
| 📉 **Analytics** | Interactive charts — stock distribution (pie), stock value trend (line), stock IN vs OUT (bar) |
| 📤 **Export Reports** | Export inventory, transactions and sales reports as CSV files and share via WhatsApp, Gmail, Google Drive etc. |
| 💱 **Multi-Currency** | Choose your preferred currency from a dropdown — USD, EUR, GBP, PKR, INR, AED and more |
| 🔒 **PIN Security** | Optional 4-digit PIN lock to protect app data on every launch |
| 🌐 **Navigation Drawer** | Quick access to all screens from anywhere in the app |

---

## 📱 Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java |
| Platform | Android (Min SDK 24, Target SDK 36) |
| Database | SQLite (DatabaseHelper singleton) |
| Charts | MPAndroidChart v3.1.0 (local .aar) |
| UI | Material Design, CardView, RecyclerView |
| Architecture | Activity-based MVC with Adapter pattern |

---

## 🚀 Setup Instructions

### Prerequisites
- Android Studio (latest stable)
- Android SDK 36
- Java 11 or higher
- Android device or emulator (Android 7.0 / API 24+)

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/ayeshaa007/Business-Stock-Management-App.git
   ```

2. **Open in Android Studio**
   - File > Open > select the cloned folder

3. **Verify MPAndroidChart library**
   - Ensure `app/libs/MPAndroidChart-v3.1.0.aar` exists
   - `app/build.gradle.kts` should contain:
     ```kotlin
     implementation(files("libs/MPAndroidChart-v3.1.0.aar"))
     ```

4. **Sync Gradle**
   - Click *Sync Now* when prompted

5. **Run the app**
   - Connect a device or start an emulator
   - Press `Shift + F10` or click the Run button

---

## 📂 Project Structure

```
app/
├── src/main/
│   ├── java/com/ayesha/stockwise/
│   │   ├── activities/        # All Activity classes
│   │   ├── adapters/          # RecyclerView Adapters
│   │   ├── database/          # DatabaseHelper (SQLite)
│   │   ├── models/            # Product, Category, StockTransaction
│   │   └── utils/             # PinManager
│   └── res/
│       ├── layout/            # XML layout files
│       ├── drawable/          # Icons, gradients, backgrounds
│       ├── menu/              # Navigation drawer menu
│       ├── xml/               # FileProvider paths
│       └── values/            # Colors, strings, themes
└── libs/
    └── MPAndroidChart-v3.1.0.aar
```

---

## 🗄️ Database Schema

### `categories`
| Column | Type |
|--------|------|
| id | INTEGER PRIMARY KEY |
| name | TEXT |
| description | TEXT |
| created_at | TEXT |

### `products`
| Column | Type |
|--------|------|
| id | INTEGER PRIMARY KEY |
| name | TEXT |
| sku | TEXT |
| category_id | INTEGER (FK) |
| purchase_price | REAL |
| selling_price | REAL |
| current_stock | INTEGER |
| minimum_stock | INTEGER |
| unit | TEXT |

### `stock_transactions`
| Column | Type |
|--------|------|
| id | INTEGER PRIMARY KEY |
| product_id | INTEGER (FK) |
| transaction_type | TEXT (IN / OUT) |
| quantity | INTEGER |
| price_per_unit | REAL |
| stock_before | INTEGER |
| stock_after | INTEGER |
| notes | TEXT |
| transaction_date | TEXT |

---

## 📊 Business Calculations

| Metric | Formula |
|--------|---------|
| **Stock IN Cost** | Quantity × Purchase Price |
| **Stock OUT Revenue** | Quantity × Actual Sale Price |
| **Realized Profit/Loss** | Quantity × (Sale Price − Purchase Price) |
| **Potential Profit** | Current Stock × (Selling Price − Purchase Price) |
| **Total Stock Value** | Sum of (Current Stock × Purchase Price) for all products |

---

## 🔒 PIN Security

- PIN stored securely in `SharedPreferences`
- On every app launch, if PIN is set, user must enter it before accessing any data
- Supports Create, Change and Remove PIN flows
- Back press on PIN screen exits the app — cannot be bypassed

---

## 📤 Export & Share

After exporting, the app opens Android's native **share sheet** allowing you to send the CSV file instantly via:
- WhatsApp
- Gmail
- Google Drive
- Bluetooth
- Save to Downloads

---

## 📦 Generating the APK

1. In Android Studio: **Build > Generate Signed Bundle / APK**
2. Choose **APK**
3. Create or select a keystore
4. Select **release** build variant
5. Click **Finish**
6. APK saved to `app/release/app-release.apk`

---

## 👩‍💻 Developer

**Ayesha**
Android Developer
StockWise v1.0 — 2026

---

## 📄 License

This project is submitted as an academic project. All rights reserved.
