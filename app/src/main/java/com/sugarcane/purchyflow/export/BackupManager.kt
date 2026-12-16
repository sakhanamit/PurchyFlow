package com.sugarcane.purchyflow.export

import android.content.Context
import android.net.Uri
import com.sugarcane.purchyflow.data.model.PurchyToken
import com.sugarcane.purchyflow.data.model.TokenStatus
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Portable JSON Backup & Restore manager for PurchyFlow.
 *
 * Exports all records (Active Tokens, Dispatched Receipts, Expired, Archived,
 * and Local Jaggery / Charkhi entries) into a human-readable, device-independent
 * JSON file so backups survive app reinstalls and device migrations even though
 * the local Room database is SQLCipher-encrypted.
 */
object BackupManager {

    private const val BACKUP_APP_ID = "PurchyFlow"
    private const val BACKUP_VERSION = 1

    fun defaultBackupFileName(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(Date())
        return "PurchyFlow_Backup_$stamp.json"
    }

    fun createBackupJson(tokens: List<PurchyToken>): String {
        val root = JSONObject().apply {
            put("app", BACKUP_APP_ID)
            put("backupVersion", BACKUP_VERSION)
            put("exportedAtEpochMs", System.currentTimeMillis())
            put("recordCount", tokens.size)
        }

        val recordsArray = JSONArray()
        for (token in tokens) {
            recordsArray.put(tokenToJson(token))
        }
        root.put("records", recordsArray)
        return root.toString(2)
    }

    fun parseBackupJson(jsonString: String): List<PurchyToken> {
        val root = JSONObject(jsonString)
        val appId = root.optString("app", "")
        if (appId.isNotEmpty() && !appId.equals(BACKUP_APP_ID, ignoreCase = true)) {
            throw IllegalArgumentException("Invalid backup file (app=$appId)")
        }

        val recordsArray = root.optJSONArray("records")
            ?: throw IllegalArgumentException("Backup file is missing 'records' array")

        val result = ArrayList<PurchyToken>(recordsArray.length())
        for (i in 0 until recordsArray.length()) {
            val obj = recordsArray.optJSONObject(i) ?: continue
            val token = jsonToToken(obj) ?: continue
            result.add(token)
        }
        return result
    }

    fun writeBackupToUri(context: Context, uri: Uri, tokens: List<PurchyToken>): Int {
        val json = createBackupJson(tokens)
        val out = context.contentResolver.openOutputStream(uri)
            ?: throw IllegalStateException("Unable to open destination file for writing")
        out.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(json)
        }
        return tokens.size
    }

    fun createShareableBackupFile(context: Context, tokens: List<PurchyToken>): File {
        val exportDir = File(context.cacheDir, "exports").apply {
            if (!exists()) mkdirs()
        }
        val file = File(exportDir, defaultBackupFileName())
        file.writeText(createBackupJson(tokens), Charsets.UTF_8)
        return file
    }

    fun readBackupFromUri(context: Context, uri: Uri): List<PurchyToken> {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException("Unable to open selected backup file")
        val content = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        if (content.isBlank()) {
            throw IllegalArgumentException("Selected backup file is empty")
        }
        return parseBackupJson(content)
    }

    private fun tokenToJson(token: PurchyToken): JSONObject {
        return JSONObject().apply {
            put("purchyNo", token.purchyNo)
            put("growerName", token.growerName)
            put("growerCode", token.growerCode)
            put("ugc", token.ugc)
            put("caneType", token.caneType)
            put("fc", token.fc)
            put("allottedWeight", token.allottedWeight)
            put("allottedWeightNumber", token.allottedWeightNumber)
            put("issueDateStr", token.issueDateStr)
            put("issueDateEpochMs", token.issueDateEpochMs)
            put("validUntilStr", token.validUntilStr)
            put("validUntilEpochMs", token.validUntilEpochMs)
            put("society", token.society)
            put("centre", token.centre)
            put("status", token.status.name)
            putOpt("actualNettedWeight", token.actualNettedWeight)
            putOpt("actualNettedWeightNumber", token.actualNettedWeightNumber)
            putOpt("dispatchDateStr", token.dispatchDateStr)
            putOpt("dispatchDateEpochMs", token.dispatchDateEpochMs)
            putOpt("weightReceiptNo", token.weightReceiptNo)
            putOpt("grossWeight", token.grossWeight)
            putOpt("tareWeight", token.tareWeight)
            putOpt("rawTokenMessage", token.rawTokenMessage)
            putOpt("rawReceiptMessage", token.rawReceiptMessage)
            put("createdAt", token.createdAt)
            put("updatedAt", token.updatedAt)
        }
    }

    private fun jsonToToken(obj: JSONObject): PurchyToken? {
        val purchyNo = obj.optString("purchyNo", "").trim()
        if (purchyNo.isEmpty()) return null

        val statusName = obj.optString("status", TokenStatus.ACTIVE.name)
        val status = try {
            TokenStatus.valueOf(statusName)
        } catch (_: Exception) {
            TokenStatus.ACTIVE
        }

        val now = System.currentTimeMillis()
        return PurchyToken(
            purchyNo = purchyNo,
            growerName = obj.optString("growerName", ""),
            growerCode = obj.optString("growerCode", ""),
            ugc = obj.optString("ugc", ""),
            caneType = obj.optString("caneType", ""),
            fc = obj.optString("fc", ""),
            allottedWeight = obj.optString("allottedWeight", ""),
            allottedWeightNumber = obj.optDouble("allottedWeightNumber", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            issueDateStr = obj.optString("issueDateStr", ""),
            issueDateEpochMs = obj.optLong("issueDateEpochMs", now),
            validUntilStr = obj.optString("validUntilStr", ""),
            validUntilEpochMs = obj.optLong("validUntilEpochMs", now),
            society = obj.optString("society", ""),
            centre = obj.optString("centre", ""),
            status = status,
            actualNettedWeight = obj.optNullableString("actualNettedWeight"),
            actualNettedWeightNumber = if (obj.has("actualNettedWeightNumber") && !obj.isNull("actualNettedWeightNumber")) {
                obj.optDouble("actualNettedWeightNumber").takeIf { !it.isNaN() }
            } else null,
            dispatchDateStr = obj.optNullableString("dispatchDateStr"),
            dispatchDateEpochMs = if (obj.has("dispatchDateEpochMs") && !obj.isNull("dispatchDateEpochMs")) {
                obj.optLong("dispatchDateEpochMs")
            } else null,
            weightReceiptNo = obj.optNullableString("weightReceiptNo"),
            grossWeight = obj.optNullableString("grossWeight"),
            tareWeight = obj.optNullableString("tareWeight"),
            rawTokenMessage = obj.optNullableString("rawTokenMessage"),
            rawReceiptMessage = obj.optNullableString("rawReceiptMessage"),
            createdAt = obj.optLong("createdAt", now),
            updatedAt = obj.optLong("updatedAt", now)
        )
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val value = optString(key, "")
        return value.ifEmpty { null }
    }
}
