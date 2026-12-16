package com.sugarcane.purchyflow.ui.i18n

import android.content.Context
import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val code: String, val nativeLabel: String, val subtitle: String) {
    ENGLISH("en", "English", "Default UI language"),
    HINDI("hi", "हिन्दी", "हिंदी में ऐप चलाएं")
}

object LanguagePrefs {
    private const val PREFS_NAME = "purchyflow_prefs"
    private const val KEY_LANGUAGE = "app_language"

    fun getLanguage(context: Context): AppLanguage {
        val code = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)
        return AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.ENGLISH
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.code)
            .apply()
    }
}

data class AppStrings(
    val appSubtitle: String,
    val tabToken: String,
    val tabDispatched: String,
    val tabAudit: String,
    val searchPlaceholder: String,
    val emptyTokenTitle: String,
    val emptyTokenBody: String,
    val emptyDispatchedTitle: String,
    val emptyDispatchedBody: String,
    val emptyAuditTitle: String,
    val emptyAuditBody: String,
    val btnSyncSeasonTokens: String,
    val btnCheckInbox: String,
    val btnAddManual: String,
    val differentSimAdvice: String,
    val menuSyncSms: String,
    val menuSyncSmsDesc: String,
    val menuImport: String,
    val menuImportDesc: String,
    val menuExport: String,
    val menuExportDesc: String,
    val menuBackupRestore: String,
    val menuBackupRestoreDesc: String,
    val menuSettings: String,
    val menuSettingsDesc: String,
    val menuWelcome: String,
    val menuWelcomeDesc: String,
    val menuUpdate: String,
    val menuUpdateDesc: String,
    val settingsTitle: String,
    val settingsSubtitle: String,
    val sectionLanguage: String,
    val sectionSecurity: String,
    val biometricTitle: String,
    val biometricDesc: String,
    val biometricUnavailable: String,
    val sectionPermissions: String,
    val notificationAccessTitle: String,
    val notificationAccessActive: String,
    val notificationAccessDisabled: String,
    val btnEnable: String,
    val btnManage: String,
    val sectionAbout: String,
    val offlineBadgeTitle: String,
    val offlineBadgeDesc: String,
    val btnCheckUpdate: String,
    val btnOpenGuide: String,
    val btnDone: String,
    val labelDetails: String,
    val labelHide: String
)

val EnglishStrings = AppStrings(
    appSubtitle = "Token & Mill Dispatch",
    tabToken = "TOKEN",
    tabDispatched = "DISPATCHED",
    tabAudit = "AUDIT",
    searchPlaceholder = "Search by Grower, Purchy No, Centre...",
    emptyTokenTitle = "No Cane Tokens Available",
    emptyTokenBody = "Incoming sugarcane token messages from CANEDEPTT will automatically appear here as tokens for dispatch.",
    emptyDispatchedTitle = "No Dispatched Mill Receipts Yet",
    emptyDispatchedBody = "Once sugarcane is dispatched and weighed in the mill, weighbridge receipts and compiled weights appear here.",
    emptyAuditTitle = "No Pending Audits",
    emptyAuditBody = "All expired tokens have been successfully reconciled or weighed! Unfulfilled tokens past their 2-day validity will appear here for manual verification.",
    btnSyncSeasonTokens = "Sync Season Tokens",
    btnCheckInbox = "Check Inbox for Weighments",
    btnAddManual = "Add Manual Entry",
    differentSimAdvice = "Not using the mobile number that receives Cane Department SMS? Please add your tokens and receipts manually using the + button, SMS Paste, or Excel Import.",
    menuSyncSms = "Sync Season SMS",
    menuSyncSmsDesc = "Scan CANEDEPTT messages",
    menuImport = "Import Data",
    menuImportDesc = "Load Excel (.xlsx) / CSV file",
    menuExport = "Export Records",
    menuExportDesc = "Generate Excel & PDF report",
    menuBackupRestore = "Backup & Restore",
    menuBackupRestoreDesc = "Save or restore .json backup",
    menuSettings = "App Settings",
    menuSettingsDesc = "Language, lock & permissions",
    menuWelcome = "Welcome & Guide",
    menuWelcomeDesc = "Features & guide",
    menuUpdate = "Update App (GitHub)",
    menuUpdateDesc = "One-click latest APK download",
    settingsTitle = "App Settings",
    settingsSubtitle = "Language, security & sync preferences",
    sectionLanguage = "LANGUAGE / भाषा",
    sectionSecurity = "SECURITY",
    biometricTitle = "Biometric / PIN App Lock",
    biometricDesc = "Require fingerprint, face, or PIN when opening the app",
    biometricUnavailable = "No fingerprint, face unlock, or screen PIN is configured on this device.",
    sectionPermissions = "SMS & PERMISSIONS",
    notificationAccessTitle = "Notification Access",
    notificationAccessActive = "Enabled • Auto-detecting cane SMS alerts",
    notificationAccessDisabled = "Disabled • Tap Enable for auto-sync",
    btnEnable = "Enable",
    btnManage = "Manage",
    sectionAbout = "UPDATES & ABOUT",
    offlineBadgeTitle = "100% Offline & Encrypted",
    offlineBadgeDesc = "No internet permission • SQLCipher local DB",
    btnCheckUpdate = "Download Latest Update",
    btnOpenGuide = "Welcome & User Guide",
    btnDone = "Done",
    labelDetails = "Details",
    labelHide = "Hide"
)

