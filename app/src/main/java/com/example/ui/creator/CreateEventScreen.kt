package com.example.ui.creator

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.LocationPinOutlineIcon
import com.example.ui.components.PlusIcon
import com.example.ui.components.rememberReduceMotionEnabled
import com.example.ui.components.softClickable
import com.example.ui.components.softRowClickable
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.home.EventCategory
import com.example.ui.map.BackChevronIcon
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme
import kotlinx.coroutines.launch

@Immutable
data class CreateEventResult(
  val existingCreatorEventId: String?,
  val title: String,
  val description: String,
  val category: EventCategory,
  val categoryLabels: List<String> = emptyList(),
  val benefits: List<String>,
  val schedule: String,
  val location: String,
  val isFree: Boolean,
  val priceAmount: Int,
  val maxMembers: Int,
  val photos: List<EventPhotoDraft>,
  val coverPhotoId: String?,
)

private enum class CreateEventPickerScreen {
  CATEGORY,
  BENEFIT,
  SCHEDULE,
  LOCATION,
}

@Composable
fun CreateEventScreen(
  initialEvent: CreatorEventItem? = null,
  onBackClick: () -> Unit,
  onSubmit: (CreateEventResult) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isEditMode = initialEvent != null
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  var selectedPhotos by remember(initialEvent?.id) {
    mutableStateOf(initialEvent?.photos ?: emptyList())
  }
  var coverPhotoId by remember(initialEvent?.id) {
    mutableStateOf(initialEvent?.coverPhotoId ?: initialEvent?.photos?.firstOrNull()?.id)
  }
  var photoCounter by remember(initialEvent?.id) {
    mutableIntStateOf(initialEvent?.photos?.size ?: 0)
  }

  var title by remember(initialEvent?.id) {
    mutableStateOf(initialEvent?.title ?: "")
  }
  var description by remember(initialEvent?.id) {
    mutableStateOf(initialEvent?.description ?: "")
  }
  var selectedCategories by remember(initialEvent?.id) {
    mutableStateOf(
      when {
        initialEvent == null -> emptyList()
        initialEvent.categoryLabels.isNotEmpty() -> initialEvent.categoryLabels
        initialEvent.category != null -> listOf(initialEvent.category.label)
        else -> emptyList()
      },
    )
  }
  var selectedBenefits by remember(initialEvent?.id) {
    mutableStateOf(initialEvent?.benefits ?: emptyList())
  }
  var schedule by remember(initialEvent?.id) {
    mutableStateOf(
      initialEvent?.scheduleFull?.ifBlank { initialEvent.dateLabel } ?: "",
    )
  }
  var scheduleDates by remember(initialEvent?.id) {
    mutableStateOf<Set<ScheduleDate>>(emptySet())
  }
  var startHour by remember(initialEvent?.id) { mutableIntStateOf(13) }
  var startMinute by remember(initialEvent?.id) { mutableIntStateOf(0) }
  var endHour by remember(initialEvent?.id) { mutableIntStateOf(17) }
  var endMinute by remember(initialEvent?.id) { mutableIntStateOf(0) }

  var location by remember(initialEvent?.id) {
    mutableStateOf(initialEvent?.location ?: "")
  }
  var locationLatitude by remember(initialEvent?.id) { mutableDoubleStateOf(-6.20686) }
  var locationLongitude by remember(initialEvent?.id) { mutableDoubleStateOf(106.84546) }

  var isFree by remember(initialEvent?.id) {
    mutableStateOf(initialEvent?.isFree ?: false)
  }
  var priceText by remember(initialEvent?.id) {
    mutableStateOf(
      if (initialEvent != null && !initialEvent.isFree && initialEvent.priceAmount > 0) {
        initialEvent.priceAmount.toString()
      } else {
        ""
      },
    )
  }
  var quotaText by remember(initialEvent?.id) {
    mutableStateOf(initialEvent?.maxMembers?.toString() ?: "20")
  }

  var showValidationErrors by remember { mutableStateOf(false) }
  var activePicker by remember { mutableStateOf<CreateEventPickerScreen?>(null) }
  var latestPicker by remember { mutableStateOf<CreateEventPickerScreen?>(null) }
  if (activePicker != null) {
    latestPicker = activePicker
  }

  val validationMessage = stringResource(R.string.create_event_validation_error)
  val placeholderColor = if (DiajakTheme.colors.isLight) Color(0xFF9A9A9A) else DiajakTheme.colors.textSecondary
  val fieldShape = RoundedCornerShape(DiajakTheme.radius.buttonAndField)

  BackHandler(enabled = activePicker == null) {
    onBackClick()
  }

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      snackbarHost = {
        SnackbarHost(hostState = snackbarHostState) { data ->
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
      },
      topBar = {
        AppPageHeader(
          title = stringResource(
            if (isEditMode) R.string.create_event_edit_title else R.string.create_event_title,
          ),
          centerTitle = false,
          modifier = Modifier.statusBarsPadding(),
          leadingContent = {
            CircleIconButton(
              contentDescription = stringResource(R.string.cd_back),
              onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                onBackClick()
              },
              modifier = Modifier.testTag("create_event_back_button"),
            ) {
              BackChevronIcon(
                tint = DiajakTheme.colors.textPrimary,
                size = 20.dp,
              )
            }
          },
        )
      },
      bottomBar = {
        CreateEventBottomActionBar(
          onSubmitClick = {
            focusManager.clearFocus()
            keyboardController?.hide()

            val cleanTitle = title.trim()
            val cleanSchedule = schedule.trim()
            val cleanLocation = location.trim()

            if (cleanTitle.isEmpty() || selectedCategories.isEmpty() || cleanSchedule.isEmpty() || cleanLocation.isEmpty()) {
              showValidationErrors = true
              coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(validationMessage)
              }
            } else {
              val parsedPrice = if (isFree) 0 else priceText.toIntOrNull()?.coerceAtLeast(0) ?: 0
              val parsedQuota = quotaText.toIntOrNull()?.coerceIn(2, 500) ?: 20
              onSubmit(
                CreateEventResult(
                  existingCreatorEventId = initialEvent?.id,
                  title = cleanTitle,
                  description = description.trim(),
                  category = mapCategoryLabelsToPrimary(selectedCategories),
                  categoryLabels = selectedCategories,
                  benefits = selectedBenefits,
                  schedule = cleanSchedule,
                  location = cleanLocation,
                  isFree = isFree,
                  priceAmount = parsedPrice,
                  maxMembers = parsedQuota,
                  photos = selectedPhotos,
                  coverPhotoId = coverPhotoId,
                ),
              )
            }
          },
        )
      },
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(DiajakTheme.colors.background)
          .padding(innerPadding),
        contentAlignment = Alignment.TopCenter,
      ) {
        Column(
          modifier = Modifier
            .widthIn(max = DiajakTheme.sizes.maxContentWidth)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(bottom = DiajakTheme.spacing.xl)
            .testTag("create_event_scroll_content"),
        ) {
          // Bagian 1 — Foto
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          ) {
            SectionTitleText(text = stringResource(R.string.create_event_section_photo))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.create_event_photo_subtitle, selectedPhotos.size),
              style = DiajakTheme.typography.body.copy(
                fontSize = 14.sp,
                lineHeight = 20.sp,
              ),
              color = DiajakTheme.colors.textSecondary,
              modifier = Modifier.testTag("create_event_photo_subtitle"),
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = DiajakTheme.spacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item(key = "add_photo_tile") {
              AddPhotoDashedTile(
                onClick = {
                  val presets = CreatorEventSampleData.photoPresets
                  val preset = presets[photoCounter % presets.size]
                  photoCounter += 1
                  val added = preset.copy(id = "draft_photo_$photoCounter")
                  selectedPhotos = selectedPhotos + added
                  if (coverPhotoId == null) {
                    coverPhotoId = added.id
                  }
                },
              )
            }

            items(
              items = selectedPhotos,
              key = { it.id },
            ) { photo ->
              PhotoDraftCard(
                photo = photo,
                isCover = photo.id == coverPhotoId,
                onSelectCover = { coverPhotoId = photo.id },
                onRemove = {
                  val remaining = selectedPhotos.filterNot { it.id == photo.id }
                  selectedPhotos = remaining
                  if (coverPhotoId == photo.id) {
                    coverPhotoId = remaining.firstOrNull()?.id
                  }
                },
              )
            }
          }

          Spacer(modifier = Modifier.height(24.dp))

          // Bagian 2 — Judul ajakan
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          ) {
            SectionTitleText(text = stringResource(R.string.create_event_section_title))
            Spacer(modifier = Modifier.height(10.dp))

            val titleBorderColor = if (showValidationErrors && title.isBlank()) {
              DiajakTheme.colors.accent
            } else {
              DiajakTheme.colors.border
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(fieldShape)
                .background(DiajakTheme.colors.background)
                .border(width = DiajakTheme.sizes.hairline, color = titleBorderColor, shape = fieldShape)
                .padding(horizontal = 16.dp),
              contentAlignment = Alignment.CenterStart,
            ) {
              BasicTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                textStyle = DiajakTheme.typography.body,
                cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("create_event_title_input"),
                decorationBox = { innerTextField ->
                  Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                  ) {
                    if (title.isEmpty()) {
                      Text(
                        text = stringResource(R.string.create_event_title_placeholder),
                        style = DiajakTheme.typography.body,
                        color = placeholderColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    innerTextField()
                  }
                },
              )
            }
          }

          Spacer(modifier = Modifier.height(24.dp))

          // Bagian 3 — Tentang ajakan
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          ) {
            SectionTitleText(text = stringResource(R.string.create_event_section_about))
            Spacer(modifier = Modifier.height(10.dp))

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 128.dp)
                .clip(fieldShape)
                .background(DiajakTheme.colors.background)
                .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = fieldShape)
                .padding(16.dp),
              contentAlignment = Alignment.TopStart,
            ) {
              BasicTextField(
                value = description,
                onValueChange = { description = it },
                singleLine = false,
                textStyle = DiajakTheme.typography.body,
                cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 96.dp)
                  .testTag("create_event_about_input"),
                decorationBox = { innerTextField ->
                  Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopStart,
                  ) {
                    if (description.isEmpty()) {
                      Text(
                        text = stringResource(R.string.create_event_about_placeholder),
                        style = DiajakTheme.typography.body,
                        color = placeholderColor,
                      )
                    }
                    innerTextField()
                  }
                },
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Bagian 4 — Daftar Baris Pilihan Datar (Kategori, Benefit, Jadwal, Lokasi)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          ) {
            FlatSelectorRow(
              icon = {
                TagOutlineIcon(
                  tint = DiajakTheme.colors.textPrimary,
                  size = 22.dp,
                )
              },
              label = stringResource(R.string.create_event_row_category),
              isRequired = true,
              value = selectedCategories.joinToString(", "),
              placeholder = stringResource(R.string.create_event_row_category_placeholder),
              isError = showValidationErrors && selectedCategories.isEmpty(),
              onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                activePicker = CreateEventPickerScreen.CATEGORY
              },
              testTag = "create_event_row_category",
            )

            FlatSelectorRow(
              icon = {
                MegaphoneOutlineIcon(
                  tint = DiajakTheme.colors.textPrimary,
                  size = 22.dp,
                )
              },
              label = stringResource(R.string.create_event_row_benefit),
              isRequired = false,
              value = selectedBenefits.joinToString(", "),
              placeholder = stringResource(R.string.create_event_row_benefit_placeholder),
              isError = false,
              onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                activePicker = CreateEventPickerScreen.BENEFIT
              },
              testTag = "create_event_row_benefit",
            )

            FlatSelectorRow(
              icon = {
                CalendarOutlineIcon(
                  tint = DiajakTheme.colors.textPrimary,
                  size = 22.dp,
                )
              },
              label = stringResource(R.string.create_event_row_schedule),
              isRequired = true,
              value = schedule,
              placeholder = stringResource(R.string.create_event_row_schedule_placeholder),
              isError = showValidationErrors && schedule.isBlank(),
              onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                activePicker = CreateEventPickerScreen.SCHEDULE
              },
              testTag = "create_event_row_schedule",
            )

            FlatSelectorRow(
              icon = {
                LocationPinOutlineIcon(
                  tint = DiajakTheme.colors.textPrimary,
                  size = 22.dp,
                  strokeWidth = 1.7.dp,
                )
              },
              label = stringResource(R.string.create_event_row_location),
              isRequired = true,
              value = location,
              placeholder = stringResource(R.string.create_event_row_location_placeholder),
              isError = showValidationErrors && location.isBlank(),
              onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                activePicker = CreateEventPickerScreen.LOCATION
              },
              testTag = "create_event_row_location",
            )
          }

          Spacer(modifier = Modifier.height(24.dp))

          // Bagian 5 — Biaya
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          ) {
            SectionTitleText(text = stringResource(R.string.create_event_section_cost))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CostSegmentPill(
                label = stringResource(R.string.create_event_cost_free),
                selected = isFree,
                onClick = { isFree = true },
                testTag = "create_event_cost_free_pill",
              )
              CostSegmentPill(
                label = stringResource(R.string.create_event_cost_paid),
                selected = !isFree,
                onClick = { isFree = false },
                testTag = "create_event_cost_paid_pill",
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              // Left box: Biaya (Rp)
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(52.dp)
                  .clip(fieldShape)
                  .background(
                    if (isFree) DiajakTheme.colors.surfaceSoft else DiajakTheme.colors.background,
                  )
                  .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = fieldShape)
                  .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                if (isFree) {
                  Text(
                    text = "Rp 0",
                    style = DiajakTheme.typography.body,
                    color = DiajakTheme.colors.textSecondary,
                    maxLines = 1,
                  )
                } else {
                  BasicTextField(
                    value = priceText,
                    onValueChange = { input ->
                      priceText = input.filter { it.isDigit() }.take(9)
                    },
                    singleLine = true,
                    textStyle = DiajakTheme.typography.body,
                    cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("create_event_price_input"),
                    decorationBox = { innerTextField ->
                      Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart,
                      ) {
                        if (priceText.isEmpty()) {
                          Text(
                            text = stringResource(R.string.create_event_cost_placeholder),
                            style = DiajakTheme.typography.body,
                            color = placeholderColor,
                            maxLines = 1,
                          )
                        }
                        innerTextField()
                      }
                    },
                  )
                }
              }

              // Right box: Kuota maksimal anggota
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(52.dp)
                  .clip(fieldShape)
                  .background(DiajakTheme.colors.background)
                  .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = fieldShape)
                  .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                BasicTextField(
                  value = quotaText,
                  onValueChange = { input ->
                    quotaText = input.filter { it.isDigit() }.take(3)
                  },
                  singleLine = true,
                  textStyle = DiajakTheme.typography.body,
                  cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_event_quota_input"),
                  decorationBox = { innerTextField ->
                    Box(
                      modifier = Modifier.fillMaxWidth(),
                      contentAlignment = Alignment.CenterStart,
                    ) {
                      if (quotaText.isEmpty()) {
                        Text(
                          text = stringResource(R.string.create_event_quota_placeholder),
                          style = DiajakTheme.typography.body,
                          color = placeholderColor,
                          maxLines = 1,
                        )
                      }
                      innerTextField()
                    }
                  },
                )
              }
            }
          }
        }
      }
    }

    // Full-screen Form Picker Screens (replacing temporary modal bottom sheets)
    val reduceMotion = rememberReduceMotionEnabled()
    AnimatedVisibility(
      visible = activePicker != null,
      enter = fadeIn(animationSpec = tween(durationMillis = if (reduceMotion) 0 else 150)),
      exit = fadeOut(animationSpec = tween(durationMillis = if (reduceMotion) 0 else 150)),
    ) {
      when (latestPicker) {
        CreateEventPickerScreen.CATEGORY -> {
          SelectCategoryScreen(
            initialSelectedCategories = selectedCategories,
            onBackClick = { activePicker = null },
            onSaveClick = { updated ->
              selectedCategories = updated
              activePicker = null
            },
          )
        }
        CreateEventPickerScreen.BENEFIT -> {
          SelectBenefitScreen(
            initialSelectedBenefits = selectedBenefits,
            onBackClick = { activePicker = null },
            onSaveClick = { updated ->
              selectedBenefits = updated
              activePicker = null
            },
          )
        }
        CreateEventPickerScreen.SCHEDULE -> {
          SelectScheduleScreen(
            initialSelectedDates = scheduleDates,
            initialStartHour = startHour,
            initialStartMinute = startMinute,
            initialEndHour = endHour,
            initialEndMinute = endMinute,
            onBackClick = { activePicker = null },
            onSaveClick = { result ->
              scheduleDates = result.dates
              startHour = result.startHour
              startMinute = result.startMinute
              endHour = result.endHour
              endMinute = result.endMinute
              schedule = result.summaryLabel
              activePicker = null
            },
          )
        }
        CreateEventPickerScreen.LOCATION -> {
          SelectLocationScreen(
            initialLocationName = location,
            initialLatitude = locationLatitude,
            initialLongitude = locationLongitude,
            onBackClick = { activePicker = null },
            onSaveClick = { selectedLocation, lat, lng ->
              location = selectedLocation
              locationLatitude = lat
              locationLongitude = lng
              activePicker = null
            },
          )
        }
        null -> Unit
      }
    }
  }
}

