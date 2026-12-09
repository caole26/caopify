package com.cao.dap

import java.util.Calendar

/** Thực đơn của capybara. */
val FOODS = listOf(
    // Món Việt
    Food("Phở", "🍜"), Food("Bún bò", "🍜"), Food("Bún chả", "🍜"), Food("Hủ tiếu", "🍜"),
    Food("Mì Quảng", "🍜"), Food("Mì gói", "🍜"), Food("Cơm tấm", "🍛"), Food("Cơm gà", "🍗"),
    Food("Bánh mì", "🥖"), Food("Xôi", "🍙"), Food("Bánh xèo", "🥞"), Food("Gỏi cuốn", "🌯"),
    Food("Chả giò", "🥟"), Food("Bánh bao", "🥟"), Food("Bánh flan", "🍮"), Food("Chè", "🍧"),
    Food("Trà sữa", "🧋"), Food("Cà phê sữa đá", "☕"), Food("Nước mía", "🥤"), Food("Sinh tố", "🥤"),
    // Trái cây
    Food("Dừa", "🥥"), Food("Xoài", "🥭"), Food("Dứa", "🍍"), Food("Nho", "🍇"),
    Food("Dâu", "🍓"), Food("Quýt", "🍊"), Food("Đào", "🍑"), Food("Dưa hấu", "🍉"),
    Food("Chuối", "🍌"), Food("Táo", "🍎"), Food("Lê", "🍐"), Food("Bơ", "🥑"),
    // Rau củ
    Food("Cà rốt", "🥕"), Food("Rau cải", "🥬"), Food("Súp lơ xanh", "🥦"), Food("Bắp", "🌽"),
    Food("Khoai lang", "🍠"), Food("Dưa leo", "🥒"), Food("Cà chua", "🍅"),
    // Ăn vặt, đồ ngọt, đồ Tây
    Food("Khoai tây chiên", "🍟"), Food("Bắp rang", "🍿"), Food("Bánh quy", "🍪"), Food("Donut", "🍩"),
    Food("Bánh kem", "🍰"), Food("Cupcake", "🧁"), Food("Sô cô la", "🍫"), Food("Kẹo", "🍬"),
    Food("Kem", "🍦"), Food("Bánh sừng bò", "🥐"), Food("Pizza", "🍕"), Food("Hamburger", "🍔"),
    Food("Sushi", "🍣"),
)

/** Thông tin để điền vào câu thoại: {food} {emoji} {title} {artist} {temp}. */
data class PetCtx(val food: Food, val title: String, val artist: String, val temp: Int?)

/** Vài trăm câu thoại của capybara, chia theo hoàn cảnh. */
object PetLines {

