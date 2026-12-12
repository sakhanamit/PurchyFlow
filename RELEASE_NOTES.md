# PurchyFlow Release Notes

## v1.2.0 (Latest) — 2026-12-12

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
