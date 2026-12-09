package com.cao.dap

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.exoplayer.ExoPlayer

/**
 * Hẹn giờ ngủ. Hết giờ thì nhỏ dần âm lượng trong 5 giây rồi dừng nhạc.
 * Chạy trong cùng tiến trình với PlaybackService nên vẫn hoạt động khi tắt màn hình.
 */
object SleepTimer {
    private val handler = Handler(Looper.getMainLooper())
    private val fadeToken = Any()
    private var fadeFrom: Float? = null

    /** PlaybackService gán vào khi khởi động. */
    var player: ExoPlayer? = null

    /** Thời điểm hết giờ theo SystemClock.elapsedRealtime(), 0 = không hẹn. */
    var endAt by mutableLongStateOf(0L); private set
    var endOfTrack by mutableStateOf(false); private set

    val active: Boolean get() = endAt > 0L || endOfTrack

    private val fire = Runnable { fadeOutAndPause() }

    fun start(minutes: Int) {
        cancel()
        val ms = minutes * 60_000L
        endAt = SystemClock.elapsedRealtime() + ms
        handler.postDelayed(fire, ms)
    }

    fun startEndOfTrack() {
        cancel()
        endOfTrack = true
        player?.pauseAtEndOfMediaItems = true
    }

    fun cancel() {
        handler.removeCallbacks(fire)
        handler.removeCallbacksAndMessages(fadeToken)
        fadeFrom?.let { player?.volume = it }
        fadeFrom = null
        endAt = 0L
        if (endOfTrack) player?.pauseAtEndOfMediaItems = false
        endOfTrack = false
    }

    fun remainingMs(now: Long = SystemClock.elapsedRealtime()): Long =
        if (endAt > 0L) (endAt - now).coerceAtLeast(0L) else 0L

    /** Gọi khi player tự dừng ở cuối bài (chế độ "hết bài này"). */
    fun onPausedAtEndOfItem() {
        if (!endOfTrack) return
        endOfTrack = false
        player?.pauseAtEndOfMediaItems = false
    }

    private fun fadeOutAndPause() {
        val p = player
        if (p == null) {
            endAt = 0L
            return
        }
        val start = p.volume
        fadeFrom = start
        val steps = 20
        val now = SystemClock.uptimeMillis()
        for (i in 1..steps) {
            handler.postAtTime({
                p.volume = start * (1f - i / steps.toFloat())
                if (i == steps) {
                    p.pause()
                    p.volume = start
                    fadeFrom = null
                    endAt = 0L
                }
            }, fadeToken, now + i * 250L)
        }
    }
}