    // ---------------- Đang ăn
    val eat = listOf(
        "{food} ngon quá {emoji}", "Một miếng {food}, một câu hát 🎶", "{food} hôm nay chuẩn vị luôn {emoji}",
        "Nhai {food} theo nhịp nhạc nè 🎧", "Ai làm {food} mà ngon dữ vậy {emoji}", "Cho xin thêm phần {food} nữa nha {emoji}",
        "Bài này hay ghê 🎶", "Gật gù nè 🎧", "Nhạc hay, đồ ăn ngon, đời vậy là đủ ✨",
        "Nghe nhạc mà có {food} là hết sảy {emoji}", "Ăn chậm nhai kỹ, nghe nhạc thật kỹ 😌", "Bro có muốn chia {food} không? {emoji}",
        "Món {food} này 10 điểm không có nhưng {emoji}", "Cứ ăn {food} là thấy đời đẹp 🌸", "Mood hôm nay: {food} và nhạc hay {emoji}",
        "Măm măm {emoji}", "Nhóp nhép {emoji}", "Ăn xong miếng này rồi nhảy nha 💃",
        "{food} nóng hổi vừa thổi vừa ăn {emoji}", "Bữa nay có {food}, sướng ghê {emoji}", "Nhạc lên là đói, kỳ ghê 😆",
        "Ăn {food} phải nghe nhạc này mới hợp 🎵", "Đang thưởng thức {food} bản hi-res {emoji}", "Capybara ăn uống lành mạnh nè {emoji}",
        "Bro chọn nhạc gu ghê 👌", "Âm thanh này mượt như {food} {emoji}", "Bass này đã tai thật 🔊",
        "Nhạc này hợp với {food} ghê {emoji}", "Thêm chút nhạc, thêm chút {food} {emoji}", "Có {food} là có hạnh phúc {emoji}",
        "Nghe bài này nhớ cái hồi ăn {food} lần đầu 🥹", "Ngon đến mức muốn hát theo 🎤", "Ăn xong rửa tay nha mọi người 🧼",
        "Đồ ăn ngon là đồ ăn có nhạc 🎶", "Tai nghe nhạc, miệng nhai {food}, đời chill {emoji}", "Hôm nay mình là food reviewer {emoji}",
        "{food}: 5 sao. Bài này: 5 sao ⭐", "Bro ơi bài kế tiếp là gì đó? 🎵", "Nhạc này nghe hoài không chán 🔁",
        "Ăn {food} mà không nghe nhạc là phí {emoji}",
    )
    val eatNight = listOf(
        "Khuya rồi, nghe bài này xong đi ngủ nha 🌙", "{food} lúc nửa đêm là chân ái {emoji}", "Ăn khuya xíu thôi, không mập đâu 🤫",
        "Đêm yên tĩnh, nhạc càng thấm 🌌", "Cả thành phố ngủ hết rồi, còn mình với bro 🌃", "Nghe nhạc đêm thì để nhỏ volume nha 🔉",
        "Mai còn dậy sớm đó bro 😴", "Một bài nữa thôi nha, rồi ngủ 🌙", "Đêm nay trăng đẹp ghê 🌕",
        "Bữa khuya có {food} {emoji}", "Hẹn giờ ngủ ở góc trên đó bro, bật đi 💤", "Ăn đêm phải lén lút {emoji}",
        "Nhạc đêm luôn nghe khác hẳn ✨", "Thức khuya hại da lắm bro ơi 🫣", "Đêm khuya + {food} = combo hủy diệt {emoji}",
    )
    val tiredLines = listOf(
        "Buồn ngủ quá… 🥱", "Mắt díp lại rồi bro ơi 😪", "Nghe xong bài này cho mình ngủ nha 🥱",
        "Hết pin rồi… 🪫", "Ngáp lần thứ mười rồi đó 🥱", "Pause chút cho mình chợp mắt được không 😴",
        "Mệt quá mà nhạc hay quá, khó xử ghê 😵‍💫", "Năng lượng còn có xíu à ⚡", "Cứ để nhạc nhẹ nhẹ là mình ngủ 💤",
        "Gật gù… không phải theo nhạc đâu, buồn ngủ đó 😪", "Cho mình nằm xuống chút nha 🛏️", "Ai đó tắt đèn giùm với 💡",
        "Mắt mở mà não đi ngủ rồi 🫠", "Mình cần một giấc thiệt dài 😴", "Mệt nhưng vẫn ráng nghe với bro nè 🥹",
    )
    val hungryEating = listOf(
        "Đói quá, ăn bù nè {emoji}", "Cuối cùng cũng có đồ ăn 🥹", "Cứu đói kịp thời {emoji}",
        "Ăn từ từ… mà thôi ăn nhanh luôn {emoji}", "Bụng kêu nãy giờ luôn đó 😵", "Nhạc lên là có cơm, tuyệt vời {emoji}",
        "Cảm ơn bro đã bật nhạc, mình sống lại rồi {emoji}", "Thêm phần {food} nữa được không 🥺", "Đói muốn xỉu luôn á 😮‍💨",
        "Ăn cho lại sức nè 💪", "Một bài là một miếng, nghe tiếp nha bro 🎶", "{food} cứu đói ngon nhất quả đất {emoji}",
    )

