package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ui.activity.ActivityScreen
import com.example.ui.activity.ActivitySegment
import com.example.ui.activity.ActivityTagItem
import com.example.ui.activity.TagDetailScreen
import com.example.ui.activity.TraceReview
import com.example.ui.activity.WriteTraceBottomSheetContent
import com.example.ui.auth.LoginScreen
import com.example.ui.components.AppBottomNav
import com.example.ui.components.AvatarBadge
import com.example.ui.components.BottomNavIcon
import com.example.ui.components.BottomNavItem
import com.example.ui.components.CreatorBottomNav
import com.example.ui.components.rememberReduceMotionEnabled
import com.example.ui.components.HeartIcon
import com.example.ui.components.NavActivityRouteIcon
import com.example.ui.components.NavHomeOutlineIcon
import com.example.ui.components.NavMessageBubbleIcon
import com.example.ui.creator.CreateEventResult
import com.example.ui.creator.CreateEventScreen
import com.example.ui.creator.CreatorActivityScreen
import com.example.ui.creator.CreatorBalanceScreen
import com.example.ui.creator.CreatorEventItem
import com.example.ui.creator.CreatorEventSampleData
import com.example.ui.creator.CreatorManageSampleData
import com.example.ui.creator.CreatorManageScreen
import com.example.ui.creator.CreatorMessageScreen
import com.example.ui.creator.CreatorMessageSegment
import com.example.ui.creator.CreatorPendingRequest
import com.example.ui.creator.CreatorTodayScreen
import com.example.ui.creator.CreatorTraceSampleData
import com.example.ui.creator.CreatorTraceScreen
import com.example.ui.creator.RegistrantStatus
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.detail.DetailScreen
import com.example.ui.favorite.FavoriteScreen
import com.example.ui.home.EventArtworkType
import com.example.ui.home.EventCategory
import com.example.ui.home.HomeEventItem
import com.example.ui.home.HomeSampleData
import com.example.ui.home.HomeScreen
import com.example.ui.map.MapScreen
import com.example.ui.messages.ChatMessage
import com.example.ui.messages.ChatRoomScreen
import com.example.ui.messages.ChatThread
import com.example.ui.messages.MessageSampleData
import com.example.ui.messages.MessageScreen
import com.example.ui.messages.MessageSegment
import com.example.ui.payment.BookingSuccessScreen
import com.example.ui.payment.PaymentMethodScreen
import com.example.ui.payment.PaymentProcessingScreen
import com.example.ui.payment.PaymentScreen
import com.example.ui.profile.EditProfileScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.profile.UserProfileData
import com.example.ui.profile.UserProfileRepository
import com.example.ui.profile.UserProfileScreen
import com.example.ui.review.ReviewScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.DiajakTheme
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    window.setBackgroundDrawableResource(R.color.diajak_background_light)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
    )
    setContent {
      AppTheme(darkTheme = false, dynamicColor = false) {
        DiajakRoot()
      }
    }
  }
}

private enum class CheckoutStep {
  NONE,
  REVIEW,
  PAYMENT_METHOD,
  PAYMENT,
  PROCESSING,
  SUCCESS,
}

@Immutable
private sealed interface RootOverlay {
  data class Detail(val eventId: String) : RootOverlay

  data class Chat(
    val threadId: String,
    val preferEmojiAvatar: Boolean = false,
  ) : RootOverlay

  data class UserProfile(
    val profileId: String,
    val fallbackName: String = "",
    val fallbackInitial: String = "",
    val avatarColor: Color = Color(0xFFE61E4D),
    val isCreator: Boolean = false,
    val fallbackCity: String = "Jakarta",
    val eventId: String? = null,
  ) : RootOverlay

  data object EditProfile : RootOverlay

  data class CreatorManage(val creatorEventId: String) : RootOverlay

  data class CreateEvent(
    val creatorEventId: String? = null,
    val fromUserActivity: Boolean = false,
  ) : RootOverlay

  data object CreatorProfileMenu : RootOverlay
}

@Immutable
private sealed interface ActiveRoute {
  data class Checkout(val eventId: String, val step: CheckoutStep) : ActiveRoute

  data class Overlay(val stackDepth: Int, val overlay: RootOverlay) : ActiveRoute

  data class ActivityTag(val tag: ActivityTagItem) : ActiveRoute

  data object Map : ActiveRoute

  data class Tabs(val isCreatorMode: Boolean) : ActiveRoute
}

