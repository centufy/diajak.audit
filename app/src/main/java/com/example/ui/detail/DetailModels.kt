package com.example.ui.detail

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.favorite.FavoriteEventItem
import com.example.ui.home.EventArtworkType
import com.example.ui.home.HomeEventItem
import com.example.ui.home.HomeSampleData

@Immutable
data class DetailReviewItem(
  val id: String,
  val authorName: String,
  val authorInitial: String,
  val avatarColor: Color,
  val city: String,
  val rating: Int,
  val dateLabel: String,
  val previewComment: String,
  val fullComment: String,
  val isExpandable: Boolean = false,
)

@Immutable
data class DetailEventData(
  val event: HomeEventItem,
  val slideDrawables: List<Int>,
  val ratingText: String,
  val reviewCountText: String,
  val dateTitle: String,
  val timeSubtitle: String,
  val locationAreaSubtitle: String,
  val memberCountTitle: String,
  val remainingSlotsSubtitle: String,
  val aboutDescription: String,
  val benefits: List<String>,
  val creatorName: String,
  val creatorInitial: String,
  val reviews: List<DetailReviewItem>,
  val recommendations: List<FavoriteEventItem>,
)

object DetailSampleRepository {
  private val reviewBlue = Color(0xFF4A89DC)
  private val reviewCoral = Color(0xFFE96A4D)

  private val defaultReviews: List<DetailReviewItem> = listOf(
    DetailReviewItem(
      id = "rev_bagas",
      authorName = "Bagas",
      authorInitial = "B",
      avatarColor = reviewBlue,
      city = "Surabaya",
      rating = 5,
      dateLabel = "September 2026",
      previewComment = "Overall bagus. Sedikit antre di awal, tapi setelah itu lancar. Kualitas ajakan sepadan dengan harganya dan dokumentasinya juga rapi.",
      fullComment = "Overall bagus. Sedikit antre di awal, tapi setelah itu lancar. Kualitas ajakan sepadan dengan harganya dan dokumentasinya juga rapi. Panitia sangat membantu dan suasana komunitasnya ramah untuk peserta baru.",
      isExpandable = true,
    ),
    DetailReviewItem(
      id = "rev_nadia",
      authorName = "Nadia",
      authorInitial = "N",
      avatarColor = reviewCoral,
      city = "Semarang",
      rating = 5,
      dateLabel = "Agustus 2026",
      previewComment = "Suasananya hangat, banyak orang baru yang seru diajak ngobrol. Fasilitasnya lengkap dan kreator selalu mengecek kondisi diajak. Recommended untuk yang mau cari komunitas baru dan kegiatan...",
      fullComment = "Suasananya hangat, banyak orang baru yang seru diajak ngobrol. Fasilitasnya lengkap dan kreator selalu mengecek kondisi diajak. Recommended untuk yang mau cari komunitas baru dan kegiatan akhir pekan yang positif.",
      isExpandable = true,
    ),
    DetailReviewItem(
      id = "rev_fajar",
      authorName = "Fajar",
      authorInitial = "F",
      avatarColor = reviewBlue,
      city = "Malang",
      rating = 5,
      dateLabel = "Agustus 2026",
      previewComment = "Informasinya jelas dan e-tiket QR-nya praktis.",
      fullComment = "Informasinya jelas dan e-tiket QR-nya praktis.",
      isExpandable = false,
    ),
    DetailReviewItem(
      id = "rev_putri",
      authorName = "Putri",
      authorInitial = "P",
      avatarColor = reviewBlue,
      city = "Bekasi",
      rating = 5,
      dateLabel = "Juli 2026",
      previewComment = "Seru dan bermanfaat. Semoga ke depan jadwalnya lebih sering.",
      fullComment = "Seru dan bermanfaat. Semoga ke depan jadwalnya lebih sering.",
      isExpandable = false,
    ),
    DetailReviewItem(
      id = "rev_rizky",
      authorName = "Rizky",
      authorInitial = "R",
      avatarColor = reviewCoral,
      city = "Depok",
      rating = 5,
      dateLabel = "Juli 2026",
      previewComment = "Sudah ketiga kalinya ikut dan selalu puas. Komunitasnya solid dan kreatornya komunikatif lewat chat.",
      fullComment = "Sudah ketiga kalinya ikut dan selalu puas. Komunitasnya solid dan kreatornya komunikatif lewat chat.",
      isExpandable = false,
    ),
  )

