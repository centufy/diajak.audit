package com.example.ui.profile

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.favorite.FavoriteEventItem
import com.example.ui.home.HomeSampleData

enum class UserProfileSegment {
  JEJAK,
  AJAKAN,
}

@Immutable
data class UserProfileData(
  val id: String,
  val name: String,
  val initial: String,
  val avatarColor: Color,
  val isCreator: Boolean,
  val city: String,
  val joinedSince: String,
  val jejakEvents: List<FavoriteEventItem>,
  val ajakanEvents: List<FavoriteEventItem>,
  val isOwnProfile: Boolean = false,
)

object UserProfileRepository {
  private val accentPink = Color(0xFFE61E4D)
  private val memberBlue = Color(0xFF4A89DC)
  private val memberCoral = Color(0xFFE87A64)
  private val memberGreen = Color(0xFF57B87B)

  private fun eventCard(eventId: String): FavoriteEventItem {
    val resolvedId = DetailSampleRepository.resolveEventId(eventId)
    val event = HomeSampleData.events.firstOrNull { it.id == resolvedId }
      ?: HomeSampleData.events.first()
    return FavoriteEventItem(
      id = event.id,
      monthLabel = event.monthLabel,
      dayNumber = event.dayNumber,
      title = event.title,
      location = event.location,
      priceLabel = event.fullPriceLabel,
      priceAmount = event.priceAmount,
      photoRes = DetailSampleRepository.drawableForArtwork(event.artwork),
    )
  }

  private val staticProfiles: List<UserProfileData> = listOf(
    UserProfileData(
      id = "creator_esport",
      name = "E-Sport Community Jakarta",
      initial = "E",
      avatarColor = accentPink,
      isCreator = true,
      city = "Jakarta Pusat",
      joinedSince = "Mei 2026",
      jejakEvents = listOf(eventCard("yoga_sunrise")),
      ajakanEvents = listOf(eventCard("esport_sparring")),
    ),
    UserProfileData(
      id = "creator_lari",
      name = "Lari Pagi Jakarta",
      initial = "L",
      avatarColor = accentPink,
      isCreator = true,
      city = "Jakarta Selatan",
      joinedSince = "April 2026",
      jejakEvents = listOf(eventCard("yoga_sunrise")),
      ajakanEvents = listOf(eventCard("fun_run_5k")),
    ),
    UserProfileData(
      id = "creator_futsal",
      name = "Kemang Futsal Club",
      initial = "K",
      avatarColor = accentPink,
      isCreator = true,
      city = "Jakarta Selatan",
      joinedSince = "Maret 2026",
      jejakEvents = listOf(eventCard("fun_run_5k")),
      ajakanEvents = listOf(eventCard("futsal_kemang")),
    ),
    UserProfileData(
      id = "creator_design",
      name = "Design Coffee Club",
      initial = "D",
      avatarColor = accentPink,
      isCreator = true,
      city = "Yogyakarta",
      joinedSince = "Juni 2026",
      jejakEvents = listOf(eventCard("boardgame_scbd")),
      ajakanEvents = listOf(eventCard("ngopi_desain")),
    ),
    UserProfileData(
      id = "rev_bagas",
      name = "Bagas",
      initial = "B",
      avatarColor = memberBlue,
      isCreator = false,
      city = "Surabaya",
      joinedSince = "Agustus 2026",
      jejakEvents = listOf(eventCard("fun_run_5k"), eventCard("ngopi_desain")),
      ajakanEvents = emptyList(),
    ),
    UserProfileData(
      id = "rev_nadia",
      name = "Nadia",
      initial = "N",
      avatarColor = memberCoral,
      isCreator = false,
      city = "Semarang",
      joinedSince = "Juli 2026",
      jejakEvents = listOf(eventCard("esport_sparring"), eventCard("yoga_sunrise")),
      ajakanEvents = emptyList(),
    ),
    UserProfileData(
      id = "rev_fajar",
      name = "Fajar",
      initial = "F",
      avatarColor = memberBlue,
      isCreator = false,
      city = "Malang",
      joinedSince = "Agustus 2026",
      jejakEvents = listOf(eventCard("futsal_kemang")),
      ajakanEvents = emptyList(),
    ),
    UserProfileData(
      id = "rev_putri",
      name = "Putri",
      initial = "P",
      avatarColor = memberBlue,
      isCreator = false,
      city = "Bekasi",
      joinedSince = "September 2026",
      jejakEvents = listOf(eventCard("padel_senopati")),
      ajakanEvents = emptyList(),
    ),
    UserProfileData(
      id = "rev_rizky",
      name = "Rizky",
      initial = "R",
      avatarColor = memberCoral,
      isCreator = false,
      city = "Depok",
      joinedSince = "Juli 2026",
      jejakEvents = listOf(eventCard("gowes_sudirman"), eventCard("hiking_sentul")),
      ajakanEvents = emptyList(),
    ),
    UserProfileData(
      id = "member_rina",
      name = "Rina",
      initial = "R",
      avatarColor = memberBlue,
      isCreator = false,
      city = "Bandung",
      joinedSince = "Oktober 2026",
      jejakEvents = listOf(eventCard("fun_run_5k")),
      ajakanEvents = emptyList(),
    ),
    UserProfileData(
      id = "member_dimas",
      name = "Dimas",
      initial = "D",
      avatarColor = memberGreen,
      isCreator = false,
      city = "Jakarta Timur",
      joinedSince = "September 2026",
      jejakEvents = listOf(eventCard("fun_run_5k"), eventCard("futsal_kemang")),
      ajakanEvents = emptyList(),
    ),
    UserProfileData(
      id = "member_salsa",
      name = "Salsa",
      initial = "S",
      avatarColor = memberGreen,
      isCreator = false,
      city = "Tangerang",
      joinedSince = "Agustus 2026",
      jejakEvents = listOf(eventCard("esport_sparring"), eventCard("yoga_sunrise")),
      ajakanEvents = emptyList(),
    ),
  )