private fun mapCategoryLabelsToPrimary(labels: List<String>): EventCategory {
  val normalized = labels.map { it.lowercase() }
  return when {
    "kebugaran" in normalized -> EventCategory.FITNESS
    "lari" in normalized -> EventCategory.RUNNING
    "olahraga" in normalized -> EventCategory.SPORTS
    else -> EventCategory.COMMUNITY
  }
}

@Composable
private fun SectionTitleText(
  text: String,
  modifier: Modifier = Modifier,
) {
  Text(
    text = text,
    style = DiajakTheme.typography.sectionTitle.copy(
      fontWeight = FontWeight.ExtraBold,
      fontSize = 19.sp,
      letterSpacing = (-0.3).sp,
      lineHeight = 24.sp,
    ),
    color = DiajakTheme.colors.textPrimary,
    modifier = modifier,
  )
}

@Composable
private fun AddPhotoDashedTile(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dashColor = if (DiajakTheme.colors.isLight) Color(0xFF8E8E93) else Color(0xFF7A7A80)
  val tileShape = RoundedCornerShape(16.dp)

  Column(
    modifier = modifier
      .size(width = 96.dp, height = 104.dp)
      .softClickable(
        role = Role.Button,
        onClick = onClick,
      )
      .clip(tileShape)
      .background(DiajakTheme.colors.background)
      .drawBehind {
        val strokeWidthPx = 1.2.dp.toPx()
        val cornerPx = 16.dp.toPx()
        drawRoundRect(
          color = dashColor,
          topLeft = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f),
          size = Size(size.width - strokeWidthPx, size.height - strokeWidthPx),
          cornerRadius = CornerRadius(cornerPx, cornerPx),
          style = Stroke(
            width = strokeWidthPx,
            pathEffect = PathEffect.dashPathEffect(
              floatArrayOf(5.dp.toPx(), 4.dp.toPx()),
              0f,
            ),
          ),
        )
      }
      .testTag("create_event_add_photo_button"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    PlusIcon(
      tint = DiajakTheme.colors.textPrimary,
      size = 24.dp,
      strokeWidth = 1.8.dp,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.create_event_add_photo),
      style = DiajakTheme.typography.changeButtonLabel.copy(fontSize = 14.sp),
      color = DiajakTheme.colors.textPrimary,
    )
  }
}

