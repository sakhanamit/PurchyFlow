# PurchyFlow Release Notes

## v1.2.5 (Latest) — 2026-12-19

### Highlights
- **Streamlined Manual Entry Bottom Sheet & Auto-Fill Grower Suggestions**:
  - Redesigned `ManualAddDialog` as a Material 3 bottom sheet with a `Mill Receipt` | `Local` | `Cane Token` segmented selector and `Qtl` unit badge on Net Weight.
  - Added database-backed **Grower Name Auto-Fill** (`PurchyDao.getDistinctGrowers()`): shows quick-tap chips for recent growers when empty and filtered suggestion rows when typing, auto-filling both Grower Name and Grower Code.
  - Added a **floating inline mini-calendar popover** anchored directly above the Date field without vertically expanding the sheet.
- **Offline Security Hardening & Least-Privilege Permissions**:
  - Removed `READ_SMS`, `INTERNET`, `REQUEST_INSTALL_PACKAGES`, `WRITE_EXTERNAL_STORAGE`, `READ_EXTERNAL_STORAGE`, and `RECEIVE_BOOT_COMPLETED` from `AndroidManifest.xml`, and removed external cache paths from `file_paths.xml`.
  - Tightened `proguard-rules.pro` so R8 obfuscates `parser` and `security` logic in release builds.
  - Fixed `PurchyViewModel.checkPermissions()` to validate `POST_NOTIFICATIONS` + `NotificationListenerService` without requiring `READ_SMS`.
- **Manual-Only Pattern Learning**:
  - Gated `SmsPatternLearner.learn()` behind verified manual save callbacks (`onSaved`) so only confirmed entries train the classifier.

## v1.2.4 — 2026-12-16

### Highlights
- **Portable JSON Backup & Restore**:
  - Added **Backup & Restore** in the 3-dot overflow menu (`BackupManager` + `BackupRestoreDialog`) to save or share all records (Active Tokens, Dispatched Receipts, Expired, Archived, and Local Jaggery / Charkhi entries) as a portable `.json` file and restore/merge them across reinstalls or devices.
- **Smart SMS Identification & Auto-Routing**:
  - `SmsPasteDialog` now routes pasted SMS messages automatically to **TOKENS** or **DISPATCHED** based on the detected SMS type, regardless of which tab the dialog was opened from.
  - Upgraded `TokenMessageParser.identifyMessageType()` to a weighted confidence classifier with fast substring pre-checks, and added on-device `SmsPatternLearner` so PurchyFlow learns new regional SMS formats over time.
- **Local Charkhi / Jaggery Receipt Protection & Extended Season Window**:
  - Excluded `JAG-*` / `JAGGERY` / `LOCAL JAGGERY` records from `getStandaloneDispatchedReceipts()`, `correlateAllUnmatched()`, and `deleteOutsideSeason()`, and protected `Manual Entry:%` records from season-window deletion.
  - Extended `DateUtil.getCurrentCaneSeason()` acceptance window by 1 month before and 1 month after (**October 1 – May 31**).
- **New Midnight Navy & Gold App Icon + Welcome Permissions Flow**:
  - Updated the app launcher icon and brand emblem to **Midnight Navy & Amber Gold** for crisp contrast against the green splash/welcome theme.
  - Added per-permission status rows (**SMS Inbox Access** & **Notification Auto-Sync**) with animated Granted/Pending colors on `WelcomeScreen` and automatic navigation to the Dashboard once permissions are granted.
- **In-App Updater**:
  - Added `AppUpdater` support for seamless in-app APK updates.

## v1.2.3 — 2026-12-13

### Highlights
- **Local Jaggery (`Kolhu`) Handwritten Receipt Support**:
  - Added a 3-option selector in Manual Add: **`Mill Receipt`** | **`Local Jaggery`** | **`Cane Token`**.
  - Accepts any short alphanumeric handwritten slip number (`1`, `42`, `A-12`, etc.) with optional Grower Code.
  - Saves with a unique internal `JAG-<date>-<slip>` key (preventing collisions between different jaggery makers) and skips `CorrelationEngine` so local slips never merge into sugar mill `CANEDEPTT` tokens.
- **Automatic CAPS Input**: All user-entered text (`ManualAddDialog` fields, `SmsPasteDialog` typing & clipboard paste, and the dashboard search bar) now automatically converts to uppercase.
- **Protected Manual Entries**: Tightened `deleteCorruptedOrPlaceholderRecords()` so manually entered records (`Manual Entry:...`) are never auto-deleted on app startup.

## v1.2.2 — 2026-12-13

### Highlights
- **Restored Token-to-Dispatch Correlation**:
  - `saveScannedReceipt()` now runs `CorrelationEngine.findBestMatchingToken()` so incoming/pasted/manual Mill Weighment receipts link directly to the matching active token and transition it to `DISPATCHED`.
  - Fixed `SmsPasteDialog` and `ManualAddDialog` so Mill Slip numbers are no longer copied into `societyPurchyNo`, and forwarded `ugc` from weighment SMS messages.
