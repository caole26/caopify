package com.cao.dap

/** Thực đơn của rái cá: thiên về hải sản, thêm vài món ngọt. */
val OTTER_FOODS = listOf(
    Food("Cá hồi", "🐟"), Food("Cá thu", "🐟"), Food("Cá nục", "🐟"), Food("Cá kho", "🐟"),
    Food("Tôm", "🦐"), Food("Tôm hùm", "🦞"), Food("Tôm tempura", "🍤"), Food("Cua", "🦀"),
    Food("Ghẹ", "🦀"), Food("Mực", "🦑"), Food("Bạch tuộc", "🐙"), Food("Sò điệp", "🐚"),
    Food("Ốc", "🐚"), Food("Hàu", "🦪"), Food("Nghêu", "🦪"), Food("Sushi", "🍣"),
    Food("Sashimi", "🍣"), Food("Cơm nắm", "🍙"), Food("Chả cá", "🍥"), Food("Cá viên chiên", "🍢"),
    Food("Lẩu hải sản", "🍲"), Food("Mì hải sản", "🍜"), Food("Bánh canh cua", "🍜"), Food("Bánh cá", "🐟"),
    Food("Trứng luộc", "🥚"), Food("Dâu", "🍓"), Food("Dưa hấu", "🍉"), Food("Kem", "🍦"),
    Food("Bánh quy", "🍪"), Food("Trà sữa", "🧋"), Food("Hạt hướng dương", "🌻"),
)

/** Câu thoại của rái cá. Rái cá xưng "tớ", gọi người nghe là "cậu". */
object OtterLines {

    val eat = listOf(
        "{food} ngon xỉu {emoji}", "Ngửa mặt lên trời ăn {food} mới đúng điệu {emoji}", "Măm măm {emoji}",
        "Rộp rộp {emoji}", "{food} tươi rói luôn {emoji}", "Cậu ăn {food} không? Tớ chừa cho một miếng nè {emoji}",
        "Ăn bằng hai tay mới là rái cá chính hiệu 🤲", "Nhạc hay mà có {food} nữa thì hết ý {emoji}", "Hôm nay bắt được {food} to ghê {emoji}",
        "Tớ là food reviewer hải sản đó {emoji}", "{food} 10 điểm, bài này cũng 10 điểm 🎶", "Vừa ăn vừa lắc lư theo nhạc nè 🎧",
        "Ai đánh bắt {food} mà khéo vậy {emoji}", "Ăn xong rồi lấy đá ra chơi tiếp 🪨", "Nhạc lên là tớ đói, kỳ ghê 😆",
        "Một miếng {food}, một nốt nhạc 🎵", "Tớ ăn nhanh lắm, đừng giành nha {emoji}", "Gặm gặm {emoji}",
        "{food} mà nghe bài này thì hợp lắm {emoji}", "Bụng tớ kêu ọt ọt từ sáng tới giờ {emoji}", "Ăn ngon thì phải lắc đầu như vầy nè 😋",
        "Bài này nghe như sóng vỗ vậy 🌊", "Cậu chọn nhạc gu ghê 👌", "Tai nghe nhạc, miệng nhai {food}, đời chill quá {emoji}",
        "Ngon tới mức muốn vỗ tay 👏", "Rái cá ăn uống lành mạnh nè {emoji}", "Lại là {food}, mà tớ không bao giờ chán {emoji}",
        "Bass này làm tớ rung râu luôn 🔊", "Cậu nghe bài này chưa? Hay lắm đó 🎶", "Ăn {food} xong là tớ đủ sức bơi cả con sông {emoji}",
        "Khoan, để tớ ngửi thử… thơm ghê {emoji}", "Cho tớ xin thêm phần {food} nữa nha 🥺", "Ăn mà không có nhạc là thiếu muối đó 🧂",
        "Tớ ăn hết cả vỏ luôn, đùa thôi 🐚", "Nhạc này mượt như nước sông chảy 🏞️", "Bữa nay {food} nè {emoji}",
        "Rái cá khỏe là nhờ ăn {food} {emoji}", "Râu tớ dính đầy {food} rồi 🫣", "Nhai theo nhịp, chuẩn chưa cậu? 🥁",
        "{food} + nhạc hay = rái cá hạnh phúc {emoji}",
    )
    val eatNight = listOf(
        "Khuya rồi mà vẫn đói {emoji}", "Ăn khuya xíu thôi, không ai biết đâu 🤫", "Đêm yên tĩnh, nghe nhạc thấm ghê 🌙",
        "Trăng lên rồi kìa cậu 🌕", "Một bài nữa thôi rồi ngủ nha 🌙", "Cả con sông ngủ hết rồi, còn tớ với cậu 🌌",
        "Nghe nhạc đêm thì vặn nhỏ nha 🔉", "Mai cậu còn đi học đi làm đó 😴", "Hẹn giờ ngủ ở góc trên đó, bật đi cậu 💤",
        "{food} lúc nửa đêm là chân ái {emoji}", "Thức khuya râu tớ xẹp hết rồi 🥱", "Đêm nay sao nhiều ghê ✨",
    )
    val tired = listOf(
        "Buồn ngủ quá… 🥱", "Mắt tớ díp lại rồi 😪", "Cho tớ cuộn tròn ngủ xíu được không 🥺",
        "Hết pin rồi cậu ơi 🪫", "Tớ ôm cục đá đi ngủ nha 🪨", "Ngáp tới chảy nước mắt luôn 🥱",
        "Bơi cả ngày mệt quá 😮‍💨", "Pause chút cho tớ chợp mắt nha 😴", "Năng lượng còn xíu xiu à ⚡",
        "Tớ gật gù không phải vì nhạc đâu, buồn ngủ đó 😪", "Cần một giấc thiệt dài trên tảng đá ấm 🛏️", "Mệt mà vẫn ráng nghe với cậu nè 🥹",
    )
    val hungry = listOf(
        "Đói quá, ăn bù nè {emoji}", "Cuối cùng cũng có cá 🥹", "Cứu đói kịp thời {emoji}",
        "Bụng tớ kêu nãy giờ đó 😵", "Cảm ơn cậu đã bật nhạc, tớ sống lại rồi {emoji}", "Thêm phần {food} nữa được không 🥺",
        "Ăn cho lại sức rồi đi bơi 💪", "Đói muốn xỉu luôn á 😮‍💨", "Một bài là một con cá, nghe tiếp nha cậu 🎶",
        "{food} cứu đói ngon nhất quả đất {emoji}",
    )