    // ---------------- No căng, xoa bụng
    val full = listOf(
        "No căng bụng rồi 😌", "Ăn thêm miếng nữa thôi 🤏", "Bụng tròn vo rồi nè 🫃",
        "No quá mà vẫn thèm {food} {emoji}", "Xoa xoa bụng cho xuống bớt 🤲", "Ăn no rồi thì nghe nhạc thôi 🎶",
        "Không ăn nổi nữa… mà thôi, thêm miếng 🤭", "Bụng này chứa được thêm một bài nữa 🎵", "Ăn no dễ buồn ngủ ghê 😪",
        "Phải đi bộ tiêu cơm thôi 🚶", "No nê rồi, đời đẹp ghê ✨", "Mình là quả bóng capybara 🎈",
        "Dạ dày báo đầy rồi bro ơi 📈", "Ăn vậy mai chắc tăng ký 😅", "Cảm giác no nê thật hạnh phúc 🥰",
        "Nghỉ ăn xíu rồi ăn tiếp 😌", "Chừa bụng cho món tráng miệng 🍮", "Thở cũng thấy no 🫠",
        "Bụng to nhưng tâm hồn nhẹ nhàng 🍃", "No rồi mà nhạc hay quá vẫn muốn nhai 🎧",
    )

    // ---------------- Nói mớ khi ngủ
    val sleepTalk = listOf(
        "zzz… 💤", "…{food} ngon quá… 😪", "Ưm… 5 phút nữa thôi…", "Zzz… cho thêm {food}… {emoji}",
        "…bro bật nhạc lại đi… 🎵", "…mơ thấy suối nước nóng… ♨️", "…đừng giành {food} của mình… 😤",
        "Khò khò… 💤", "…bass hơi mạnh… 🔊", "…ai lấy mũ của mình… 🧢", "…một bài nữa thôi mà… 🎶",
        "Zzz… capybara bay lên trời… ☁️", "…hôm nay vui ghê… 😊", "…ăn chè không bro… 🍧",
        "…nhạc này hay quá… zzz", "…sợ ai đánh thức… 🤫", "Khò… khò… 🐽", "…để mình ngủ đông luôn… ❄️",
        "…mai nghe tiếp nha… 💤", "…cà rốt bay vòng vòng… 🥕", "…mát quá, có gió… 🍃",
        "…bro có nhớ uống nước chưa… 💧", "…mình là ca sĩ… 🎤", "Zzz… 🌙", "…ấm áp ghê… 🧸",
    )

    // ---------------- Bị chạm vào
    val tapAwake = listOf(
        "Hihi 💚", "Nhột quá bro 😆", "Thương bro 🫶", "Hôm nay bro ổn không? 🌼",
        "Vuốt nữa đi 🥰", "Ê ê đừng chọc nữa 🤭", "Bro rảnh ghê ha 😄", "Mình đang ăn mà 😤",
        "Gãi lưng giùm luôn đi 🙏", "Cảm ơn bro đã ghé thăm 💚", "Hello bro! 👋", "Có gì vui kể nghe coi 👂",
        "Bro có muốn ăn chung không? {emoji}", "Thả tim cho bro nè 💕", "Đừng lo, mọi chuyện sẽ ổn thôi 🍃",
        "Nhìn gì mà nhìn 😳", "Bro chạm nhẹ thôi nha, mình mong manh lắm 🥺", "Yêu bro 3000 ❤️",
        "Ui da, trúng mũ của mình 🧢", "Mình là capybara chill nhất quả đất 😎", "Bro hôm nay đẹp trai ghê 😏",
        "Đang nghe nhạc thì đừng phá nha 🎧", "Muốn được ôm quá 🤗", "Chọc nữa là mình cắn đó 😤",
        "Ủa ai đó? À bro 😆", "Hôm nay bro làm gì vui không? ✨", "Mình nhớ bro quá 🥹",
        "Vỗ vỗ đầu nè 🫳", "Cứ thong thả nha bro 🍵", "Bro là nhất 👍",
    )
    val tapSleep = listOf(
        "Ưm… cho ngủ thêm chút 😪", "Đang mơ đẹp mà… 😴", "Ai đánh thức mình vậy… 🥱",
        "Bật nhạc thì mình dậy liền 🎵", "Zzz… đừng chọc… 💤", "5 phút nữa thôi bro… 😪",
        "Mắt không mở nổi… 🫣", "Đang ngủ ngon mà 😤", "Hơ… gì vậy… 🥱",
        "Để mình ngủ tiếp nha 🛏️", "Ủa sáng rồi hả… 🌅", "Mình đang sạc pin đó 🔋",
    )
    val tapFaint = listOf("@@…", "…xỉu rồi… 😵", "…cứu… 🥴", "…ngất ngây… 😵‍💫", "…chóng mặt… 💫", "…đói… mệt… 🫠")

