package com.cao.dap

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import kotlinx.coroutines.delay
import kotlin.random.Random
import androidx.compose.foundation.lazy.grid.items as gridItems

// ---------------------------------------------------------------- Màu & theme

// Capy Mode (easter egg 5) đổi tông xanh lá sang màu lông capybara.
// Màu theo theme: mặc định (xanh Spotify), Capy (nâu cam), Giáng sinh (đỏ + xanh thông)
private fun themed(default: Long, capy: Long, noel: Long) =
    Color(if (CapyMode.noel) noel else if (CapyMode.on) capy else default)
private val Green: Color get() = themed(0xFF1ED760, 0xFFE39A55, 0xFFE5484D)
private val Bg: Color get() = themed(0xFF121212, 0xFF17110C, 0xFF0D1511)
private val CardBg: Color get() = themed(0xFF181818, 0xFF1F1711, 0xFF13201A)
private val Elevated: Color get() = themed(0xFF282828, 0xFF33261C, 0xFF1E3327)
private val Muted: Color get() = themed(0xFFB3B3B3, 0xFFC9B6A3, 0xFFB9CBBF)

@Composable
fun DapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Green,
            onPrimary = Color.Black,
            background = Bg,
            onBackground = Color.White,
            surface = CardBg,
            onSurface = Color.White,
            surfaceVariant = Elevated,
            onSurfaceVariant = Muted,
        ),
        content = content,
    )
}

/** Màu riêng cho mỗi album/nghệ sĩ khi không có ảnh bìa (ví dụ file WAV). */
private fun albumColor(name: String): Color {
    val hue = ((name.hashCode() and 0x7fffffff) % 360).toFloat()
    return Color.hsv(hue, 0.6f, 0.55f)
}

private fun Color.darken(f: Float) = Color(red * f, green * f, blue * f, alpha)

@Composable
private fun rememberArtColor(song: Song): Color {
    val context = LocalContext.current
    val fallback = albumColor(song.album)
    val color by produceState(fallback, song.albumId) {
        value = ArtCache.color(context, song)?.let { Color(it) } ?: fallback
    }
    return color
}

// ---------------------------------------------------------------- Root

private fun hasAudioPermission(context: Context): Boolean {
    val perm = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    return ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
}

