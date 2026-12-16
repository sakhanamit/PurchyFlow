package com.sugarcane.purchyflow.util

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInfo
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL

object AppUpdater {
    private const val GRADLE_URL = "https://raw.githubusercontent.com/sakhanamit/PurchyFlow/main/app/build.gradle.kts"
    private const val APK_URL = "https://github.com/sakhanamit/PurchyFlow/raw/main/PurchyFlow-release.apk"

    suspend fun checkForUpdate(context: Context): Boolean = withContext(Dispatchers.IO) {
        try {
            val gradleContent = URL(GRADLE_URL).readText()
            val match = Regex("""versionCode\s*=\s*(\d+)""").find(gradleContent)
            if (match != null) {
                val remoteVersionCode = match.groupValues[1].toInt()
                val localVersionCode = getLocalVersionCode(context)
                return@withContext remoteVersionCode > localVersionCode
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        false
    }

    private fun getLocalVersionCode(context: Context): Int {
        return try {
            val pInfo: PackageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pInfo.versionCode
            }
        } catch (e: Exception) {
            0
        }
    }

    fun downloadAndInstall(context: Context) {
        try {
            val request = DownloadManager.Request(Uri.parse(APK_URL))
                .setTitle("PurchyFlow Update")
                .setDescription("Downloading latest version...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "PurchyFlow-update.apk")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val downloadId = downloadManager.enqueue(request)

            val onComplete = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                    if (id == downloadId) {
                        installApk(context)
                        context.unregisterReceiver(this)
                    }
                }
            }
            ContextCompat.registerReceiver(
                context, 
                onComplete, 
                IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                ContextCompat.RECEIVER_EXPORTED
            )

            Toast.makeText(context, "Downloading update...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to start download.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun installApk(context: Context) {
        try {
            val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "PurchyFlow-update.apk")
            if (file.exists()) {
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
                }
                context.startActivity(installIntent)
            } else {
                Toast.makeText(context, "Update file not found", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to install update.", Toast.LENGTH_SHORT).show()
        }
    }
}