- **Streamlined Dispatched Card Layout**:
  - Removed duplicate `Purchy` / `Mill Slip` / `Net` rows above `Hide`.
  - Correlated cards now show the **`MILL WEIGHMENT`** box directly under the grower name by default, and tapping the card expands the **`CORRELATED CANE TOKEN`** section below.
- **Permanent Delete (No Archiving)**:
  - Deleting any token or weighment receipt now permanently removes it from the database (`deleteByPurchyNo`) instead of moving it to `ARCHIVED`.
  - Updated the delete warning dialog to clearly state permanent removal.
- **Card Action & Scroll Polish**:
  - Shortened `"Delete Message"` to **`"Delete"`** for cleaner spacing beside `"Unlink"` and `"Copy SMS"`.
  - Increased list bottom padding (`104.dp`) so bottom cards scroll clear of the floating `+` button.

## v1.2.1 — 2026-12-12

### Highlights
- **Fixed Token Number Overwrite Bug**:
  - `saveManualToken()` now matches **strictly by primary key** (`dao.getByPurchyNo(cleanPurchy)`), never against another row's `weightReceiptNo` or grower/date/weight.
  - `findActiveByUgcOrCode()` now excludes expired tokens (`validUntilEpochMs >= now`) and empty strings.
  - `saveScannedReceipt()` and `linkWeighmentReceipt()` skip fuzzy fallbacks when an explicit Purchy number is provided.
  - `CorrelationEngine.findBestMatchingToken()` never merges two different explicit Cane Department Purchy numbers.
  - Added regression unit tests covering the exact `103301122198` vs `110241122483` SMS scenario.
- **Hindi (`हिन्दी`) Language Support**: Instant English ↔ हिन्दी (`पर्ची` / `तौल` / `ऑडिट`) switching across the dashboard, search bar, empty states, advisories, and menu — saved locally without requiring an app restart.
- **Redesigned 3-Dot (`⋮`) Settings Menu Card**: Unified floating card with **PF** logo header, `v1.2.1` badge, inline `English | हिन्दी` pill switcher, tonal icon-badged rows, inline Biometric / PIN App Lock switch, Permissions shortcut, and highlighted one-click GitHub Update row.
- **Permissions Upgrade**: Added `READ_SMS` and legacy storage permissions (`WRITE_EXTERNAL_STORAGE` ≤ Android 9, `READ_EXTERNAL_STORAGE` ≤ Android 12) alongside `POST_NOTIFICATIONS` (Android 13+) and Notification Access disclosure. `android.permission.INTERNET` remains strictly excluded.

## v1.2.0 — 2026-12-12

### Highlights
- **New `PF` Monogram App Logo**: Replaced the launcher icon and in-app emblem with a clean, high-contrast **PF** geometric monogram on a deep forest emerald gradient (`#065F46` → `#022C22`).
- **Animated Startup Splash Screen**: App opens seamlessly into a deep emerald splash screen showcasing the new **PF** logo with smooth scale and fade-in animation (no white flash on cold start).
- **Delete Warning Confirmation**: Deleting any token or receipt now displays a clear red warning dialog (`Warning: Delete Record?`) with the Purchy number and grower name before archiving the record for audit integrity.
- **Different Mobile Number Guidance**: Added clear advisory banners in both the Welcome Guide and empty `TOKEN`/`AUDIT` tabs explaining that users on a different SIM from their Cane Department SMS number should add records manually via `+`, SMS Paste, or Excel Import.
- **Token Number Overwrite Fix**: Removed the `findDuplicateByGrowerDateWeight` fallback in `saveManualToken()` and cleared hardcoded default values (`45.0`, `"GENERAL"`, `"1/1"`, `"Deoband"`, `"100"`) so manually added new token numbers are never silently replaced by older expired/archived tokens.
- **TokenCard Layout Upgrades**:
  - Grower names now support up to 2 lines so long names display in full beside the date pill.
  - Linked `Purchy #...` and `Mill Slip #...` IDs render on separate lines to prevent truncation.
  - Expanded `CANE TOKEN` weight now sits in a crisp, non-wrapping pill badge.
- **Header & UI Polish**: Refined TopAppBar with a single-line `Token & Mill Dispatch` subtitle, squircle mint-bordered logo framing, and consistent styling across `AppLockScreen` and `WelcomeScreen`.
- **Unit Test Fix**: Updated `TokenMessageParserTest` to align with the removal of the hardcoded `"Deoband"` society fallback.

### Previous: v1.1.4 — 2026-11-28
- One-click **Update App (GitHub)** option in the app overflow menu.
- Modern editorial dashboard header, glassmorphic season weight pill, segmented pill tabs, and squircle search bar.
- Reliable Excel `.xlsx` round-trip import/export fix and formula injection sanitization.
- Redesigned `README.md` and custom GitHub Pages landing page (`https://sakhanamit.github.io/PurchyFlow/`).
- Play Store 2026 compliance & SQLCipher `4.6.1` database encryption.

---

**Direct APK Download:** [PurchyFlow-release.apk](https://github.com/sakhanamit/PurchyFlow/raw/main/PurchyFlow-release.apk)  
**Versioned APK:** [PurchyFlow-v1.2.0-release.apk](https://github.com/sakhanamit/PurchyFlow/raw/main/PurchyFlow-v1.2.0-release.apk)
