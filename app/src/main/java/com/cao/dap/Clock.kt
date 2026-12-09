package com.cao.dap

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/*
 * Máy đã tắt animation trong cài đặt (animation scale = 0), mà Compose áp cài đặt đó
 * cho mọi animation thường. Nên các hiệu ứng của Caopify tự tính theo thời gian khung hình,
 * không bị cài đặt đó làm cho chạy xong ngay lập tức.
 */

/** Số mili giây trôi qua kể từ khi composable xuất hiện, cập nhật mỗi khung hình. */
@Composable
fun rememberElapsedMs(): State<Long> {
    val t = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) {
            withFrameMillis { now -> t.longValue = now - start }
        }
    }
    return t
}

/** Sóng tam giác 0..1..0 với chu kỳ periodMs. */
fun pingPong(ms: Long, periodMs: Long): Float {
    val f = (ms % periodMs).toFloat() / periodMs
    return if (f < 0.5f) f * 2f else (1f - f) * 2f
}

/** Tỉ lệ 0..1 lặp lại theo chu kỳ periodMs. */
fun loop(ms: Long, periodMs: Long): Float = (ms % periodMs).toFloat() / periodMs

/** Chữ chạy ngang tự viết, thay cho basicMarquee (vốn bị tắt theo animation scale). */
@Composable
fun TimeMarquee(
    text: String,
    color: Color,
    fontSize: TextUnit,
    fontStyle: FontStyle? = null,
    modifier: Modifier = Modifier,
) {
    val scroll: ScrollState = rememberScrollState()
    val pxPerMs = with(LocalDensity.current) { 35.dp.toPx() } / 1000f
    LaunchedEffect(text) {
        scroll.scrollTo(0)
        while (true) {
            delay(1500)
            val max = scroll.maxValue
            if (max <= 0 || max == Int.MAX_VALUE) continue
            val start = withFrameMillis { it }
            var reached = false
            while (!reached) {
                withFrameMillis { now ->
                    val target = ((now - start) * pxPerMs).coerceAtMost(max.toFloat())
                    scroll.dispatchRawDelta(target - scroll.value)
                    reached = target >= max
                }
            }
            delay(1500)
            scroll.scrollTo(0)
        }
    }
    Text(
        text,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        maxLines = 1,
        softWrap = false,
        modifier = modifier.horizontalScroll(scroll, enabled = false),
    )
}

/**
 * Vuốt ngang để chuyển bài: sang trái = bài sau, sang phải = bài trước.
 * onDrag báo khoảng đã kéo để giao diện trượt theo ngón tay.
 */
fun Modifier.swipeTrack(
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onDrag: (Float) -> Unit = {},
): Modifier = pointerInput(Unit) {
    var total = 0f
    val threshold = 72.dp.toPx()
    detectHorizontalDragGestures(
        onDragStart = { total = 0f },
        onDragEnd = {
            when {
                total < -threshold -> onNext()
                total > threshold -> onPrev()
            }
            total = 0f
            onDrag(0f)
        },
        onDragCancel = {
            total = 0f
            onDrag(0f)
        },
    ) { change, dx ->
        change.consume()
        total += dx
        onDrag(total)
    }
}