  private val defaultBenefits = listOf(
    "Air mineral gratis",
    "Jejak digital dengan kode QR",
    "Kenalan dengan komunitas",
    "Foto dokumentasi ajakan",
    "Sertifikat partisipasi",
  )

  fun resolveEventId(rawId: String): String {
    return when (rawId) {
      "fav_esport" -> "esport_sparring"
      "fav_fun_run" -> "fun_run_5k"
      "fav_futsal" -> "futsal_kemang"
      "fav_yoga" -> "yoga_sunrise"
      "fav_ngopi_desain" -> "ngopi_desain"
      "fav_hiking" -> "hiking_sentul"
      else -> rawId
    }
  }

  @DrawableRes
  fun drawableForArtwork(artwork: EventArtworkType): Int =
    when (artwork) {
      EventArtworkType.ESPORT -> R.drawable.img_esport_night_1796337147560
      EventArtworkType.FUN_RUN -> R.drawable.img_fun_run_1796337149773
      EventArtworkType.COFFEE_DESIGN -> R.drawable.img_coffee_design_1796337149330
      EventArtworkType.YOGA_SUNRISE -> R.drawable.img_yoga_sunrise_1796337374683
      EventArtworkType.FUTSAL_NIGHT -> R.drawable.img_futsal_night_1796338370561
      EventArtworkType.HIKING_TRAIL -> R.drawable.img_hiking_sunrise_1796338372536
      EventArtworkType.PADEL_MATCH -> R.drawable.img_padel_match_1796338698113
      EventArtworkType.CYCLING_MORNING -> R.drawable.img_cycling_morning_1796338698194
      EventArtworkType.PHOTO_WALK -> R.drawable.img_photo_walk_1796338711859
      EventArtworkType.BOARDGAME_CAFE -> R.drawable.img_boardgame_cafe_1796338699413
    }

  private val customEventMap = mutableMapOf<String, DetailEventData>()

  fun upsertCustomEvent(
    event: HomeEventItem,
    dateTitle: String,
    timeSubtitle: String,
    aboutDescription: String,
    benefits: List<String>,
    memberCount: Int,
    maxMembers: Int,
    creatorName: String,
    creatorInitial: String,
  ) {
    val primaryDrawable = drawableForArtwork(event.artwork)
    val slides = listOf(
      primaryDrawable,
      R.drawable.img_coffee_design_1796337149330,
      R.drawable.img_photo_walk_1796338711859,
    )
    val remainingSlots = (maxMembers - memberCount).coerceAtLeast(0)
    val otherEvents = HomeSampleData.events.filter { it.id != event.id }.take(6)
    val recommendations = otherEvents.map { rec ->
      FavoriteEventItem(
        id = rec.id,
        monthLabel = rec.monthLabel,
        dayNumber = rec.dayNumber,
        title = rec.title,
        location = rec.location,
        priceLabel = rec.fullPriceLabel,
        priceAmount = rec.priceAmount,
        photoRes = drawableForArtwork(rec.artwork),
        isFavorite = false,
      )
    }

    customEventMap[event.id] = DetailEventData(
      event = event,
      slideDrawables = slides,
      ratingText = "5,0",
      reviewCountText = "Baru",
      dateTitle = dateTitle,
      timeSubtitle = timeSubtitle,
      locationAreaSubtitle = event.location,
      memberCountTitle = "$memberCount anggota",
      remainingSlotsSubtitle = "Sisa $remainingSlots slot",
      aboutDescription = aboutDescription.ifBlank {
        "Ikuti ${event.title} di ${event.location} bersama komunitas Diajak."
      },
      benefits = benefits.ifEmpty { defaultBenefits },
      creatorName = creatorName,
      creatorInitial = creatorInitial,
      reviews = defaultReviews,
      recommendations = recommendations,
    )
  }

