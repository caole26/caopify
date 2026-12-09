package com.cao.dap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// ---------------------------------------------------------------- Đĩa than + capybara

@Composable
fun VinylWithPet(song: Song, playing: Boolean, favorite: Boolean, modifier: Modifier = Modifier) {
    var angle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var prev = withFrameMillis { it }
        while (true) {
            withFrameMillis { now ->
                angle = (angle + (now - prev) * 0.2f) % 360f // khoảng 33 vòng/phút
                prev = now
            }
        }
    }

    BoxWithConstraints(modifier) {
        val disc = maxWidth * 0.84f
        Box(
            Modifier
                .size(disc)
                .align(Alignment.TopStart)
                .graphicsLayer { rotationZ = angle },
        ) { VinylDisc(song, disc.value) }

        // Vệt sáng đứng yên trên mặt đĩa cho có cảm giác đĩa đang quay
        Box(
            Modifier
                .size(disc)
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.White.copy(alpha = 0.05f), Color.Transparent),
                    ),
                ),
        )

        PetCapybara(
            song, playing, favorite,
            Modifier
                .size(maxWidth * 0.5f)
                .align(Alignment.BottomEnd)
                .offset(x = 6.dp, y = 10.dp),
        )
    }
}

@Composable
private fun VinylDisc(song: Song, discDp: Float) {
    Box(Modifier.fillMaxSize().clip(CircleShape).background(Color(0xFF0E0E0E)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            for (i in 0..22) {
                drawCircle(
                    Color.White.copy(alpha = 0.03f + (i % 3) * 0.015f),
                    radius = r * (0.4f + i * 0.026f),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            drawCircle(Color.White.copy(alpha = 0.12f), radius = r * 0.995f, style = Stroke(width = 1.5.dp.toPx()))
        }
        Artwork(song, 400, Modifier.size((discDp * 0.38f).dp), CircleShape)
        Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF0E0E0E)))
    }
}

// ---------------------------------------------------------------- Capybara

private enum class PetMode { EAT, RUB, IDLE, HUNGRY, SLEEP, FAINT }

