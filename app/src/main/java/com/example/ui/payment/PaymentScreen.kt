package com.example.ui.payment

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
fun PaymentScreen(
  eventId: String,
  participantName: String,
  participantPhone: String,
  quantity: Int,
  selectedMethodId: String,
  onCloseClick: () -> Unit,
  onBackClick: () -> Unit = onCloseClick,
  onEditOrderClick: () -> Unit,
  onEditPaymentMethodClick: () -> Unit,
  onConfirmPayment: () -> Unit = onCloseClick,
  modifier: Modifier = Modifier,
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
  val paymentMethod = remember(selectedMethodId) {
    PaymentMethodOptions.items.firstOrNull { it.id == selectedMethodId }
      ?: PaymentMethodOptions.items.first()
  }

  val totalAmount = event.priceAmount * quantity
  val totalPriceLabel = remember(totalAmount) {
    if (totalAmount == 0) {
      "Gratis"
    } else {
      val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
      "Rp ${formatter.format(totalAmount)}"
    }
  }

  var showSuccessDialog by remember { mutableStateOf(false) }

  BackHandler(onBack = onBackClick)

  Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = DiajakTheme.colors.background,
      contentWindowInsets = WindowInsets(0),
      topBar = {
        AppPageHeader(
          title = stringResource(R.string.payment_title),
          modifier = Modifier.statusBarsPadding(),
          trailingContent = {
            CircleIconButton(
              contentDescription = stringResource(R.string.cd_close_payment),
              onClick = onCloseClick,
              backgroundColor = DiajakTheme.colors.surfaceSoft,
              modifier = Modifier.testTag("payment_close_button"),
            ) {
              CloseXIcon(
                tint = DiajakTheme.colors.textPrimary,
                size = DiajakTheme.sizes.searchAndChipIconSize,
              )
            }
          },
        )
      },
      bottomBar = {
        PaymentBottomActionBar(
          onOkClick = onConfirmPayment,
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
            .testTag("payment_scroll_content"),
        ) {
          // Card 1: Order Summary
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
              .testTag("payment_summary_card"),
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
            PaymentEditableInfoRow(
              label = stringResource(R.string.review_name_label),
              value = "$participantName · $participantPhone",
              onChangeClick = onEditOrderClick,
              testTag = "payment_change_name_button",
              modifier = Modifier.padding(vertical = 12.dp),
            )

            HorizontalDivider(thickness = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border)

            // Section 4: Quantity + Change button
            PaymentEditableInfoRow(
              label = stringResource(R.string.review_quantity_label),
              value = "$quantity orang",
              onChangeClick = onEditOrderClick,
              testTag = "payment_change_quantity_button",
              modifier = Modifier.padding(vertical = 12.dp),
            )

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
                modifier = Modifier.testTag("payment_total_price_text"),
              )
            }
          }

          Spacer(modifier = Modifier.height(DiajakTheme.spacing.md))

          // Card 2: Payment Method Card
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
              .testTag("payment_method_summary_card"),
          ) {
            PaymentEditableInfoRow(
              label = stringResource(R.string.payment_method_label),
              value = paymentMethod.title,
              onChangeClick = onEditPaymentMethodClick,
              testTag = "payment_change_method_button",
            )
          }

          Spacer(modifier = Modifier.height(DiajakTheme.spacing.screenBottom))
        }
      }
    }

    FlatModalBottomSheet(
      visible = showSuccessDialog,
      title = "Pembayaran berhasil",
      onDismiss = { showSuccessDialog = false },
      sheetTestTag = "payment_success_sheet",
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
          text = "$participantName · $quantity orang · $totalPriceLabel (${paymentMethod.title})",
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
              onClick = {
                showSuccessDialog = false
                onConfirmPayment()
              },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.accent),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Selesai",
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onAccent,
          )
        }
      }
    }
  }
}

@Composable
private fun PaymentEditableInfoRow(
  label: String,
  value: String,
  onChangeClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .padding(end = DiajakTheme.spacing.sm),
    ) {
      Text(
        text = label,
        style = DiajakTheme.typography.eventTitleSmall.copy(lineHeight = 20.sp),
      )
      Spacer(modifier = Modifier.height(DiajakTheme.spacing.xxs))
      Text(
        text = value,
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
          onClick = onChangeClick,
        )
        .clip(DiajakTheme.radius.buttonAndFieldShape)
        .background(DiajakTheme.colors.surfaceSoft)
        .padding(horizontal = 18.dp)
        .testTag(testTag),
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
}

@Composable
private fun PaymentBottomActionBar(
  onOkClick: () -> Unit,
) {
  val buttonGradient = Brush.horizontalGradient(
    colors = listOf(
      DiajakTheme.colors.progressGradientStart,
      DiajakTheme.colors.progressGradientMid,
      DiajakTheme.colors.progressGradientEnd,
    ),
  )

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
            onClick = onOkClick,
          )
          .clip(DiajakTheme.radius.buttonAndFieldShape)
          .background(buttonGradient)
          .testTag("payment_ok_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.payment_ok_button),
          style = DiajakTheme.typography.primaryButtonLabel,
          color = DiajakTheme.colors.onAccent,
          maxLines = 1,
        )
      }
    }
  }
}