val HindiStrings = AppStrings(
    appSubtitle = "पर्ची और मिल तौल प्रबंधन",
    tabToken = "पर्ची",
    tabDispatched = "तौल",
    tabAudit = "ऑडिट",
    searchPlaceholder = "किसान नाम, पर्ची नं., सेंटर खोजें...",
    emptyTokenTitle = "कोई सक्रिय पर्ची उपलब्ध नहीं",
    emptyTokenBody = "गन्ना विभाग (CANEDEPTT) से आने वाले नए पर्ची SMS यहाँ अपने आप दिखाई देंगे।",
    emptyDispatchedTitle = "अभी कोई मिल तौल रसीद नहीं",
    emptyDispatchedBody = "मिल में गन्ना तौल होने के बाद तौल रसीदें और कुल वजन यहाँ दिखाई देंगे।",
    emptyAuditTitle = "कोई लंबित ऑडिट नहीं",
    emptyAuditBody = "सभी समाप्त हुई पर्चियों का मिलान हो चुका है। 2 दिन की वैधता खत्म होने वाली अनमिल पर्चियाँ यहाँ दिखेंगी।",
    btnSyncSeasonTokens = "सीज़न पर्ची सिंक करें",
    btnCheckInbox = "इनबॉक्स में तौल जांचें",
    btnAddManual = "मैन्युअल एंट्री जोड़ें",
    differentSimAdvice = "यदि आप उस मोबाइल नंबर का उपयोग नहीं कर रहे हैं जिस पर गन्ना विभाग के SMS आते हैं, तो कृपया + बटन, SMS पेस्ट या Excel इम्पोर्ट से डेटा मैन्युअल रूप से जोड़ें।",
    menuSyncSms = "सीज़न SMS सिंक करें",
    menuSyncSmsDesc = "CANEDEPTT संदेश स्कैन करें",
    menuImport = "डेटा इम्पोर्ट करें",
    menuImportDesc = "Excel (.xlsx) / CSV फ़ाइल लोड करें",
    menuExport = "रिपोर्ट एक्सपोर्ट करें",
    menuExportDesc = "Excel और PDF रिपोर्ट बनाएं",
    menuBackupRestore = "बैकअप और रिस्टोर",
    menuBackupRestoreDesc = ".json बैकअप सेव या रिस्टोर करें",
    menuSettings = "ऐप सेटिंग्स",
    menuSettingsDesc = "भाषा, लॉक और अनुमतियाँ",
    menuWelcome = "परिचय और गाइड",
    menuWelcomeDesc = "ऐप की सुविधाएँ और जानकारी",
    menuUpdate = "ऐप अपडेट (GitHub)",
    menuUpdateDesc = "एक क्लिक में नया APK डाउनलोड करें",
    settingsTitle = "ऐप सेटिंग्स",
    settingsSubtitle = "भाषा, सुरक्षा और सिंक विकल्प",
    sectionLanguage = "भाषा / LANGUAGE",
    sectionSecurity = "सुरक्षा",
    biometricTitle = "फिंगरप्रिंट / पिन ऐप लॉक",
    biometricDesc = "ऐप खोलने पर फिंगरप्रिंट, फेस या पिन मांगें",
    biometricUnavailable = "इस फ़ोन में फिंगरप्रिंट, फेस अनलॉक या स्क्रीन पिन सेट नहीं है।",
    sectionPermissions = "SMS और अनुमतियाँ",
    notificationAccessTitle = "नोटिफिकेशन एक्सेस",
    notificationAccessActive = "चालू • गन्ना SMS अपने आप पहचाने जा रहे हैं",
    notificationAccessDisabled = "बंद • ऑटो-सिंक के लिए चालू करें",
    btnEnable = "चालू करें",
    btnManage = "बदलें",
    sectionAbout = "अपडेट और जानकारी",
    offlineBadgeTitle = "100% ऑफलाइन और सुरक्षित",
    offlineBadgeDesc = "इंटरनेट अनुमति नहीं • SQLCipher एन्क्रिप्टेड डेटाबेस",
    btnCheckUpdate = "नया अपडेट डाउनलोड करें",
    btnOpenGuide = "परिचय और उपयोग गाइड",
    btnDone = "पूर्ण",
    labelDetails = "विवरण",
    labelHide = "छुपाएं"
)

fun appStringsFor(language: AppLanguage): AppStrings {
    return when (language) {
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.HINDI -> HindiStrings
    }
}

val LocalAppStrings = compositionLocalOf { EnglishStrings }