@Composable
fun DiajakRoot() {
  var isLoggedIn by rememberSaveable { mutableStateOf(false) }
  var showLoginScreen by rememberSaveable { mutableStateOf(false) }
  var pendingAuthAction by remember { mutableStateOf<(() -> Unit)?>(null) }

  var selectedTabId by rememberSaveable { mutableStateOf("beranda") }
  var showMapScreen by rememberSaveable { mutableStateOf(false) }
  var mapInitialQuery by rememberSaveable { mutableStateOf("") }
  var overlayStack by remember { mutableStateOf<List<RootOverlay>>(emptyList()) }
  var reviewEventId by rememberSaveable { mutableStateOf<String?>(null) }
  var checkoutStep by rememberSaveable { mutableStateOf(CheckoutStep.NONE) }
  var bookingParticipantName by rememberSaveable { mutableStateOf("Anggy") }
  var bookingParticipantPhone by rememberSaveable { mutableStateOf("0812 3456 7890") }
  var bookingQuantity by rememberSaveable { mutableStateOf(1) }
  var selectedPaymentMethodId by rememberSaveable { mutableStateOf("qris") }
  var favoriteIds by rememberSaveable { mutableStateOf(setOf("futsal_kemang")) }
  var activitySegment by rememberSaveable { mutableStateOf(ActivitySegment.DIAJAK) }
  var joinedEventIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
  var selectedActivityTag by remember { mutableStateOf<ActivityTagItem?>(null) }
  var traceReviews by remember { mutableStateOf<Map<String, TraceReview>>(emptyMap()) }
  var writeTraceTarget by remember { mutableStateOf<ActivityTagItem?>(null) }
  var latestWriteTraceTarget by remember { mutableStateOf<ActivityTagItem?>(null) }
  if (writeTraceTarget != null) {
    latestWriteTraceTarget = writeTraceTarget
  }
  var messageSegment by rememberSaveable { mutableStateOf(MessageSegment.GRUP) }
  var creatorMessageSegment by rememberSaveable { mutableStateOf(CreatorMessageSegment.GRUP) }
  var groupThreads by remember { mutableStateOf(MessageSampleData.initialGroupThreads) }
  var creatorThreads by remember { mutableStateOf(MessageSampleData.initialCreatorThreads) }
  var creatorMemberThreads by remember { mutableStateOf(MessageSampleData.initialCreatorMemberThreads) }
  var directThreads by remember { mutableStateOf<List<ChatThread>>(emptyList()) }
  var isCreatorMode by rememberSaveable { mutableStateOf(false) }
  var creatorSelectedTabId by rememberSaveable { mutableStateOf("hari_ini") }
  var creatorRegistrants by remember { mutableStateOf(CreatorManageSampleData.initialRegistrants) }
  var creatorEvents by remember { mutableStateOf(CreatorEventSampleData.initialEvents) }
  var homeEvents by remember { mutableStateOf(HomeSampleData.events) }
  var creatorMemberCount by rememberSaveable { mutableStateOf(24) }
  var creatorWithdrawnAmount by rememberSaveable { mutableStateOf(0L) }
  var creatorTraceReplies by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
  var pausedCreatorEventIds by rememberSaveable { mutableStateOf(emptySet<String>()) }
  var profileName by rememberSaveable { mutableStateOf("Anggy Saputra") }
  var profileCity by rememberSaveable { mutableStateOf("Yogyakarta, Indonesia") }
  var profileAbout by rememberSaveable { mutableStateOf("") }
  var profilePhotoUri by rememberSaveable { mutableStateOf<String?>(null) }

  val rootSnackbarHostState = remember { SnackbarHostState() }
  val rootCoroutineScope = rememberCoroutineScope()
  val createdFeedbackMessage = stringResource(R.string.create_event_created_feedback)
  val updatedFeedbackMessage = stringResource(R.string.create_event_updated_feedback)

  val profileInitial = remember(profileName) {
    profileName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"
  }

  val extraAjakanItems = remember(creatorEvents) {
    creatorEvents
      .filter { it.eventId.startsWith("custom_event_") }
      .map { item ->
        ActivityTagItem(
          id = "ajakan_${item.id}",
          eventId = item.eventId,
          title = item.title,
          dateTimeLabel = item.scheduleFull.ifBlank { item.dateLabel },
          location = item.location.ifBlank { "Jakarta" },
          gradientColors = item.gradientColors,
          photoRes = DetailSampleRepository.drawableForArtwork(item.artwork),
          emoji = item.emoji,
          bookingCode = "DJK-${item.id.takeLast(4).uppercase()}",
          segment = ActivitySegment.AJAKAN,
        )
      }
  }

  val saveCreatorEventResult: (CreateEventResult, Boolean) -> Unit = { result, fromUserActivity ->
    val isEdit = result.existingCreatorEventId != null
    val existingItem = result.existingCreatorEventId?.let { targetId ->
      creatorEvents.firstOrNull { it.id == targetId }
    }
    val coverPhoto = result.photos.firstOrNull { it.id == result.coverPhotoId }
      ?: result.photos.firstOrNull()
    val artwork = coverPhoto?.artwork ?: defaultArtworkForCategory(result.category)
    val emoji = coverPhoto?.emoji ?: defaultEmojiForCategory(result.category)
    val gradientColors = coverPhoto?.gradientColors ?: defaultGradientForCategory(result.category)
    val dateLabel = extractCompactDateLabel(result.schedule)
    val (monthLabel, dayNumber) = extractMonthAndDay(result.schedule)
    val dateTitle = result.schedule.substringBefore("·").trim().ifEmpty { result.schedule }
    val timeSubtitle = result.schedule.substringAfter("·", "").trim().ifEmpty { "08.00–10.00 WIB" }
    val (fullPriceLabel, pinPriceLabel) = formatPriceLabels(
      isFree = result.isFree,
      priceAmount = result.priceAmount,
    )
    val mappedCategories = mapCategoryLabelsToSet(result.categoryLabels, result.category)

    if (existingItem != null) {
      val updatedCreatorItem = existingItem.copy(
        title = result.title,
        dateLabel = dateLabel,
        maxMembers = result.maxMembers,
        gradientColors = gradientColors,
        emoji = emoji,
        description = result.description,
        category = result.category,
        categoryLabels = result.categoryLabels,
        benefits = result.benefits,
        scheduleFull = result.schedule,
        location = result.location,
        isFree = result.isFree,
        priceAmount = result.priceAmount,
        photos = result.photos,
        coverPhotoId = result.coverPhotoId,
        artwork = artwork,
      )
      creatorEvents = creatorEvents.map { item ->
        if (item.id == existingItem.id) updatedCreatorItem else item
      }

      val existingHome = homeEvents.firstOrNull { it.id == existingItem.eventId }
      val updatedHomeItem = existingHome?.copy(
        title = result.title,
        monthLabel = monthLabel,
        dayNumber = dayNumber,
        location = result.location,
        fullPriceLabel = fullPriceLabel,
        pinPriceLabel = pinPriceLabel,
        priceAmount = if (result.isFree) 0 else result.priceAmount,
        categories = mappedCategories,
        artwork = artwork,
      ) ?: HomeEventItem(
        id = existingItem.eventId,
        title = result.title,
        monthLabel = monthLabel,
        dayNumber = dayNumber,
        location = result.location,
        fullPriceLabel = fullPriceLabel,
        pinPriceLabel = pinPriceLabel,
        priceAmount = if (result.isFree) 0 else result.priceAmount,
        distanceKm = 1.5f,
        avatars = listOf(AvatarBadge(profileInitial, Color(0xFFE61E4D))),
        extraCount = (existingItem.memberCount - 1).coerceAtLeast(0),
        categories = mappedCategories,
        artwork = artwork,
        mapXFraction = 0.50f,
        mapYFraction = 0.50f,
      )

      homeEvents = if (existingHome != null) {
        homeEvents.map { item -> if (item.id == existingHome.id) updatedHomeItem else item }
      } else {
        listOf(updatedHomeItem) + homeEvents
      }

      DetailSampleRepository.upsertCustomEvent(
        event = updatedHomeItem,
        dateTitle = dateTitle,
        timeSubtitle = timeSubtitle,
        aboutDescription = result.description,
        benefits = result.benefits,
        memberCount = existingItem.memberCount,
        maxMembers = result.maxMembers,
        creatorName = profileName,
        creatorInitial = profileInitial,
      )

      groupThreads = groupThreads.map { thread ->
        if (thread.eventId == existingItem.eventId) {
          thread.copy(
            title = "Grup ${result.title}",
            gradientColors = gradientColors,
            emoji = emoji,
          )
        } else {
          thread
        }
      }
    } else {
      val stamp = System.currentTimeMillis()
      val newCreatorId = "creator_event_${stamp}_${creatorEvents.size}"
      val newEventId = "custom_event_${stamp}_${creatorEvents.size}"
      val newCreatorItem = CreatorEventItem(
        id = newCreatorId,
        eventId = newEventId,
        title = result.title,
        dateLabel = dateLabel,
        memberCount = 1,
        maxMembers = result.maxMembers,
        gradientColors = gradientColors,
        emoji = emoji,
        description = result.description,
        category = result.category,
        categoryLabels = result.categoryLabels,
        benefits = result.benefits,
        scheduleFull = result.schedule,
        location = result.location,
        isFree = result.isFree,
        priceAmount = result.priceAmount,
        photos = result.photos,
        coverPhotoId = result.coverPhotoId,
        artwork = artwork,
      )
      creatorEvents = listOf(newCreatorItem) + creatorEvents

      val newHomeItem = HomeEventItem(
        id = newEventId,
        title = result.title,
        monthLabel = monthLabel,
        dayNumber = dayNumber,
        location = result.location,
        fullPriceLabel = fullPriceLabel,
        pinPriceLabel = pinPriceLabel,
        priceAmount = if (result.isFree) 0 else result.priceAmount,
        distanceKm = 1.5f,
        avatars = listOf(AvatarBadge(profileInitial, Color(0xFFE61E4D))),
        extraCount = 0,
        categories = mappedCategories,
        artwork = artwork,
        mapXFraction = 0.50f,
        mapYFraction = 0.50f,
      )
      homeEvents = listOf(newHomeItem) + homeEvents

      DetailSampleRepository.upsertCustomEvent(
        event = newHomeItem,
        dateTitle = dateTitle,
        timeSubtitle = timeSubtitle,
        aboutDescription = result.description,
        benefits = result.benefits,
        memberCount = 1,
        maxMembers = result.maxMembers,
        creatorName = profileName,
        creatorInitial = profileInitial,
      )

      val createdGroupThread = ChatThread(
        id = "group_${newEventId}",
        eventId = newEventId,
        title = "Grup ${result.title}",
        subtitleType = "Grup",
        segment = MessageSegment.GRUP,
        gradientColors = gradientColors,
        photoRes = null,
        emoji = emoji,
        messages = listOf(
          ChatMessage(
            id = "${newEventId}_m1",
            senderId = "creator_${newEventId}",
            senderName = profileName,
            senderInitial = profileInitial,
            avatarColor = Color(0xFFE61E4D),
            isCreator = true,
            text = "Selamat datang di grup ${result.title}! Kenalan dulu yuk.",
          ),
        ),
      )
      groupThreads = listOf(createdGroupThread) + groupThreads

      if (fromUserActivity) {
        activitySegment = ActivitySegment.AJAKAN
      }
    }

    if (overlayStack.isNotEmpty()) {
      overlayStack = overlayStack.dropLast(1)
    }

    val feedback = if (isEdit) updatedFeedbackMessage else createdFeedbackMessage
    rootCoroutineScope.launch {
      rootSnackbarHostState.currentSnackbarData?.dismiss()
      rootSnackbarHostState.showSnackbar(feedback)
    }
  }

  val creatorPendingRequests = remember(creatorRegistrants, creatorEvents) {
    creatorRegistrants
      .filter { it.status == RegistrantStatus.PENDING }
      .map { registrant ->
        val eventTitle = creatorEvents.firstOrNull { it.id == registrant.creatorEventId }?.title
          ?: "Community E-Sport Sparring Night & Watch Party"
        CreatorPendingRequest(
          id = registrant.id,
          userId = registrant.userId,
          name = registrant.name,
          initial = registrant.initial,
          avatarColor = registrant.avatarColor,
          eventId = registrant.eventId,
          eventTitle = eventTitle,
        )
      }
  }

  val approveCreatorRegistrant: (String) -> Unit = { registrantId ->
    val target = creatorRegistrants.firstOrNull {
      it.id == registrantId && it.status == RegistrantStatus.PENDING
    }
    if (target != null) {
      creatorRegistrants = creatorRegistrants.map { item ->
        if (item.id == registrantId) item.copy(status = RegistrantStatus.APPROVED) else item
      }
      creatorMemberCount += 1
      creatorEvents = creatorEvents.map { event ->
        if (event.id == target.creatorEventId) {
          event.copy(memberCount = event.memberCount + 1)
        } else {
          event
        }
      }
    }
  }

  val rejectCreatorRegistrant: (String) -> Unit = { registrantId ->
    creatorRegistrants = creatorRegistrants.filterNot { it.id == registrantId }
  }

  val ensureGroupThread: (String) -> ChatThread = { rawEventId ->
    val resolvedId = DetailSampleRepository.resolveEventId(rawEventId)
    val existing = groupThreads.firstOrNull { it.eventId == resolvedId }
    if (existing != null) {
      existing
    } else {
      val created = MessageSampleData.createGroupForEvent(resolvedId)
      groupThreads = listOf(created) + groupThreads
      created
    }
  }

  val ensureDirectThread: (UserProfileData) -> ChatThread = { profile ->
    if (profile.isCreator) {
      val existing = creatorThreads.firstOrNull { thread ->
        thread.id == profile.id ||
          thread.id == "dm_${profile.id}" ||
          thread.title.equals(profile.name, ignoreCase = true)
      }
      if (existing != null) {
        existing
      } else {
        val sampleEvent = profile.ajakanEvents.firstOrNull() ?: profile.jejakEvents.firstOrNull()
        val created = ChatThread(
          id = "dm_${profile.id}",
          eventId = sampleEvent?.id.orEmpty(),
          title = profile.name,
          subtitleType = "Kreator",
          segment = MessageSegment.KREATOR,
          gradientColors = listOf(Color(0xFFE61E4D), Color(0xFFFF5A7F)),
          photoRes = sampleEvent?.photoRes,
          emoji = "",
          messages = listOf(
            ChatMessage(
              id = "init_${profile.id}",
              senderId = profile.id,
              senderName = profile.name,
              senderInitial = profile.initial,
              avatarColor = profile.avatarColor,
              isCreator = true,
              text = "Halo! Ada yang ingin ditanyakan soal ajakan atau komunitas kami?",
            ),
          ),
        )
        creatorThreads = listOf(created) + creatorThreads
        created
      }
    } else if (isCreatorMode) {
      val existing = creatorMemberThreads.firstOrNull {
        it.id == "creator_dm_${profile.id}" || it.title.equals(profile.name, ignoreCase = true)
      }
      if (existing != null) {
        existing
      } else {
        val defaultEventTitle = creatorEvents.firstOrNull()?.title
          ?: "Community E-Sport Sparring Night & Watch Party"
        val created = ChatThread(
          id = "creator_dm_${profile.id}",
          eventId = creatorEvents.firstOrNull()?.eventId ?: "esport_sparring",
          title = profile.name,
          subtitleType = "Anggota · $defaultEventTitle",
          segment = MessageSegment.KREATOR,
          gradientColors = listOf(profile.avatarColor, profile.avatarColor),
          photoRes = null,
          emoji = "",
          showSenderLabels = false,
          subtitleMaxLines = 2,
          messages = listOf(
            ChatMessage(
              id = "cdm_${profile.id}_1",
              senderId = profile.id,
              senderName = profile.name,
              senderInitial = profile.initial,
              avatarColor = profile.avatarColor,
              isCreator = false,
              text = "Halo! Aku mau tanya soal ajakannya, boleh?",
            ),
          ),
        )
        creatorMemberThreads = listOf(created) + creatorMemberThreads
        created
      }
    } else {
      val existing = directThreads.firstOrNull { it.id == "dm_${profile.id}" }
      if (existing != null) {
        existing
      } else {
        val sampleEvent = profile.jejakEvents.firstOrNull()
        val created = ChatThread(
          id = "dm_${profile.id}",
          eventId = sampleEvent?.id.orEmpty(),
          title = profile.name,
          subtitleType = profile.city,
          segment = MessageSegment.KREATOR,
          gradientColors = listOf(profile.avatarColor, profile.avatarColor),
          photoRes = null,
          emoji = "",
          messages = listOf(
            ChatMessage(
              id = "init_${profile.id}",
              senderId = profile.id,
              senderName = profile.name,
              senderInitial = profile.initial,
              avatarColor = profile.avatarColor,
              isCreator = false,
              text = "Halo! Salam kenal dari ${profile.city}, senang bisa terhubung di Diajak.",
            ),
          ),
        )
        directThreads = listOf(created) + directThreads
        created
      }
    }
  }

  val extraDiajakItems = remember(joinedEventIds) {
    joinedEventIds.map { id ->
      val detail = DetailSampleRepository.getDetailForEvent(
        rawEventId = id,
        favoriteIds = emptySet(),
      )
      val event = detail.event
      ActivityTagItem(
        id = "tag_${event.id}",
        eventId = event.id,
        title = event.title,
        dateTimeLabel = "${detail.dateTitle} · ${detail.timeSubtitle}",
        location = event.location,
        gradientColors = listOf(Color(0xFF3E444F), Color(0xFF4F5764)),
        photoRes = DetailSampleRepository.drawableForArtwork(event.artwork),
        bookingCode = "DJK-97DA67",
        segment = ActivitySegment.DIAJAK,
      )
    }
  }

  val requireAuth: (action: () -> Unit) -> Unit = { action ->
    if (isLoggedIn) {
      action()
    } else {
      pendingAuthAction = action
      showLoginScreen = true
    }
  }

  val toggleFavorite: (String) -> Unit = { eventId ->
    requireAuth {
      favoriteIds = if (eventId in favoriteIds) {
        favoriteIds - eventId
      } else {
        favoriteIds + eventId
      }
    }
  }

  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  val homeLabel = stringResource(R.string.nav_home)
  val favoritesLabel = stringResource(R.string.nav_favorites)
  val activityLabel = stringResource(R.string.nav_activity)
  val messagesLabel = stringResource(R.string.nav_messages)
  val profileLabel = stringResource(R.string.nav_profile)

  val userBottomNavItems = remember(
    homeLabel,
    favoritesLabel,
    activityLabel,
    messagesLabel,
    profileLabel,
    profileInitial,
  ) {
    listOf(
      BottomNavItem(
        id = "beranda",
        label = homeLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavHomeOutlineIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "favorit",
        label = favoritesLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          HeartIcon(tint = tint, filled = false, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "aktivitas",
        label = activityLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavActivityRouteIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "pesan",
        label = messagesLabel,
        icon = BottomNavIcon.Vector { tint, strokeWidth, _ ->
          NavMessageBubbleIcon(tint = tint, strokeWidth = strokeWidth)
        },
      ),
      BottomNavItem(
        id = "profil",
        label = profileLabel,
        icon = BottomNavIcon.Avatar(initial = profileInitial),
      ),
    )
  }

  val onSelectBottomNavTab: (String) -> Unit = { tabId ->
    focusManager.clearFocus()
    keyboardController?.hide()
    if (tabId == "beranda") {
      overlayStack = emptyList()
      showMapScreen = false
      selectedActivityTag = null
      selectedTabId = tabId
    } else if (tabId == "favorit" || tabId == "aktivitas" || tabId == "pesan" || tabId == "profil") {
      requireAuth {
        overlayStack = emptyList()
        showMapScreen = false
        selectedActivityTag = null
        selectedTabId = tabId
      }
    }
  }

  val activeReviewId = reviewEventId
  val activeActivityTag = selectedActivityTag
  val topOverlay = overlayStack.lastOrNull()
  val activeRoute: ActiveRoute = when {
    activeReviewId != null && checkoutStep != CheckoutStep.NONE -> {
      ActiveRoute.Checkout(eventId = activeReviewId, step = checkoutStep)
    }
    topOverlay != null -> ActiveRoute.Overlay(stackDepth = overlayStack.size, overlay = topOverlay)
    activeActivityTag != null -> ActiveRoute.ActivityTag(activeActivityTag)
    showMapScreen -> ActiveRoute.Map
    else -> ActiveRoute.Tabs(isCreatorMode = isCreatorMode)
  }

  val reduceMotion = rememberReduceMotionEnabled()

  Box(modifier = Modifier.fillMaxSize()) {
  AnimatedContent(
    targetState = activeRoute,
    transitionSpec = {
      if (reduceMotion) {
        EnterTransition.None togetherWith ExitTransition.None
      } else {
        fadeIn(animationSpec = tween(durationMillis = 150)) togetherWith
          fadeOut(animationSpec = tween(durationMillis = 150))
      }
    },
    label = "root_screen_transition",
  ) { route ->
    when (route) {
      is ActiveRoute.Checkout -> when (route.step) {
        CheckoutStep.SUCCESS -> {
          BookingSuccessScreen(
            eventId = route.eventId,
            participantName = bookingParticipantName,
            quantity = bookingQuantity,
            onOpenGroupClick = {
              val thread = ensureGroupThread(route.eventId)
              val resolvedId = DetailSampleRepository.resolveEventId(route.eventId)
              joinedEventIds = listOf(resolvedId) + joinedEventIds.filterNot { it == resolvedId }
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
              showMapScreen = false
              selectedActivityTag = null
              selectedTabId = "pesan"
              messageSegment = MessageSegment.GRUP
              overlayStack = listOf(RootOverlay.Chat(thread.id))
            },
            onReadyClick = {
              val resolvedId = DetailSampleRepository.resolveEventId(route.eventId)
              joinedEventIds = listOf(resolvedId) + joinedEventIds.filterNot { it == resolvedId }
              activitySegment = ActivitySegment.DIAJAK
              selectedActivityTag = null
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
              overlayStack = emptyList()
              showMapScreen = false
              selectedTabId = "aktivitas"
            },
          )
        }
        CheckoutStep.PROCESSING -> {
          PaymentProcessingScreen(
            onProcessingComplete = {
              val resolvedId = DetailSampleRepository.resolveEventId(route.eventId)
              joinedEventIds = listOf(resolvedId) + joinedEventIds.filterNot { it == resolvedId }
              ensureGroupThread(resolvedId)
              checkoutStep = CheckoutStep.SUCCESS
            },
          )
        }
        CheckoutStep.PAYMENT -> {
          PaymentScreen(
            eventId = route.eventId,
            participantName = bookingParticipantName,
            participantPhone = bookingParticipantPhone,
            quantity = bookingQuantity,
            selectedMethodId = selectedPaymentMethodId,
            onBackClick = { checkoutStep = CheckoutStep.PAYMENT_METHOD },
            onCloseClick = {
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
            },
            onEditOrderClick = { checkoutStep = CheckoutStep.REVIEW },
            onEditPaymentMethodClick = { checkoutStep = CheckoutStep.PAYMENT_METHOD },
            onConfirmPayment = {
              checkoutStep = CheckoutStep.PROCESSING
            },
          )
        }
        CheckoutStep.PAYMENT_METHOD -> {
          PaymentMethodScreen(
            initialSelectedMethodId = selectedPaymentMethodId,
            onMethodSelected = { option ->
              selectedPaymentMethodId = option.id
            },
            onNextClick = { option ->
              selectedPaymentMethodId = option.id
              checkoutStep = CheckoutStep.PAYMENT
            },
            onBackClick = { checkoutStep = CheckoutStep.REVIEW },
            onCloseClick = {
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
            },
          )
        }
        CheckoutStep.REVIEW, CheckoutStep.NONE -> {
          ReviewScreen(
            eventId = route.eventId,
            initialParticipantName = bookingParticipantName,
            initialParticipantPhone = bookingParticipantPhone,
            initialQuantity = bookingQuantity,
            onCloseClick = {
              checkoutStep = CheckoutStep.NONE
              reviewEventId = null
            },
            onNextClick = { name, phone, qty ->
              bookingParticipantName = name
              bookingParticipantPhone = phone
              bookingQuantity = qty
              checkoutStep = CheckoutStep.PAYMENT_METHOD
            },
          )
        }
      }

      is ActiveRoute.Overlay -> when (val overlay = route.overlay) {
        is RootOverlay.Chat -> {
          val thread = (groupThreads + creatorThreads + directThreads + creatorMemberThreads)
            .firstOrNull { it.id == overlay.threadId }
          if (thread != null) {
            ChatRoomScreen(
              thread = thread,
              preferEmojiAvatar = overlay.preferEmojiAvatar,
              onBackClick = {
                if (overlayStack.isNotEmpty()) {
                  overlayStack = overlayStack.dropLast(1)
                }
              },
              onHeaderAvatarClick = { clickedThread ->
                val rawProfileId = when {
                  clickedThread.id.startsWith("creator_dm_") -> clickedThread.id.removePrefix("creator_dm_")
                  clickedThread.id.startsWith("dm_") -> clickedThread.id.removePrefix("dm_")
                  clickedThread.id.startsWith("creator_") -> clickedThread.id
                  else -> clickedThread.id
                }
                val isCreatorChat = clickedThread.subtitleType == "Kreator"
                val cityLabel = if (
                  clickedThread.subtitleType != "Grup" &&
                  clickedThread.subtitleType != "Kreator" &&
                  !clickedThread.subtitleType.startsWith("Anggota")
                ) {
                  clickedThread.subtitleType
                } else {
                  "Jakarta"
                }
                overlayStack = overlayStack + RootOverlay.UserProfile(
                  profileId = rawProfileId,
                  fallbackName = clickedThread.title,
                  fallbackInitial = clickedThread.title.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "D",
                  avatarColor = clickedThread.gradientColors.firstOrNull() ?: Color(0xFFE61E4D),
                  isCreator = isCreatorChat,
                  fallbackCity = cityLabel,
                  eventId = clickedThread.eventId.ifBlank { null },
                )
              },
              onSenderAvatarClick = { msg ->
                overlayStack = overlayStack + RootOverlay.UserProfile(
                  profileId = msg.senderId,
                  fallbackName = msg.senderName,
                  fallbackInitial = msg.senderInitial,
                  avatarColor = msg.avatarColor,
                  isCreator = msg.isCreator,
                  eventId = thread.eventId.ifBlank { null },
                )
              },
              onSendMessage = { messageText ->
                val newMessage = ChatMessage(
                  id = "self_${System.currentTimeMillis()}_${thread.messages.size}",
                  senderId = "self",
                  senderName = profileName,
                  senderInitial = profileInitial,
                  avatarColor = Color(0xFFE61E4D),
                  isCreator = isCreatorMode,
                  text = messageText,
                  isSelf = true,
                )
                when {
                  creatorMemberThreads.any { it.id == thread.id } -> {
                    creatorMemberThreads = creatorMemberThreads.map { t ->
                      if (t.id == thread.id) t.copy(messages = t.messages + newMessage) else t
                    }
                  }
                  directThreads.any { it.id == thread.id } -> {
                    directThreads = directThreads.map { t ->
                      if (t.id == thread.id) t.copy(messages = t.messages + newMessage) else t
                    }
                  }
                  thread.segment == MessageSegment.KREATOR -> {
                    creatorThreads = creatorThreads.map { t ->
                      if (t.id == thread.id) t.copy(messages = t.messages + newMessage) else t
                    }
                  }
                  else -> {
                    groupThreads = groupThreads.map { t ->
                      if (t.id == thread.id) t.copy(messages = t.messages + newMessage) else t
                    }
                  }
                }
              },
            )
          }
        }

        is RootOverlay.Detail -> {
          DetailScreen(
            eventId = overlay.eventId,
            favoriteIds = favoriteIds,
            onToggleFavorite = toggleFavorite,
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onOpenEventDetail = { nextId ->
              overlayStack = overlayStack + RootOverlay.Detail(nextId)
            },
            onOpenMapLocation = { locationQuery ->
              mapInitialQuery = locationQuery
              overlayStack = emptyList()
              showMapScreen = true
            },
            onJoinClick = {
              requireAuth {
                bookingQuantity = 1
                reviewEventId = overlay.eventId
                checkoutStep = CheckoutStep.REVIEW
              }
            },
            onCreatorProfileClick = { creatorName, creatorInitial, eventId ->
              overlayStack = overlayStack + RootOverlay.UserProfile(
                profileId = "creator_$eventId",
                fallbackName = creatorName,
                fallbackInitial = creatorInitial,
                avatarColor = Color(0xFFE61E4D),
                isCreator = true,
                eventId = eventId,
              )
            },
            onReviewerProfileClick = { review ->
              overlayStack = overlayStack + RootOverlay.UserProfile(
                profileId = review.id,
                fallbackName = review.authorName,
                fallbackInitial = review.authorInitial,
                avatarColor = review.avatarColor,
                isCreator = false,
                fallbackCity = review.city,
                eventId = overlay.eventId,
              )
            },
            onChatCreatorClick = { creatorName, creatorInitial, eventId ->
              requireAuth {
                val creatorProfile = UserProfileRepository.findByIdOrFallback(
                  id = "creator_$eventId",
                  name = creatorName,
                  initial = creatorInitial,
                  avatarColor = Color(0xFFE61E4D),
                  isCreator = true,
                  eventId = eventId,
                )
                val thread = ensureDirectThread(creatorProfile)
                overlayStack = overlayStack + RootOverlay.Chat(thread.id)
              }
            },
          )
        }

        is RootOverlay.UserProfile -> {
          val resolvedProfile = remember(overlay, profileName, profileCity) {
            UserProfileRepository.findByIdOrFallback(
              id = overlay.profileId,
              name = overlay.fallbackName,
              initial = overlay.fallbackInitial,
              avatarColor = overlay.avatarColor,
              isCreator = overlay.isCreator,
              city = overlay.fallbackCity,
              eventId = overlay.eventId,
              ownName = profileName,
              ownCity = profileCity,
            )
          }
          UserProfileScreen(
            profile = resolvedProfile,
            favoriteIds = favoriteIds,
            ownPhotoUri = profilePhotoUri,
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onEditProfileClick = {
              overlayStack = overlayStack + RootOverlay.EditProfile
            },
            onMessageClick = { targetProfile ->
              requireAuth {
                val thread = ensureDirectThread(targetProfile)
                overlayStack = overlayStack + RootOverlay.Chat(thread.id)
              }
            },
            onToggleFavorite = toggleFavorite,
            onEventClick = { eventItem ->
              val nextId = DetailSampleRepository.resolveEventId(eventItem.id)
              overlayStack = overlayStack + RootOverlay.Detail(nextId)
            },
            onRequireAuth = requireAuth,
            bottomBar = {
              if (isCreatorMode) {
                CreatorBottomNav(
                  selectedId = creatorSelectedTabId,
                  onSelect = { tabId ->
                    overlayStack = emptyList()
                    creatorSelectedTabId = tabId
                  },
                )
              } else {
                AppBottomNav(
                  items = userBottomNavItems,
                  selectedId = selectedTabId,
                  onSelect = onSelectBottomNavTab,
                )
              }
            },
          )
        }

        RootOverlay.EditProfile -> {
          EditProfileScreen(
            initialName = profileName,
            initialCity = profileCity,
            initialAbout = profileAbout,
            initialPhotoUri = profilePhotoUri,
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onSaveClick = { newName, newCity, newAbout, newPhotoUri ->
              profileName = newName
              profileCity = newCity
              profileAbout = newAbout
              profilePhotoUri = newPhotoUri
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            bottomBar = {
              if (isCreatorMode) {
                CreatorBottomNav(
                  selectedId = creatorSelectedTabId,
                  onSelect = { tabId ->
                    overlayStack = emptyList()
                    creatorSelectedTabId = tabId
                  },
                )
              } else {
                AppBottomNav(
                  items = userBottomNavItems,
                  selectedId = selectedTabId,
                  onSelect = onSelectBottomNavTab,
                )
              }
            },
          )
        }

        is RootOverlay.CreatorManage -> {
          val managedEvent = creatorEvents.firstOrNull { it.id == overlay.creatorEventId }
            ?: creatorEvents.first()
          val eventRegistrants = remember(creatorRegistrants, managedEvent.id) {
            creatorRegistrants.filter { it.creatorEventId == managedEvent.id }
          }
          CreatorManageScreen(
            event = managedEvent,
            registrants = eventRegistrants,
            isPaused = managedEvent.id in pausedCreatorEventIds,
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onEditEventClick = {
              overlayStack = overlayStack + RootOverlay.CreateEvent(creatorEventId = managedEvent.id)
            },
            onTogglePause = {
              pausedCreatorEventIds = if (managedEvent.id in pausedCreatorEventIds) {
                pausedCreatorEventIds - managedEvent.id
              } else {
                pausedCreatorEventIds + managedEvent.id
              }
            },
            onViewPageClick = {
              overlayStack = overlayStack + RootOverlay.Detail(managedEvent.eventId)
            },
            onApproveRegistrant = { registrant ->
              approveCreatorRegistrant(registrant.id)
            },
            onRejectRegistrant = { registrant ->
              rejectCreatorRegistrant(registrant.id)
            },
            onApplicantClick = { registrant ->
              overlayStack = overlayStack + RootOverlay.UserProfile(
                profileId = registrant.userId,
                fallbackName = registrant.name,
                fallbackInitial = registrant.initial,
                avatarColor = registrant.avatarColor,
                isCreator = false,
                eventId = registrant.eventId,
              )
            },
            bottomBar = {
              CreatorBottomNav(
                selectedId = "aktivitas",
                onSelect = { tabId ->
                  overlayStack = emptyList()
                  creatorSelectedTabId = tabId
                },
              )
            },
          )
        }

        is RootOverlay.CreateEvent -> {
          val initialEvent = overlay.creatorEventId?.let { targetId ->
            creatorEvents.firstOrNull { it.id == targetId }
          }
          CreateEventScreen(
            initialEvent = initialEvent,
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onSubmit = { result ->
              saveCreatorEventResult(result, overlay.fromUserActivity)
            },
          )
        }

        RootOverlay.CreatorProfileMenu -> {
          ProfileScreen(
            userName = profileName,
            userLocation = profileCity,
            userAbout = profileAbout,
            userPhotoUri = profilePhotoUri,
            joinedEventsCount = 4 + extraDiajakItems.size,
            tracesCount = traceReviews.size,
            switchModeLabel = stringResource(R.string.creator_trace_switch_user_mode),
            onBackClick = {
              if (overlayStack.isNotEmpty()) {
                overlayStack = overlayStack.dropLast(1)
              }
            },
            onEditProfileClick = {
              overlayStack = overlayStack + RootOverlay.EditProfile
            },
            onViewOwnProfileClick = {
              overlayStack = overlayStack + RootOverlay.UserProfile(
                profileId = "self",
                fallbackName = profileName,
                fallbackInitial = profileInitial,
                avatarColor = Color(0xFFE61E4D),
                isCreator = false,
                fallbackCity = profileCity,
              )
            },
            onNotificationClick = {
              overlayStack = emptyList()
              isCreatorMode = false
              messageSegment = MessageSegment.NOTIFIKASI
              selectedTabId = "pesan"
            },
            onSwitchToCreatorMode = {
              overlayStack = emptyList()
              showMapScreen = false
              selectedActivityTag = null
              selectedTabId = "beranda"
              isCreatorMode = false
            },
            onLogoutClick = {
              isLoggedIn = false
              isCreatorMode = false
              creatorSelectedTabId = "hari_ini"
              pendingAuthAction = null
              showLoginScreen = false
              overlayStack = emptyList()
              selectedActivityTag = null
              showMapScreen = false
              reviewEventId = null
              checkoutStep = CheckoutStep.NONE
              selectedTabId = "beranda"
            },
            bottomBar = {
              CreatorBottomNav(
                selectedId = creatorSelectedTabId,
                onSelect = { tabId ->
                  overlayStack = emptyList()
                  creatorSelectedTabId = tabId
                },
              )
            },
          )
        }
      }

      is ActiveRoute.ActivityTag -> {
        TagDetailScreen(
          tagItem = route.tag,
          participantName = bookingParticipantName,
          quantity = bookingQuantity,
          onBackClick = { selectedActivityTag = null },
          onOpenGroupClick = {
            val thread = ensureGroupThread(route.tag.eventId)
            overlayStack = overlayStack + RootOverlay.Chat(thread.id)
          },
          onViewJejakClick = {
            selectedActivityTag = null
            overlayStack = emptyList()
            showMapScreen = false
            activitySegment = ActivitySegment.JEJAK
            selectedTabId = "aktivitas"
          },
        )
      }

      ActiveRoute.Map -> {
        MapScreen(
          initialQuery = mapInitialQuery,
          favoriteIds = favoriteIds,
          onToggleFavorite = toggleFavorite,
          onBackClick = { showMapScreen = false },
          onEventClick = { event ->
            overlayStack = overlayStack + RootOverlay.Detail(event.id)
          },
        )
      }

      is ActiveRoute.Tabs -> {
        if (route.isCreatorMode) {
          BackHandler(enabled = creatorSelectedTabId != "hari_ini") {
            creatorSelectedTabId = "hari_ini"
          }
          BackHandler(enabled = creatorSelectedTabId == "hari_ini") {
            isCreatorMode = false
          }

          val creatorBottomBar: @Composable () -> Unit = {
            CreatorBottomNav(
              selectedId = creatorSelectedTabId,
              onSelect = { creatorSelectedTabId = it },
            )
          }

          AnimatedContent(
            targetState = creatorSelectedTabId,
            transitionSpec = {
              val duration = if (reduceMotion) 0 else 150
              fadeIn(tween(duration)) togetherWith fadeOut(tween(duration))
            },
            label = "creator_tab_transition",
          ) { currentCreatorTab ->
          when (currentCreatorTab) {
            "aktivitas" -> CreatorActivityScreen(
              events = creatorEvents,
              onCreateEventClick = {
                overlayStack = overlayStack + RootOverlay.CreateEvent()
              },
              onEventClick = { event ->
                overlayStack = overlayStack + RootOverlay.CreatorManage(event.id)
              },
              bottomBar = creatorBottomBar,
            )
            "pesan" -> {
              val creatorEventIds = remember(creatorEvents) {
                creatorEvents.map { it.eventId }.toSet()
              }
              val creatorGroupThreads = remember(groupThreads, creatorEventIds) {
                groupThreads.filter { it.eventId in creatorEventIds }
              }
              CreatorMessageScreen(
                groupThreads = creatorGroupThreads,
                memberThreads = creatorMemberThreads,
                selectedSegment = creatorMessageSegment,
                onSegmentSelected = { creatorMessageSegment = it },
                onGroupThreadClick = { thread ->
                  overlayStack = overlayStack + RootOverlay.Chat(
                    threadId = thread.id,
                    preferEmojiAvatar = true,
                  )
                },
                onMemberThreadClick = { thread ->
                  overlayStack = overlayStack + RootOverlay.Chat(
                    threadId = thread.id,
                    preferEmojiAvatar = false,
                  )
                },
                bottomBar = creatorBottomBar,
              )
            }
            "saldo" -> CreatorBalanceScreen(
              events = creatorEvents,
              withdrawnAmount = creatorWithdrawnAmount,
              onWithdrawConfirmed = { amount, _, _ ->
                creatorWithdrawnAmount += amount
              },
              bottomBar = creatorBottomBar,
            )
            "jejak" -> CreatorTraceScreen(
              reviews = CreatorTraceSampleData.initialReviews,
              replies = creatorTraceReplies,
              onSendReply = { reviewId, replyText ->
                creatorTraceReplies = creatorTraceReplies + (reviewId to replyText)
              },
              onReviewerClick = { review ->
                overlayStack = overlayStack + RootOverlay.UserProfile(
                  profileId = review.id,
                  fallbackName = review.authorName,
                  fallbackInitial = review.authorInitial,
                  avatarColor = review.avatarColor,
                  isCreator = false,
                  fallbackCity = review.city,
                )
              },
              onSettingsClick = {
                overlayStack = overlayStack + RootOverlay.CreatorProfileMenu
              },
              bottomBar = creatorBottomBar,
            )
            else -> CreatorTodayScreen(
              pendingRequests = creatorPendingRequests,
              memberCount = creatorMemberCount,
              activeEventCount = creatorEvents.size,
              upcomingEvents = creatorEvents,
              onApproveRequest = { request ->
                approveCreatorRegistrant(request.id)
              },
              onRejectRequest = { request ->
                rejectCreatorRegistrant(request.id)
              },
              onApplicantClick = { request ->
                overlayStack = overlayStack + RootOverlay.UserProfile(
                  profileId = request.userId,
                  fallbackName = request.name,
                  fallbackInitial = request.initial,
                  avatarColor = request.avatarColor,
                  isCreator = false,
                  eventId = request.eventId,
                )
              },
              onEventClick = { eventId ->
                val targetCreatorEvent = creatorEvents.firstOrNull { it.eventId == eventId }
                  ?: creatorEvents.firstOrNull()
                if (targetCreatorEvent != null) {
                  overlayStack = overlayStack + RootOverlay.CreatorManage(targetCreatorEvent.id)
                } else {
                  overlayStack = overlayStack + RootOverlay.Detail(eventId)
                }
              },
              bottomBar = creatorBottomBar,
            )
          }
          }
        } else {
        BackHandler(enabled = selectedTabId != "beranda") {
          selectedTabId = "beranda"
        }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = DiajakTheme.colors.background,
          contentWindowInsets = WindowInsets(0),
          bottomBar = {
            AppBottomNav(
              items = userBottomNavItems,
              selectedId = selectedTabId,
              onSelect = onSelectBottomNavTab,
            )
          },
        ) { innerPadding ->
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding),
          ) {
            AnimatedContent(
              targetState = selectedTabId,
              transitionSpec = {
                val duration = if (reduceMotion) 0 else 150
                fadeIn(tween(duration)) togetherWith fadeOut(tween(duration))
              },
              label = "user_tab_transition",
            ) { currentTab ->
            when (currentTab) {
              "favorit" -> FavoriteScreen(
                onEventClick = { favEvent ->
                  overlayStack = overlayStack + RootOverlay.Detail(favEvent.id)
                },
              )
              "aktivitas" -> ActivityScreen(
                selectedSegment = activitySegment,
                onSegmentSelected = { activitySegment = it },
                extraDiajakItems = extraDiajakItems,
                extraAjakanItems = extraAjakanItems,
                traceReviews = traceReviews,
                onCreateEventClick = {
                  requireAuth {
                    overlayStack = overlayStack + RootOverlay.CreateEvent(fromUserActivity = true)
                  }
                },
                onWriteTraceClick = { item ->
                  writeTraceTarget = item
                },
                onTagClick = { tagItem ->
                  if (tagItem.segment == ActivitySegment.DIAJAK) {
                    selectedActivityTag = tagItem
                  } else {
                    overlayStack = overlayStack + RootOverlay.Detail(tagItem.eventId)
                  }
                },
              )
              "pesan" -> MessageScreen(
                groupThreads = groupThreads,
                creatorThreads = creatorThreads,
                notifications = MessageSampleData.initialNotifications,
                selectedSegment = messageSegment,
                onSegmentSelected = { messageSegment = it },
                onThreadClick = { thread ->
                  overlayStack = overlayStack + RootOverlay.Chat(thread.id)
                },
                onNotificationClick = { notif ->
                  overlayStack = overlayStack + RootOverlay.Detail(notif.eventId)
                },
              )
              "profil" -> ProfileScreen(
                userName = profileName,
                userLocation = profileCity,
                userAbout = profileAbout,
                userPhotoUri = profilePhotoUri,
                joinedEventsCount = 4 + extraDiajakItems.size,
                tracesCount = traceReviews.size,
                onEditProfileClick = {
                  overlayStack = overlayStack + RootOverlay.EditProfile
                },
                onViewOwnProfileClick = {
                  overlayStack = overlayStack + RootOverlay.UserProfile(
                    profileId = "self",
                    fallbackName = profileName,
                    fallbackInitial = profileInitial,
                    avatarColor = Color(0xFFE61E4D),
                    isCreator = false,
                    fallbackCity = profileCity,
                  )
                },
                onNotificationClick = {
                  messageSegment = MessageSegment.NOTIFIKASI
                  selectedTabId = "pesan"
                },
                onSwitchToCreatorMode = {
                  creatorSelectedTabId = "hari_ini"
                  isCreatorMode = true
                },
                onLogoutClick = {
                  isLoggedIn = false
                  isCreatorMode = false
                  creatorSelectedTabId = "hari_ini"
                  pendingAuthAction = null
                  showLoginScreen = false
                  overlayStack = emptyList()
                  selectedActivityTag = null
                  showMapScreen = false
                  reviewEventId = null
                  checkoutStep = CheckoutStep.NONE
                  selectedTabId = "beranda"
                },
              )
              else -> HomeScreen(
                userName = profileName,
                eventsSource = homeEvents,
                favoriteIds = favoriteIds,
                onToggleFavorite = toggleFavorite,
                onSearchSubmit = { submitted ->
                  mapInitialQuery = submitted
                  showMapScreen = true
                },
                onNotificationClick = {
                  requireAuth {
                    messageSegment = MessageSegment.NOTIFIKASI
                    selectedTabId = "pesan"
                  }
                },
                onEventClick = { event ->
                  overlayStack = overlayStack + RootOverlay.Detail(event.id)
                },
              )
            }
            }
          }
        }
        }
      }
    }
  }

  // Full-screen Write Trace Bottom Sheet Overlay (dims header & AppBottomNav)
  AnimatedVisibility(
    visible = writeTraceTarget != null,
    enter = fadeIn(),
    exit = fadeOut(),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(DiajakTheme.colors.scrim)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { writeTraceTarget = null },
        ),
    )
  }

  AnimatedVisibility(
    visible = writeTraceTarget != null,
    enter = slideInVertically(initialOffsetY = { it }),
    exit = slideOutVertically(targetOffsetY = { it }),
    modifier = Modifier.align(Alignment.BottomCenter),
  ) {
    val sheetTarget = latestWriteTraceTarget
    if (sheetTarget != null) {
      WriteTraceBottomSheetContent(
        eventTitle = sheetTarget.title,
        initialReview = traceReviews[sheetTarget.eventId],
        onDismiss = { writeTraceTarget = null },
        onSaveTrace = { rating, comment ->
          traceReviews = traceReviews + (sheetTarget.eventId to TraceReview(rating = rating, comment = comment))
          writeTraceTarget = null
        },
      )
    }
  }

  if (showLoginScreen) {
    LoginScreen(
      onBackClick = {
        pendingAuthAction = null
        showLoginScreen = false
      },
      onLoginSuccess = {
        isLoggedIn = true
        showLoginScreen = false
        val action = pendingAuthAction
        pendingAuthAction = null
        action?.invoke()
      },
    )
  }
  SnackbarHost(
    hostState = rootSnackbarHostState,
    modifier = Modifier
      .align(Alignment.BottomCenter)
      .navigationBarsPadding()
      .padding(horizontal = DiajakTheme.spacing.screenHorizontal, vertical = 76.dp),
  ) { data ->
    Snackbar(
      containerColor = DiajakTheme.colors.darkPrimary,
      contentColor = DiajakTheme.colors.onDarkPrimary,
      shape = DiajakTheme.radius.buttonAndFieldShape,
    ) {
      Text(
        text = data.visuals.message,
        style = DiajakTheme.typography.body.copy(
          color = DiajakTheme.colors.onDarkPrimary,
        ),
      )
    }
  }
  }
}