@Composable
fun PetCapybara(song: Song, playing: Boolean, favorite: Boolean, modifier: Modifier = Modifier) {
    val ms by rememberElapsedMs()
    val food = remember(song.id) { FOODS.random() }
    val context = LocalContext.current
    val weather = remember { WeatherRepo.cached(context) }
    val pctx = PetCtx(food, song.title, song.artist, weather?.tempC?.roundToInt())
    val sleepFoods = remember { FOODS.shuffled().take(6) }
    val full = Pet.fullness >= 95f
    val tired = Pet.energy < 20f
    val night = isNightHour()

    var fullSince by remember { mutableLongStateOf(-1L) }
    LaunchedEffect(full) { fullSince = if (full) ms else -1L }
    var pausedSince by remember { mutableLongStateOf(-1L) }
    LaunchedEffect(playing) { pausedSince = if (playing) -1L else ms }

    val mode = when {
        Pet.fainted -> PetMode.FAINT
        !playing -> PetMode.SLEEP // bấm pause là nằm bẹp ngủ luôn
        // No căng: xoa bụng 5 giây, ăn tiếp 1 phút, còn no thì lại xoa bụng
        full && fullSince >= 0 && (ms - fullSince) % 65_000 < 5_000 -> PetMode.RUB
        else -> PetMode.EAT
    }

    var bubble by remember { mutableStateOf<String?>(null) }
    var bubbleAt by remember { mutableLongStateOf(-10_000L) }
    var tapAt by remember { mutableLongStateOf(-10_000L) }
    fun say(text: String?) {
        if (text == null) return
        bubble = text
        bubbleAt = ms
    }

    val curMode by rememberUpdatedState(mode)
    val curCtx by rememberUpdatedState(pctx)
    val curNight by rememberUpdatedState(night)
    val curTired by rememberUpdatedState(tired)

    fun ambient(): String? = when (curMode) {
        PetMode.FAINT -> null
        PetMode.SLEEP -> PetLines.sleep(curCtx)
        PetMode.RUB -> PetLines.rub(curCtx)
        else -> PetLines.ambientAwake(
            curCtx, curTired, Pet.fullness < 25f, curNight, Greeting.slot(), weather,
        )
    }

    LaunchedEffect(Pet.revivedAt) {
        if (Pet.revivedAt > 0 && System.currentTimeMillis() - Pet.revivedAt < 15_000) {
            delay(600)
            say(PetLines.revive(curCtx))
        }
    }
    LaunchedEffect(song.id, favorite, playing) {
        if (!playing) return@LaunchedEffect
        delay(1500)
        when {
            favorite -> say(PetLines.favorite(curCtx))
            Random.nextFloat() < 0.35f -> say(PetLines.songChange(curCtx))
        }
    }
    LaunchedEffect(mode) {
        if (mode == PetMode.RUB && Random.nextFloat() < 0.6f) say(PetLines.rub(curCtx))
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(25_000, 45_000))
            say(ambient())
        }
    }

    val bubbleAlpha = run {
        val age = ms - bubbleAt
        when {
            bubble == null || age > 4500 -> 0f
            age > 4000 -> (4500 - age) / 500f
            else -> 1f
        }
    }

    BoxWithConstraints(
        modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ) {
            tapAt = ms
            say(PetLines.tap(curCtx, sleeping = curMode == PetMode.SLEEP, fainted = curMode == PetMode.FAINT))
        },
    ) {
        val s = maxWidth
        val bob = if (mode == PetMode.EAT) sin(ms / 300.0).toFloat() else 0f
        val chew = if (mode == PetMode.EAT) pingPong(ms, 360) else 0f

        Canvas(Modifier.fillMaxSize()) {
            drawCapybara(mode, ms, bob, chew, tired)
        }

        // Đồ ăn trên tay khi đang ăn
        if (mode == PetMode.EAT) {
            Text(
                food.emoji,
                fontSize = (s.value * 0.15f).sp,
                modifier = Modifier.offset(x = s * 0.13f, y = s * 0.47f + s * 0.01f * bob),
            )
        }

        // Ngủ: một đống đồ ăn bày quanh (đứng yên) và chữ z bay lên từ đầu
        if (mode == PetMode.SLEEP) {
            val spots = listOf(52f to 44f, 63f to 42f, 74f to 44f, -6f to 84f, 90f to 86f, 101f to 77f)
            sleepFoods.zip(spots).forEach { (f, pos) ->
                Text(
                    f.emoji,
                    fontSize = (s.value * 0.09f).sp,
                    modifier = Modifier.offset(x = s * (pos.first / 108f), y = s * (pos.second / 108f)),
                )
            }
            for (i in 0..2) {
                val ph = loop(ms + i * 900L, 2700)
                Text(
                    if (i == 1) "Z" else "z",
                    color = Color.White.copy(alpha = (1f - ph) * 0.9f),
                    fontWeight = FontWeight.Bold,
                    fontSize = (s.value * (0.07f + i * 0.02f)).sp,
                    modifier = Modifier.offset(x = s * (0.36f + ph * 0.1f + i * 0.05f), y = s * (0.48f - ph * 0.24f)),
                )
            }
        }

        // Xỉu: sao quay quanh đầu
        if (mode == PetMode.FAINT) {
            Text(
                "💫",
                fontSize = (s.value * 0.14f).sp,
                modifier = Modifier.offset(x = s * (0.14f + 0.05f * cos(ms / 400.0).toFloat()), y = s * 0.36f),
            )
        }

        // Tim bay lên khi được vuốt ve
        val tapAge = ms - tapAt
        if (tapAge in 0..1400) {
            val ph = tapAge / 1400f
            for (i in 0..2) {
                Text(
                    "💚",
                    fontSize = (s.value * 0.09f).sp,
                    modifier = Modifier
                        .offset(x = s * (0.42f + (i - 1) * 0.12f), y = s * (0.3f - ph * 0.3f - i * 0.04f))
                        .alpha(1f - ph),
                )
            }
        }

        // Thanh no và năng lượng, nhỏ và mờ cho chill
        Row(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp).alpha(0.8f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatBar("🍽", Pet.fullness)
            Spacer(Modifier.width(6.dp))
            StatBar("⚡", Pet.energy)
        }

        // Bong bóng thoại
        if (bubbleAlpha > 0f) {
            Text(
                bubble.orEmpty(),
                color = Color.Black,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = -s * 0.25f, y = -s * 0.12f)
                    .alpha(bubbleAlpha)
                    .widthIn(max = s * 1.3f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun StatBar(icon: String, value: Float) {
    Text(icon, fontSize = 9.sp)
    Spacer(Modifier.width(2.dp))
    val c = when {
        value < 20f -> Color(0xFFFF5A5A)
        value < 45f -> Color(0xFFFFB347)
        else -> Color(0xFF1ED760)
    }
    Box(Modifier.width(26.dp).height(4.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.15f))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth((value / 100f).coerceIn(0f, 1f)).background(c))
    }
}

// ---------------------------------------------------------------- Vẽ capybara (cùng dáng với logo)

private fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float) =
    "M${cx - rx},$cy a$rx,$ry 0 1,0 ${2 * rx},0 a$rx,$ry 0 1,0 ${-2 * rx},0 Z"

