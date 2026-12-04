package com.example.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.ui.home.EventCardArtwork

@Composable
fun MapEventArtwork(
  artwork: MapArtworkType,
  modifier: Modifier = Modifier,
) {
  EventCardArtwork(
    artwork = artwork,
    modifier = modifier,
  )
}
