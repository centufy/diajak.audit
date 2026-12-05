package com.example.ui.theme

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

val FigtreeFontFamily: FontFamily = FontFamily(
  Font(resId = R.font.figtree_regular, weight = FontWeight.Normal),
  Font(resId = R.font.figtree_medium, weight = FontWeight.Medium),
  Font(resId = R.font.figtree_semibold, weight = FontWeight.SemiBold),
  Font(resId = R.font.figtree_bold, weight = FontWeight.Bold),
  Font(resId = R.font.figtree_extrabold, weight = FontWeight.ExtraBold),
)

@Immutable
data class DiajakColors(
  val accent: Color,
  val darkPrimary: Color,
  val onDarkPrimary: Color,
  val background: Color,
  val surfaceSoft: Color,
  val border: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val successGreen: Color,
  val onAccent: Color,
  val onMedia: Color,
  val progressGradientStart: Color,
  val progressGradientMid: Color,
  val progressGradientEnd: Color,
  val infoBlue: Color,
  val scrim: Color,
  val shadow: Color,
  val tagHoleRing: Color,
  val isLight: Boolean,
)

val LightDiajakColors = DiajakColors(
  accent = Color(0xFFE61E4D),
  darkPrimary = Color(0xFF222222),
  onDarkPrimary = Color(0xFFFFFFFF),
  background = Color(0xFFFCFCFC),
  surfaceSoft = Color(0xFFF3F3F3),
  border = Color(0xFFE8E8E8),
  textPrimary = Color(0xFF222222),
  textSecondary = Color(0xFF6A6A6A),
  successGreen = Color(0xFF0B7A4B),
  onAccent = Color(0xFFFFFFFF),
  onMedia = Color(0xFFFFFFFF),
  progressGradientStart = Color(0xFFC91D5C),
  progressGradientMid = Color(0xFFE61E4D),
  progressGradientEnd = Color(0xFFE0114A),
  infoBlue = Color(0xFF2563EB),
  scrim = Color(0x73000000),
  shadow = Color(0x1F000000),
  tagHoleRing = Color(0xFFCFD3D8),
  isLight = true,
)

val DarkDiajakColors = DiajakColors(
  accent = Color(0xFFE61E4D),
  darkPrimary = Color(0xFFF2F2F2),
  onDarkPrimary = Color(0xFF121212),
  background = Color(0xFF121212),
  surfaceSoft = Color(0xFF222222),
  border = Color(0xFF2E2E2E),
  textPrimary = Color(0xFFF2F2F2),
  textSecondary = Color(0xFFA3A3A3),
  successGreen = Color(0xFF4CC38A),
  onAccent = Color(0xFFFFFFFF),
  onMedia = Color(0xFFFFFFFF),
  progressGradientStart = Color(0xFFC91D5C),
  progressGradientMid = Color(0xFFE61E4D),
  progressGradientEnd = Color(0xFFE0114A),
  infoBlue = Color(0xFF2563EB),
  scrim = Color(0x73000000),
  shadow = Color(0x1F000000),
  tagHoleRing = Color(0xFFCFD3D8),
  isLight = false,
)

@Immutable
data class DiajakTypography(
  val pageTitleHeader: TextStyle,
  val pageTitle: TextStyle,
  val sectionTitle: TextStyle,
  val profileNameSuccessTitle: TextStyle,
  val eventTitle: TextStyle,
  val eventTitleSmall: TextStyle,
  val price: TextStyle,
  val priceSmall: TextStyle,
  val overlineLabel: TextStyle,
  val body: TextStyle,
  val caption: TextStyle,
  val tagValue: TextStyle,
  val primaryButtonLabel: TextStyle,
  val changeButtonLabel: TextStyle,
  val chipLabel: TextStyle,
  val bottomNavLabel: TextStyle,
  val statusGreenLabel: TextStyle,
  val photoBadge: TextStyle,
  val stackedAvatarCount: TextStyle,
  val barcodeNumber: TextStyle,
)

