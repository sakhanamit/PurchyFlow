<div align="center">

<img src="purchyflow_logo.png" alt="PurchyFlow PF Logo" width="124" />

# PurchyFlow

**Smart Sugarcane Token & Mill Dispatch Manager for Indian Farmers**  
*आधुनिक गन्ना किसान और मिल तौल प्रबंधन ऐप*

[![Download APK](https://img.shields.io/badge/Download_APK-v1.2.0-059669?style=for-the-badge&logo=android&logoColor=white)](https://github.com/sakhanamit/PurchyFlow/raw/main/PurchyFlow-release.apk)
[![Website](https://img.shields.io/badge/Website-sakhanamit.github.io-064E3B?style=for-the-badge&logo=githubpages&logoColor=white)](https://sakhanamit.github.io/PurchyFlow/)
[![Release Notes](https://img.shields.io/badge/Release_Notes-v1.2.0-0F172A?style=for-the-badge)](RELEASE_NOTES.md)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#-download--install)

</div>

---

## 📥 Download & Install

- **One-Click Latest APK Download:** [**Download PurchyFlow v1.2.0 APK**](https://github.com/sakhanamit/PurchyFlow/raw/main/PurchyFlow-release.apk)
- **Versioned APK:** [PurchyFlow-v1.2.0-release.apk](https://github.com/sakhanamit/PurchyFlow/raw/main/PurchyFlow-v1.2.0-release.apk)
- **Official Landing Page:** [https://sakhanamit.github.io/PurchyFlow/](https://sakhanamit.github.io/PurchyFlow/)
- **Release Notes:** [RELEASE_NOTES.md](RELEASE_NOTES.md)
- **In-App Updates:** Open **⋮ Menu → Update App (GitHub)** inside PurchyFlow for one-click APK updates anytime.

---

## 🌾 Overview

**PurchyFlow** is an offline-first, encrypted Android ledger built for sugarcane growers, harvesting coordinators, and mill transport operators. Replace cluttered SMS inboxes and fragile paper slips with a fast, reliable workflow:

- **Never Miss a 2-Day Purchy Deadline:** Active tokens are sorted strictly in **FIFO (First-In, First-Out)** order by expiration urgency.
- **Auto-Match Mill Weighments:** Correlates `CANEDEPTT` tokens with sugar mill weighbridge receipts across ERP code formatting variations.
- **100% Offline & Private:** Zero `INTERNET` permission in the app manifest — your grower and weighment records never leave your phone.

---

## ✨ What's New in v1.2.0

- 🆕 **New `PF` Monogram Logo:** Clean, bold **PF** geometric monogram across launcher icons, in-app header, Welcome Guide, and App Lock screen.
- 🚀 **Animated Launch Splash Screen:** Seamless deep forest emerald startup screen featuring the new **PF** logo with zero white flash.
- ⚠️ **Delete Warning Confirmation:** Prominent red warning dialog (`Warning: Delete Record?`) before archiving any token or receipt.
- 📱 **Different SIM Guidance:** Clear advisory cards explaining how to add records manually (`+`, SMS Paste, or Excel Import) when using a mobile number different from the Cane Department SMS SIM.
- 🛠️ **Manual Token Overwrite Fix:** Fixed an issue where newly entered manual token numbers could be overwritten by older expired/archived tokens; removed hardcoded defaults (`45.0`, `"GENERAL"`, `"Deoband"`, `"100"`).
- 🧩 **Improved TokenCard Layout:** Full 2-line grower names, separate untruncated `Purchy #...` and `Mill Slip #...` rows, and crisp non-wrapping weight pill badges.

See full changelog in [RELEASE_NOTES.md](RELEASE_NOTES.md).

---

## 🧩 Complete Feature Set

| Feature | Description |
| :--- | :--- |
| **🎫 Active `TOKEN` Queue (FIFO)** | Shows valid unexpired tokens ordered by urgency (`Expiring Today`, `1–2 Days Left`, `2+ Days Left`). |
| **⚖️ `DISPATCHED` Mill Receipts** | Live cumulative tonnage (`ql`), A–Z grower sorting, date filters, and dynamic grower chips. |
| **🔍 `AUDIT` Tab (Expired Tokens)** | Automatically flags expired tokens without a matching mill receipt for reconciliation. |
| **🔗 Fuzzy Correlation Engine** | Matches tokens and weighments across ERP leading zeros, separators, UGC suffixes, and queue date windows. |
| **📷 On-Device OCR Slip Scanner** | Scan physical paper weighbridge slips using your camera or gallery via Google ML Kit. |
| **📥 Selective SMS & Notification Sync** | Review detected messages, filter by status, and sync selectively without duplicates. |
| **✍️ Manual Entry & SMS Paste** | Add tokens or receipts manually anytime — ideal when using a different SIM number. |
| **📊 Excel, CSV & PDF Reports** | Export clean season ledgers and re-import exported `.xlsx` sheets accurately without scrambling. |
| **🔄 One-Click GitHub Updates** | Update directly from **⋮ Menu → Update App (GitHub)** without Play Store accounts. |
| **⚠️ Safe Delete & Unlink Warnings** | Confirmation dialogs safeguard financial and audit records against accidental removal. |
| **🔐 Encrypted Offline Security** | SQLCipher (`4.6.1`), Android Keystore AES-256-GCM, Biometric/PIN lock, and **no `INTERNET` permission**. |
| **🚀 Branded Startup Splash** | Instant deep emerald launch experience with animated **PF** monogram logo. |

---

## 📱 App Preview

| Active Token Ledger (FIFO) | Dispatched Receipts (Privacy Masked) |
| :---: | :---: |
| <img src="docs/screenshots/active_tokens.png" width="290" alt="Active Tokens Screen" /> | <img src="docs/screenshots/dispatched_receipts_masked.png" width="290" alt="Dispatched Receipts Screen" /> |

---

## 🛠️ Build from Source

Requires **Android Studio Ladybug+**, **JDK 17**, **Gradle 8.13**, and **Android SDK 37** (`minSdk 26`, `targetSdk 36`).

```bash
git clone https://github.com/sakhanamit/PurchyFlow.git
cd PurchyFlow

# Run all 29 unit tests
./gradlew testDebugUnitTest

# Build signed release APK
./gradlew assembleRelease
```

---

## 📄 License

Licensed under the **MIT License**. Built for the Indian sugarcane farming community.
