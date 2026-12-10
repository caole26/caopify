package com.cao.dap

import java.util.Calendar
import kotlin.math.roundToInt
import kotlin.random.Random

enum class DaySlot { MORNING, NOON, AFTERNOON, EVENING, NIGHT, LATE }
enum class SkyKind { CLEAR, PARTLY, CLOUDY, FOG, RAIN, STORM }

/** Lời chào và câu chúc theo buổi trong ngày, có xét thời tiết. */
object Greeting {
    fun slot(hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): DaySlot = when (hour) {
        in 5..10 -> DaySlot.MORNING
        in 11..13 -> DaySlot.NOON
        in 14..17 -> DaySlot.AFTERNOON
        in 18..21 -> DaySlot.EVENING
        in 2..4 -> DaySlot.LATE
        else -> DaySlot.NIGHT
    }

    fun title(slot: DaySlot = slot()): String = when (slot) {
        DaySlot.MORNING -> "Chào buổi sáng"
        DaySlot.NOON -> "Chào buổi trưa"
        DaySlot.AFTERNOON -> "Chào buổi chiều"
        DaySlot.EVENING -> "Chào buổi tối"
        DaySlot.NIGHT -> "Tối muộn rồi"
        DaySlot.LATE -> "Khuya rồi, đi ngủ đi bro"
    }

    private val wishes = mapOf(
        DaySlot.MORNING to listOf(
            "Chúc bro một ngày năng suất",
            "Cà phê chưa bro? Bật nhạc lên nào",
            "Ngày mới, năng lượng mới",
        ),
        DaySlot.NOON to listOf(
            "Hôm nay bro thế nào?",
            "Ăn trưa chưa bro?",
            "Nghỉ trưa với vài bài chill nhé",
        ),
        DaySlot.AFTERNOON to listOf(
            "Chiều rồi, cố thêm chút nữa nha",
            "Một bài cho đỡ mệt nhé bro",
            "Sắp hết ngày rồi, giữ phong độ nhé",
        ),
        DaySlot.EVENING to listOf(
            "Tối nay nghe gì đây bro?",
            "Xong việc rồi thì chill thôi",
            "Một ngày dài rồi, thả lỏng đi bro",
        ),
        DaySlot.NIGHT to listOf(
            "Vài bài nhẹ trước khi ngủ nhé",
            "Đêm yên tĩnh, nhạc càng hay",
            "Nghe trên giường thì nhớ hẹn giờ ngủ nha",
        ),
        DaySlot.LATE to listOf(
            "Mai còn dậy sớm đó. Bật hẹn giờ ngủ ở màn hình đang phát nhé",
            "Capybara cũng đi ngủ hết rồi kìa",
        ),
    )

    private val noelWishes = listOf(
        "Giáng sinh an lành nha bro 🎄",
        "Tháng 12 rồi, nhớ mặc ấm nha",
        "Noel này nghe nhạc với ai đó đặc biệt đi bro",
        "Capy đội nón Noel rồi kìa, vào xem đi",
        "Uống ly cacao nóng rồi nghe nhạc nha",
    )

    fun wish(slot: DaySlot, w: Weather?): String {
        if (Season.isNoel && Random.nextFloat() < 0.5f) return noelWishes.random()
        val base = wishes.getValue(slot).random()
        if (slot == DaySlot.LATE || w == null) return base
        val byWeather = when {
            w.kind == SkyKind.STORM -> listOf(
                "Có dông đó, ở trong nhà nghe nhạc cho an toàn",
                "Sấm chớp ngoài kia, bật nhạc to lên bro",
            ).random()
            w.kind == SkyKind.RAIN -> listOf(
                "Trời mưa, nghe nhạc là chuẩn bài",
                "Ra đường nhớ mang áo mưa nha bro",
            ).random()
            w.tempC >= 34 -> "Nóng ${w.tempC.roundToInt()}° lận, uống nhiều nước nha bro"
            else -> null
        }
        return if (byWeather != null && Random.nextFloat() < 0.6f) byWeather else base
    }
}