private fun rrect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${x + r},$y H${x + w - r} A$r,$r 0 0 1 ${x + w},${y + r} V${y + h - r} A$r,$r 0 0 1 ${x + w - r},${y + h} " +
        "H${x + r} A$r,$r 0 0 1 $x,${y + h - r} V${y + r} A$r,$r 0 0 1 ${x + r},$y Z"

private fun p(d: String): Path = PathParser().parsePathString(d).toPath()

private val DARK = Color(0xFF6E3B1F)
private val MID = Color(0xFF9C5A2E)
private val LIGHT = Color(0xFFC27A40)
private val BELLY = Color(0xFFD79457)
private val NOSE = Color(0xFF3B2A24)
private val EYE = Color(0xFF1A120E)
private val CAP = Color(0xFF1ED760)
private val CAP_D = Color(0xFF13A84A)

private object CapyPaths {
    val legBackFar = p(rrect(73f, 74f, 8f, 15f, 3.5f))
    val legFrontFar = p(rrect(47f, 75f, 7f, 14f, 3f))
    val body = p(ellipse(64f, 70f, 23f, 17f))
    val back = p("M46,60 C52,52 72,50 84,58 C88,62 88,68 86,72 C78,62 62,58 46,60 Z")
    val chest = p(ellipse(51f, 69f, 11f, 13f))
    val belly = p(ellipse(49f, 73f, 7f, 9f))
    val legFront = p(rrect(52f, 77f, 7.5f, 13f, 3.5f))
    val legBack = p(rrect(77f, 77f, 7.5f, 12f, 3.5f))
    val head = p("M61,38 C51,36 37,39 30.5,43.5 C26.5,46.5 26.5,55 30.5,58 C36,61.5 48,62.5 57,62 C64,57 67,44 61,38 Z")
    val jaw = p("M40,60 C47,62 54,62 57,62 C60,58 62,54 62,50 C56,55 48,58 40,60 Z")
    val nose = p("M30.5,43.5 C27,46.5 26.8,54.5 30.5,58 C32.5,58.6 34,57.5 34,56 C32,52 32,48 34.5,44.5 C33.5,43.6 32,43.2 30.5,43.5 Z")
    val nostril = p(ellipse(29.6f, 48.6f, 1.1f, 1.6f))
    val ear = p(ellipse(59.5f, 40.5f, 3.4f, 3.4f))
    val earIn = p(ellipse(59.5f, 40.8f, 1.6f, 1.6f))
    val cap = p("M43,41 C42.5,32 52,27.5 58.5,30 C64,32 66,36.5 65.5,40.5 C58,39 50,39.5 43,41 Z")
    val brim = p("M46,39.6 C39,38.8 32.5,39.8 28.5,42.4 C29,44.2 33,45 40,44.2 C43,43.8 45.5,43.2 47.5,42.4 Z")
    val seam = p("M52,29.6 C49,32 47.5,36 47.5,40 L49,39.8 C49,36 50.5,32.5 53,30 Z")
    val button = p(ellipse(55.5f, 29.4f, 1.3f, 1.3f))
    val paw = p(rrect(31f, 60f, 6.5f, 10f, 3.2f))
}

