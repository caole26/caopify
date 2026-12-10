package com.cao.dap

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.sin

private val SPIRAL = Color(0xFF1A120E)

/**
 * Vẽ rái cá theo trạng thái, trong khung 108×108 (k là hệ số phóng).
 * - EAT: ngửa mặt lên ăn, hai tay đưa đồ ăn lên miệng, cục đá để dưới chân
 * - HONG: đứng thẳng dậy, ôm đá, ngó qua ngó lại
 * - RUB (no căng): tung hứng cục đá ghiền
 * - SLEEP: cuộn tròn ngủ trên tảng đá
 * - FAINT: nằm lăn ra, mắt xoáy
 */
internal fun DrawScope.drawOtter(
    mode: PetMode, ms: Long, bob: Float, chew: Float, tired: Boolean, k: Float = size.width / 108f,
) {
    scale(k, k, pivot = Offset.Zero) {
        when (mode) {
            PetMode.SLEEP -> drawOtterSleepingOnRock(ms)
            PetMode.FAINT -> translate(6f, 16f) {
                rotate(-80f, pivot = Offset(56f, 60f)) {
                    drawArt(OtterArt.base)
                    drawArt(OtterArt.headNone)
                    drawArt(OtterArt.sunflower)
                    for (c in listOf(Offset(46.4f, 21.2f), Offset(57.6f, 21.2f))) {
                        drawCircle(SPIRAL, 1.8f, c, style = Stroke(0.5f))
                        drawCircle(SPIRAL, 0.9f, c, style = Stroke(0.45f))
                    }
                    if (Season.isNoel) drawArt(OtterArt.scarf)
                    drawArt(OtterArt.arms)
                    drawArt(OtterArt.feet)
                }
                translate(32f, 20f) { drawArt(OtterArt.stone) } // cục đá lăn ra cạnh
            }
            else -> drawOtterStanding(mode, ms, bob, chew, tired)
        }
    }
}

private fun DrawScope.drawOtterStanding(mode: PetMode, ms: Long, bob: Float, chew: Float, tired: Boolean) {
    val breathe = 1f + 0.012f * sin(ms / 700.0).toFloat()
    val stretch = if (mode == PetMode.HONG) 1.04f else 1f // đứng dậy hóng thì vươn cao lên
    val blink = ms % 3800 < 140

    // Đang ăn thì cục đá đặt dưới chân
    if (mode == PetMode.EAT) translate(-12f, 41.4f) { drawArt(OtterArt.stone) }

    scale(1f, breathe * stretch, pivot = Offset(56f, 97f)) {
        drawArt(OtterArt.base)

        val headAngle = when (mode) {
            PetMode.EAT -> -7f + bob * 1.5f
            PetMode.HONG -> 9f * sin(ms / 650.0).toFloat()
            PetMode.RUB -> -3f * sin(ms / 450.0).toFloat()
            else -> if (tired) 5f else 0f
        }
        val headLift = if (mode == PetMode.EAT) -1f else 0f
        translate(0f, headLift) {
            rotate(headAngle, pivot = Offset(52f, 33f)) {
                val face = when {
                    mode == PetMode.RUB -> OtterArt.headHappy
                    blink || (tired && ms % 2400 < 900) -> OtterArt.headClosed
                    else -> OtterArt.headOpen
                }
                drawArt(face)
                drawArt(OtterArt.sunflower)
            }
        }

        if (Season.isNoel) drawArt(OtterArt.scarf) // khăn quàng đỏ mùa Noel

        when (mode) {
            PetMode.EAT -> translate(0f, -0.8f * chew) { drawArt(OtterArt.eatArms) }
            PetMode.RUB -> {
                // Tung hứng: đá bay lên theo đường parabol, tay nhún theo
                val ph = loop(ms, 900)
                val handDip = if (ph < 0.12f || ph > 0.88f) 0.8f else 0f
                translate(0f, handDip) { drawArt(OtterArt.arms) }
                val h = 4f * ph * (1f - ph)
                translate(2.5f * sin(ms / 900.0 * Math.PI).toFloat(), -17f * h) { drawArt(OtterArt.stone) }
            }
            else -> {
                drawArt(OtterArt.arms)
                drawArt(OtterArt.stone)
            }
        }
        drawArt(OtterArt.feet)
    }
}

/** Ngủ một mình: cuộn tròn trên tảng đá, giữa khung. */
private fun DrawScope.drawOtterSleepingOnRock(ms: Long) {
    val s = 1.6f
    translate(54f - 117f * s, 94f - 91f * s) {
        scale(s, s, pivot = Offset.Zero) {
            drawArt(OtterArt.rock)
            drawCurledOtter(ms)
            drawArt(OtterArt.pebble)
        }
    }
}
