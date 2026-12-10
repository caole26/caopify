package com.cao.dap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// ---------------------------------------------------------------- Màn hình chào

@Composable
fun SplashScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val slot = remember { Greeting.slot() }
    var weather by remember { mutableStateOf(WeatherRepo.cached(context)) }
    var wish by remember { mutableStateOf<String?>(null) }
    var wishAt by remember { mutableLongStateOf(-1L) }
    val elapsed by rememberElapsedMs()

    LaunchedEffect(Unit) {
        withTimeoutOrNull(2500) { WeatherRepo.refresh(context)?.let { weather = it } }
        wish = Greeting.wish(slot, weather)
    }
    LaunchedEffect(wish) { if (wish != null && wishAt < 0) wishAt = elapsed }
    LaunchedEffect(Unit) {
        delay(7000)
        onDone()
    }

    val progress = (elapsed / 7000f).coerceIn(0f, 1f)
    val fade = (elapsed / 900f).coerceIn(0f, 1f)
    val wishAlpha = if (wishAt < 0) 0f else ((elapsed - wishAt) / 800f).coerceIn(0f, 1f)

    val kind = weather?.kind ?: SkyKind.CLEAR
    val target = skyGradient(slot, kind)
    val c0 = target[0]
    val c1 = target[1]
    val c2 = target[2]

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c0, c1, c2)))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onDone() },
    ) {
        if (Season.isNoel) SnowFall(Modifier.matchParentSize(), count = 60)
        Column(
            Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SkyIcon(slot, kind, Modifier.size(170.dp).alpha(fade))
            Spacer(Modifier.height(24.dp))
            Text(
                Greeting.title(slot),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(fade),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                wish ?: " ",
                fontSize = 17.sp,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(wishAlpha),
            )
            weather?.let { w ->
                Spacer(Modifier.height(14.dp))
                Text(
                    "${w.tempC.roundToInt()}°  •  ${w.label}",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.alpha(wishAlpha),
                )
            }
        }

        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null, modifier = Modifier.size(84.dp))
            Text("Caopify", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.9f))
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .width(120.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.2f)),
            ) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress).background(Color.White))
            }
            Spacer(Modifier.height(8.dp))
            Text("Chạm để vào", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
        }
    }
}

/** Màu nền theo buổi và thời tiết, từ trên xuống dưới. */
fun skyGradient(slot: DaySlot, kind: SkyKind): List<Color> {
    val night = slot == DaySlot.NIGHT || slot == DaySlot.LATE
    return when (kind) {
        SkyKind.STORM -> listOf(Color(0xFF3A2F4F), Color(0xFF231C33), Color(0xFF0D0A14))
        SkyKind.RAIN -> listOf(Color(0xFF4A5D73), Color(0xFF2F3D4F), Color(0xFF121820))
        SkyKind.FOG -> if (night) listOf(Color(0xFF2B3442), Color(0xFF1A202B), Color(0xFF0C0F15))
        else listOf(Color(0xFFA7AFB8), Color(0xFF707A85), Color(0xFF1F242A))
        SkyKind.CLOUDY -> if (night) listOf(Color(0xFF2B3442), Color(0xFF1A202B), Color(0xFF0C0F15))
        else listOf(Color(0xFF8A9BB0), Color(0xFF5C6F86), Color(0xFF1E2733))
        else -> when (slot) {
            DaySlot.MORNING -> listOf(Color(0xFFFF9A5A), Color(0xFFFF6F91), Color(0xFF2A1B3D))
            DaySlot.NOON -> listOf(Color(0xFF2EA8FF), Color(0xFF66D3FA), Color(0xFF0F3550))
            DaySlot.AFTERNOON -> listOf(Color(0xFFFFB347), Color(0xFFE8744A), Color(0xFF3A1F2B))
            DaySlot.EVENING -> listOf(Color(0xFF7B4397), Color(0xFFDC6B4A), Color(0xFF1B1033))
            DaySlot.NIGHT, DaySlot.LATE -> listOf(Color(0xFF0B1026), Color(0xFF1C2350), Color(0xFF05070F))
        }
    }
}

