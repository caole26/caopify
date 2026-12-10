package com.cao.dap

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import kotlin.math.sin

/** Mùa Noel: cả tháng 12 tới hết ngày 1/1. */
object Season {
    private var cacheAt = 0L
    private var cache = false

    /** Đang mùa Noel không (tính lại mỗi phút, gọi trong vòng vẽ thoải mái). */
    val isNoel: Boolean
        get() {
            val t = System.currentTimeMillis()
            if (t - cacheAt > 60_000) { cache = noel(); cacheAt = t }
            return cache
        }

    fun noel(now: Calendar = Calendar.getInstance()): Boolean {
        val m = now.get(Calendar.MONTH)
        val d = now.get(Calendar.DAY_OF_MONTH)
        return m == Calendar.DECEMBER || (m == Calendar.JANUARY && d == 1)
    }

    /** Hộp quà mở từ 0 giờ ngày 25/12. */
    fun giftOpen(now: Calendar = Calendar.getInstance()): Boolean {
        val m = now.get(Calendar.MONTH)
        return m == Calendar.JANUARY || (m == Calendar.DECEMBER && now.get(Calendar.DAY_OF_MONTH) >= 25)
    }

    /** Còn bao lâu tới lúc mở quà, nói kiểu người. */
    fun untilGift(now: Calendar = Calendar.getInstance()): String {
        val open = (now.clone() as Calendar).apply {
            set(Calendar.MONTH, Calendar.DECEMBER); set(Calendar.DAY_OF_MONTH, 25)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val mins = ((open.timeInMillis - now.timeInMillis) / 60_000).coerceAtLeast(1)
        return when {
            mins >= 48 * 60 -> "${mins / (24 * 60)} ngày nữa"
            mins >= 60 -> "${mins / 60} tiếng nữa"
            else -> "$mins phút nữa"
        }
    }
}

val NOEL_FOODS = listOf(
    Food("Gà tây", "🦃"), Food("Bánh khúc cây", "🍰"), Food("Kẹo gậy", "🍬"), Food("Cacao nóng", "☕"),
    Food("Bánh gừng", "🍪"), Food("Hạt dẻ nướng", "🌰"), Food("Bánh quy Noel", "🍪"), Food("Cacao nóng thêm kem", "☕"),
)
val OTTER_NOEL_FOODS = listOf(
    Food("Cacao nóng", "☕"), Food("Cá hồi nướng Noel", "🐟"), Food("Tôm nướng", "🍤"), Food("Bánh khúc cây", "🍰"),
    Food("Kẹo gậy", "🍬"), Food("Cacao nóng thêm kem", "☕"),
)

/** Thoại mùa đông. Ở một mình thì than lạnh, ở chung thì ấm. */
object WinterLines {
    val capyCold = listOf(
        "Lạnh quá… phải chi có ai nằm cạnh 🥶", "Noel mà ăn một mình, buồn ghê 🍗", "Brrr… lông mình mỏng lắm 🥶",
        "Nghe nói ôm nhau thì ấm hơn á 🫂", "Cacao nóng thì có, người uống chung thì không ☕", "Gió lạnh ghê, ai cho mình mượn cái khăn với 🧣",
        "Ngồi một mình nhìn tuyết rơi… chill mà hơi lẻ loi ❄️", "Đông này lạnh hơn mình tưởng 🥶", "Phải chi có ai nằm trên lưng cho ấm 🥺",
        "Run lập cập nè… 🥶", "Nón Noel ấm đầu, còn lòng thì hơi lạnh 🎅", "Mình chill được, nhưng mà lạnh quá 🥶",
    )
    val otterCold = listOf(
        "Tay tớ lạnh cóng, ai nắm giùm với 🥺", "Ôm cục đá thì đâu có ấm 🪨❄️", "Brrr… nước sông lạnh buốt luôn 🥶",
        "Khăn quàng có rồi, còn thiếu người quàng chung 🧣", "Noel một mình… tớ đi ôm hướng dương vậy 🌻", "Lạnh quá, tớ cuộn tròn lại đây 🥶",
        "Ước gì có ai to to ấm ấm để rúc vào 🥺", "Tuyết đẹp ghê mà lạnh ghê ❄️", "Cacao nóng ơi, cứu tớ ☕",
        "Run tới rớt cục đá luôn 🪨", "Tớ muốn có bạn ngủ chung mùa đông này 🥺", "Lạnh tới nỗi râu đông đá luôn rồi 🥶",
    )
    val capyNoel = listOf(
        "Giáng sinh an lành nha bro 🎄", "Nón Noel hợp với mình ghê 🎅", "Gà tây ngon xỉu 🦃",
        "Tuyết rơi kìa ❄️", "Bài nhạc Noel nào cũng hay 🎶", "Ông già Noel có ghé không ta 🎁",
        "Treo vớ lên lò sưởi chưa bro? 🧦", "Mùa này ăn gì cũng ngon 🍪",
    )
    val otterNoel = listOf(
        "Giáng sinh vui vẻ nha cậu 🎄", "Khăn quàng đỏ dễ thương không? 🧣", "Cacao nóng thơm quá ☕",
        "Tớ gói cục đá làm quà tặng cậu nè 🎁🪨", "Tuyết rơi trên râu tớ ❄️", "Đèn cây thông nhấp nháy đẹp ghê ✨",
        "Năm nay cậu ngoan không? 🎅", "Ước gì Noel kéo dài cả năm 🎄",
    )

