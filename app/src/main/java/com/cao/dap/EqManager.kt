package com.cao.dap

import android.content.Context
import android.content.SharedPreferences
import android.media.audiofx.DynamicsProcessing
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.sqrt

/**
 * EQ đồ họa 10 dải dùng DynamicsProcessing (Android 9+), không phụ thuộc số dải
 * mà hãng máy cung cấp như Equalizer cũ. Có tự hạ đầu vào và limiter để khỏi méo tiếng.
 */
object EqManager {
    val freqsHz = listOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)
    const val MIN_DB = -12f
    const val MAX_DB = 12f

    data class Preset(val name: String, val gains: List<Float>)

    val presets = listOf(
        Preset("Phẳng", List(10) { 0f }),
        Preset("Zero:2 Bass", listOf(5f, 5f, 3.5f, 1.5f, 0f, 0f, -0.5f, -1f, 0.5f, 1f)),
        Preset("Bass Boost", listOf(7f, 6f, 4f, 2f, 0f, 0f, 0f, 0f, 0f, 0f)),
        Preset("Vui tai", listOf(5f, 4f, 2f, 0f, -2f, -2f, 0f, 2f, 4f, 4f)),
        Preset("Giọng hát", listOf(-2f, -1f, 0f, 1f, 3f, 4f, 3f, 1f, 0f, -1f)),
        Preset("Trữ tình", listOf(2f, 2f, 1.5f, 1f, 1f, 2f, 2f, 0f, -1f, -2f)),
        Preset("Rock", listOf(4f, 3f, 1f, -1f, -1f, 1f, 2f, 3f, 3f, 3f)),
        Preset("Acoustic", listOf(3f, 2f, 1f, 1f, 1f, 1f, 2f, 2f, 2f, 1f)),
        Preset("Treble", listOf(0f, 0f, 0f, 0f, 0f, 1f, 2f, 4f, 5f, 6f)),
    )

    private var dp: DynamicsProcessing? = null
    private var prefs: SharedPreferences? = null

    var ready by mutableStateOf(false); private set
    var enabled by mutableStateOf(false); private set
    var gains by mutableStateOf(List(10) { 0f }); private set
    var currentPreset by mutableIntStateOf(0); private set // -1 = tùy chỉnh

    fun attach(context: Context, sessionId: Int) {
        release()
        val p = context.getSharedPreferences("eq10", Context.MODE_PRIVATE)
        prefs = p
        enabled = p.getBoolean("enabled", false)
        gains = freqsHz.indices.map { p.getFloat("g_$it", 0f).coerceIn(MIN_DB, MAX_DB) }
        currentPreset = p.getInt("preset", 0)

        try {
            val config = DynamicsProcessing.Config.Builder(
                DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                2,
                true, freqsHz.size, // pre-EQ: 10 dải
                false, 0,           // không dùng nén đa dải
                false, 0,           // không dùng post-EQ
                true,               // limiter chống méo
            ).build()
            val d = DynamicsProcessing(0, sessionId, config)
            dp = d
            applyAll()
            d.enabled = enabled
            ready = true
        } catch (e: Exception) {
            dp = null
            ready = false
        }
    }

    private fun cutoff(i: Int): Float =
        if (i == freqsHz.lastIndex) 20000f
        else sqrt(freqsHz[i].toFloat() * freqsHz[i + 1].toFloat())

    private fun applyBand(i: Int) {
        dp?.setPreEqBandAllChannelsTo(i, DynamicsProcessing.EqBand(true, cutoff(i), gains[i]))
    }

    /** Hạ đầu vào theo dải tăng nhiều nhất, phần còn lại để limiter lo. */
    private fun applyHeadroom() {
        val d = dp ?: return
        val maxBoost = (gains.maxOrNull() ?: 0f).coerceAtLeast(0f)
        d.setInputGainAllChannelsTo(-maxBoost * 0.75f)
        d.setLimiterAllChannelsTo(
            DynamicsProcessing.Limiter(true, true, 0, 1f, 60f, 10f, -1f, 0f)
        )
    }

    private fun applyAll() {
        gains.indices.forEach { applyBand(it) }
        applyHeadroom()
    }

    fun toggleEnabled(on: Boolean) {
        enabled = on
        dp?.enabled = on
        prefs?.edit()?.putBoolean("enabled", on)?.apply()
    }

    fun changeBand(index: Int, db: Float) {
        val v = (Math.round(db * 2f) / 2f).coerceIn(MIN_DB, MAX_DB) // bước 0.5 dB
        gains = gains.toMutableList().also { it[index] = v }
        applyBand(index)
        applyHeadroom()
        currentPreset = -1
        save()
    }

    fun usePreset(index: Int) {
        gains = presets[index].gains
        applyAll()
        currentPreset = index
        save()
    }

    fun reset() = usePreset(0)

    private fun save() {
        val ed = prefs?.edit() ?: return
        gains.forEachIndexed { i, g -> ed.putFloat("g_$i", g) }
        ed.putInt("preset", currentPreset)
        ed.apply()
    }

    fun release() {
        dp?.release()
        dp = null
        ready = false
    }
}