// ---------------------------------------------------------------- Icon trời vẽ tay, có chuyển động

@Composable
fun SkyIcon(slot: DaySlot, kind: SkyKind, modifier: Modifier = Modifier) {
    val ms by rememberElapsedMs()
    val spin = loop(ms, 24000) * 360f
    val fall = loop(ms, 900)
    val twinkle = 0.3f + 0.7f * pingPong(ms, 2800)
    val flash = loop(ms, 2600)
    val night = slot == DaySlot.NIGHT || slot == DaySlot.LATE
    val heavy = kind == SkyKind.CLOUDY || kind == SkyKind.FOG || kind == SkyKind.RAIN || kind == SkyKind.STORM

    Canvas(modifier) {
        val w = size.width
        val h = size.height

        if (night) {
            if (!heavy) drawStars(twinkle)
            drawMoon(Offset(w * 0.5f, h * 0.42f), w * 0.22f)
        } else {
            drawSun(slot, spin)
        }

        val u = w * 0.5f
        when (kind) {
            SkyKind.PARTLY -> drawCloud(Offset(w * 0.64f, h * 0.64f), u * 0.6f, Color.White.copy(alpha = 0.95f))
            SkyKind.CLOUDY -> drawCloud(Offset(w * 0.5f, h * 0.58f), u * 0.95f, Color(0xFFE6EBF2))
            SkyKind.FOG -> {
                drawCloud(Offset(w * 0.5f, h * 0.5f), u * 0.85f, Color(0xFFE6EBF2))
                for (i in 0..2) {
                    val y = h * (0.78f + i * 0.07f)
                    drawLine(
                        Color.White.copy(alpha = 0.65f - i * 0.15f),
                        Offset(w * (0.18f + i * 0.06f), y), Offset(w * (0.82f - i * 0.06f), y),
                        strokeWidth = w * 0.035f, cap = StrokeCap.Round,
                    )
                }
            }
            SkyKind.RAIN -> {
                drawCloud(Offset(w * 0.5f, h * 0.46f), u * 0.95f, Color(0xFFC9D3DF))
                drawRain(Offset(w * 0.5f, h * 0.46f), u * 0.95f, fall)
            }
            SkyKind.STORM -> {
                drawCloud(Offset(w * 0.5f, h * 0.42f), u * 0.95f, Color(0xFF8C93A3))
                drawRain(Offset(w * 0.5f, h * 0.42f), u * 0.95f, fall)
                val bright = flash < 0.06f || (flash > 0.12f && flash < 0.16f)
                drawBolt(Offset(w * 0.5f, h * 0.62f), u * 0.5f, if (bright) 1f else 0.4f)
            }
            SkyKind.CLEAR -> Unit
        }
    }
}

private fun DrawScope.drawSun(slot: DaySlot, spin: Float) {
    val w = size.width
    val h = size.height
    data class Sun(val cx: Float, val cy: Float, val r: Float, val color: Color, val rays: Int, val len: Float, val horizon: Boolean)
    val s = when (slot) {
        DaySlot.MORNING -> Sun(0.5f, 0.62f, 0.21f, Color(0xFFFFD36E), 10, 0.35f, true)
        DaySlot.NOON -> Sun(0.5f, 0.45f, 0.19f, Color(0xFFFFE066), 12, 0.6f, false)
        DaySlot.AFTERNOON -> Sun(0.5f, 0.5f, 0.19f, Color(0xFFFFB347), 8, 0.45f, false)
        else -> Sun(0.5f, 0.64f, 0.23f, Color(0xFFFF7A45), 8, 0.3f, true) // hoàng hôn
    }
    val c = Offset(w * s.cx, h * s.cy)
    val r = w * s.r
    val horizonY = h * 0.68f

    val body: DrawScope.() -> Unit = {
        drawCircle(s.color.copy(alpha = 0.22f), r * 1.7f, c)
        for (i in 0 until s.rays) {
            val a = Math.toRadians((spin + i * 360f / s.rays).toDouble())
            val start = Offset(c.x + cos(a).toFloat() * r * 1.3f, c.y + sin(a).toFloat() * r * 1.3f)
            val end = Offset(
                c.x + cos(a).toFloat() * r * (1.3f + s.len),
                c.y + sin(a).toFloat() * r * (1.3f + s.len),
            )
            drawLine(s.color, start, end, strokeWidth = w * 0.03f, cap = StrokeCap.Round)
        }
        drawCircle(s.color, r, c)
    }

    if (s.horizon) {
        clipRect(bottom = horizonY) { body() }
        drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.12f, horizonY), Offset(w * 0.88f, horizonY), w * 0.025f, StrokeCap.Round)
        drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.28f, horizonY + h * 0.07f), Offset(w * 0.72f, horizonY + h * 0.07f), w * 0.02f, StrokeCap.Round)
    } else {
        body()
    }
}