    // ---------------- No căng: tung hứng cục đá ghiền
    val juggle = listOf(
        "No rồi, chơi đá thôi 🪨", "Xem tớ tung hứng nè ✨", "Cục đá này là bảo bối của tớ đó 🪨",
        "Tung lên… bắt được! 🙌", "Đố cậu tung được như tớ 😎", "Ăn no phải vận động xíu 🤸",
        "Đá ơi đá, đừng rớt nha 🪨", "Rái cá tung đá giỏi nhất vùng 🏆", "Cục đá này tớ nhặt ở bờ sông đó 🏞️",
        "Lăn lăn, tung tung, vui ghê 😆", "Không ai được đụng vào cục đá của tớ nha 😤", "Tớ đặt tên cho nó rồi, là Đá Đá 🪨",
        "Bụng tròn vo rồi, chơi xíu cho xuống 🫃", "No căng mà tay vẫn ngứa ngáy 🤲", "Nhạc hay thì tung theo nhịp luôn 🎶",
        "Rớt rồi… thôi lượm lại 😅", "Tung cao hơn nữa nè! ⬆️", "Cậu có cục đá nào đẹp không, cho tớ với 🥺",
        "Đá mát lạnh, cầm sướng tay ghê 🪨", "Hôm nay tung được 100 cái rồi đó 💯",
    )

    // ---------------- Đứng dậy hóng
    val hong = listOf(
        "Có gì đằng kia vậy ta? 👀", "Hóng hóng… 👀", "Nghe tiếng gì đó… 👂",
        "Đứng lên cho cao mới thấy rõ 🧍", "Có ai mang cá tới không ta? 🐟", "Kiểm tra xung quanh xíu 🔍",
        "Tớ đang canh gác cục đá đó 🪨", "Ủa ai gọi tớ hả? 👀", "Gió hôm nay mát ghê 🍃",
        "Bên kia sông có gì vui không ta 🏞️", "Đứng thẳng thế này nhìn có ngầu không cậu 😎", "Hít hà… có mùi cá 👃",
        "Thấy cậu rồi nè! 👋", "Rình rình… 🫣", "Nhạc này hay quá, đứng dậy nghe cho kỹ 🎧",
    )

