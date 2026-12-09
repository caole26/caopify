package com.cao.dap

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val FAVORITES_ID = -1L

class PlayerViewModel(app: Application) : AndroidViewModel(app) {

    private val libPrefs = app.getSharedPreferences("library", Context.MODE_PRIVATE)

    // ---------------- Yêu thích (bài mới gắn sao nằm trên cùng)
    var favorites by mutableStateOf(
        libPrefs.getString("favs", "").orEmpty().split(",").mapNotNull { it.toLongOrNull() }
    ); private set

    fun isFavorite(s: Song) = s.id in favorites

    val favoriteSongs: List<Song> get() = favorites.mapNotNull { byId[it] }

    fun favoritesAlbum() = Album(FAVORITES_ID, "Bài hát yêu thích", "Caopify", favoriteSongs)

    fun toggleFavorite(s: Song) {
        if (s.id in favorites) {
            favorites = favorites - s.id
            showNotice("Đã gỡ khỏi Yêu thích")
        } else {
            favorites = listOf(s.id) + favorites
            showNotice("Đã thêm vào Yêu thích")
        }
        libPrefs.edit().putString("favs", favorites.joinToString(",")).apply()
    }

    // ---------------- Thông báo trong app
    var notice by mutableStateOf<String?>(null); private set
    var noticeId by mutableIntStateOf(0); private set

    fun showNotice(msg: String) {
        notice = msg
        noticeId++
    }

    fun clearNotice(id: Int) {
        if (id == noticeId) notice = null
    }

    // ---------------- Câu nói chạy ở Trang chủ
    var quotes by mutableStateOf(QuoteRepo.cached(app)); private set

    fun refreshQuotes() {
        viewModelScope.launch {
            QuoteRepo.refreshIfStale(getApplication())?.let { quotes = it }
        }
    }

    /** Danh sách đang phát xuất phát từ đâu (album id, FAVORITES_ID...). */
    var queueSource by mutableStateOf<Long?>(null); private set

    // Tự quét lại khi có nhạc mới chép vào máy
    private var refreshJob: Job? = null
    private val mediaObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            if (!loaded) return
            refreshJob?.cancel()
            refreshJob = viewModelScope.launch {
                delay(1500)
                refresh()
            }
        }
    }

    var songs by mutableStateOf<List<Song>>(emptyList()); private set
    var albums by mutableStateOf<List<Album>>(emptyList()); private set
    var loaded by mutableStateOf(false); private set

    var current by mutableStateOf<Song?>(null); private set
    var isPlaying by mutableStateOf(false); private set
    var shuffle by mutableStateOf(false); private set
    var repeatMode by mutableIntStateOf(Player.REPEAT_MODE_OFF); private set
    var durationMs by mutableLongStateOf(0L); private set
    var formatInfo by mutableStateOf(""); private set

    private var byId: Map<Long, Song> = emptyMap()
    private var controller: MediaController? = null

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            sync(player)
        }
    }

    private val future = MediaController.Builder(
        app,
        SessionToken(app, ComponentName(app, PlaybackService::class.java))
    ).buildAsync()

    init {
        try {
            app.contentResolver.registerContentObserver(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, true, mediaObserver
            )
        } catch (e: Exception) {
        }
        future.addListener({
            try {
                val c = future.get()
                controller = c
                c.addListener(listener)
                sync(c)
            } catch (e: Exception) {
                // không kết nối được service, bỏ qua
            }
        }, ContextCompat.getMainExecutor(app))
    }

    private fun sync(p: Player) {
        isPlaying = p.playWhenReady &&
            (p.playbackState == Player.STATE_READY || p.playbackState == Player.STATE_BUFFERING)
        shuffle = p.shuffleModeEnabled
        repeatMode = p.repeatMode
        durationMs = p.duration.takeIf { it != C.TIME_UNSET } ?: 0L
        current = p.currentMediaItem?.mediaId?.toLongOrNull()?.let { byId[it] }
        val audio = p.currentTracks.groups.firstOrNull { it.type == C.TRACK_TYPE_AUDIO && it.isSelected }
        val fmt = audio?.let { g -> (0 until g.length).firstOrNull { g.isTrackSelected(it) }?.let { g.getTrackFormat(it) } }
        formatInfo = current?.let { describeFormat(fmt, it.mime) } ?: ""
    }

    fun refresh() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { MusicRepository.load(getApplication()) }
            byId = list.associateBy { it.id }
            songs = list
            albums = list.toAlbums()
            loaded = true
            reportSync(list)
            controller?.let { sync(it) }
        }
    }

    fun playQueue(list: List<Song>, index: Int, source: Long? = null) {
        val c = controller ?: return
        queueSource = source
        c.setMediaItems(list.map { it.toMediaItem() }, index, 0L)
        c.prepare()
        c.play()
    }

    fun playShuffled(list: List<Song>, source: Long? = null) {
        val c = controller ?: return
        if (list.isEmpty()) return
        queueSource = source
        c.shuffleModeEnabled = true
        c.setMediaItems(list.map { it.toMediaItem() }, list.indices.random(), 0L)
        c.prepare()
        c.play()
    }

    fun togglePlay() {
        val c = controller ?: return
        if (c.playWhenReady && c.playbackState != Player.STATE_ENDED) {
            c.pause()
        } else {
            if (c.playbackState == Player.STATE_IDLE) c.prepare()
            if (c.playbackState == Player.STATE_ENDED) c.seekTo(0L)
            c.play()
        }
    }

    fun next() { controller?.seekToNext() }
    fun previous() { controller?.seekToPrevious() }
    fun previousTrack() { controller?.seekToPreviousMediaItem() }
    fun seekTo(ms: Long) { controller?.seekTo(ms) }
    fun position(): Long = controller?.currentPosition ?: 0L

    fun toggleShuffle() {
        controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled }
    }

    fun cycleRepeat() {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    /** So với lần quét trước để báo "đã đồng bộ N bài". */
    private fun reportSync(list: List<Song>) {
        val ids = list.map { it.id }.toSet()
        val raw = libPrefs.getString("known", null)
        if (raw == null) {
            if (ids.isNotEmpty()) showNotice("Đã đồng bộ ${ids.size} bài hát")
        } else {
            val known = raw.split(",").mapNotNull { it.toLongOrNull() }.toSet()
            val added = ids.count { it !in known }
            val removed = known.count { it !in ids }
            when {
                added > 0 && removed > 0 -> showNotice("Đã đồng bộ $added bài mới, gỡ $removed bài")
                added > 0 -> showNotice("Đã đồng bộ $added bài hát mới")
                removed > 0 -> showNotice("Đã gỡ $removed bài khỏi thư viện")
            }
        }
        libPrefs.edit().putString("known", ids.joinToString(",")).apply()
    }

    override fun onCleared() {
        try {
            getApplication<Application>().contentResolver.unregisterContentObserver(mediaObserver)
        } catch (e: Exception) {
        }
        MediaController.releaseFuture(future)
        super.onCleared()
    }
}
