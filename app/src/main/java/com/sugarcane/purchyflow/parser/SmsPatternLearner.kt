package com.sugarcane.purchyflow.parser

import android.content.Context
import java.util.Locale

/**
 * Lightweight on-device Naive-Bayes-style keyword learner for SMS classification.
 *
 * Stores keyword frequencies in SharedPreferences whenever the user saves an SMS,
 * allowing PurchyFlow to recognize new or regional Sugar Mill / Cane Society SMS
 * templates automatically over time without any network calls.
 */
object SmsPatternLearner {

    private const val PREFS_NAME = "purchyflow_sms_learner"
    private const val PREFIX_TOKEN = "tok_"
    private const val PREFIX_TAUL = "tau_"

    private val STOP_WORDS = setOf(
        "THE", "AND", "FOR", "YOUR", "WITH", "FROM", "THIS", "THAT", "DATE", "NO", "IN", "OF", "TO", "IS"
    )

    /**
     * Predicts the SMS type by combining rule-based scoring in [TokenMessageParser]
     * with learned keyword weights when the rule-based classifier returns UNKNOWN.
     */
    fun predictType(context: Context, rawMessage: String?): CaneMessageType {
        if (rawMessage.isNullOrBlank()) return CaneMessageType.UNKNOWN

        val ruleType = TokenMessageParser.identifyMessageType(rawMessage)
        if (ruleType != CaneMessageType.UNKNOWN) return ruleType

        val features = extractFeatures(rawMessage)
        if (features.isEmpty()) return CaneMessageType.UNKNOWN

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        var tokenScore = 0.0
        var taulScore = 0.0

        for (feat in features) {
            val tokCount = prefs.getInt(PREFIX_TOKEN + feat, 0)
            val tauCount = prefs.getInt(PREFIX_TAUL + feat, 0)
            if (tokCount > tauCount) {
                tokenScore += (tokCount - tauCount).coerceAtMost(5)
            } else if (tauCount > tokCount) {
                taulScore += (tauCount - tokCount).coerceAtMost(5)
            }
        }

        return when {
            tokenScore >= 3.0 && tokenScore > taulScore + 1.5 -> CaneMessageType.PURCHY_TOKEN
            taulScore >= 3.0 && taulScore > tokenScore + 1.5 -> CaneMessageType.TAUL_RECEIPT
            else -> CaneMessageType.UNKNOWN
        }
    }

    /**
     * Records distinctive structural keywords from a user-saved SMS under its confirmed type.
     */
    fun learn(context: Context, rawMessage: String, confirmedType: CaneMessageType) {
        if (confirmedType == CaneMessageType.UNKNOWN || rawMessage.isBlank()) return
        val features = extractFeatures(rawMessage)
        if (features.isEmpty()) return

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val prefix = if (confirmedType == CaneMessageType.PURCHY_TOKEN) PREFIX_TOKEN else PREFIX_TAUL

        for (feat in features) {
            val key = prefix + feat
            val current = prefs.getInt(key, 0)
            editor.putInt(key, (current + 1).coerceAtMost(50))
        }
        editor.apply()
    }

    internal fun extractFeatures(rawMessage: String): Set<String> {
        val upper = rawMessage.uppercase(Locale.ENGLISH)
        val tokens = upper
            .replace(Regex("[0-9]+"), " ")
            .split(Regex("[^A-Z:/-]+"))
            .map { it.trim(':', '/', '-', ' ') }
            .filter { it.length >= 3 && it !in STOP_WORDS }

        return tokens.toSet()
    }
}