    val sleepTalk = listOf(
        "…cá… cá to quá… 💤", "…cục đá… của tớ… 😴", "…zzz… 🫧", "…bơi… bơi nữa… 💤",
        "…đừng lấy đá của tớ… 😴", "…hướng dương… 🌻", "…ấm quá… 💤", "…nhạc… hay… 🎶",
        "…cậu… ngủ ngon… 🌙", "…tôm hùm… khổng lồ… 🦞", "…zzz… zzz… 💤", "…nắm tay… đừng trôi… 🫶",
    )

    val tapAwake = listOf(
        "Hí, nhột quá 😆", "Cậu xoa đầu tớ hả? 🥰", "Kít kít! 🦦", "Ủa cậu muốn chơi đá chung hông? 🪨",
        "Đừng giật râu tớ nha 😤", "Thêm cái nữa đi 🥹", "Tớ thơm mùi sông đó 🏞️", "Chào cậu nè 👋",
        "Cậu có mang cá theo không? 🐟", "Hihi, thích ghê 💛", "Vuốt ngược lông kìa 😆", "Tớ đang ăn mà 😋",
        "Cậu dễ thương ghê 🥰", "Ôm cái coi 🤗", "Nhẹ tay thôi, tớ mỏng manh lắm 🥺",
    )
    val tapSleep = listOf(
        "…ưm… đang ngủ mà… 😪", "…năm phút nữa thôi… 💤", "…cậu hả… ngủ chung không… 😴",
        "…để tớ ngủ… 🥱", "…ấm quá… đừng đi… 💤", "…zzz… ơ… zzz… 😴",
    )
    val tapFaint = listOf("@@…", "…xỉu rồi… 😵", "…đói… mệt… 🫠", "…chóng mặt quá… 💫", "…cá… cứu… 🥴")

    val revive = listOf(
        "Tớ tỉnh rồi nè! 🦦", "Cảm ơn cậu đã quay lại 🥹", "Hồi sinh thành công ✨", "Xỉu một lúc mà như ngủ cả mùa đông 😵‍💫",
        "Nhớ cậu quá trời 💛", "Có cá chưa cậu? Đói quá 🐟", "Tớ còn sống nha 😤", "Đá của tớ đâu rồi? À đây rồi 🪨",
    )
    val favorite = listOf(
        "Bài ruột của cậu nè 💛", "Ôi bài này! Tớ thuộc luôn rồi 🎤", "Gắn sao bài này là chuẩn ⭐",
        "Bài này nghe hoài không chán 🔁", "Tớ cũng thích bài này lắm 🥰", "{title} hay dữ vậy trời ✨",
        "Bài này làm tớ muốn tung đá theo nhịp 🪨",
    )
    val songChange = listOf(
        "Bài mới nè! 🎶", "Ồ, {title} hả 👀", "{artist} hát hay ghê 🎤", "Đổi gió xíu nha 🍃",
        "Bài này lạ ghê, nghe thử coi 🎧", "Tớ đoán bài này hay 👂", "Tiếp tục ăn và nghe thôi 😋",
        "{title} nghe hợp với {food} lắm {emoji}",
    )

    val philosophy = listOf(
        "Có một cục đá để thương là đủ rồi 🪨", "Bơi chậm cũng tới bờ mà 🏞️", "Ngủ ngon thì nắm tay ai đó nha 🫶",
        "Ăn ngon, ngủ đủ, có người thương là vui 💛", "Sông có lúc êm lúc động, cứ trôi thôi 🌊",
        "Mỗi ngày nhặt một điều nhỏ xinh 🌻", "Mệt thì nằm ngửa ra nghỉ, không sao hết 🫧",
        "Hướng dương luôn quay về phía mặt trời, cậu cũng vậy nha 🌻",
    )

    // ---------------- Chọn câu

    fun ambientAwake(c: PetCtx, tired: Boolean, hungry: Boolean, night: Boolean, slot: DaySlot, weather: Weather?): String? {
        if (tired) return PetLines.pickFrom(this.tired, c)
        if (hungry) return PetLines.pickFrom(this.hungry, c)
        val pool = mutableListOf<String>()
        repeat(3) { pool += eat }
        if (night) repeat(2) { pool += eatNight }
        pool += philosophy
        pool += PetLines.sharedAmbient(slot, weather)
        return PetLines.pickFrom(pool, c)
    }