private fun defaultArtworkForCategory(category: EventCategory): EventArtworkType =
  when (category) {
    EventCategory.FITNESS -> EventArtworkType.YOGA_SUNRISE
    EventCategory.RUNNING -> EventArtworkType.FUN_RUN
    EventCategory.SPORTS -> EventArtworkType.FUTSAL_NIGHT
    EventCategory.COMMUNITY, EventCategory.ALL -> EventArtworkType.BOARDGAME_CAFE
  }

private fun defaultEmojiForCategory(category: EventCategory): String =
  when (category) {
    EventCategory.FITNESS -> "\uD83E\uDDD8"
    EventCategory.RUNNING -> "\uD83C\uDFC3"
    EventCategory.SPORTS -> "\u26BD"
    EventCategory.COMMUNITY, EventCategory.ALL -> "\u2728"
  }

private fun defaultGradientForCategory(category: EventCategory): List<Color> =
  when (category) {
    EventCategory.FITNESS -> listOf(Color(0xFFC27947), Color(0xFFE3A87C))
    EventCategory.RUNNING -> listOf(Color(0xFF2E7D67), Color(0xFF5EB39A))
    EventCategory.SPORTS -> listOf(Color(0xFF2873C5), Color(0xFF69A5E8))
    EventCategory.COMMUNITY, EventCategory.ALL -> listOf(Color(0xFF3E444F), Color(0xFF5D6675))
  }

