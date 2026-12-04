package com.example.ui.messages

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.home.EventArtworkType

enum class MessageSegment(val id: String, val labelRes: Int) {
  KREATOR("kreator", R.string.message_segment_kreator),
  GRUP("grup", R.string.message_segment_grup),
  NOTIFIKASI("notifikasi", R.string.message_segment_notifikasi),
}

@Immutable
data class ChatMessage(
  val id: String,
  val senderId: String,
  val senderName: String,
  val senderInitial: String,
  val avatarColor: Color,
  val isCreator: Boolean = false,
  val text: String,
  val isSelf: Boolean = false,
)

@Immutable
data class ChatThread(
  val id: String,
  val eventId: String,
  val title: String,
  val subtitleType: String,
  val segment: MessageSegment,
  val gradientColors: List<Color>,
  @DrawableRes val photoRes: Int? = null,
  val emoji: String = "",
  val messages: List<ChatMessage>,
  val showSenderLabels: Boolean = true,
  val subtitleMaxLines: Int = 1,
) {
  val lastMessagePreview: String
    get() = messages.lastOrNull()?.text.orEmpty()
}

@Immutable
data class NotificationThreadItem(
  val id: String,
  val eventId: String,
  val title: String,
  val message: String,
  val gradientColors: List<Color>,
  @DrawableRes val photoRes: Int? = null,
  val emoji: String = "",
)

object MessageSampleData {
  private val creatorPink = Color(0xFFE61E4D)
  private val memberBlue = Color(0xFF4A89DC)
  private val memberGreen = Color(0xFF57B87B)

  val initialGroupThreads: List<ChatThread> = listOf(
    ChatThread(
      id = "group_fun_run_5k",
      eventId = "fun_run_5k",
      title = "Grup Fun Run 5K Pagi di Jalan Sudirman",
      subtitleType = "Grup",
      segment = MessageSegment.GRUP,
      gradientColors = listOf(Color(0xFF4AA470), Color(0xFF7EC599)),
      photoRes = R.drawable.img_fun_run_1796337149773,
      emoji = "\uD83C\uDFC3",
      messages = listOf(
        ChatMessage(
          id = "fr_1",
          senderId = "creator_lari",
          senderName = "Lari Pagi Jakarta",
          senderInitial = "L",
          avatarColor = creatorPink,
          isCreator = true,
          text = "Selamat datang di grup! Kenalan dulu yuk.",
        ),
        ChatMessage(
          id = "fr_2",
          senderId = "member_rina",
          senderName = "Rina",
          senderInitial = "R",
          avatarColor = memberBlue,
          text = "Halo semua! Aku Rina, baru pertama kali ikut \uD83D\uDC4B",
        ),
        ChatMessage(
          id = "fr_3",
          senderId = "member_rina",
          senderName = "Rina",
          senderInitial = "R",
          avatarColor = memberBlue,
          text = "Ada yang dari Bandung juga?",
        ),
        ChatMessage(
          id = "fr_4",
          senderId = "member_dimas",
          senderName = "Dimas",
          senderInitial = "D",
          avatarColor = memberGreen,
          text = "Dimas di sini. Sampai ketemu hari H!",
        ),
      ),
    ),
    ChatThread(
      id = "group_esport_sparring",
      eventId = "esport_sparring",
      title = "Grup Community E-Sport Sparring Night & Watch Party",
      subtitleType = "Grup",
      segment = MessageSegment.GRUP,
      gradientColors = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
      photoRes = R.drawable.img_esport_night_1796337147560,
      emoji = "\uD83C\uDFAE",
      messages = listOf(
        ChatMessage(
          id = "es_1",
          senderId = "creator_esport",
          senderName = "E-Sport Community Jakarta",
          senderInitial = "E",
          avatarColor = creatorPink,
          isCreator = true,
          text = "Selamat datang di grup! Kenalan dulu yuk.",
        ),
        ChatMessage(
          id = "es_2",
          senderId = "member_rina",
          senderName = "Rina",
          senderInitial = "R",
          avatarColor = memberBlue,
          text = "Halo semua! Aku Rina, baru pertama kali ikut \uD83D\uDC4B",
        ),
        ChatMessage(
          id = "es_3",
          senderId = "member_rina",
          senderName = "Rina",
          senderInitial = "R",
          avatarColor = memberBlue,
          text = "Ada yang dari Bandung juga?",
        ),
        ChatMessage(
          id = "es_4",
          senderId = "member_dimas",
          senderName = "Dimas",
          senderInitial = "D",
          avatarColor = memberGreen,
          text = "Dimas di sini. Sampai ketemu hari H!",
        ),
      ),
    ),
    ChatThread(
      id = "group_futsal_kemang",
      eventId = "futsal_kemang",
      title = "Grup Mabar Futsal Malam Mingguan",
      subtitleType = "Grup",
      segment = MessageSegment.GRUP,
      gradientColors = listOf(Color(0xFF2873C5), Color(0xFF69A5E8)),
      photoRes = R.drawable.img_futsal_night_1796338370561,
      emoji = "\u26BD",
      messages = listOf(
        ChatMessage(
          id = "ft_1",
          senderId = "creator_futsal",
          senderName = "Kemang Futsal Club",
          senderInitial = "K",
          avatarColor = creatorPink,
          isCreator = true,
          text = "Lapangan B sudah siap! Jangan lupa bawa sepatu futsal dan air minum.",
        ),
        ChatMessage(
          id = "ft_2",
          senderId = "member_dimas",
          senderName = "Dimas",
          senderInitial = "D",
          avatarColor = memberGreen,
          text = "Dimas di sini. Sampai ketemu hari H!",
        ),
      ),
    ),
    ChatThread(
      id = "group_ngopi_desain",
      eventId = "ngopi_desain",
      title = "Grup Ngopi & Diskusi Desain Aplikasi",
      subtitleType = "Grup",
      segment = MessageSegment.GRUP,
      gradientColors = listOf(Color(0xFF7B4FE2), Color(0xFFA78BFA)),
      photoRes = R.drawable.img_coffee_design_1796337149330,
      emoji = "\u2615",
      messages = listOf(
        ChatMessage(
          id = "ng_1",
          senderId = "creator_design",
          senderName = "Design Coffee Club",
          senderInitial = "D",
          avatarColor = creatorPink,
          isCreator = true,
          text = "Selamat datang! Boleh bawa laptop atau portofolio kalau mau sharing.",
        ),
        ChatMessage(
          id = "ng_2",
          senderId = "member_dimas",
          senderName = "Dimas",
          senderInitial = "D",
          avatarColor = memberGreen,
          text = "Dimas di sini. Sampai ketemu hari H!",
        ),
      ),
    ),
  )