@Composable
private fun PhotoDraftCard(
  photo: EventPhotoDraft,
  isCover: Boolean,
  onSelectCover: () -> Unit,
  onRemove: () -> Unit,
) {
  val cardShape = RoundedCornerShape(16.dp)
  val drawableRes = remember(photo.artwork) {
    DetailSampleRepository.drawableForArtwork(photo.artwork)
  }

  Box(
    modifier = Modifier
      .size(width = 96.dp, height = 104.dp)
      .softClickable(
        scaleDown = 0.96f,
        role = Role.Button,
        onClick = onSelectCover,
      )
      .clip(cardShape)
      .then(
        if (isCover) {
          Modifier.border(
            width = 2.dp,
            color = DiajakTheme.colors.accent,
            shape = cardShape,
          )
        } else {
          Modifier
        },
      )
      .testTag("create_event_photo_card_${photo.id}"),
  ) {
    Image(
      painter = painterResource(id = drawableRes),
      contentDescription = stringResource(R.string.create_event_section_photo),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    if (isCover) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(6.dp)
          .clip(CircleShape)
          .background(DiajakTheme.colors.accent)
          .padding(horizontal = 10.dp, vertical = 3.dp)
          .testTag("create_event_cover_badge"),
      ) {
        Text(
          text = stringResource(R.string.create_event_cover_badge),
          style = DiajakTheme.typography.stackedAvatarCount.copy(
            fontSize = 11.5.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.sp,
          ),
          color = DiajakTheme.colors.onAccent,
        )
      }
    }

    Box(
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(6.dp)
        .size(28.dp)
        .softClickable(
          scaleDown = 0.92f,
          role = Role.Button,
          onClickLabel = stringResource(R.string.cd_remove_photo),
          onClick = onRemove,
        )
        .clip(CircleShape)
        .background(Color(0xFFFFFFFF))
        .border(
          width = DiajakTheme.sizes.hairline,
          color = DiajakTheme.colors.border,
          shape = CircleShape,
        )
        .testTag("create_event_remove_photo_${photo.id}"),
      contentAlignment = Alignment.Center,
    ) {
      CloseXIcon(
        tint = Color(0xFF222222),
        size = 14.dp,
      )
    }
  }
}