@Composable
fun App(vm: PlayerViewModel = viewModel()) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(hasAudioPermission(context)) }
    val request = remember {
        if (Build.VERSION.SDK_INT >= 33) {
            arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        granted = hasAudioPermission(context)
        if (granted) vm.refresh()
    }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    // Quét nhạc ngay trong lúc màn chào đang chạy
    LaunchedEffect(Unit) {
        if (granted) vm.refresh()
    }

    if (showSplash) {
        SplashScreen { showSplash = false }
        return
    }

    LaunchedEffect(Unit) {
        if (!granted) {
            launcher.launch(request)
        } else {
            val p = context.getSharedPreferences("weather", Context.MODE_PRIVATE)
            val hasLoc = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            if (!hasLoc && !p.getBoolean("asked", false)) {
                p.edit().putBoolean("asked", true).apply()
                locLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .systemBarsPadding()
    ) {
        if (granted) {
            MainScreen(vm)
        } else {
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Caopify", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Green)
                Spacer(Modifier.height(12.dp))
                Text("Cần quyền đọc nhạc trong máy để quét thư viện.", color = Muted)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { launcher.launch(request) },
                    colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.Black),
                ) { Text("Cấp quyền", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ---------------------------------------------------------------- Khung chính

@Composable
private fun MainScreen(vm: PlayerViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var openAlbumId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var showEq by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }

    val openAlbum = if (openAlbumId == FAVORITES_ID) vm.favoritesAlbum() else vm.albums.firstOrNull { it.id == openAlbumId }
    val onOpenAlbum: (Album) -> Unit = { openAlbumId = it.id }

    // Đăng ký sau thì ưu tiên cao hơn.
    BackHandler(enabled = tab != 0 && openAlbum == null) { tab = 0 }
    BackHandler(enabled = openAlbum != null) { openAlbumId = null }
    BackHandler(enabled = showPlayer) { showPlayer = false }
    BackHandler(enabled = showEq) { showEq = false }
    BackHandler(enabled = showSettings) { showSettings = false }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    !vm.loaded -> Centered("Đang quét nhạc…")
                    vm.songs.isEmpty() -> Centered("Chưa thấy bài nào. Chép nhạc vào máy rồi mở lại app.")
                    openAlbum != null -> AlbumScreen(openAlbum, vm) { openAlbumId = null }
                    tab == 0 -> HomeScreen(vm, onOpenAlbum)
                    tab == 1 -> SearchScreen(vm, query, { query = it }, onOpenAlbum)
                    else -> LibraryScreen(vm, onOpenAlbum) { showSettings = true }
                }
            }
            if (vm.current != null) {
                MiniPlayer(vm) { showPlayer = true }
            }
            BottomNav(tab) {
                tab = it
                openAlbumId = null
            }
        }

        if (showPlayer && vm.current != null) {
            NowPlaying(vm, onOpenEq = { showEq = true }) { showPlayer = false }
        }
        if (showEq) {
            EqScreen { showEq = false }
        }
        if (showSettings) {
            SettingsScreen { showSettings = false }
        }

        if (EasterEggs.walkId > 0) {
            key(EasterEggs.walkId) { CapyWalk { EasterEggs.walkId = 0 } }
        }
        if (EasterEggs.rainId > 0) {
            key(EasterEggs.rainId) { CapyRain { EasterEggs.rainId = 0 } }
        }

        vm.notice?.let { msg ->
            NoticeBanner(msg, Modifier.align(Alignment.TopCenter))
        }
        LaunchedEffect(vm.noticeId) {
            val id = vm.noticeId
            if (vm.notice != null) {
                delay(2800)
                vm.clearNotice(id)
            }
        }
    }
}

@Composable
private fun NoticeBanner(text: String, modifier: Modifier) {
    Row(
        modifier
            .padding(top = 12.dp, start = 24.dp, end = 24.dp)
            .shadow(12.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Green)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FavoritesArt(modifier: Modifier, iconSize: Int, shape: Shape = RoundedCornerShape(4.dp)) {
    Box(
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF0E7A35), Green, Color(0xFFB7F5CF)))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(iconSize.dp))
    }
}

@Composable
private fun StarButton(vm: PlayerViewModel, song: Song, size: Int = 20) {
    val fav = vm.isFavorite(song)
    IconButton(onClick = { vm.toggleFavorite(song) }) {
        Icon(
            if (fav) Icons.Default.Star else Icons.Default.StarBorder,
            contentDescription = if (fav) "Bỏ yêu thích" else "Yêu thích",
            tint = if (fav) Green else Muted,
            modifier = Modifier.size(size.dp),
        )
    }
}

@Composable
private fun BottomNav(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        "Trang chủ" to Icons.Default.Home,
        "Tìm kiếm" to Icons.Default.Search,
        "Thư viện" to Icons.Default.LibraryMusic,
    )
    NavigationBar(
        containerColor = Color.Black,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        items.forEachIndexed { i, (label, icon) ->
            NavigationBarItem(
                selected = selected == i,
                onClick = { onSelect(i) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedIconColor = Muted,
                    unselectedTextColor = Muted,
                    indicatorColor = Color.Transparent,
                ),
            )
        }
    }
}

@Composable
private fun Centered(text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Muted)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 12.dp),
    )
}

@Composable
private fun appVersion(): String {
    val context = LocalContext.current
    return remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}