  val initialCreatorThreads: List<ChatThread> = listOf(
    ChatThread(
      id = "creator_esport",
      eventId = "esport_sparring",
      title = "E-Sport Community Jakarta",
      subtitleType = "Kreator",
      segment = MessageSegment.KREATOR,
      gradientColors = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
      photoRes = R.drawable.img_esport_night_1796337147560,
      emoji = "\uD83C\uDFAE",
      messages = listOf(
        ChatMessage(
          id = "cr_1",
          senderId = "creator_esport",
          senderName = "E-Sport Community Jakarta",
          senderInitial = "E",
          avatarColor = creatorPink,
          isCreator = true,
          text = "Halo! Kalau ada pertanyaan soal perlengkapan sparring, kabari di sini ya.",
        ),
      ),
    ),
    ChatThread(
      id = "creator_lari",
      eventId = "fun_run_5k",
      title = "Lari Pagi Jakarta",
      subtitleType = "Kreator",
      segment = MessageSegment.KREATOR,
      gradientColors = listOf(Color(0xFF4AA470), Color(0xFF7EC599)),
      photoRes = R.drawable.img_fun_run_1796337149773,
      emoji = "\uD83C\uDFC3",
      messages = listOf(
        ChatMessage(
          id = "cr_2",
          senderId = "creator_lari",
          senderName = "Lari Pagi Jakarta",
          senderInitial = "L",
          avatarColor = creatorPink,
          isCreator = true,
          text = "Titik kumpul mulai pukul 05.15 WIB di dekat Bundaran HI sisi timur.",
        ),
      ),
    ),
  )

  val initialNotifications: List<NotificationThreadItem> = listOf(
    NotificationThreadItem(
      id = "notif_confirm_esport",
      eventId = "esport_sparring",
      title = "Konfirmasi Tag Community E-Sport Sparring Night",
      message = "Pembayaran berhasil! Tunjukkan kode DJK-97DA67 saat check-in.",
      gradientColors = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
      photoRes = R.drawable.img_esport_night_1796337147560,
      emoji = "\uD83C\uDFAE",
    ),
    NotificationThreadItem(
      id = "notif_reminder_run",
      eventId = "fun_run_5k",
      title = "Pengingat H-1 Fun Run 5K Pagi di Jalan Sudirman",
      message = "Siapkan sepatu lari terbaikmu, pemanasan dimulai pukul 05.30 WIB.",
      gradientColors = listOf(Color(0xFF4AA470), Color(0xFF7EC599)),
      photoRes = R.drawable.img_fun_run_1796337149773,
      emoji = "\uD83C\uDFC3",
    ),
  )