@Composable
private fun FlatSelectorRow(
  icon: @Composable () -> Unit,
  label: String,
  isRequired: Boolean,
  value: String,
  placeholder: String,
  isError: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .softRowClickable(
          role = Role.Button,
          onClick = onClick,
        )
        .padding(vertical = 14.dp)
        .testTag(testTag),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      icon()

      Spacer(modifier = Modifier.width(12.dp))

      Row(
        modifier = Modifier.width(112.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = label,
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textPrimary,
          maxLines = 1,
        )
        if (isRequired) {
          Text(
            text = " *",
            style = DiajakTheme.typography.body.copy(fontWeight = FontWeight.SemiBold),
            color = DiajakTheme.colors.accent,
            maxLines = 1,
          )
        }
      }

      if (value.isNotBlank()) {
        Text(
          text = value,
          style = DiajakTheme.typography.body.copy(fontWeight = FontWeight.SemiBold),
          color = DiajakTheme.colors.textPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      } else {
        Text(
          text = placeholder,
          style = DiajakTheme.typography.body,
          color = if (isError) DiajakTheme.colors.accent else DiajakTheme.colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      }
    }

    HorizontalDivider(
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )
  }
}

@Composable
private fun CostSegmentPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier = Modifier
      .height(DiajakTheme.sizes.chipHeight)
      .softClickable(
        role = Role.RadioButton,
        onClick = onClick,
      )
      .clip(CircleShape)
      .background(
        if (selected) DiajakTheme.colors.darkPrimary else DiajakTheme.colors.background,
      )
      .then(
        if (selected) {
          Modifier
        } else {
          Modifier.border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = CircleShape)
        },
      )
      .semantics { this.selected = selected }
      .padding(horizontal = 18.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = DiajakTheme.typography.chipLabel,
      color = if (selected) DiajakTheme.colors.onDarkPrimary else DiajakTheme.colors.textPrimary,
      maxLines = 1,
    )
  }
}

