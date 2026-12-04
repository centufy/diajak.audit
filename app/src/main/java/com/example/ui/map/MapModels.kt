package com.example.ui.map

import androidx.compose.runtime.Immutable
import com.example.ui.home.EventArtworkType
import com.example.ui.home.EventCategory
import com.example.ui.home.HomeSampleData

enum class MapCategory(val id: String, val label: String) {
  ALL("semua", "Semua"),
  FITNESS("kebugaran", "Kebugaran"),
  RUNNING("lari", "Lari"),
  SPORTS("olahraga", "Olahraga"),
  ESPORT("esport", "E-sport"),
  HIKING("hiking", "Hiking"),
  CREATIVE("kreatif", "Kreatif"),
}

typealias MapArtworkType = EventArtworkType

@Immutable
data class MapEventItem(
  val id: String,
  val title: String,
  val location: String,
  val pinPriceLabel: String,
  val fullPriceLabel: String,
  val priceAmount: Int,
  val distanceKm: Float,
  val categories: Set<MapCategory>,
  val artwork: MapArtworkType,
  val mapXFraction: Float,
  val mapYFraction: Float,
  val isFavorite: Boolean = false,
)

@Immutable
data class MapFilterState(
  val selectedCategories: Set<MapCategory> = emptySet(),
  val minPrice: Int = 0,
  val maxPrice: Int = MAX_PRICE_LIMIT,
  val minDistanceKm: Int = 0,
  val maxDistanceKm: Int = MAX_DISTANCE_LIMIT,
) {
  companion object {
    const val MAX_PRICE_LIMIT = 100_000
    const val MAX_DISTANCE_LIMIT = 5
  }
}

object MapSampleData {
  val events: List<MapEventItem> = HomeSampleData.events.map { homeEvent ->
    val mappedCategories = buildSet {
      homeEvent.categories.forEach { cat ->
        when (cat) {
          EventCategory.ALL -> Unit
          EventCategory.FITNESS -> add(MapCategory.FITNESS)
          EventCategory.RUNNING -> add(MapCategory.RUNNING)
          EventCategory.SPORTS -> add(MapCategory.SPORTS)
          EventCategory.COMMUNITY -> Unit
        }
      }
      if ("esport" in homeEvent.mapExtraTags) add(MapCategory.ESPORT)
      if ("kreatif" in homeEvent.mapExtraTags) add(MapCategory.CREATIVE)
      if ("hiking" in homeEvent.mapExtraTags) add(MapCategory.HIKING)
    }

    MapEventItem(
      id = homeEvent.id,
      title = homeEvent.title,
      location = homeEvent.location,
      pinPriceLabel = homeEvent.pinPriceLabel,
      fullPriceLabel = homeEvent.fullPriceLabel,
      priceAmount = homeEvent.priceAmount,
      distanceKm = homeEvent.distanceKm,
      categories = mappedCategories,
      artwork = homeEvent.artwork,
      mapXFraction = homeEvent.mapXFraction,
      mapYFraction = homeEvent.mapYFraction,
    )
  }

  fun filterEvents(
    events: List<MapEventItem>,
    query: String,
    chipCategory: MapCategory,
    filterState: MapFilterState,
  ): List<MapEventItem> {
    val trimmedQuery = query.trim()
    return events.filter { item ->
      val matchesQuery =
        trimmedQuery.isEmpty() ||
          item.title.contains(trimmedQuery, ignoreCase = true) ||
          item.location.contains(trimmedQuery, ignoreCase = true)
      val matchesChip =
        chipCategory == MapCategory.ALL || chipCategory in item.categories
      val matchesFilterCategories =
        filterState.selectedCategories.isEmpty() ||
          item.categories.any { it in filterState.selectedCategories }
      val matchesMinPrice = item.priceAmount >= filterState.minPrice
      val matchesMaxPrice =
        if (filterState.maxPrice >= MapFilterState.MAX_PRICE_LIMIT) true
        else item.priceAmount <= filterState.maxPrice
      val matchesMinDistance = item.distanceKm >= filterState.minDistanceKm.toFloat()
      val matchesMaxDistance =
        if (filterState.maxDistanceKm >= MapFilterState.MAX_DISTANCE_LIMIT) true
        else item.distanceKm <= filterState.maxDistanceKm.toFloat()

      matchesQuery &&
        matchesChip &&
        matchesFilterCategories &&
        matchesMinPrice &&
        matchesMaxPrice &&
        matchesMinDistance &&
        matchesMaxDistance
    }
  }
}
