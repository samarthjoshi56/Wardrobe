package com.samarthjoshi.wardrobe.recommendation

import android.content.Context
import android.util.Base64
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * Tiny on-device logistic ranker.
 * Eight signed INT8 weights are persisted as an 8-byte Base64 payload.
 * Feedback updates the weights with logistic SGD, then requantizes them.
 */
class QuantizedPreferenceModel(context: Context) {
    private val prefs = context.getSharedPreferences("wardrobe_ranker_v1", Context.MODE_PRIVATE)
    private val scale = 64f
    private val defaults = floatArrayOf(0.24f, 0.18f, 0.15f, 0.12f, 0.10f, 0.08f, 0.08f, 0.05f)

    private fun defaultWeights() = defaults.map { (it * scale).roundToInt().coerceIn(-127, 127) }.toIntArray()

    private fun quantized(): IntArray {
        val encoded = prefs.getString("weights_i8", null) ?: return defaultWeights()
        val bytes = runCatching { Base64.decode(encoded, Base64.NO_WRAP) }.getOrNull()
        return if (bytes?.size == FEATURE_COUNT) IntArray(FEATURE_COUNT) { bytes[it].toInt() }
        else defaultWeights()
    }

    fun score(features: FloatArray): Float {
        val weights = quantized()
        val logit = (0 until FEATURE_COUNT).sumOf { i ->
            (weights[i] / scale * features.getOrElse(i) { 0f }).toDouble()
        }.toFloat()
        return 1f / (1f + exp(-logit.coerceIn(-12f, 12f)))
    }

    fun learn(features: FloatArray, liked: Boolean) {
        val weights = quantized().map { it / scale }.toFloatArray()
        val target = if (liked) 1f else 0f
        val prediction = score(features)
        val error = target - prediction
        val learningRate = 0.12f
        for (i in 0 until FEATURE_COUNT) {
            val x = features.getOrElse(i) { 0f }.coerceIn(-1f, 1f)
            weights[i] = (weights[i] + learningRate * error * x).coerceIn(-1.5f, 1.5f)
        }
        val packed = ByteArray(FEATURE_COUNT) { i ->
            (weights[i] * scale).roundToInt().coerceIn(-127, 127).toByte()
        }
        prefs.edit()
            .putString("weights_i8", Base64.encodeToString(packed, Base64.NO_WRAP))
            .putInt("feedback_count", feedbackCount() + 1)
            .apply()
    }

    fun feedbackCount(): Int = prefs.getInt("feedback_count", 0)

    companion object { const val FEATURE_COUNT = 8 }
}