    /** Hai đứa đứng chung: capy nói trước, rái cá đáp. */
    val duoWarm = listOf(
        "Đông này không lạnh nữa rồi ☃️" to "Tại có cậu đó 🧣",
        "Lại đây đứng sát cho ấm nè 🫂" to "Lông cậu ấm như lò sưởi 🔥",
        "Uống cacao chung không? ☕" to "Một ly hai ống hút nha 🥤",
        "Năm nay có quà gì không ta? 🎁" to "Có cậu là quà rồi 💛",
        "Tuyết rơi đẹp ghê ❄️" to "Đứng chung coi mới đẹp 🥰",
        "Nón Noel của tui sao? 🎅" to "Ngầu lắm, mà tớ quàng khăn xinh hơn 🧣",
        "Lạnh không? 🥶" to "Không, có cậu rồi mà 🫶",
        "Ăn gà tây không? 🦃" to "Tớ ăn cá hồi nướng thôi 🐟",
        "Đêm Noel đi đâu chơi ta? 🎄" to "Nằm cạnh lò sưởi với cậu là đủ 🔥",
        "Ước gì năm sau cũng vầy ha 🎄" to "Năm nào cũng vầy luôn 💛",
    )
    val otterWarm = listOf(
        "Nắm tay cho ấm nha 🫶" to "Nắm hoài luôn cũng được 🎄",
        "Cậu ấm quá à 🥰" to "Tui là máy sưởi biết đi mà 😎",
        "Quàng chung khăn với tớ không? 🧣" to "Khăn ngắn quá, ôm luôn cho lẹ 🫂",
    )
}

/** Tuyết rơi nhẹ, vẽ bằng đồng hồ khung hình nên chạy được cả khi máy tắt animation. */
@Composable
fun SnowFall(modifier: Modifier = Modifier, count: Int = 40) {
    val ms by rememberElapsedMs()
    val flakes = remember {
        val r = kotlin.random.Random(7)
        List(count) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.4f + r.nextFloat() * 0.8f, 1f + r.nextFloat() * 2f, r.nextFloat() * 6f) }
    }
    Canvas(modifier) {
        for (f in flakes) {
            val t = ms / 1000f
            val y = ((f[1] + t * 0.045f * f[2]) % 1.08f) - 0.04f
            val x = f[0] + 0.02f * sin(t * 0.8f + f[4])
            drawCircle(Color.White.copy(alpha = 0.35f + 0.4f * (f[3] - 1f) / 2f), f[3] * density, Offset(x * size.width, y * size.height))
        }
    }
}

/** Hộp quà cạnh đĩa than: chạm trước 25/12 thì bị từ chối, từ 25/12 mở ra lá thư. */
@Composable
fun GiftBox(modifier: Modifier = Modifier) {
    val ms by rememberElapsedMs()
    var hint by remember { mutableStateOf<String?>(null) }
    var hintAt by remember { mutableLongStateOf(-10_000L) }
    var showLetter by remember { mutableStateOf(false) }
    val open = Season.giftOpen()

    Box(modifier) {
        val wobble = if (open) 6f * sin(ms / 160.0).toFloat() * (if (ms % 3000 < 700) 1f else 0f) else 0f
        Text(
            "🎁",
            fontSize = 30.sp,
            modifier = Modifier
                .offset(y = (2 * sin(ms / 600.0)).dp)
                .rotate(wobble)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    if (Season.giftOpen()) {
                        showLetter = true
                    } else {
                        hint = listOf(
                            "Chưa tới giờ mở đâu nha! Còn ${Season.untilGift()} 🤫",
                            "Không được mở trước 25/12 đâu 🙅",
                            "Lắc lắc… nghe như có gì quan trọng lắm 👀",
                            "Ráng đợi thêm ${Season.untilGift()} nha 🎄",
                        ).random()
                        hintAt = ms
                    }
                },
        )
        val age = ms - hintAt
        if (hint != null && age < 3500) {
            Text(
                hint.orEmpty(),
                color = Color.Black,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset(x = (-130).dp, y = 40.dp)
                    .alpha(if (age > 3000) (3500 - age) / 500f else 1f)
                    .widthIn(max = 170.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }

    if (showLetter) {
        AlertDialog(
            onDismissRequest = { showLetter = false },
            confirmButton = { TextButton(onClick = { showLetter = false }) { Text("💛") } },
            title = { Text(GIFT_TITLE, fontWeight = FontWeight.Bold) },
            text = {
                Text(GIFT_LETTER, modifier = Modifier.verticalScroll(rememberScrollState()), lineHeight = 22.sp)
            },
        )
    }
}