private object SleepyPaths {
    val shadow = p(ellipse(56f, 89f, 46f, 3.2f))
    val hindLeg = p(rrect(84f, 80f, 12f, 8f, 4f))
    val body = p("M38,88 C31,88 29,80 33,72 C39,60 56,55 73,56 C89,57 99,65 99,76 C99,84 94,88 87,88 Z")
    val back = p("M44,62 C54,55 74,53 88,58 C95,61 99,67 99,73 C92,64 72,60 52,63 C49,63.5 46,63 44,62 Z")
    val chest = p("M36,80 C40,74 48,72 56,74 C60,77 60,84 56,88 L38,88 C35,86 34,83 36,80 Z")
    val head = p("M46,63 C37,60 24,63 15,69.5 C10,73.5 10,84 15,87 C21,89.5 36,89.5 47,86.5 C52,80 52,68 46,63 Z")
    val cheek = p("M24,87.5 C32,88.8 41,88.5 47,86.5 C50,82 51.5,77 51.5,72 C46,78 36,84 24,87.5 Z")
    val nose = p("M15,69.5 C10,73.5 10,84 15,87 C17,87.6 18.6,86.6 18.6,85 C16.6,80.5 16.6,75.5 19.4,71.5 C18.4,70 16.8,69.3 15,69.5 Z")
    val nostril = p(ellipse(13.6f, 76.5f, 1f, 1.5f))
    val ear = p(ellipse(45f, 62.5f, 3.3f, 3.3f))
    val earIn = p(ellipse(45f, 62.8f, 1.5f, 1.5f))
    val paw = p(rrect(20f, 85.5f, 13f, 4.5f, 2.2f))
    val cap = p("M27,66 C26.5,58 35,53.5 41.5,55.5 C46.5,57.5 48,61.5 47.5,65.5 C40.5,64.5 33.5,65 27,66 Z")
    val brim = p("M29.5,65.4 C23.5,64.8 17.5,66 13.5,68.6 C14.5,70.3 18.5,70.9 24.5,70.2 C27,69.8 29.3,69.2 31,68.5 Z")
    val button = p(ellipse(39f, 55f, 1.2f, 1.2f))
    val eye = p("M30.5,74.6 Q33.5,77 36.5,74.6")
}

/** Capybara nằm bẹp ngủ, cằm tì đất, thở phập phồng. */
private fun DrawScope.drawSleepyCapybara(ms: Long) {
    val k = size.width / 108f
    val breathe = 1f + 0.025f * sin(ms / 900.0).toFloat()
    scale(k, k, pivot = Offset.Zero) {
        drawPath(SleepyPaths.shadow, Color.Black.copy(alpha = 0.35f))
        drawPath(SleepyPaths.hindLeg, DARK)
        scale(1f, breathe, pivot = Offset(66f, 88f)) {
            drawPath(SleepyPaths.body, MID)
            drawPath(SleepyPaths.back, DARK)
            drawPath(SleepyPaths.chest, LIGHT)
        }
        drawPath(SleepyPaths.head, LIGHT)
        drawPath(SleepyPaths.cheek, MID)
        drawPath(SleepyPaths.nose, NOSE)
        drawPath(SleepyPaths.nostril, EYE)
        drawPath(SleepyPaths.ear, DARK)
        drawPath(SleepyPaths.earIn, Color(0xFFB86A5A))
        drawPath(SleepyPaths.eye, EYE, style = Stroke(0.9f, cap = StrokeCap.Round))
        drawPath(SleepyPaths.paw, MID)
        drawPath(SleepyPaths.cap, CAP)
        drawPath(SleepyPaths.brim, CAP_D)
        drawPath(SleepyPaths.button, CAP_D)
    }
}