  fun createGroupForEvent(rawEventId: String): ChatThread {
    val resolvedId = DetailSampleRepository.resolveEventId(rawEventId)
    val existing = initialGroupThreads.firstOrNull { it.eventId == resolvedId }
    if (existing != null) return existing

    val detail = DetailSampleRepository.getDetailForEvent(
      rawEventId = resolvedId,
      favoriteIds = emptySet(),
    )
    val event = detail.event
    val gradient = when (event.artwork) {
      EventArtworkType.ESPORT -> listOf(Color(0xFF3E444F), Color(0xFF4F5764))
      EventArtworkType.FUN_RUN -> listOf(Color(0xFF4AA470), Color(0xFF7EC599))
      EventArtworkType.FUTSAL_NIGHT -> listOf(Color(0xFF2873C5), Color(0xFF69A5E8))
      EventArtworkType.COFFEE_DESIGN -> listOf(Color(0xFF7B4FE2), Color(0xFFA78BFA))
      EventArtworkType.YOGA_SUNRISE -> listOf(Color(0xFFC27947), Color(0xFFE3A87C))
      else -> listOf(Color(0xFF3E444F), Color(0xFF5D6675))
    }

    return ChatThread(
      id = "group_${event.id}",
      eventId = event.id,
      title = "Grup ${event.title}",
      subtitleType = "Grup",
      segment = MessageSegment.GRUP,
      gradientColors = gradient,
      photoRes = DetailSampleRepository.drawableForArtwork(event.artwork),
      messages = listOf(
        ChatMessage(
          id = "${event.id}_m1",
          senderId = "creator_${event.id}",
          senderName = detail.creatorName,
          senderInitial = detail.creatorInitial,
          avatarColor = creatorPink,
          isCreator = true,
          text = "Selamat datang di grup ${event.title}! Kenalan dulu yuk.",
        ),
        ChatMessage(
          id = "${event.id}_m2",
          senderId = "member_rina",
          senderName = "Rina",
          senderInitial = "R",
          avatarColor = memberBlue,
          text = "Halo semua! Aku Rina, baru pertama kali ikut \uD83D\uDC4B",
        ),
        ChatMessage(
          id = "${event.id}_m3",
          senderId = "member_dimas",
          senderName = "Dimas",
          senderInitial = "D",
          avatarColor = memberGreen,
          text = "Dimas di sini. Sampai ketemu hari H!",
        ),
      ),
    )
  }

  val initialCreatorMemberThreads: List<ChatThread> = listOf(
    ChatThread(
      id = "creator_dm_member_rina",
      eventId = "esport_sparring",
      title = "Rina",
      subtitleType = "Anggota · Community E-Sport Sparring Night & Watch Party",
      segment = MessageSegment.KREATOR,
      gradientColors = listOf(Color(0xFF4A90E2), Color(0xFF4A90E2)),
      photoRes = null,
      emoji = "",
      showSenderLabels = false,
      subtitleMaxLines = 2,
      messages = listOf(
        ChatMessage(
          id = "cdm_rina_1",
          senderId = "member_rina",
          senderName = "Rina",
          senderInitial = "R",
          avatarColor = Color(0xFF4A90E2),
          isCreator = false,
          text = "Halo! Aku mau tanya soal ajakannya, boleh?",
        ),
      ),
    ),
    ChatThread(
      id = "creator_dm_member_dimas",
      eventId = "esport_sparring",
      title = "Dimas",
      subtitleType = "Anggota · Community E-Sport Sparring Night & Watch Party",
      segment = MessageSegment.KREATOR,
      gradientColors = listOf(Color(0xFF5CA974), Color(0xFF5CA974)),
      photoRes = null,
      emoji = "",
      showSenderLabels = false,
      subtitleMaxLines = 2,
      messages = listOf(
        ChatMessage(
          id = "cdm_dimas_1",
          senderId = "member_dimas",
          senderName = "Dimas",
          senderInitial = "D",
          avatarColor = Color(0xFF5CA974),
          isCreator = false,
          text = "Halo! Aku mau tanya soal ajakannya, boleh?",
        ),
      ),
    ),
    ChatThread(
      id = "creator_dm_member_salsa",
      eventId = "esport_sparring",
      title = "Salsa",
      subtitleType = "Anggota · Community E-Sport Sparring Night & Watch Party",
      segment = MessageSegment.KREATOR,
      gradientColors = listOf(Color(0xFF5CA974), Color(0xFF5CA974)),
      photoRes = null,
      emoji = "",
      showSenderLabels = false,
      subtitleMaxLines = 2,
      messages = listOf(
        ChatMessage(
          id = "cdm_salsa_1",
          senderId = "member_salsa",
          senderName = "Salsa",
          senderInitial = "S",
          avatarColor = Color(0xFF5CA974),
          isCreator = false,
          text = "Halo! Aku mau tanya soal ajakannya, boleh?",
        ),
      ),
    ),
    ChatThread(
      id = "creator_dm_rev_bagas",
      eventId = "esport_sparring",
      title = "Bagas",
      subtitleType = "Anggota · Community E-Sport Sparring Night & Watch Party",
      segment = MessageSegment.KREATOR,
      gradientColors = listOf(Color(0xFF4A90E2), Color(0xFF4A90E2)),
      photoRes = null,
      emoji = "",
      showSenderLabels = false,
      subtitleMaxLines = 2,
      messages = listOf(
        ChatMessage(
          id = "cdm_bagas_1",
          senderId = "rev_bagas",
          senderName = "Bagas",
          senderInitial = "B",
          avatarColor = Color(0xFF4A90E2),
          isCreator = false,
          text = "Halo! Aku mau tanya soal ajakannya, boleh?",
        ),
      ),
    ),
  )
}