    fun sleep(c: PetCtx) = PetLines.pickFrom(sleepTalk, c)
    fun juggle(c: PetCtx) = PetLines.pickFrom(juggle, c)
    fun hong(c: PetCtx) = PetLines.pickFrom(hong, c)
    fun tap(c: PetCtx, sleeping: Boolean, fainted: Boolean) = PetLines.pickFrom(
        when {
            fainted -> tapFaint
            sleeping -> tapSleep
            else -> tapAwake
        }, c,
    )
    fun revive(c: PetCtx) = PetLines.pickFrom(revive, c)
    fun favorite(c: PetCtx) = PetLines.pickFrom(favorite, c)
    fun songChange(c: PetCtx) = PetLines.pickFrom(songChange, c)
}

/** Hai đứa ngủ chung, và vài màn đối đáp khi cùng thức. */
object DuoLines {
    val sleep = listOf(
        "…capy ấm quá… 💤", "…rái cá… đừng lăn xuống nha… 😴", "…ngủ ngon nha bạn… 🌙",
        "…zzz… (cả hai cùng ngáy) 💤", "…ai giành chăn đó… 😪", "…mai đi bơi tiếp nha… 🏞️",
        "…nắm chặt nè… 🫶", "…hướng dương… cho bạn… 🌻", "…đá của tớ… để kế bên… 🪨",
        "…capy là cái gối êm nhất… 💤",
    )

    /** Nói mớ qua lại khi ngủ chung: (ai nói, câu) rồi (ai đáp, câu). */
    val sleepPairs = listOf(
        (PetKind.CAPY to "…ai giành chăn đó…") to (PetKind.OTTER to "…tớ đâu có… zzz"),
        (PetKind.OTTER to "…nắm chặt nha…") to (PetKind.CAPY to "…ừm… không buông…"),
        (PetKind.CAPY to "…lưng tui… nặng nặng…") to (PetKind.OTTER to "…tại tớ ăn nhiều cá… 🐟"),
        (PetKind.OTTER to "…cậu ấm quá…") to (PetKind.CAPY to "…ngủ đi… zzz…"),
        (PetKind.CAPY to "…mai ăn gì…") to (PetKind.OTTER to "…hải sản… zzz…"),
        (PetKind.OTTER to "…cục đá đâu rồi…") to (PetKind.CAPY to "…tui giữ cho rồi… ngủ đi…"),
        (PetKind.CAPY to "…ngáy nhỏ thôi…") to (PetKind.OTTER to "…cậu ngáy to hơn… 😪"),
        (PetKind.OTTER to "…mơ thấy cậu…") to (PetKind.CAPY to "…tui cũng vậy… 💤"),
        (PetKind.CAPY to "…lạnh hông…") to (PetKind.OTTER to "…hông… có cậu rồi…"),
        (PetKind.OTTER to "…hướng dương… cho cậu…") to (PetKind.CAPY to "…cảm ơn… zzz… 🌻"),
    )

    /** Cặp câu: capy nói trước, rái cá đáp. */
    val chats = listOf(
        "Rái cá ơi, ăn {food} không? 🍽" to "Cho tớ xin con cá thôi 🐟",
        "Bài này hay ha 🎶" to "Hay xỉu luôn á 🎧",
        "Đừng tung đá trúng đầu tui nha 😅" to "Hứa không trúng… lần nữa 🪨",
        "Lát ngủ chung không? 😴" to "Tớ nằm trên lưng cậu nha 🦦",
        "Hướng dương đẹp ghê 🌻" to "Tặng cậu nè 🌻",
        "Ăn xong rồi làm gì ta? 🤔" to "Nằm phơi nắng đi 🌞",
        "Cục đá đó có gì đặc biệt vậy? 🪨" to "Nó là bảo bối mà 😤",
        "Tui chill nhất vùng này 😎" to "Còn tớ dễ thương nhất 🥰",
        "Bơi chung không? 🏊" to "Tớ bơi nhanh hơn đó nha 🌊",
        "Bro mở nhạc hay ghê 🎵" to "Cậu ấy gu xịn mà 👌",
        "Mai ăn gì ta? 🍜" to "Hải sản! Hải sản! 🦐",
        "Tui buồn ngủ rồi 🥱" to "Ráng nghe hết bài này đã 🎶",
    )
}