    // ---------------- Tỉnh lại sau khi xỉu
    val revive = listOf(
        "Ơ... bro về rồi à 🥹", "Mình tưởng bro quên mình rồi 🥺", "Bro về rồi, có cơm rồi 🍚",
        "Hồi sinh thành công ✨", "Mình mới xỉu xíu thôi, không sao 😅", "Đói meo luôn đó bro 😵",
        "Nhớ bro quá trời 🫂", "Bật nhạc cho mình ăn với 🥺", "Mình còn sống nè! 🙌",
        "Lần sau ghé thường xuyên nha 🥹", "Cứ tưởng không gặp lại nữa 😭", "Mình ổn rồi, bro đừng lo 💚",
    )

    // ---------------- Bài yêu thích và đổi bài
    val favorite = listOf(
        "Bài ruột của bro nè ⭐", "Ồ bài này bro gắn sao nè ⭐", "Bài tủ tới rồi 🎉", "Nghe bài này là bro vui liền 😄",
        "{title} là chân ái ⭐", "Mình cũng thích bài này ghê 💚", "Repeat 100 lần cũng được 🔁",
        "Bài này hợp với {food} lắm {emoji}", "Gu của bro đỉnh ghê ⭐", "Đợi bài này nãy giờ 🥹",
        "Nhạc yêu thích, đồ ăn yêu thích ⭐{emoji}", "Bài này nghe hoài không chán 🎧", "Hát theo đi bro 🎤",
        "Bài này là kỷ niệm phải không 🥹", "Top 1 trong lòng bro đây rồi 🏆",
    )
    val songChange = listOf(
        "Ồ, bài {title} nè 🎵", "Đổi bài rồi, đổi món luôn {emoji}", "Bài mới, mood mới ✨",
        "{title}… nghe tên đã thấy hay 🎶", "Ủa bài này lạ ta 🤔", "Bài này của {artist} đúng không 🎤",
        "{artist} hát hay ghê 🎤", "Chọn bài khéo ghê bro 👌", "Tới bài {title} rồi, gật gù thôi 🎧",
        "Bài này nghe chill nè 🍃", "Mở to lên xíu được không 🔊", "Món mới: {food} {emoji}",
        "Bài kế tiếp, xin mời ✨", "Next bài ngon lành 👍", "Bài này hợp thời tiết ghê 🌤️",
        "Bro đang có tâm trạng gì vậy? 🎵", "Bài này mà ăn {food} thì hết ý {emoji}", "Nghe {artist} hoài không chán 💚",
        "Wow, bài này hay nha 😮", "Mình nhún nhảy nè 💃",
    )

