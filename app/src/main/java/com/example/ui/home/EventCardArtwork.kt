package com.example.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun EventCardArtwork(
  artwork: EventArtworkType,
  modifier: Modifier = Modifier,
) {
  val (drawableRes, description) = when (artwork) {
    EventArtworkType.ESPORT ->
      R.drawable.img_esport_night_1796337147560 to "Foto Community E-Sport Sparring Night"
    EventArtworkType.FUN_RUN ->
      R.drawable.img_fun_run_1796337149773 to "Foto Fun Run 5K Pagi di Jalan Sudirman"
    EventArtworkType.COFFEE_DESIGN ->
      R.drawable.img_coffee_design_1796337149330 to "Foto Ngopi & Diskusi Desain Aplikasi"
    EventArtworkType.YOGA_SUNRISE ->
      R.drawable.img_yoga_sunrise_1796337374683 to "Foto Yoga Sunrise di Taman Kota"
    EventArtworkType.FUTSAL_NIGHT ->
      R.drawable.img_futsal_night_1796338370561 to "Foto Mabar Futsal Malam Mingguan"
    EventArtworkType.HIKING_TRAIL ->
      R.drawable.img_hiking_sunrise_1796338372536 to "Foto Hiking Pagi Bukit Paniisan"
    EventArtworkType.PADEL_MATCH ->
      R.drawable.img_padel_match_1796338698113 to "Foto Padel & Badminton Fun Match"
    EventArtworkType.CYCLING_MORNING ->
      R.drawable.img_cycling_morning_1796338698194 to "Foto Gowes Pagi Sudirman Loop 25K"
    EventArtworkType.PHOTO_WALK ->
      R.drawable.img_photo_walk_1796338711859 to "Foto Heritage Photo Walk Kota Tua"
    EventArtworkType.BOARDGAME_CAFE ->
      R.drawable.img_boardgame_cafe_1796338699413 to "Foto Board Game Night & Social Meetup"
  }

  Box(modifier = modifier) {
    Image(
      painter = painterResource(id = drawableRes),
      contentDescription = description,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    // Subtle top gradient scrim so the white favorite heart remains crisp over bright skies
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(72.dp)
        .align(Alignment.TopCenter)
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0x45000000), Color.Transparent),
          )
        ),
    )
  }
}
