package com.example.ui.creator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme
import java.util.Locale

private const val DefaultCenterLat = -6.20686
private const val DefaultCenterLng = 106.84546

@Composable
fun SelectLocationScreen(
  initialLocationName: String,
  initialLatitude: Double = DefaultCenterLat,
  initialLongitude: Double = DefaultCenterLng,
  onBackClick: () -> Unit,
  onSaveClick: (locationName: String, latitude: Double, longitude: Double) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val density = LocalDensity.current

  var locationName by remember(initialLocationName) { mutableStateOf(initialLocationName) }
  var latitude by remember(initialLatitude) { mutableDoubleStateOf(initialLatitude) }
  var longitude by remember(initialLongitude) { mutableDoubleStateOf(initialLongitude) }
  var panOffset by remember { mutableStateOf(Offset.Zero) }
  var bottomPanelHeightPx by remember { mutableIntStateOf(0) }

  val latFormatted = remember(latitude) { String.format(Locale.US, "%.5f", latitude) }
  val lngFormatted = remember(longitude) { String.format(Locale.US, "%.5f", longitude) }

  val placeholderColor = if (DiajakTheme.colors.isLight) Color(0xFF9A9A9A) else DiajakTheme.colors.textSecondary
  val fieldShape = RoundedCornerShape(DiajakTheme.radius.buttonAndField)
  val sheetShape = RoundedCornerShape(
    topStart = DiajakTheme.radius.bottomSheetTop,
    topEnd = DiajakTheme.radius.bottomSheetTop,
  )

  val bottomPanelHeightDp = with(density) { bottomPanelHeightPx.toDp() }

  BackHandler {
    focusManager.clearFocus()
    keyboardController?.hide()
    onBackClick()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(if (DiajakTheme.colors.isLight) Color(0xFFFAF9F6) else Color(0xFF1A1A1D)),
  ) {
    // 1. Interactive Minimalist Grid Map Canvas (Full Screen)
    InteractiveLocationGridMap(
      panOffset = panOffset,
      onDrag = { dragAmount ->
        panOffset += dragAmount
        latitude = (latitude + dragAmount.y * 0.00003).coerceIn(-85.0, 85.0)
        longitude = (longitude - dragAmount.x * 0.00003).coerceIn(-180.0, 180.0)
      },
      onTapMap = {
        focusManager.clearFocus()
        keyboardController?.hide()
      },
      modifier = Modifier
        .fillMaxSize()
        .testTag("select_location_map_canvas"),
    )

    // 2. Classic Red Map Pin centered in visible viewport between header & bottom panel
    Box(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .padding(top = 72.dp, bottom = bottomPanelHeightDp),
      contentAlignment = Alignment.Center,
    ) {
      ClassicRedMapPin(
        modifier = Modifier.testTag("select_location_center_pin"),
      )
    }

    // 3. Floating Header above Map
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
        .statusBarsPadding(),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(
            top = DiajakTheme.spacing.screenTop,
            bottom = DiajakTheme.spacing.headerToFirst,
          )
          .height(DiajakTheme.sizes.headerHeight),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val floatingGlassBg = if (DiajakTheme.colors.isLight) Color(0xEBFFFFFF) else Color(0xEB1C1C1E)
        val floatingGlassBorder = Color(0x1A000000)

        CircleIconButton(
          contentDescription = stringResource(R.string.cd_back),
          onClick = {
            focusManager.clearFocus()
            keyboardController?.hide()
            onBackClick()
          },
          backgroundColor = floatingGlassBg,
          borderWidth = DiajakTheme.sizes.hairline,
          borderColor = floatingGlassBorder,
          shadowElevation = 0.dp,
          modifier = Modifier.testTag("select_location_back_button"),
        ) {
          BackChevronIcon(
            tint = DiajakTheme.colors.textPrimary,
            size = 20.dp,
          )
        }

        Spacer(modifier = Modifier.width(DiajakTheme.spacing.sm))

        Text(
          text = stringResource(R.string.select_location_title),
          style = DiajakTheme.typography.pageTitleHeader,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(DiajakTheme.spacing.xs))

        Box(
          modifier = Modifier
            .height(40.dp)
            .softClickable(
              role = Role.Button,
              onClick = {
                latitude = DefaultCenterLat
                longitude = DefaultCenterLng
                panOffset = Offset.Zero
              },
            )
            .clip(fieldShape)
            .background(floatingGlassBg)
            .border(width = DiajakTheme.sizes.hairline, color = floatingGlassBorder, shape = fieldShape)
            .padding(horizontal = 16.dp)
            .testTag("select_location_near_me_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.select_location_near_me),
            style = DiajakTheme.typography.changeButtonLabel.copy(fontSize = 14.sp),
            color = DiajakTheme.colors.textPrimary,
            maxLines = 1,
          )
        }
      }
    }

    // 4. Flat White Bottom Panel Anchored at Screen Bottom
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .onSizeChanged { bottomPanelHeightPx = it.height }
        .clip(sheetShape)
        .background(DiajakTheme.colors.background)
        .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = sheetShape),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = DiajakTheme.sizes.maxContentWidth)
          .fillMaxWidth()
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal, vertical = 20.dp),
      ) {
        Text(
          text = stringResource(
            R.string.select_location_coord_hint,
            latFormatted,
            lngFormatted,
          ),
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
          ),
          color = DiajakTheme.colors.textSecondary,
          modifier = Modifier.testTag("select_location_coord_label"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(fieldShape)
            .background(DiajakTheme.colors.background)
            .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = fieldShape)
            .padding(horizontal = 16.dp),
          contentAlignment = Alignment.CenterStart,
        ) {
          BasicTextField(
            value = locationName,
            onValueChange = { locationName = it },
            singleLine = true,
            textStyle = DiajakTheme.typography.body,
            cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("select_location_name_input"),
            decorationBox = { innerTextField ->
              Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart,
              ) {
                if (locationName.isEmpty()) {
                  Text(
                    text = stringResource(R.string.select_location_name_placeholder),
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

        Spacer(modifier = Modifier.height(16.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                val result = locationName.trim().ifEmpty { "$latFormatted, $lngFormatted" }
                onSaveClick(result, latitude, longitude)
              },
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
            .testTag("select_location_save_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.action_save),
            style = DiajakTheme.typography.primaryButtonLabel,
            color = DiajakTheme.colors.onAccent,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun InteractiveLocationGridMap(
  panOffset: Offset,
  onDrag: (Offset) -> Unit,
  onTapMap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgColor = if (DiajakTheme.colors.isLight) Color(0xFFFAF9F6) else Color(0xFF1A1A1D)
  val gridColor = if (DiajakTheme.colors.isLight) Color(0xFFEEEEEC) else Color(0xFF2B2B30)

  Canvas(
    modifier = modifier
      .pointerInput(Unit) {
        detectDragGestures(
          onDragStart = { onTapMap() },
          onDrag = { change, dragAmount ->
            change.consume()
            onDrag(dragAmount)
          },
        )
      },
  ) {
    drawRect(color = bgColor)

    val step = 56.dp.toPx()
    val lineStroke = 1.dp.toPx()
    val offsetX = ((panOffset.x % step) + step) % step
    val offsetY = ((panOffset.y % step) + step) % step

    var x = offsetX
    while (x <= size.width) {
      drawLine(
        color = gridColor,
        start = Offset(x, 0f),
        end = Offset(x, size.height),
        strokeWidth = lineStroke,
      )
      x += step
    }

    var y = offsetY
    while (y <= size.height) {
      drawLine(
        color = gridColor,
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = lineStroke,
      )
      y += step
    }
  }
}

@Composable
private fun ClassicRedMapPin(
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(width = 32.dp, height = 40.dp)) {
    val w = size.width
    val h = size.height
    val centerX = w / 2f
    val headRadius = 9.dp.toPx()
    val headCenterY = headRadius + 2.dp.toPx()
    val tipY = h - 4.dp.toPx()

    // Soft ground shadow
    drawOval(
      color = Color(0x28000000),
      topLeft = Offset(centerX - 6.dp.toPx(), tipY - 2.dp.toPx()),
      size = Size(12.dp.toPx(), 4.dp.toPx()),
    )

    // Metallic pin needle
    drawLine(
      color = Color(0xFF70757A),
      start = Offset(centerX, headCenterY + headRadius * 0.7f),
      end = Offset(centerX, tipY),
      strokeWidth = 2.4.dp.toPx(),
      cap = StrokeCap.Round,
    )

    // Red sphere head with subtle 3D radial shading
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFFFF6B7A),
          Color(0xFFE11D2E),
          Color(0xFFAC1220),
        ),
        center = Offset(centerX - headRadius * 0.3f, headCenterY - headRadius * 0.3f),
        radius = headRadius * 1.35f,
      ),
      radius = headRadius,
      center = Offset(centerX, headCenterY),
    )

    // Subtle specular highlight dot
    drawCircle(
      color = Color(0x88FFFFFF),
      radius = headRadius * 0.24f,
      center = Offset(centerX - headRadius * 0.32f, headCenterY - headRadius * 0.32f),
    )
  }
}