@Composable
private fun CreateEventBottomActionBar(
  onSubmitClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .navigationBarsPadding(),
  ) {
    HorizontalDivider(
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(DiajakTheme.sizes.bottomActionBarHeight)
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .height(DiajakTheme.sizes.primaryButtonHeight)
          .softClickable(
            role = Role.Button,
            onClick = onSubmitClick,
          )
          .clip(DiajakTheme.radius.buttonAndFieldShape)
          .background(
            Brush.horizontalGradient(
              colors = listOf(
                DiajakTheme.colors.progressGradientStart,
                DiajakTheme.colors.progressGradientMid,
                DiajakTheme.colors.progressGradientEnd,
              ),
            ),
          )
          .testTag("create_event_submit_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.create_event_submit_button),
          style = DiajakTheme.typography.primaryButtonLabel,
          color = DiajakTheme.colors.onAccent,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun TagOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val path = Path().apply {
      moveTo(3.5f * s, 5.2f * s)
      cubicTo(3.5f * s, 4.2f * s, 4.2f * s, 3.5f * s, 5.2f * s, 3.5f * s)
      lineTo(10.6f * s, 3.5f * s)
      cubicTo(11.3f * s, 3.5f * s, 12.0f * s, 3.8f * s, 12.5f * s, 4.3f * s)
      lineTo(19.9f * s, 11.7f * s)
      cubicTo(20.7f * s, 12.5f * s, 20.7f * s, 13.8f * s, 19.9f * s, 14.6f * s)
      lineTo(14.6f * s, 19.9f * s)
      cubicTo(13.8f * s, 20.7f * s, 12.5f * s, 20.7f * s, 11.7f * s, 19.9f * s)
      lineTo(4.3f * s, 12.5f * s)
      cubicTo(3.8f * s, 12.0f * s, 3.5f * s, 11.3f * s, 3.5f * s, 10.6f * s)
      close()
    }
    drawPath(path = path, color = tint, style = stroke)
    drawCircle(
      color = tint,
      radius = 1.4f * s,
      center = Offset(7.6f * s, 7.6f * s),
    )
  }
}

@Composable
private fun MegaphoneOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val cone = Path().apply {
      moveTo(4.0f * s, 11.2f * s)
      lineTo(18.6f * s, 5.6f * s)
      cubicTo(19.2f * s, 5.4f * s, 19.8f * s, 5.8f * s, 19.8f * s, 6.5f * s)
      lineTo(19.8f * s, 16.3f * s)
      cubicTo(19.8f * s, 17.0f * s, 19.2f * s, 17.4f * s, 18.6f * s, 17.2f * s)
      lineTo(4.0f * s, 11.6f * s)
      close()
    }
    drawPath(path = cone, color = tint, style = stroke)
    val handle = Path().apply {
      moveTo(7.4f * s, 13.0f * s)
      lineTo(8.5f * s, 17.8f * s)
      cubicTo(8.7f * s, 18.6f * s, 9.4f * s, 19.0f * s, 10.2f * s, 18.8f * s)
      cubicTo(11.0f * s, 18.6f * s, 11.4f * s, 17.9f * s, 11.2f * s, 17.1f * s)
      lineTo(10.4f * s, 14.1f * s)
    }
    drawPath(path = handle, color = tint, style = stroke)
  }
}

@Composable
private fun CalendarOutlineIcon(
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 22.dp,
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.width / 24f
    val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawRoundRect(
      color = tint,
      topLeft = Offset(3.8f * s, 5.6f * s),
      size = Size(16.4f * s, 14.6f * s),
      cornerRadius = CornerRadius(2.8f * s, 2.8f * s),
      style = stroke,
    )
    drawLine(
      color = tint,
      start = Offset(3.8f * s, 10.2f * s),
      end = Offset(20.2f * s, 10.2f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(8.2f * s, 3.2f * s),
      end = Offset(8.2f * s, 7.0f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = tint,
      start = Offset(15.8f * s, 3.2f * s),
      end = Offset(15.8f * s, 7.0f * s),
      strokeWidth = stroke.width,
      cap = StrokeCap.Round,
    )
  }
}
