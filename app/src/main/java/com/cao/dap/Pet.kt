package com.cao.dap

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Calendar
import kotlin.math.max

data class Food(val name: String, val emoji: String)

fun isNightHour(hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) = hour >= 23 || hour < 7

/**
 * Con capybara ảo. Không chết, chỉ đói và mệt:
 * - No: tụt hết trong khoảng 36 giờ, nghe nhạc thì được ăn (mỗi phút một miếng).
 * - Năng lượng: thức thì tụt, ban đêm nghỉ thì hồi, nghe nhạc thâu đêm thì tụt nhanh.
 * - Cạn một trong hai thì xỉu; mở app là tỉnh lại và ăn bù.
 * Chỉ số tính theo thời gian thật nên vắng app lâu vẫn đúng.
 */
object Pet {
    var fullness by mutableFloatStateOf(70f); private set
    var energy by mutableFloatStateOf(80f); private set
    var fainted by mutableStateOf(false); private set

    /** Thời điểm vừa được hồi tỉnh (để capybara chào bro). */
    var revivedAt by mutableLongStateOf(0L); private set

    private var last = 0L
    private var prefs: SharedPreferences? = null

    fun load(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("pet", Context.MODE_PRIVATE)
        prefs = p
        fullness = p.getFloat("full", 70f)
        energy = p.getFloat("energy", 80f)
        fainted = p.getBoolean("fainted", false)
        last = p.getLong("last", System.currentTimeMillis())
    }

    /** Gọi mỗi khi mở app: tính phần thời gian vắng mặt, xỉu thì cho tỉnh. */
    fun onAppOpen(context: Context) {
        load(context)
        tick(playing = false)
        if (fainted) {
            fainted = false
            fullness = max(fullness, 45f)
            energy = max(energy, 45f)
            revivedAt = System.currentTimeMillis()
            save()
        }
    }

    fun tick(playing: Boolean) {
        val now = System.currentTimeMillis()
        if (last == 0L) last = now
        val dtH = (now - last).coerceAtLeast(0L) / 3_600_000f
        last = now
        if (dtH <= 0f) return

        val night = isNightHour()
        fullness -= dtH * (100f / 36f)
        if (playing) fullness += dtH * 180f // 3 điểm mỗi phút nghe

        val energyRate = when {
            dtH > 1f -> 4f            // vắng lâu: có thức có ngủ, tính trung bình
            playing && night -> -12f  // nghe nhạc thâu đêm
            playing -> -4f
            night -> 15f              // đêm yên tĩnh thì ngủ
            else -> -2f
        }
        energy += dtH * energyRate

        fullness = fullness.coerceIn(0f, 100f)
        energy = energy.coerceIn(0f, 100f)
        if (fullness <= 0f || energy <= 0f) fainted = true
        save()
    }

    private fun save() {
        prefs?.edit()
            ?.putFloat("full", fullness)
            ?.putFloat("energy", energy)
            ?.putBoolean("fainted", fainted)
            ?.putLong("last", last)
            ?.apply()
    }
}
