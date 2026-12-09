package com.cao.dap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import android.media.audiofx.AudioEffect
import android.os.Handler
import android.os.Looper
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Service phát nhạc nền. Giữ ExoPlayer + MediaSession để có thông báo,
 * điều khiển ở màn hình khóa, nút tai nghe và Bluetooth.
 */
@OptIn(UnstableApi::class)
class PlaybackService : MediaSessionService() {

    private var session: MediaSession? = null
    private var exo: ExoPlayer? = null
    private val handler = Handler(Looper.getMainLooper())

    /** Cập nhật con capybara mỗi 15 giây (nghe nhạc thì nó được ăn). */
    private val petTick = object : Runnable {
        override fun run() {
            Pet.tick(exo?.isPlaying == true)
            handler.postDelayed(this, 15_000)
        }
    }

    /** Cao Launcher hỏi "đang phát gì?" khi quay về màn hình chính. */
    private val requestReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = broadcastNowPlaying()
    }

    /** Gửi bài đang phát cho Cao Launcher (cả bản release lẫn bản debug). */
    private fun broadcastNowPlaying(clear: Boolean = false) {
        val p = exo
        val meta = p?.currentMediaItem?.mediaMetadata
        val title = if (clear) "" else meta?.title?.toString().orEmpty()
        val artist = if (clear) "" else meta?.artist?.toString().orEmpty()
        val playing = !clear && p?.isPlaying == true
        for (pkg in LAUNCHER_PACKAGES) {
            sendBroadcast(Intent(ACTION_NOW_PLAYING).apply {
                setPackage(pkg)
                putExtra("title", title)
                putExtra("artist", artist)
                putExtra("playing", playing)
            })
        }
    }
    private var effectSessionId: Int = C.AUDIO_SESSION_ID_UNSET

    /** Báo cho app EQ ngoài (Wavelet, Poweramp EQ...) biết có phiên nhạc để gắn vào. */
    private fun announceSession(id: Int) {
        if (id == effectSessionId) return
        closeAnnouncedSession()
        if (id == C.AUDIO_SESSION_ID_UNSET || id == 0) return
        sendBroadcast(Intent(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION).apply {
            putExtra(AudioEffect.EXTRA_AUDIO_SESSION, id)
            putExtra(AudioEffect.EXTRA_PACKAGE_NAME, packageName)
            putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
        })
        effectSessionId = id
    }

    private fun closeAnnouncedSession() {
        if (effectSessionId == C.AUDIO_SESSION_ID_UNSET) return
        sendBroadcast(Intent(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION).apply {
            putExtra(AudioEffect.EXTRA_AUDIO_SESSION, effectSessionId)
            putExtra(AudioEffect.EXTRA_PACKAGE_NAME, packageName)
        })
        effectSessionId = C.AUDIO_SESSION_ID_UNSET
    }

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .setHandleAudioBecomingNoisy(true) // rút tai nghe thì tự dừng
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        // Gắn EQ vào audio session của player; nếu session đổi thì gắn lại.
        EqManager.attach(this, player.audioSessionId)
        announceSession(player.audioSessionId)
        exo = player
        Pet.load(this)
        handler.post(petTick)
        ContextCompat.registerReceiver(
            this, requestReceiver, IntentFilter(ACTION_REQUEST_NOW_PLAYING), ContextCompat.RECEIVER_EXPORTED
        )
        player.addListener(object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                if (events.containsAny(
                        Player.EVENT_MEDIA_ITEM_TRANSITION,
                        Player.EVENT_IS_PLAYING_CHANGED,
                        Player.EVENT_MEDIA_METADATA_CHANGED,
                    )
                ) broadcastNowPlaying()
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM) {
                    SleepTimer.onPausedAtEndOfItem()
                }
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                EqManager.attach(this@PlaybackService, audioSessionId)
                announceSession(audioSessionId)
            }
        })
        SleepTimer.player = player
        session = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = session?.player
        // Vuốt app khỏi recents: đang phát thì cứ phát tiếp, không thì tắt service.
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(petTick)
        Pet.tick(exo?.isPlaying == true)
        broadcastNowPlaying(clear = true)
        try { unregisterReceiver(requestReceiver) } catch (e: Exception) {}
        exo = null
        EqManager.release()
        SleepTimer.cancel()
        SleepTimer.player = null
        closeAnnouncedSession()
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }
}

const val ACTION_NOW_PLAYING = "com.cao.dap.NOW_PLAYING"
const val ACTION_REQUEST_NOW_PLAYING = "com.cao.dap.REQUEST_NOW_PLAYING"
private val LAUNCHER_PACKAGES = listOf("com.cao.olauncher", "com.cao.olauncher.debug")