  fun getDetailForEvent(rawEventId: String, favoriteIds: Set<String>): DetailEventData {
    val resolvedId = resolveEventId(rawEventId)
    val customDetail = customEventMap[resolvedId]
    if (customDetail != null) {
      return customDetail.copy(
        event = customDetail.event.copy(isFavorite = customDetail.event.id in favoriteIds),
        recommendations = customDetail.recommendations.map { it.copy(isFavorite = it.id in favoriteIds) },
      )
    }

    val event = HomeSampleData.events.firstOrNull { it.id == resolvedId }
      ?: HomeSampleData.events.first()

    val primaryDrawable = drawableForArtwork(event.artwork)
    val slides = when (event.id) {
      "esport_sparring" -> listOf(
        R.drawable.img_esport_night_1796337147560,
        R.drawable.img_boardgame_cafe_1796338699413,
        R.drawable.img_coffee_design_1796337149330,
      )
      else -> listOf(
        primaryDrawable,
        R.drawable.img_coffee_design_1796337149330,
        R.drawable.img_photo_walk_1796338711859,
      )
    }

    val (dateTitle, timeSubtitle, areaSubtitle, membersTitle, slotsSubtitle, aboutText, creatorName, creatorInitial) =
      detailCopyForEvent(event)

    val otherEvents = HomeSampleData.events.filter { it.id != event.id }
    val recommendedHomeEvents = if (event.id == "esport_sparring") {
      val preferredOrder = listOf(
        "fun_run_5k",
        "futsal_kemang",
        "yoga_sunrise",
        "padel_senopati",
        "gowes_sudirman",
        "hiking_sentul",
      )
      preferredOrder.mapNotNull { id -> otherEvents.firstOrNull { it.id == id } }
    } else {
      otherEvents.take(6)
    }

    val recommendations = recommendedHomeEvents.map { rec ->
      FavoriteEventItem(
        id = rec.id,
        monthLabel = rec.monthLabel,
        dayNumber = rec.dayNumber,
        title = rec.title,
        location = rec.location,
        priceLabel = rec.fullPriceLabel,
        priceAmount = rec.priceAmount,
        photoRes = drawableForArtwork(rec.artwork),
        isFavorite = rec.id in favoriteIds,
      )
    }

    return DetailEventData(
      event = event.copy(isFavorite = event.id in favoriteIds),
      slideDrawables = slides,
      ratingText = "4,9",
      reviewCountText = "110 jejak",
      dateTitle = dateTitle,
      timeSubtitle = timeSubtitle,
      locationAreaSubtitle = areaSubtitle,
      memberCountTitle = membersTitle,
      remainingSlotsSubtitle = slotsSubtitle,
      aboutDescription = aboutText,
      benefits = defaultBenefits,
      creatorName = creatorName,
      creatorInitial = creatorInitial,
      reviews = defaultReviews,
      recommendations = recommendations,
    )
  }

  private data class DetailCopyBundle(
    val dateTitle: String,
    val timeSubtitle: String,
    val areaSubtitle: String,
    val membersTitle: String,
    val slotsSubtitle: String,
    val aboutText: String,
    val creatorName: String,
    val creatorInitial: String,
  )

  private fun detailCopyForEvent(event: HomeEventItem): DetailCopyBundle {
    if (event.id == "esport_sparring") {
      return DetailCopyBundle(
        dateTitle = "Jumat, 4 Des 2026",
        timeSubtitle = "19.00–21.00 WIB",
        areaSubtitle = "Tanah Abang, Jakarta Pusat",
        membersTitle = "24 anggota",
        slotsSubtitle = "Sisa 6 slot",
        aboutText = "Sparring seru dan nonton bareng bersama komunitas e-sport. Dapat air mineral gratis dan akses penuh ke fasilitas gym selama ajakan berlangsung.",
        creatorName = "E-Sport Community Jakarta",
        creatorInitial = "E",
      )
    }
    val dayOfWeek = when ((event.dayNumber.toIntOrNull() ?: 5) % 7) {
      4 -> "Jumat"
      5 -> "Sabtu"
      6 -> "Minggu"
      0 -> "Senin"
      1 -> "Selasa"
      2 -> "Rabu"
      else -> "Kamis"
    }
    val memberCount = event.avatars.size + event.extraCount
    return DetailCopyBundle(
      dateTitle = "$dayOfWeek, ${event.dayNumber} Des 2026",
      timeSubtitle = "07.00–09.30 WIB",
      areaSubtitle = event.location,
      membersTitle = "$memberCount anggota",
      slotsSubtitle = "Sisa 6 slot",
      aboutText = "Ikuti ${event.title} di ${event.location} bersama komunitas Diajak. Cocok untuk pemula maupun peserta berpengalaman yang ingin menambah teman baru dan tetap aktif.",
      creatorName = "Komunitas ${event.location.substringBefore(',')}",
      creatorInitial = event.title.firstOrNull()?.uppercase() ?: "D",
    )
  }
}