    // ---------------- Theo buổi
    val morning = listOf(
        "Chào buổi sáng bro ☀️", "Cà phê chưa bro? ☕", "Sáng nay trời đẹp ghê 🌤️", "Ăn sáng chưa đó? 🥖",
        "Ngày mới năng suất nha bro 💪", "Dậy sớm ghê ta 🌅", "Sáng sớm nghe nhạc tỉnh cả người 🎶",
        "Hôm nay sẽ là một ngày tốt 🍀", "Vươn vai cái nào 🙆", "Sáng nay mình ăn {food} {emoji}",
        "Đánh răng chưa bro 🪥", "Bắt đầu ngày mới bằng bài này là chuẩn ✨",
    )
    val noon = listOf(
        "Trưa rồi, ăn cơm chưa bro? 🍚", "Nghỉ trưa xíu đi bro 😴", "Trưa nắng ghê ☀️", "Hôm nay bro thế nào? 🌼",
        "Ăn trưa xong nghe nhạc chill 🎶", "Buổi trưa mà có {food} là nhất {emoji}", "Nghỉ ngơi chút rồi chiến tiếp 💪",
        "Uống nước đi bro, trưa nóng lắm 💧", "Trưa nay ăn gì đó? 🤔", "Một giấc trưa ngắn là đủ ⏰",
        "Buổi trưa lười biếng nhất ngày 🫠", "Nửa ngày rồi, cố lên bro 🔥",
    )
    val afternoon = listOf(
        "Chiều rồi, cố thêm chút nữa nha 💪", "Một bài cho đỡ mệt nhé bro 🎵", "Xế chiều ăn vặt không? 🍪",
        "Sắp hết ngày rồi 🌇", "Chiều nay trời đẹp ghê 🌤️", "Uống ly trà sữa không bro 🧋",
        "Giờ này buồn ngủ nhất luôn 🥱", "Nghỉ mắt xíu đi bro 👀", "Chiều chiều nghe nhạc là đúng bài 🎶",
        "Làm xong việc chưa bro? ✅", "Bữa xế có {food} {emoji}", "Chiều nay chill thôi 🍃",
    )
    val evening = listOf(
        "Chào buổi tối bro 🌆", "Tối nay nghe gì đây? 🎵", "Xong việc rồi thì chill thôi 🍃", "Ăn tối chưa đó? 🍛",
        "Một ngày dài rồi, thả lỏng đi 😌", "Tối nay trời mát ghê 🌙", "Bữa tối có {food} {emoji}",
        "Tắm rửa rồi nghe nhạc là nhất 🛁", "Tối nay bro định làm gì? ✨", "Tắt đèn bớt, bật nhạc lên 🎶",
        "Hoàng hôn đẹp quá trời 🌇", "Cuối ngày rồi, tự thưởng một bài 🎁",
    )
    val night = listOf(
        "Vài bài nhẹ trước khi ngủ nhé 🌙", "Đêm yên tĩnh, nhạc càng hay 🌌", "Nghe trên giường thì nhớ hẹn giờ ngủ nha 💤",
        "Tối muộn rồi bro 🌙", "Mai còn đi làm đó 😴", "Để volume nhỏ thôi kẻo hàng xóm 🤫",
        "Trăng lên cao rồi 🌕", "Đêm nay ngủ ngon nha bro 💚", "Bài cuối rồi đi ngủ nha 🥱",
        "Đêm khuya tâm sự cùng nhạc 🎧", "Mình cũng buồn ngủ rồi nè 😪", "Tắt màn hình cho đỡ chói mắt nha 📵",
    )
    val late = listOf(
        "Khuya rồi, đi ngủ đi bro 🌙", "Mai còn dậy sớm đó 😴", "2 giờ sáng rồi bro ơi 🕑",
        "Capybara cũng đi ngủ hết rồi kìa 💤", "Thức khuya không tốt đâu 🫣", "Ngủ đi, mai nghe tiếp 🌙",
        "Bật hẹn giờ ngủ đi bro 💤", "Đêm nay dài ghê 🌌", "Mắt thâm quầng bây giờ 🐼", "Ngủ ngon nha bro 💚",
    )

    // ---------------- Thời tiết
    val rain = listOf(
        "Trời mưa, nghe nhạc là chuẩn bài 🌧️", "Ra đường nhớ mang áo mưa nha bro ☔", "Mưa rơi tí tách hợp nhạc ghê 🌧️",
        "Trời mưa mà ăn {food} là nhất {emoji}", "Mưa vầy chỉ muốn ở nhà 🏠", "Nghe tiếng mưa với tiếng nhạc 🎶",
        "Cẩn thận đường trơn nha bro 🛵", "Mưa làm mình buồn ngủ ghê 😪", "Trời mưa, mood tình ca 💧",
        "Nhớ đem dù nha 🌂", "Mưa to quá, ở nhà nghe nhạc thôi 🌧️", "Mưa này mà có ly cà phê nóng ☕",
    )
    val storm = listOf(
        "Có dông đó, ở trong nhà cho an toàn ⛈️", "Sấm to quá, mình sợ 😨", "Ngoài kia giông bão, trong này chill 🏠",
        "Rút sạc mấy đồ điện khi sấm nha bro ⚡", "Ôm mình cho đỡ sợ đi 🫂", "Bật nhạc to lên át tiếng sấm 🔊",
        "Đừng ra ngoài lúc này nha bro ⛈️", "Bão bùng nhưng nhạc vẫn hay 🎶",
    )
    val hot = listOf(
        "Nóng {temp}° lận, uống nhiều nước nha 💧", "Nắng như đổ lửa ☀️", "Muốn nhảy xuống hồ quá 🏊",
        "Ăn kem cho mát không bro 🍦", "Nóng quá, capybara tan chảy 🫠", "Bật quạt lên đi bro 🌀",
        "Ra đường nhớ đội nón nha 🧢", "Nóng vầy uống nước mía là nhất 🥤", "Mình muốn ngâm suối mát ♨️",
        "Trời {temp}° rồi đó bro 🥵",
    )
    val cool = listOf(
        "Trời mát ghê, dễ chịu quá 🍃", "Se se lạnh, hợp nghe nhạc buồn 🌬️", "Mặc thêm áo nha bro 🧥",
        "Trời {temp}°, mát rượi 😌", "Thời tiết này ăn {food} nóng là nhất {emoji}", "Lạnh lạnh muốn ôm gấu bông 🧸",
    )