  fun ownProfile(
    name: String,
    city: String,
  ): UserProfileData {
    val cleanName = name.trim().ifEmpty { "Anggy Saputra" }
    val cleanCity = city.substringBefore(",").trim().ifEmpty { "Yogyakarta" }
    val initial = cleanName.firstOrNull()?.uppercaseChar()?.toString() ?: "A"
    return UserProfileData(
      id = "self",
      name = cleanName,
      initial = initial,
      avatarColor = accentPink,
      isCreator = false,
      city = cleanCity,
      joinedSince = "Desember 2026",
      jejakEvents = listOf(eventCard("fun_run_5k")),
      ajakanEvents = emptyList(),
      isOwnProfile = true,
    )
  }

  fun findByIdOrFallback(
    id: String,
    name: String = "",
    initial: String = "",
    avatarColor: Color = accentPink,
    isCreator: Boolean = false,
    city: String = "Jakarta",
    eventId: String? = null,
    ownName: String = "Anggy Saputra",
    ownCity: String = "Yogyakarta, Indonesia",
  ): UserProfileData {
    if (id == "self") {
      return ownProfile(name = ownName, city = ownCity)
    }
    staticProfiles.firstOrNull { it.id == id }?.let { return it }
    if (name.isNotBlank()) {
      staticProfiles.firstOrNull { it.name.equals(name, ignoreCase = true) }?.let { return it }
    }
    val resolvedName = name.ifBlank { "Komunitas Diajak" }
    val resolvedInitial = initial.ifBlank {
      resolvedName.firstOrNull()?.uppercaseChar()?.toString() ?: "D"
    }
    val hostedEvents = if (isCreator && !eventId.isNullOrBlank()) {
      listOf(eventCard(eventId))
    } else {
      emptyList()
    }
    return UserProfileData(
      id = id.ifBlank { "profile_${resolvedName.lowercase().replace(' ', '_')}" },
      name = resolvedName,
      initial = resolvedInitial,
      avatarColor = avatarColor,
      isCreator = isCreator,
      city = city,
      joinedSince = "Mei 2026",
      jejakEvents = listOf(eventCard("fun_run_5k")),
      ajakanEvents = hostedEvents,
      isOwnProfile = false,
    )
  }
}
