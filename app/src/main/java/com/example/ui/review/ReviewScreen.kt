package com.example.ui.review

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.FlatModalBottomSheet
import com.example.ui.components.LocationPinOutlineIcon
import com.example.ui.components.softClickable
import com.example.ui.detail.DetailSampleRepository
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ReviewScreen(
  eventId: String,
  onCloseClick: () -> Unit,
  modifier: Modifier = Modifier,
  initialParticipantName: String = "Anggy",
  initialParticipantPhone: String = "0812 3456 7890",
  initialQuantity: Int = 1,
  onNextClick: (participantName: String, participantPhone: String, quantity: Int) -> Unit = { _, _, _ -> },
) {
  val detail = remember(eventId) {
    DetailSampleRepository.getDetailForEvent(
      rawEventId = eventId,
      favoriteIds = emptySet(),
    )
  }
  val event = detail.event
  val photoRes = remember(event.artwork) {
    DetailSampleRepository.drawableForArtwork(event.artwork)
  }

  var participantName by rememberSaveable(eventId) { mutableStateOf(initialParticipantName) }
  var participantPhone by rememberSaveable(eventId) { mutableStateOf(initialParticipantPhone) }
  var quantity by rememberSaveable(eventId) { mutableIntStateOf(initialQuantity) }

  var showEditDialog by remember { mutableStateOf(false) }
  var showNextConfirmation by remember { mutableStateOf(false) }

  val maxQuantity = 6
  val totalAmount = event.priceAmount * quantity
  val totalPriceLabel = remember(totalAmount) {
    if (totalAmount == 0) {
      "Gratis"
    } else {
      val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
      "Rp ${formatter.format(totalAmount)}"
    }
  }

  BackHandler(onBack = onCloseClick)

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      topBar = {
        ReviewStickyTopBar(onCloseClick = onCloseClick)
      },
      bottomBar = {
        ReviewBottomActionBar(
          onNextClick = {
            onNextClick(participantName, participantPhone, quantity)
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
            .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
            .testTag("review_scroll_content"),
        ) {
          // Single flat white summary card with hairline border & 24dp corner radius
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(DiajakTheme.radius.largeCardShape)
              .background(DiajakTheme.colors.background)
              .border(
                width = DiajakTheme.sizes.hairline,
                color = DiajakTheme.colors.border,
                shape = DiajakTheme.radius.largeCardShape,
              )
              .padding(DiajakTheme.spacing.md)
              .testTag("review_summary_card"),
          ) {
            // Section 1: Event Summary
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
              horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.md),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Image(
                painter = painterResource(id = photoRes),
                contentDescription = event.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(116.dp)
                  .clip(DiajakTheme.radius.homeCardMediaShape),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = event.title,
                  style = DiajakTheme.typography.eventTitleSmall,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  LocationPinOutlineIcon(
                    tint = DiajakTheme.colors.textSecondary,
                    size = 14.dp,
                  )
                  Spacer(modifier = Modifier.width(DiajakTheme.spacing.xxs))
                  Text(
                    text = event.location,
                    style = DiajakTheme.typography.caption.copy(fontSize = 14.sp, lineHeight = 18.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }

            HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)

            // Section 2: Date
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            ) {
              Text(
                text = stringResource(R.string.review_date_label),
                style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
              )
              Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
              Text(
                text = "${detail.dateTitle} · ${detail.timeSubtitle}",
                style = DiajakTheme.typography.body,
                color = DiajakTheme.colors.textPrimary,
              )
            }

            HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)

            // Section 3: Name & Phone + Change button
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(
                modifier = Modifier
                  .weight(1f)
                  .padding(end = DiajakTheme.spacing.sm),
              ) {
                Text(
                  text = stringResource(R.string.review_name_label),
                  style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
                )
                Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
                Text(
                  text = "$participantName · $participantPhone",
                  style = DiajakTheme.typography.body,
                  color = DiajakTheme.colors.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Box(
                modifier = Modifier
                  .height(40.dp)
                  .softClickable(
                    role = Role.Button,
                    onClick = { showEditDialog = true },
                  )
                  .clip(DiajakTheme.radius.buttonAndFieldShape)
                  .background(DiajakTheme.colors.surfaceSoft)
                  .padding(horizontal = 18.dp)
                  .testTag("review_edit_participant_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = stringResource(R.string.review_change_button),
                  style = DiajakTheme.typography.changeButtonLabel,
                  color = DiajakTheme.colors.textPrimary,
                  maxLines = 1,
                )
              }
            }

            HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)

            // Section 4: Quantity + Interactive Stepper
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(
                modifier = Modifier
                  .weight(1f)
                  .padding(end = DiajakTheme.spacing.sm),
              ) {
                Text(
                  text = stringResource(R.string.review_quantity_label),
                  style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
                )
                Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
                Text(
                  text = detail.remainingSlotsSubtitle,
                  style = DiajakTheme.typography.caption,
                )
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                val canDecrease = quantity > 1
                val decreaseCd = stringResource(R.string.cd_decrease_quantity)
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .softClickable(
                      enabled = canDecrease,
                      role = Role.Button,
                      onClick = { if (canDecrease) quantity-- },
                    )
                    .clip(CircleShape)
                    .background(DiajakTheme.colors.background)
                    .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape)
                    .semantics { contentDescription = decreaseCd }
                    .testTag("review_decrease_button"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "−",
                    style = DiajakTheme.typography.eventTitle.copy(
                      fontSize = 18.sp,
                      fontWeight = FontWeight.Medium,
                    ),
                    color = if (canDecrease) DiajakTheme.colors.textPrimary else Color(0xFFB8B8B8),
                  )
                }

                Text(
                  text = quantity.toString(),
                  style = DiajakTheme.typography.eventTitleSmall,
                  textAlign = TextAlign.Center,
                  modifier = Modifier
                    .widthIn(min = 36.dp)
                    .testTag("review_quantity_text"),
                )

                val canIncrease = quantity < maxQuantity
                val increaseCd = stringResource(R.string.cd_increase_quantity)
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .softClickable(
                      enabled = canIncrease,
                      role = Role.Button,
                      onClick = { if (canIncrease) quantity++ },
                    )
                    .clip(CircleShape)
                    .background(DiajakTheme.colors.background)
                    .border(DiajakTheme.sizes.hairline, DiajakTheme.colors.border, CircleShape)
                    .semantics { contentDescription = increaseCd }
                    .testTag("review_increase_button"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "+",
                    style = DiajakTheme.typography.eventTitle.copy(
                      fontSize = 18.sp,
                      fontWeight = FontWeight.Medium,
                    ),
                    color = if (canIncrease) DiajakTheme.colors.textPrimary else Color(0xFFB8B8B8),
                  )
                }
              }
            }

            HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)

            // Section 5: Total Price (no bottom divider)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.review_total_price_label),
                style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
              )
              Text(
                text = totalPriceLabel,
                style = DiajakTheme.typography.price,
                modifier = Modifier.testTag("review_total_price_text"),
              )
            }
          }

          Spacer(modifier = Modifier.height(DiajakTheme.spacing.screenBottom))
        }
      }
    }

    EditParticipantSheet(
      visible = showEditDialog,
      initialName = participantName,
      initialPhone = participantPhone,
      onDismiss = { showEditDialog = false },
      onSave = { newName, newPhone ->
        if (newName.isNotBlank()) participantName = newName.trim()
        if (newPhone.isNotBlank()) participantPhone = newPhone.trim()
        showEditDialog = false
      },
    )

    FlatModalBottomSheet(
      visible = showNextConfirmation,
      title = "Pesanan siap dilanjutkan",
      onDismiss = { showNextConfirmation = false },
      sheetTestTag = "review_confirmation_sheet",
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(top = DiajakTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = event.title,
          style = DiajakTheme.typography.eventTitleSmall,
        )
        Text(
          text = "Peserta: $participantName ($participantPhone)",
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textPrimary,
        )
        Text(
          text = "Jumlah: $quantity slot · Total: $totalPriceLabel",
          style = DiajakTheme.typography.body,
          color = DiajakTheme.colors.textPrimary,
        )
        Spacer(modifier = Modifier.height(DiajakTheme.spacing.xs))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = { showNextConfirmation = false },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Oke",
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun ReviewStickyTopBar(
  onCloseClick: () -> Unit,
) {
  AppPageHeader(
    title = stringResource(R.string.review_title),
    modifier = Modifier.statusBarsPadding(),
    trailingContent = {
      CircleIconButton(
        contentDescription = stringResource(R.string.cd_close_review),
        onClick = onCloseClick,
        backgroundColor = DiajakTheme.colors.surfaceSoft,
        modifier = Modifier.testTag("review_close_button"),
      ) {
        CloseXIcon(
          tint = DiajakTheme.colors.textPrimary,
          size = DiajakTheme.sizes.searchAndChipIconSize,
        )
      }
    },
  )
}

@Composable
private fun ReviewBottomActionBar(
  onNextClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(DiajakTheme.colors.background)
      .navigationBarsPadding(),
  ) {
    HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)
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
            onClick = onNextClick,
          )
          .clip(DiajakTheme.radius.buttonAndFieldShape)
          .background(DiajakTheme.colors.darkPrimary)
          .testTag("review_next_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.review_next_button),
          style = DiajakTheme.typography.primaryButtonLabel,
          color = DiajakTheme.colors.onDarkPrimary,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
private fun EditParticipantSheet(
  visible: Boolean,
  initialName: String,
  initialPhone: String,
  onDismiss: () -> Unit,
  onSave: (String, String) -> Unit,
) {
  var nameInput by remember(visible, initialName) { mutableStateOf(initialName) }
  var phoneInput by remember(visible, initialPhone) { mutableStateOf(initialPhone) }

  FlatModalBottomSheet(
    visible = visible,
    title = stringResource(R.string.review_edit_title),
    onDismiss = onDismiss,
    sheetTestTag = "review_edit_participant_sheet",
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(top = DiajakTheme.spacing.md),
      verticalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
    ) {
      FlatSheetTextField(
        label = stringResource(R.string.review_edit_name_label),
        value = nameInput,
        onValueChange = { nameInput = it },
        inputTestTag = "review_name_input",
      )
      FlatSheetTextField(
        label = stringResource(R.string.review_edit_phone_label),
        value = phoneInput,
        onValueChange = { phoneInput = it },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        inputTestTag = "review_phone_input",
      )
      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xs))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.sm),
      ) {
        Box(
          modifier = Modifier
            .weight(1f)
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = onDismiss,
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.surfaceSoft),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.review_edit_cancel),
            style = DiajakTheme.typography.changeButtonLabel,
            color = DiajakTheme.colors.textPrimary,
          )
        }
        Box(
          modifier = Modifier
            .weight(1f)
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = { onSave(nameInput, phoneInput) },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.review_edit_save),
            style = DiajakTheme.typography.changeButtonLabel,
            color = DiajakTheme.colors.onDarkPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun FlatSheetTextField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  inputTestTag: String,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
  var isFocused by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = label,
      style = DiajakTheme.typography.caption,
      color = DiajakTheme.colors.textPrimary,
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
        .clip(DiajakTheme.radius.buttonAndFieldShape)
        .background(DiajakTheme.colors.background)
        .border(
          width = DiajakTheme.sizes.hairline,
          color = if (isFocused) DiajakTheme.colors.darkPrimary else DiajakTheme.colors.border,
          shape = DiajakTheme.radius.buttonAndFieldShape,
        )
        .padding(horizontal = DiajakTheme.spacing.md),
      contentAlignment = Alignment.CenterStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        textStyle = DiajakTheme.typography.body.copy(color = DiajakTheme.colors.textPrimary),
        cursorBrush = SolidColor(DiajakTheme.colors.accent),
        modifier = Modifier
          .fillMaxWidth()
          .onFocusChanged { isFocused = it.isFocused }
          .testTag(inputTestTag),
      )
    }
  }
}