private fun DrawScope.drawCapybara(mode: PetMode, ms: Long, bob: Float, chew: Float, tired: Boolean) {
    if (mode == PetMode.SLEEP) {
        drawSleepyCapybara(ms)
        return
    }
    val k = size.width / 108f
    val breathe = 1f + 0.012f * sin(ms / 700.0).toFloat()
    val fainted = mode == PetMode.FAINT

    scale(k, k, pivot = Offset.Zero) {
        // Xỉu: nằm lăn ra
        val tilt = if (fainted) -85f else 0f
        translate(if (fainted) 2f else 0f, if (fainted) -20f else 0f) {
            rotate(tilt, pivot = Offset(64f, 84f)) {
                drawPath(CapyPaths.legBackFar, DARK)
                drawPath(CapyPaths.legFrontFar, DARK)
                scale(1f, breathe, pivot = Offset(64f, 86f)) {
                    drawPath(CapyPaths.body, MID)
                    drawPath(CapyPaths.back, DARK)
                    drawPath(CapyPaths.chest, LIGHT)
                    drawPath(CapyPaths.belly, BELLY)
                }
                drawPath(CapyPaths.legFront, MID)
                drawPath(CapyPaths.legBack, MID)

                // Xoa bụng: tay xoay vòng trên bụng
                if (mode == PetMode.RUB || mode == PetMode.HUNGRY) {
                    val a = ms / 220.0
                    val cx = 49f + 2.5f * cos(a).toFloat()
                    val cy = 73f + 2.5f * sin(a).toFloat()
                    drawCircle(MID, 4.2f, Offset(cx, cy))
                    drawCircle(LIGHT, 2.2f, Offset(cx - 0.8f, cy - 0.6f))
                }

                // Đầu: gật gù khi ăn, gục khi ngủ
                val headAngle = when (mode) {
                    PetMode.EAT -> bob * 4f + if (tired) 5f else 0f
                    PetMode.SLEEP -> 9f + 1.5f * sin(ms / 900.0).toFloat()
                    PetMode.HUNGRY -> 6f
                    else -> 0f
                }
                rotate(headAngle, pivot = Offset(58f, 58f)) {
                    drawPath(CapyPaths.head, LIGHT)
                    drawPath(CapyPaths.jaw, MID)
                    drawPath(CapyPaths.nose, NOSE)
                    drawPath(CapyPaths.nostril, EYE)

                    // Miệng nhai
                    if (chew > 0f) drawOval(NOSE, Offset(31.5f, 58.2f), Size(5f, 0.6f + chew * 2.4f))

                    drawPath(CapyPaths.ear, DARK)
                    drawPath(CapyPaths.earIn, Color(0xFFB86A5A))
                    drawEye(mode, ms, tired)

                    drawPath(CapyPaths.cap, CAP)
                    drawPath(CapyPaths.brim, CAP_D)
                    drawPath(CapyPaths.seam, CAP_D)
                    drawPath(CapyPaths.button, CAP_D)
                }

                // Tay cầm đồ ăn đưa lên miệng
                if (mode == PetMode.EAT) {
                    translate(0f, -1.2f * chew) { drawPath(CapyPaths.paw, MID) }
                }
            }
        }
    }
}

private fun DrawScope.drawEye(mode: PetMode, ms: Long, tired: Boolean) {
    val c = Offset(45.5f, 46.6f)
    val blink = ms % 4200 < 150
    when {
        mode == PetMode.FAINT -> {
            // Mắt xoáy @@
            drawCircle(EYE, 2.4f, c, style = Stroke(0.7f))
            drawCircle(EYE, 1.2f, c, style = Stroke(0.6f))
            drawCircle(EYE, 0.35f, c)
        }
        mode == PetMode.SLEEP || blink -> {
            drawLine(EYE, Offset(c.x - 2f, c.y + 0.3f), Offset(c.x + 2f, c.y + 0.3f), 0.8f, StrokeCap.Round)
        }
        mode == PetMode.RUB -> {
            // Mắt cười ^^
            drawArc(EYE, 200f, 140f, false, Offset(c.x - 2f, c.y - 1f), Size(4f, 3f), style = Stroke(0.8f, cap = StrokeCap.Round))
        }
        tired -> {
            drawArc(EYE, 0f, 180f, true, Offset(c.x - 1.9f, c.y - 1.9f), Size(3.8f, 3.8f))
            drawLine(DARK, Offset(c.x - 2.2f, c.y - 0.2f), Offset(c.x + 2.2f, c.y - 0.2f), 0.6f, StrokeCap.Round)
        }
        else -> {
            drawCircle(EYE, 1.9f, c)
            drawCircle(Color.White, 0.55f, Offset(c.x + 0.6f, c.y - 0.6f))
        }
    }
}