    // ---------------- Ngày trong tuần
    val monday = listOf("Thứ Hai rồi, cố lên bro 💪", "Đầu tuần năng lượng lên nào 🔋", "Thứ Hai không đáng sợ lắm đâu 🥲", "Tuần mới, nhạc mới ✨", "Bắt đầu tuần bằng bài này nha 🎶")
    val friday = listOf("Thứ Sáu rồi! 🎉", "Sắp cuối tuần rồi bro ơi 🥳", "Friday mood 🕺", "Tối nay đi chơi không bro? 🌃", "Ráng nốt hôm nay thôi 💪")
    val saturday = listOf("Thứ Bảy chill thôi 😎", "Cuối tuần ngủ nướng đã ghê 🛏️", "Hôm nay không làm gì hết 🍃", "Thứ Bảy là ngày của nhạc 🎶", "Đi chơi hay ở nhà nghe nhạc đây? 🤔")
    val sunday = listOf("Chủ Nhật lười biếng 🫠", "Mai lại thứ Hai rồi 🥲", "Chủ Nhật ăn ngon nghe nhạc hay 🍜", "Chuẩn bị tinh thần cho tuần mới nha 💚", "Chủ Nhật dọn nhà hay nằm dài? 🛋️")

    // ---------------- Quan tâm sức khỏe
    val care = listOf(
        "Nghe lâu rồi đó, uống nước đi bro 💧", "Đứng dậy vươn vai cái nào 🙆", "Nhìn xa xa cho mắt nghỉ nha 👀",
        "Ngồi thẳng lưng lên bro 🪑", "Volume đừng to quá kẻo hại tai 🔉", "Hít thở sâu nào 🌬️",
        "Bro ăn uống đầy đủ chưa? 🍚", "Ra ngoài phơi nắng xíu đi ☀️", "Nghỉ tai 5 phút rồi nghe tiếp nha 🎧",
        "Uống nước chưa? Mình uống rồi nè 🥤", "Nhớ ngủ đủ giấc nha bro 💤", "Đi bộ một vòng cho khỏe 🚶",
        "Cười lên cái nào 😄", "Bro làm tốt lắm rồi 💚", "Hôm nay nhớ tự thưởng cho mình nha 🎁",
        "Nhắn tin hỏi thăm ai đó đi bro 📱", "Đừng quên ăn rau nha 🥬", "Đeo tai nghe lâu thì cho tai nghỉ xíu 🎧",
        "Mệt thì nghỉ, đừng cố quá 🍃", "Bro là người tuyệt vời ✨",
    )