private fun DrawScope.drawMoon(c: Offset, r: Float) {
    drawCircle(Color(0xFFF5F1D6).copy(alpha = 0.18f), r * 1.6f, c)
    val full = Path().apply { addOval(Rect(c, r)) }
    val cut = Path().apply { addOval(Rect(Offset(c.x + r * 0.5f, c.y - r * 0.25f), r * 0.9f)) }
    val crescent = Path()
    crescent.op(full, cut, PathOperation.Difference)
    drawPath(crescent, Color(0xFFF5F1D6))
}

private fun DrawScope.drawStars(twinkle: Float) {
    val pts = listOf(
        0.18f to 0.2f, 0.82f to 0.18f, 0.12f to 0.62f, 0.86f to 0.58f,
        0.3f to 0.85f, 0.72f to 0.84f, 0.62f to 0.1f, 0.4f to 0.14f,
    )
    pts.forEachIndexed { i, (x, y) ->
        val a = if (i % 2 == 0) twinkle else 1.3f - twinkle
        drawCircle(Color.White.copy(alpha = a.coerceIn(0.15f, 1f)), size.width * (0.012f + (i % 3) * 0.005f), Offset(size.width * x, size.height * y))
    }
}

private fun DrawScope.drawCloud(c: Offset, u: Float, color: Color) {
    drawCircle(color, u * 0.32f, Offset(c.x - u * 0.45f, c.y))
    drawCircle(color, u * 0.42f, Offset(c.x, c.y - u * 0.18f))
    drawCircle(color, u * 0.3f, Offset(c.x + u * 0.45f, c.y))
    drawRoundRect(
        color,
        topLeft = Offset(c.x - u * 0.78f, c.y - u * 0.02f),
        size = Size(u * 1.53f, u * 0.34f),
        cornerRadius = CornerRadius(u * 0.17f),
    )
}

private fun DrawScope.drawRain(c: Offset, u: Float, fall: Float) {
    for (i in 0..5) {
        val x = c.x + (i - 2.5f) * u * 0.27f
        val phase = (fall + i * 0.37f) % 1f
        val y = c.y + u * 0.42f + phase * u * 0.75f
        drawLine(
            Color(0xFF8EC9FF).copy(alpha = 1f - phase * 0.8f),
            Offset(x, y), Offset(x - u * 0.06f, y + u * 0.18f),
            strokeWidth = size.width * 0.022f, cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawBolt(top: Offset, u: Float, alpha: Float) {
    val p = Path().apply {
        moveTo(top.x + u * 0.1f, top.y)
        lineTo(top.x - u * 0.25f, top.y + u * 0.55f)
        lineTo(top.x + u * 0.02f, top.y + u * 0.55f)
        lineTo(top.x - u * 0.15f, top.y + u * 1.05f)
        lineTo(top.x + u * 0.32f, top.y + u * 0.38f)
        lineTo(top.x + u * 0.05f, top.y + u * 0.38f)
        lineTo(top.x + u * 0.25f, top.y)
        close()
    }
    drawPath(p, Color(0xFFFFD54A).copy(alpha = alpha))
}
