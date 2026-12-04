package com.example.ui.creator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme

private val DefaultCategoryOptions: List<String> = listOf(
  "Kebugaran",
  "Lari",
  "Olahraga",
  "E-sport",
  "Hiking",
  "Kreatif",
  "Kuliner",
  "Alam",
  "Amal",
  "Bahasa",
  "Budaya",
  "Film",
  "Fotografi",
  "Musik",
  "Bisnis",
  "Diskusi",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectCategoryScreen(
  initialSelectedCategories: List<String>,
  onBackClick: () -> Unit,
  onSaveClick: (List<String>) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedSet by remember(initialSelectedCategories) {
    mutableStateOf(initialSelectedCategories.toSet())
  }

  val allOptions = remember(initialSelectedCategories) {
    val extras = initialSelectedCategories.filter { item ->
      DefaultCategoryOptions.none { it.equals(item, ignoreCase = true) }
    }
    DefaultCategoryOptions + extras
  }

  BackHandler(onBack = onBackClick)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      AppPageHeader(
        title = stringResource(R.string.select_category_title),
        centerTitle = false,
        modifier = Modifier.statusBarsPadding(),
        leadingContent = {
          CircleIconButton(
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBackClick,
            modifier = Modifier.testTag("select_category_back_button"),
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
      CreatorPickerSaveBottomBar(
        onSaveClick = {
          val ordered = allOptions.filter { option ->
            selectedSet.any { it.equals(option, ignoreCase = true) }
          }
          onSaveClick(ordered)
        },
        testTag = "select_category_save_button",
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
          .padding(bottom = DiajakTheme.spacing.screenBottom)
          .testTag("select_category_content"),
      ) {
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          allOptions.forEach { category ->
            val isSelected = selectedSet.any { it.equals(category, ignoreCase = true) }
            CreatorSelectableChip(
              label = category,
              selected = isSelected,
              onClick = {
                selectedSet = if (isSelected) {
                  selectedSet.filterNot { it.equals(category, ignoreCase = true) }.toSet()
                } else {
                  selectedSet + category
                }
              },
              testTag = "select_category_chip_${category.lowercase().replace(" ", "_")}",
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = stringResource(R.string.select_category_hint),
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
          ),
          color = DiajakTheme.colors.textSecondary,
        )
      }
    }
  }
}

@Composable
internal fun CreatorSelectableChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(DiajakTheme.sizes.chipHeight)
      .softClickable(
        role = Role.Checkbox,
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
internal fun CreatorPickerSaveBottomBar(
  onSaveClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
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
            onClick = onSaveClick,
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
          .testTag(testTag),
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
