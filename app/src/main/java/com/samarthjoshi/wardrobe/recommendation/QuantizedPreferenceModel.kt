package com.samarthjoshi.wardrobe.recommendation

import android.content.Context
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * Tiny on-device logistic ranker.
 *
 * The persisted model is eight signed INT8 weights (8 bytes). Training uses
 * floating-point gradients, then quantizes weights back to INT8 after each
 * feedback event. No network, native runtime, or model download is required.
 */
class QuantizedPreferenceModel(context: Context) {
    private val prefs = context.getSharedPreferences("wardrobe_ranker_v1", Context.MODE_PRIVATE)
    private val scale = 64f
    private val defaults = floatArrayOf(0.24f, 0.18f, 0.15f, 0.12f, 0.10f, 0.08f, 0.08f, 0.05f)

    private fun quantized(): IntArray {
        val stored = prefs.getString("weights_i8", null) ?: return defaults.map { (it * scale).roundToInt().coerceIn(-127, 127) }.toIntArray()
        val values = stored.split(",").mapNotNull { it.toIntOrNull() }
        return if (values.size == FEATURE_COUNT) values.map { it.coerceIn(-127, 127) }.toIntArray()
        else defaults.map { (it * scale).roundToInt().coerceIn(-127, 127) }.toIntArray()
    }

    fun score(features: FloatArray): Float {
        val weights = quantized()
        val logit = (0 until FEATURE_COUNT).sumOf { i ->
            (weights[i] / scale * features.getOrElse(i) { 0f }).toDouble()
        }.toFloat()
        return (1f / (1f + exp(-logit.coerceIn(-12f, 12f))))
    }

    /** Online logistic-regression update from an explicit like/dislike signal. */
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
        val packed = weights.map { (it * scale).roundToInt().coerceIn(-127, 127) }
        prefs.edit().putString("weights_i8", packed.joinToString(",")).apply()
        prefs.edit().putInt("feedback_count", feedbackCount() + 1).apply()
    }

    fun feedbackCount(): Int = prefs.getInt("feedback_count", 0)

    companion object { const val FEATURE_COUNT = 8 }
}