    // ---------------- Triết lý capybara
    val philosophy = listOf(
        "Ngồi yên, mọi chuyện rồi sẽ ổn 🍃", "Không vội, không lo, không nghĩ nhiều 😌", "Cứ chill đi, đời còn dài 🌊",
        "Hạnh phúc là ăn no ngủ kỹ 😴", "Ai cũng là bạn của capybara 🤝", "Gặp chuyện khó thì ngâm suối nước nóng ♨️",
        "Sống chậm lại một chút bro 🐢", "Không có gì là một bài nhạc không giải quyết được 🎶", "Bình tĩnh là sức mạnh 🧘",
        "Thả trôi như nước 🌊", "Đôi khi chỉ cần ngồi yên thôi 🍃", "Mỗi ngày một miếng {food}, đời không cần gì thêm {emoji}",
        "Bạn không cần phải vội 🕰️", "Ăn ngon, ngủ ngon, nghe nhạc ngon ✨", "Đừng so sánh mình với ai, mình là capybara 😎",
        "Vấn đề nào rồi cũng trôi qua 🍂", "Chill là một lối sống 🍃", "Mọi thứ đều ổn nếu có nhạc 🎵",
        "Hít vào bình yên, thở ra lo âu 🌬️", "Thế giới rộng lớn, mình chỉ cần một góc chill 🛋️",
    )

    // ---------------- Chọn câu

    fun fill(line: String, c: PetCtx): String = line
        .replace("{food}", c.food.name)
        .replace("{emoji}", c.food.emoji)
        .replace("{title}", c.title)
        .replace("{artist}", c.artist)
        .replace("{temp}", c.temp?.toString() ?: "")

    private fun usable(line: String, c: PetCtx): Boolean {
        if ("{artist}" in line && (c.artist.isBlank() || c.artist.startsWith("Không rõ"))) return false
        if ("{title}" in line && c.title.isBlank()) return false
        if ("{temp}" in line && c.temp == null) return false
        return true
    }

    internal fun pickFrom(pool: List<String>, c: PetCtx): String? =
        pool.filter { usable(it, c) }.randomOrNull()?.let { fill(it, c) }

    private fun slotLines(slot: DaySlot) = when (slot) {
        DaySlot.MORNING -> morning
        DaySlot.NOON -> noon
        DaySlot.AFTERNOON -> afternoon
        DaySlot.EVENING -> evening
        DaySlot.NIGHT -> night
        DaySlot.LATE -> late
    }

    private fun weekdayLines(): List<String> = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> monday
        Calendar.FRIDAY -> friday
        Calendar.SATURDAY -> saturday
        Calendar.SUNDAY -> sunday
        else -> emptyList()
    }

    private fun weatherLines(w: Weather?): List<String> = when {
        w == null -> emptyList()
        w.kind == SkyKind.STORM -> storm
        w.kind == SkyKind.RAIN -> rain
        w.tempC >= 33 -> hot
        w.tempC <= 22 -> cool
        else -> emptyList()
    }

    /** Câu tự nói khi đang thức và đang nghe nhạc. */
    fun ambientAwake(c: PetCtx, tired: Boolean, hungry: Boolean, night: Boolean, slot: DaySlot, weather: Weather?): String? {
        if (tired) return pickFrom(tiredLines, c)
        if (hungry) return pickFrom(hungryEating, c)
        val pool = mutableListOf<String>()
        repeat(3) { pool += eat }
        if (night) repeat(2) { pool += eatNight }
        pool += slotLines(slot)
        pool += weatherLines(weather)
        pool += weekdayLines()
        pool += care
        pool += philosophy
        return pickFrom(pool, c)
    }

    /** Câu chung theo buổi, thời tiết, ngày, sức khỏe cho rái cá: bỏ câu nhắc capybara, đổi "bro" thành "cậu". */
    internal fun sharedAmbient(slot: DaySlot, weather: Weather?): List<String> =
        (slotLines(slot) + weatherLines(weather) + weekdayLines() + care)
            .filterNot { it.contains("capy", ignoreCase = true) }
            .map { it.replace("bro", "cậu").replace("Bro", "Cậu") }

    fun sleep(c: PetCtx) = pickFrom(sleepTalk, c)
    fun rub(c: PetCtx) = pickFrom(full, c)
    fun tap(c: PetCtx, sleeping: Boolean, fainted: Boolean) = pickFrom(
        when {
            fainted -> tapFaint
            sleeping -> tapSleep
            else -> tapAwake
        }, c,
    )
    fun revive(c: PetCtx) = pickFrom(revive, c)
    fun favorite(c: PetCtx) = pickFrom(favorite, c)
    fun songChange(c: PetCtx) = pickFrom(songChange, c)
}
