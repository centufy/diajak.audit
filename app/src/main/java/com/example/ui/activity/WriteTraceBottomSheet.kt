package com.example.ui.activity

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.detail.RatingStarIcon
import com.example.ui.map.CloseXIcon
import com.example.ui.theme.DiajakTheme

@Immutable
data class TraceReview(
  val rating: Int,
  val comment: String,
)

@Composable
fun WriteTraceBottomSheetContent(
  eventTitle: String,
  initialReview: TraceReview? = null,
  onDismiss: () -> Unit,
  onSaveTrace: (rating: Int, comment: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedRating by remember(eventTitle, initialReview) {
    mutableIntStateOf(initialReview?.rating ?: 5)
  }
  var traceText by remember(eventTitle, initialReview) {
    mutableStateOf(initialReview?.comment ?: "")
  }
  var showValidationError by remember(eventTitle) { mutableStateOf(false) }

  val accentGradient = Brush.horizontalGradient(
    colors = listOf(
      DiajakTheme.colors.progressGradientStart,
      DiajakTheme.colors.progressGradientMid,
      DiajakTheme.colors.progressGradientEnd,
    ),
  )

  BackHandler(onBack = onDismiss)

  Column(
    modifier = modifier
      .widthIn(max = DiajakTheme.sizes.maxContentWidth)
      .fillMaxWidth()
      .clip(DiajakTheme.radius.bottomSheetShape)
      .background(DiajakTheme.colors.background)
      .navigationBarsPadding()
      .imePadding()
      .pointerInput(Unit) { detectTapGestures { /* consume taps inside sheet */ } }
      .padding(bottom = DiajakTheme.spacing.screenBottom)
      .testTag("write_trace_bottom_sheet"),
  ) {
    // Sheet Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(top = DiajakTheme.spacing.lg, bottom = DiajakTheme.spacing.md),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.write_trace_title),
        style = DiajakTheme.typography.sectionTitle,
      )

      CircleIconButton(
        contentDescription = stringResource(R.string.cd_close_write_trace),
        onClick = onDismiss,
        backgroundColor = DiajakTheme.colors.surfaceSoft,
        modifier = Modifier.testTag("write_trace_close_button"),
      ) {
        CloseXIcon(
          tint = DiajakTheme.colors.textPrimary,
          size = DiajakTheme.sizes.searchAndChipIconSize,
        )
      }
    }

    HorizontalDivider(
      thickness = DiajakTheme.sizes.hairline,
      color = DiajakTheme.colors.border,
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
        .padding(top = DiajakTheme.spacing.md),
    ) {

    // Selected Event Title
    Text(
      text = eventTitle,
      style = DiajakTheme.typography.body,
      color = DiajakTheme.colors.textPrimary,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )

    Spacer(modifier = Modifier.height(DiajakTheme.spacing.md))

    // Interactive 5-Star Rating Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(DiajakTheme.spacing.xs, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      for (star in 1..5) {
        val isFilled = star <= selectedRating
        val starDesc = stringResource(R.string.cd_star_rating, star)

        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .semantics {
              contentDescription = starDesc
              selected = isFilled
            }
            .softClickable(
              role = Role.RadioButton,
              onClick = { selectedRating = star },
            )
            .testTag("write_trace_star_$star"),
          contentAlignment = Alignment.Center,
        ) {
          RatingStarIcon(
            tint = if (isFilled) DiajakTheme.colors.accent else DiajakTheme.colors.border,
            size = 40.dp,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(DiajakTheme.spacing.md))

    // Multiline Trace Input Field
    val borderColor = if (showValidationError) {
      DiajakTheme.colors.accent
    } else {
      DiajakTheme.colors.border
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 120.dp)
        .clip(DiajakTheme.radius.buttonAndFieldShape)
        .background(DiajakTheme.colors.background)
        .border(DiajakTheme.sizes.hairline, borderColor, DiajakTheme.radius.buttonAndFieldShape)
        .padding(14.dp)
        .testTag("write_trace_input_box"),
    ) {
      BasicTextField(
        value = traceText,
        onValueChange = { updated ->
          traceText = updated
          if (showValidationError && updated.isNotBlank()) {
            showValidationError = false
          }
        },
        textStyle = DiajakTheme.typography.body,
        cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 92.dp)
          .testTag("write_trace_text_field"),
        decorationBox = { innerTextField ->
          Box(modifier = Modifier.fillMaxWidth()) {
            if (traceText.isEmpty()) {
              Text(
                text = stringResource(R.string.write_trace_placeholder),
                style = DiajakTheme.typography.body,
                color = DiajakTheme.colors.textSecondary,
              )
            }
            innerTextField()
          }
        },
      )
    }

    if (showValidationError) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.write_trace_error_empty),
        style = DiajakTheme.typography.bottomNavLabel,
        color = DiajakTheme.colors.accent,
        modifier = Modifier.testTag("write_trace_error_text"),
      )
    }

    Spacer(modifier = Modifier.height(DiajakTheme.spacing.lg))

    // Save Button: "Simpan Jejak"
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(DiajakTheme.sizes.primaryButtonHeight)
        .softClickable(
          role = Role.Button,
          onClick = {
            val trimmed = traceText.trim()
            if (trimmed.isEmpty()) {
              showValidationError = true
            } else {
              onSaveTrace(selectedRating, trimmed)
            }
          },
        )
        .clip(DiajakTheme.radius.buttonAndFieldShape)
        .background(accentGradient)
        .testTag("write_trace_save_button"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = stringResource(R.string.write_trace_save_button),
        style = DiajakTheme.typography.primaryButtonLabel,
        color = DiajakTheme.colors.onAccent,
        maxLines = 1,
      )
    }
    }
  }
}