@Composable
private fun VersionFooter() {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Caopify v${appVersion()}", fontSize = 12.sp, color = Muted, textAlign = TextAlign.Center)
        Text(
            "Inspirational quotes provided by ZenQuotes API",
            fontSize = 11.sp,
            color = Muted.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 4.dp)
                .clickable {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://zenquotes.io/")))
                    } catch (e: Exception) {
                    }
                },
        )
    }
}

private fun greeting(): String = Greeting.title()

// ---------------------------------------------------------------- Trang chủ

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeScreen(vm: PlayerViewModel, onOpenAlbum: (Album) -> Unit) {
    val currentId = vm.current?.id
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            val context = LocalContext.current
            Text(
                greeting(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                        onLongClick = {
                            CapyMode.toggle(context)
                            vm.showNotice(if (CapyMode.on) "Capy Mode: bật" else "Capy Mode: tắt")
                        },
                    ),
            )
        }
        item { QuoteTicker(vm) }
        item {
            Column(
                Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                (listOf<Album?>(null) + vm.albums.take(5)).chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { a ->
                            if (a == null) {
                                FavQuickTile(Modifier.weight(1f)) { onOpenAlbum(vm.favoritesAlbum()) }
                            } else {
                                QuickTile(a, Modifier.weight(1f)) { onOpenAlbum(a) }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        item { SectionTitle("Album của bạn") }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(vm.albums, key = { it.id }) { a -> AlbumCard(a) { onOpenAlbum(a) } }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { SectionTitle("Tất cả bài hát") }
                PlayCircle(playing = false, size = 48) { vm.playShuffled(vm.songs) }
            }
        }
        itemsIndexed(vm.songs, key = { _, s -> s.id }) { i, s ->
            SongRow(s, s.id == currentId, vm) { vm.playQueue(vm.songs, i) }
        }
        item { VersionFooter() }
    }
}