@Suppress("DEPRECATION")
private val DiajakPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)

private val DiajakLineHeightStyle = LineHeightStyle(
  alignment = LineHeightStyle.Alignment.Center,
  trim = LineHeightStyle.Trim.None,
)

fun createDiajakTypography(colors: DiajakColors): DiajakTypography =
  DiajakTypography(
    pageTitleHeader = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 24.sp,
      letterSpacing = (-0.4).sp,
      lineHeight = 40.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    pageTitle = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 24.sp,
      letterSpacing = (-0.4).sp,
      lineHeight = 30.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    sectionTitle = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 20.sp,
      letterSpacing = 0.sp,
      lineHeight = 25.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    profileNameSuccessTitle = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 20.sp,
      letterSpacing = (-0.4).sp,
      lineHeight = 25.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    eventTitle = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 17.sp,
      letterSpacing = 0.sp,
      lineHeight = 21.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    eventTitleSmall = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      letterSpacing = 0.sp,
      lineHeight = 19.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    price = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 17.sp,
      letterSpacing = 0.sp,
      lineHeight = 23.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    priceSmall = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 15.sp,
      letterSpacing = 0.sp,
      lineHeight = 20.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    overlineLabel = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      letterSpacing = 1.sp,
      lineHeight = 16.sp,
      color = colors.textSecondary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    body = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 15.sp,
      letterSpacing = (-0.1).sp,
      lineHeight = 20.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    caption = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 13.sp,
      letterSpacing = 0.sp,
      lineHeight = 16.sp,
      color = colors.textSecondary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    tagValue = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      letterSpacing = 0.sp,
      lineHeight = 20.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    primaryButtonLabel = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 17.sp,
      letterSpacing = 0.sp,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    changeButtonLabel = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      letterSpacing = 0.sp,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    chipLabel = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 15.sp,
      letterSpacing = 0.sp,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    bottomNavLabel = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      letterSpacing = 0.sp,
      lineHeight = 18.sp,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    statusGreenLabel = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      letterSpacing = 0.sp,
      color = colors.successGreen,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    photoBadge = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      letterSpacing = 0.sp,
      lineHeight = 14.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    stackedAvatarCount = TextStyle(
      fontFamily = FigtreeFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 11.sp,
      letterSpacing = (-0.3).sp,
      color = Color(0xFFFFFFFF),
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
    barcodeNumber = TextStyle(
      fontFamily = FontFamily.Monospace,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      letterSpacing = 1.sp,
      lineHeight = 14.sp,
      color = colors.textPrimary,
      platformStyle = DiajakPlatformTextStyle,
      lineHeightStyle = DiajakLineHeightStyle,
    ),
  )

@Immutable
data class DiajakRadius(
  val homeCardMedia: Dp = 16.dp,
  val largeCard: Dp = 24.dp,
  val bottomSheetTop: Dp = 24.dp,
  val pill: Shape = CircleShape,
  val buttonAndField: Dp = 16.dp,
  val badgeAndTile: Dp = 12.dp,
  val homeCardMediaShape: Shape = RoundedCornerShape(16.dp),
  val largeCardShape: Shape = RoundedCornerShape(24.dp),
  val bottomSheetShape: Shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
  val buttonAndFieldShape: Shape = RoundedCornerShape(16.dp),
  val badgeAndTileShape: Shape = RoundedCornerShape(12.dp),
)

@Immutable
data class DiajakSizes(
  val primaryButtonHeight: Dp = 56.dp,
  val bottomActionBarHeight: Dp = 80.dp,
  val searchBarHeight: Dp = 48.dp,
  val chipHeight: Dp = 40.dp,
  val circleButtonSize: Dp = 40.dp,
  val bottomNavHeight: Dp = 62.dp,
  val bottomNavIconSize: Dp = 24.dp,
  val bottomNavStrokeInactive: Dp = 1.8.dp,
  val bottomNavStrokeActive: Dp = 2.2.dp,
  val searchAndChipIconSize: Dp = 20.dp,
  val headerHeight: Dp = 40.dp,
  val detailHeroHeight: Dp = 336.dp,
  val avatarSmall: Dp = 24.dp,
  val avatarMedium: Dp = 40.dp,
  val avatarLarge: Dp = 96.dp,
  val favoriteHeartSize: Dp = 24.dp,
  val favoriteHeartInset: Dp = 16.dp,
  val maxContentWidth: Dp = 430.dp,
  val tagHoleDiameter: Dp = 16.dp,
  val tagHoleTopOffset: Dp = 24.dp,
  val tagRingDiameter: Dp = 22.dp,
  val tagRingBorder: Dp = 3.dp,
  val tagSideNotch: Dp = 24.dp,
  val hairline: Dp = 0.75.dp,
)

/**
 * Canonical Diajak spacing contract across all screens:
 * - Header top below status bar: `screenTop` (16.dp)
 * - Header row height: `DiajakTheme.sizes.headerHeight` (40.dp)
 * - Header bottom to first content element: `headerToFirst` (16.dp) -> total 72.dp below status bar
 *   (When a header uses `bottomPadding = 12.dp` to preserve top border/shadow clearance on chips,
 *   the first content element MUST add `top = 4.dp` so `12.dp + 4.dp = 16.dp`.)
 * - Horizontal screen margin: `screenHorizontal` (20.dp)
 * - Filter/chip row to first card/list content: `chipRowToList` (20.dp)
 */
@Immutable
data class DiajakSpacing(
  val xxs: Dp = 4.dp,
  val xs: Dp = 8.dp,
  val sm: Dp = 12.dp,
  val md: Dp = 16.dp,
  val lg: Dp = 20.dp,
  val xl: Dp = 24.dp,
  val screenHorizontal: Dp = 20.dp,
  val screenTop: Dp = 16.dp,
  val screenBottom: Dp = 24.dp,
  val headerToFirst: Dp = 16.dp,
  val headerFirstElementOffsetFromStatusBar: Dp = 72.dp,
  val chipRowToList: Dp = 20.dp,
  val firstToSecond: Dp = 20.dp,
  val betweenLargeCards: Dp = 20.dp,
  val betweenSmallItems: Dp = 16.dp,
  val betweenChips: Dp = 8.dp,
  val cardTextHorizontalInset: Dp = 4.dp,
  val cardTextTopGap: Dp = 12.dp,
  val avatarOverlap: Dp = 8.dp,
  val avatarRingWidth: Dp = 2.dp,
)

val LocalDiajakColors = staticCompositionLocalOf { LightDiajakColors }
val LocalDiajakTypography = staticCompositionLocalOf { createDiajakTypography(LightDiajakColors) }
val LocalDiajakRadius = staticCompositionLocalOf { DiajakRadius() }
val LocalDiajakSizes = staticCompositionLocalOf { DiajakSizes() }
val LocalDiajakSpacing = staticCompositionLocalOf { DiajakSpacing() }

object DiajakTheme {
  val colors: DiajakColors
    @Composable @ReadOnlyComposable get() = LocalDiajakColors.current

  val typography: DiajakTypography
    @Composable @ReadOnlyComposable get() = LocalDiajakTypography.current

  val radius: DiajakRadius
    @Composable @ReadOnlyComposable get() = LocalDiajakRadius.current

  val sizes: DiajakSizes
    @Composable @ReadOnlyComposable get() = LocalDiajakSizes.current

  val spacing: DiajakSpacing
    @Composable @ReadOnlyComposable get() = LocalDiajakSpacing.current
}

private object NoIndication : IndicationNodeFactory {
  override fun create(interactionSource: InteractionSource): DelegatableNode =
    object : Modifier.Node(), DrawModifierNode {
      override fun ContentDrawScope.draw() {
        drawContent()
      }
    }

  override fun hashCode(): Int = -1
  override fun equals(other: Any?): Boolean = other === this
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTheme(
  darkTheme: Boolean = false,
  @Suppress("UNUSED_PARAMETER")
  dynamicColor: Boolean = false, // Permanently disabled so Android 12+ wallpaper tints never pollute pure white/dark surfaces
  content: @Composable () -> Unit,
) {
  val colors = if (darkTheme) DarkDiajakColors else LightDiajakColors
  val diajakTypography = createDiajakTypography(colors)
  val radius = DiajakRadius()
  val sizes = DiajakSizes()
  val spacing = DiajakSpacing()

  val materialColorScheme =
    if (darkTheme) {
      darkColorScheme(
        primary = colors.accent,
        onPrimary = colors.onAccent,
        secondary = colors.darkPrimary,
        onSecondary = colors.onDarkPrimary,
        background = Color(0xFF121212),
        onBackground = colors.textPrimary,
        surface = Color(0xFF121212),
        onSurface = colors.textPrimary,
        surfaceDim = Color(0xFF121212),
        surfaceBright = Color(0xFF121212),
        surfaceContainerLowest = Color(0xFF121212),
        surfaceContainerLow = Color(0xFF121212),
        surfaceContainer = Color(0xFF121212),
        surfaceContainerHigh = Color(0xFF121212),
        surfaceContainerHighest = Color(0xFF121212),
        surfaceVariant = colors.surfaceSoft,
        onSurfaceVariant = colors.textSecondary,
        surfaceTint = Color.Transparent,
        outline = colors.border,
      )
    } else {
      lightColorScheme(
        primary = colors.accent,
        onPrimary = colors.onAccent,
        secondary = colors.darkPrimary,
        onSecondary = colors.onDarkPrimary,
        background = colors.background,
        onBackground = colors.textPrimary,
        surface = colors.background,
        onSurface = colors.textPrimary,
        surfaceDim = colors.background,
        surfaceBright = colors.background,
        surfaceContainerLowest = colors.background,
        surfaceContainerLow = colors.background,
        surfaceContainer = colors.background,
        surfaceContainerHigh = colors.background,
        surfaceContainerHighest = colors.background,
        surfaceVariant = colors.surfaceSoft,
        onSurfaceVariant = colors.textSecondary,
        surfaceTint = Color.Transparent,
        outline = colors.border,
      )
    }

  val materialTypography =
    Typography(
      displayLarge = diajakTypography.pageTitleHeader,
      displayMedium = diajakTypography.pageTitle,
      displaySmall = diajakTypography.pageTitle,
      headlineLarge = diajakTypography.pageTitleHeader,
      headlineMedium = diajakTypography.pageTitleHeader,
      headlineSmall = diajakTypography.pageTitle,
      titleLarge = diajakTypography.sectionTitle,
      titleMedium = diajakTypography.eventTitle,
      titleSmall = diajakTypography.eventTitleSmall,
      bodyLarge = diajakTypography.body,
      bodyMedium = diajakTypography.body,
      bodySmall = diajakTypography.caption,
      labelLarge = diajakTypography.primaryButtonLabel,
      labelMedium = diajakTypography.chipLabel,
      labelSmall = diajakTypography.bottomNavLabel,
    )

  CompositionLocalProvider(
    LocalDiajakColors provides colors,
    LocalDiajakTypography provides diajakTypography,
    LocalDiajakRadius provides radius,
    LocalDiajakSizes provides sizes,
    LocalDiajakSpacing provides spacing,
    LocalRippleConfiguration provides null,
    LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
  ) {
    MaterialTheme(
      colorScheme = materialColorScheme,
      typography = materialTypography,
    ) {
      CompositionLocalProvider(LocalIndication provides NoIndication) {
        content()
      }
    }
  }
}