private fun extractCompactDateLabel(schedule: String): String {
  val datePart = schedule.substringBefore("·").trim()
  val withoutYear = datePart.replace(Regex("\\s+20\\d{2}$"), "").trim()
  return withoutYear.ifEmpty { "Sabtu, 12 Des" }
}

private fun extractMonthAndDay(schedule: String): Pair<String, String> {
  val datePart = schedule.substringBefore("·").trim()
  val dayMatch = Regex("\\b(\\d{1,2})\\b").find(datePart)
  val dayNumber = dayMatch?.groupValues?.getOrNull(1) ?: "12"
  val months = listOf("JAN", "FEB", "MAR", "APR", "MEI", "JUN", "JUL", "AGU", "SEP", "OKT", "NOV", "DES")
  val upper = datePart.uppercase(Locale.ROOT)
  val monthLabel = months.firstOrNull { upper.contains(it) } ?: "DES"
  return monthLabel to dayNumber
}

private fun formatPriceLabels(isFree: Boolean, priceAmount: Int): Pair<String, String> {
  if (isFree || priceAmount <= 0) {
    return "Gratis" to "Gratis"
  }
  val formatter = NumberFormat.getIntegerInstance(Locale("in", "ID"))
  val full = "Rp ${formatter.format(priceAmount)}"
  val pin = if (priceAmount >= 1000) {
    "Rp ${priceAmount / 1000}rb"
  } else {
    full
  }
  return full to pin
}

private fun mapCategoryLabelsToSet(
  labels: List<String>,
  fallback: EventCategory,
): Set<EventCategory> {
  if (labels.isEmpty()) return setOf(fallback)
  val mapped = labels.mapTo(mutableSetOf()) { raw ->
    when (raw.lowercase(Locale.ROOT)) {
      "kebugaran", "hiking", "alam" -> EventCategory.FITNESS
      "lari" -> EventCategory.RUNNING
      "olahraga", "e-sport" -> EventCategory.SPORTS
      else -> EventCategory.COMMUNITY
    }
  }
  return mapped.ifEmpty { setOf(fallback) }
}
