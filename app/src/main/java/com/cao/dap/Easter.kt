package com.cao.dap

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

/** Capy Mode: đổi tông xanh lá sang màu lông capybara. Giữ lâu lời chào ở Trang chủ để bật/tắt. */
object CapyMode {
    /** 0 = mặc định, 1 = Capy, 2 = Giáng sinh. */
    var theme by mutableIntStateOf(0)
        private set
    val on: Boolean get() = theme == 1
    val noel: Boolean get() = theme == 2

    fun init(context: Context) {
        val p = prefs(context)
        theme = p.getInt("theme", if (p.getBoolean("on", false)) 1 else 0)
    }

    /** Nhấn giữ lời chào ở Trang chủ: bật/tắt Capy Mode. */
    fun toggle(context: Context) = set(context, if (theme == 1) 0 else 1)

    fun set(context: Context, t: Int) {
        theme = t
        prefs(context).edit().putInt("theme", t).apply()
    }

    private fun prefs(context: Context) = context.getSharedPreferences("capy", Context.MODE_PRIVATE)
}

/** Công tắc cho các easter egg chạy đè lên giao diện. */
object EasterEggs {
    var walkId by mutableIntStateOf(0)
    var rainId by mutableIntStateOf(0)

    fun walk() { walkId++ }
    fun rain() { rainId++ }
}

/** "Vĩ nhân" Capybara, thỉnh thoảng chen vào dòng câu nói. */
val CAPY_QUOTES = listOf(
    Quote("Sit still. Everything will be fine eventually.", "Capybara"),
    Quote("Be like water. Or at least sit near some.", "Capybara"),
    Quote("I don't chase vibes. Vibes come to me.", "Capybara"),
    Quote("Chill is not a mood. It's a lifestyle.", "Capybara"),
    Quote("Every problem looks smaller from a hot spring.", "Capybara"),
)

// ---------------------------------------------------------------- Capybara đi dạo

@Composable
fun CapyWalk(onDone: () -> Unit) {
    val painter = painterResource(R.drawable.ic_launcher_foreground)
    val ms by rememberElapsedMs()
    LaunchedEffect(Unit) {
        delay(7000)
        onDone()
    }
    val x = (ms / 7000f).coerceIn(0f, 1f)
    val bob = pingPong(ms, 700)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val box = 130.dp
        val startX = maxWidth
        val endX = -box - 60.dp
        val curX = startX + (endX - startX) * x
        Column(
            Modifier.offset(x = curX, y = maxHeight - box - 200.dp - 8.dp * bob),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Chill thôi bro",
                color = Color.Black,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
            Image(painter, contentDescription = null, modifier = Modifier.size(box))
        }
    }
}

// ---------------------------------------------------------------- Mưa capybara

private data class Drop(val x: Float, val start: Float, val speed: Float, val sizeDp: Int, val spin: Float)

@Composable
fun CapyRain(onDone: () -> Unit) {
    val painter = painterResource(R.drawable.ic_launcher_foreground)
    val drops = remember {
        List(28) {
            Drop(
                x = Random.nextFloat(),
                start = Random.nextFloat() * 0.5f,
                speed = 0.3f + Random.nextFloat() * 0.18f,
                sizeDp = 60 + Random.nextInt(60),
                spin = Random.nextFloat() * 540f - 270f,
            )
        }
    }
    val ms by rememberElapsedMs()
    LaunchedEffect(Unit) {
        delay(6000)
        onDone()
    }
    val pv = (ms / 6000f).coerceIn(0f, 1f)
    Canvas(Modifier.fillMaxSize()) {
        drops.forEach { d ->
            val local = (pv - d.start) / d.speed
            if (local in 0f..1f) {
                val s = d.sizeDp.dp.toPx()
                val x = d.x * (size.width - s)
                val y = -s + local * (size.height + s)
                translate(x, y) {
                    rotate(d.spin * local, pivot = Offset(s / 2f, s / 2f)) {
                        with(painter) { draw(Size(s, s)) }
                    }
                }
            }
        }
    }
}