/**
 * Câu nói ở Trang chủ: mỗi lần một câu, tự sang câu khác sau 15 giây.
 * Vuốt ngang để lướt nhanh, chạm để xem nguyên câu.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun QuoteTicker(vm: PlayerViewModel) {
    LaunchedEffect(Unit) { vm.refreshQuotes() }
    val picks = remember(vm.quotes) {
        val base = vm.quotes.shuffled().take(12).toMutableList()
        if (base.isNotEmpty() && Random.nextInt(4) == 0) base[Random.nextInt(base.size)] = CAPY_QUOTES.random()
        base
    }
    if (picks.isEmpty()) return

    val n = picks.size
    val start = 5000 - (5000 % n)
    val pager = rememberPagerState(initialPage = start, pageCount = { 10_000 })
    var opened by remember { mutableStateOf<Quote?>(null) }

    // Mỗi câu ở lại 15 giây; vuốt tay thì đếm lại từ đầu.
    LaunchedEffect(pager.currentPage) {
        delay(15_000)
        if (!pager.isScrollInProgress) pager.animateScrollToPage(pager.currentPage + 1)
    }

    HorizontalPager(
        state = pager,
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        pageSpacing = 24.dp,
    ) { page ->
        val q = picks[page % n]
        TimeMarquee(
            "“${q.text}”  — ${q.author}",
            color = Muted,
            fontSize = 13.sp,
            fontStyle = FontStyle.Italic,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { opened = q },
        )
    }

    opened?.let { q ->
        AlertDialog(
            onDismissRequest = { opened = null },
            containerColor = Elevated,
            text = {
                Column {
                    Text(
                        "“${q.text}”",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 26.sp,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("— ${q.author}", color = Green, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                TextButton(onClick = { opened = null }) { Text("Đóng", color = Muted) }
            },
        )
    }
}

@Composable
private fun FavQuickTile(modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .height(56.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FavoritesArt(Modifier.size(56.dp), 24, RoundedCornerShape(0.dp))
        Text(
            "Bài hát yêu thích", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun QuickTile(album: Album, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier
            .height(56.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Artwork(album.songs.first(), 128, Modifier.size(56.dp), RoundedCornerShape(0.dp))
        Text(
            album.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun AlbumCard(album: Album, onClick: () -> Unit) {
    Column(Modifier.width(140.dp).clickable(onClick = onClick)) {
        Artwork(album.songs.first(), 400, Modifier.size(140.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            album.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Text(album.artist, fontSize = 12.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ---------------------------------------------------------------- Tìm kiếm

@Composable
private fun SearchScreen(
    vm: PlayerViewModel,
    query: String,
    onQuery: (String) -> Unit,
    onOpenAlbum: (Album) -> Unit,
) {
    val q = query.trim().lowercase()
    LaunchedEffect(q) {
        if (q == "capybara" || q == "capy") EasterEggs.rain()
    }
    val currentId = vm.current?.id
    val songs = remember(vm.songs, q) {
        if (q.isEmpty()) emptyList() else vm.songs.filter {
            it.title.lowercase().contains(q) || it.artist.lowercase().contains(q) || it.album.lowercase().contains(q)
        }
    }
    val albums = remember(vm.albums, q) {
        if (q.isEmpty()) emptyList() else vm.albums.filter {
            it.name.lowercase().contains(q) || it.artist.lowercase().contains(q)
        }
    }
    val artists = remember(vm.songs) { vm.songs.map { it.artist }.distinct().sortedBy { it.lowercase() } }

    Column(Modifier.fillMaxSize()) {
        Text(
            "Tìm kiếm", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White,
            modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 16.dp),
        )
        TextField(
            value = query,
            onValueChange = onQuery,
            singleLine = true,
            placeholder = { Text("Bạn muốn nghe gì?", color = Color(0xFF535353)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Black) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQuery("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Xóa", tint = Color.Black)
                    }
                }
            },
            shape = RoundedCornerShape(6.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )

        if (q.isEmpty()) {
            Text(
                "Duyệt theo nghệ sĩ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White,
                modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 12.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                gridItems(artists) { artist ->
                    Box(
                        Modifier
                            .height(96.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(albumColor(artist))
                            .clickable { onQuery(artist) }
                            .padding(12.dp),
                    ) {
                        Text(
                            artist, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp)) {
                items(albums, key = { "a${it.id}" }) { a -> AlbumRow(a) { onOpenAlbum(a) } }
                itemsIndexed(songs, key = { _, s -> "s${s.id}" }) { i, s ->
                    SongRow(s, s.id == currentId, vm) { vm.playQueue(songs, i) }
                }
                if (albums.isEmpty() && songs.isEmpty()) {
                    item {
                        Text(
                            "Không tìm thấy \"$query\"", color = Muted,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Thư viện

@Composable
private fun LibraryScreen(vm: PlayerViewModel, onOpenAlbum: (Album) -> Unit, onOpenSettings: () -> Unit) {
    var filter by rememberSaveable { mutableIntStateOf(0) }
    val currentId = vm.current?.id

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.padding(start = 16.dp, top = 20.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).background(Green),
                contentAlignment = Alignment.Center,
            ) { Text("C", color = Color.Black, fontWeight = FontWeight.Black) }
            Spacer(Modifier.width(12.dp))
            Text("Thư viện", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.weight(1f))
            var taps by remember { mutableIntStateOf(0) }
            Text(
                "v${appVersion()}", fontSize = 12.sp, color = Muted,
                modifier = Modifier
                    .padding(end = 4.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        taps++
                        when {
                            taps >= 7 -> {
                                taps = 0
                                EasterEggs.walk()
                            }
                            taps >= 4 -> vm.showNotice("Còn ${7 - taps} lần nữa…")
                        }
                    },
            )
            IconButton(onClick = onOpenSettings, modifier = Modifier.padding(end = 4.dp)) {
                Icon(Icons.Default.Settings, contentDescription = "Cài đặt", tint = Color.White)
            }
        }
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("Album", filter == 0) { filter = 0 }
            Pill("Bài hát", filter == 1) { filter = 1 }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAlbum(vm.favoritesAlbum()) }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FavoritesArt(Modifier.size(56.dp), 26)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Bài hát yêu thích", color = Color.White, fontSize = 15.sp)
                        Text("Playlist • ${vm.favoriteSongs.size} bài", color = Muted, fontSize = 12.sp)
                    }
                }
            }
            if (filter == 0) {
                items(vm.albums, key = { it.id }) { a -> AlbumRow(a) { onOpenAlbum(a) } }
            } else {
                itemsIndexed(vm.songs, key = { _, s -> s.id }) { i, s ->
                    SongRow(s, s.id == currentId, vm) { vm.playQueue(vm.songs, i) }
                }
            }
        }
    }
}

@Composable
private fun Pill(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text,
        fontSize = 13.sp,
        color = if (selected) Color.Black else Color.White,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Green else Elevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    )
}

@Composable
private fun AlbumRow(album: Album, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Artwork(album.songs.first(), 160, Modifier.size(56.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                album.name, color = Color.White, fontSize = 15.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                "Album • ${album.artist} • ${album.songs.size} bài", color = Muted, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SongRow(song: Song, active: Boolean, vm: PlayerViewModel, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Artwork(song, 128, Modifier.size(48.dp), RoundedCornerShape(2.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                song.title, fontSize = 15.sp,
                color = if (active) Green else Color.White,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                song.artist, fontSize = 12.sp, color = Muted,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        StarButton(vm, song)
        Text(fmt(song.durationMs), fontSize = 12.sp, color = Muted)
    }
}

// ---------------------------------------------------------------- Album

@Composable
private fun AlbumScreen(album: Album, vm: PlayerViewModel, onBack: () -> Unit) {
    val isFav = album.id == FAVORITES_ID
    val first = album.songs.firstOrNull()
    val accent = if (isFav || first == null) Color(0xFF0E7A35) else rememberArtColor(first)
    val currentId = vm.current?.id
    val thisPlaying = vm.isPlaying && vm.queueSource == album.id
    val totalMin = album.songs.sumOf { it.durationMs } / 60000

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(accent, Bg)))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = Color.White)
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val artMod = Modifier.size(220.dp).shadow(24.dp, RoundedCornerShape(4.dp))
                    if (isFav) {
                        FavoritesArt(artMod, 88)
                    } else if (first != null) {
                        Artwork(first, 600, artMod)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(album.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text(album.artist, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Text(
                    "${if (isFav) "Playlist" else "Album"} • ${album.songs.size} bài • $totalMin phút",
                    fontSize = 12.sp, color = Muted,
                )
                if (album.songs.isNotEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { vm.playShuffled(album.songs, album.id) }) {
                            Icon(Icons.Default.Shuffle, contentDescription = "Phát ngẫu nhiên", tint = Muted)
                        }
                        Spacer(Modifier.weight(1f))
                        PlayCircle(playing = thisPlaying, size = 56) {
                            if (vm.queueSource == album.id && vm.current != null) vm.togglePlay()
                            else vm.playQueue(album.songs, 0, album.id)
                        }
                    }
                }
            }
        }
        if (album.songs.isEmpty()) {
            item {
                Text(
                    "Chưa có bài nào. Bấm ngôi sao cạnh bài hát để thêm vào đây.",
                    color = Muted, fontSize = 14.sp,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
        itemsIndexed(album.songs, key = { _, s -> s.id }) { i, s ->
            if (isFav) {
                SongRow(s, s.id == currentId, vm) { vm.playQueue(album.songs, i, album.id) }
            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { vm.playQueue(album.songs, i, album.id) }
                        .padding(start = 16.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            s.title, fontSize = 15.sp,
                            color = if (s.id == currentId) Green else Color.White,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Text(s.artist, fontSize = 12.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    StarButton(vm, s)
                    Text(fmt(s.durationMs), fontSize = 12.sp, color = Muted, modifier = Modifier.padding(end = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun PlayCircle(playing: Boolean, size: Int, onClick: () -> Unit) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(Green).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (playing) "Tạm dừng" else "Phát",
            tint = Color.Black,
            modifier = Modifier.size((size * 0.55f).dp),
        )
    }
}

// ---------------------------------------------------------------- Ảnh bìa

@Composable
internal fun Artwork(
    song: Song?,
    px: Int,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(4.dp),
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, song?.albumId, px) {
        value = if (song == null) null else ArtCache.get(context, song, px)
    }
    val base = albumColor(song?.album ?: "")
    Box(
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(base, base.darken(0.45f)))),
        contentAlignment = Alignment.Center,
    ) {
        val b = bitmap
        if (b != null) {
            Image(
                bitmap = b.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(
                Icons.Default.MusicNote, contentDescription = null,
                tint = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.fillMaxSize(0.4f),
            )
        }
    }
}

// ---------------------------------------------------------------- Trình phát

@Composable
private fun MiniPlayer(vm: PlayerViewModel, onOpen: () -> Unit) {
    val song = vm.current ?: return
    val accent = rememberArtColor(song)
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(song.id) {
        while (true) {
            val d = if (vm.durationMs > 0) vm.durationMs else song.durationMs
            progress = if (d > 0) vm.position().toFloat() / d else 0f
            delay(500)
        }
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    Box(
        Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .fillMaxWidth()
            .graphicsLayer { translationX = dragX * 0.5f }
            .clip(RoundedCornerShape(8.dp))
            .background(accent.darken(0.55f))
            .swipeTrack(onNext = { vm.next() }, onPrev = { vm.previousTrack() }) { dragX = it }
            .clickable(onClick = onOpen),
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Artwork(song, 128, Modifier.size(40.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    song.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(song.artist, fontSize = 12.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = { vm.togglePlay() }) {
                Icon(
                    if (vm.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (vm.isPlaying) "Tạm dừng" else "Phát",
                    tint = Color.White,
                )
            }
        }
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 8.dp)
                .fillMaxWidth()
                .height(2.dp)
                .background(Color.White.copy(alpha = 0.2f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(Color.White),
            )
        }
    }
}

@Composable
private fun NowPlaying(vm: PlayerViewModel, onOpenEq: () -> Unit, onClose: () -> Unit) {
    val song = vm.current ?: return
    val accent = rememberArtColor(song)

    var position by remember { mutableLongStateOf(0L) }
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableFloatStateOf(0f) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var showTimer by remember { mutableStateOf(false) }

    LaunchedEffect(song.id) {
        while (true) {
            if (!dragging) position = vm.position()
            now = SystemClock.elapsedRealtime()
            delay(400)
        }
    }

    if (showTimer) {
        SleepTimerDialog { showTimer = false }
    }

    val duration = (if (vm.durationMs > 0) vm.durationMs else song.durationMs).coerceAtLeast(1L)
    val shown = if (dragging) dragValue.toLong() else position

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(accent.darken(0.85f), Bg)))
            .pointerInput(Unit) {}
            .padding(horizontal = 24.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Đóng", tint = Color.White)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "ĐANG PHÁT TỪ ALBUM", fontSize = 10.sp, letterSpacing = 1.sp,
                    color = Color.White.copy(alpha = 0.7f),
                )
                Text(
                    song.album, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                if (SleepTimer.endOfTrack) {
                    Text("Dừng khi hết bài này", fontSize = 11.sp, color = Green)
                } else if (SleepTimer.endAt > 0L) {
                    Text("Tắt sau ${fmt(SleepTimer.remainingMs(now))}", fontSize = 11.sp, color = Green)
                }
            }
            IconButton(onClick = { showTimer = true }) {
                Icon(
                    Icons.Default.Bedtime, contentDescription = "Hẹn giờ ngủ",
                    tint = if (SleepTimer.active) Green else Color.White,
                )
            }
            IconButton(onClick = onOpenEq) {
                Icon(
                    Icons.Default.Equalizer, contentDescription = "Equalizer",
                    tint = if (EqManager.enabled) Green else Color.White,
                )
            }
        }

        Spacer(Modifier.weight(0.6f))
        var dragX by remember { mutableFloatStateOf(0f) }
        VinylWithPet(
            song,
            playing = vm.isPlaying,
            favorite = vm.isFavorite(song),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .graphicsLayer {
                    translationX = dragX * 0.6f
                    alpha = 1f - (kotlin.math.abs(dragX) / 1200f).coerceIn(0f, 0.5f)
                }
                .swipeTrack(onNext = { vm.next() }, onPrev = { vm.previousTrack() }) { dragX = it },
        )
        Spacer(Modifier.height(32.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    song.title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(song.artist, fontSize = 16.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            StarButton(vm, song, 28)
        }
        if (vm.formatInfo.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                vm.formatInfo,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Green,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Green.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }

        Spacer(Modifier.height(16.dp))
        Slider(
            value = shown.toFloat().coerceIn(0f, duration.toFloat()),
            onValueChange = { dragging = true; dragValue = it },
            onValueChangeFinished = {
                vm.seekTo(dragValue.toLong())
                position = dragValue.toLong()
                dragging = false
            },
            valueRange = 0f..duration.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color.White.copy(alpha = 0.25f),
            ),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(fmt(shown), fontSize = 11.sp, color = Muted)
            Text(fmt(duration), fontSize = 11.sp, color = Muted)
        }

        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { vm.toggleShuffle() }) {
                Icon(
                    Icons.Default.Shuffle, contentDescription = "Trộn bài",
                    tint = if (vm.shuffle) Green else Color.White,
                )
            }
            IconButton(onClick = { vm.previous() }, modifier = Modifier.size(56.dp)) {
                Icon(
                    Icons.Default.SkipPrevious, contentDescription = "Bài trước",
                    tint = Color.White, modifier = Modifier.size(40.dp),
                )
            }
            Box(
                Modifier.size(68.dp).clip(CircleShape).background(Color.White).clickable { vm.togglePlay() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (vm.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (vm.isPlaying) "Tạm dừng" else "Phát",
                    tint = Color.Black,
                    modifier = Modifier.size(38.dp),
                )
            }
            IconButton(onClick = { vm.next() }, modifier = Modifier.size(56.dp)) {
                Icon(
                    Icons.Default.SkipNext, contentDescription = "Bài sau",
                    tint = Color.White, modifier = Modifier.size(40.dp),
                )
            }
            IconButton(onClick = { vm.cycleRepeat() }) {
                Icon(
                    if (vm.repeatMode == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                    contentDescription = "Lặp lại",
                    tint = if (vm.repeatMode == Player.REPEAT_MODE_OFF) Color.White else Green,
                )
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun SleepTimerDialog(onDismiss: () -> Unit) {
    val options = listOf(5, 15, 30, 45, 60, 90)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Elevated,
        title = { Text("Hẹn giờ ngủ", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                options.forEach { m ->
                    Text(
                        "$m phút", color = Color.White, fontSize = 16.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { SleepTimer.start(m); onDismiss() }
                            .padding(vertical = 12.dp),
                    )
                }
                Text(
                    "Hết bài này", color = Color.White, fontSize = 16.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { SleepTimer.startEndOfTrack(); onDismiss() }
                        .padding(vertical = 12.dp),
                )
                if (SleepTimer.active) {
                    Text(
                        "Tắt hẹn giờ", color = Green, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { SleepTimer.cancel(); onDismiss() }
                            .padding(vertical = 12.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng", color = Muted) }
        },
    )
}

// ---------------------------------------------------------------- Helpers

private fun fmt(ms: Long): String {
    val total = ms / 1000
    return "%d:%02d".format(total / 60, total % 60)
}
