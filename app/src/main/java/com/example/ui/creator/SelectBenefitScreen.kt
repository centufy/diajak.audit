package com.example.ui.creator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme

private val DefaultBenefitOptions: List<String> = listOf(
  "Air mineral gratis",
  "Snack / minuman",
  "E-sertifikat",
  "Peralatan disediakan",
  "Dokumentasi foto",
  "Merchandise",
  "Pemandu",
  "Transportasi PP",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectBenefitScreen(
  initialSelectedBenefits: List<String>,
  onBackClick: () -> Unit,
  onSaveClick: (List<String>) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current

  var customBenefits by remember(initialSelectedBenefits) {
    mutableStateOf(
      initialSelectedBenefits.filter { item ->
        DefaultBenefitOptions.none { it.equals(item, ignoreCase = true) }
      },
    )
  }
  var selectedSet by remember(initialSelectedBenefits) {
    mutableStateOf(initialSelectedBenefits.toSet())
  }
  var customInput by remember { mutableStateOf("") }

  val allOptions = remember(customBenefits) {
    DefaultBenefitOptions + customBenefits
  }

  val addCustomBenefit: () -> Unit = {
    val trimmed = customInput.trim()
    if (trimmed.isNotEmpty()) {
      val existingMatch = allOptions.firstOrNull { it.equals(trimmed, ignoreCase = true) }
      if (existingMatch != null) {
        if (selectedSet.none { it.equals(existingMatch, ignoreCase = true) }) {
          selectedSet = selectedSet + existingMatch
        }
      } else {
        customBenefits = customBenefits + trimmed
        selectedSet = selectedSet + trimmed
      }
      customInput = ""
    }
  }

  val placeholderColor = if (DiajakTheme.colors.isLight) Color(0xFF9A9A9A) else DiajakTheme.colors.textSecondary
  val fieldShape = RoundedCornerShape(DiajakTheme.radius.buttonAndField)

  BackHandler(onBack = onBackClick)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      AppPageHeader(
        title = stringResource(R.string.select_benefit_title),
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
            modifier = Modifier.testTag("select_benefit_back_button"),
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
          focusManager.clearFocus()
          keyboardController?.hide()
          val ordered = allOptions.filter { option ->
            selectedSet.any { it.equals(option, ignoreCase = true) }
          }
          onSaveClick(ordered)
        },
        testTag = "select_benefit_save_button",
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
          .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
          .padding(bottom = DiajakTheme.spacing.screenBottom)
          .testTag("select_benefit_content"),
      ) {
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          allOptions.forEach { benefit ->
            val isSelected = selectedSet.any { it.equals(benefit, ignoreCase = true) }
            CreatorSelectableChip(
              label = benefit,
              selected = isSelected,
              onClick = {
                selectedSet = if (isSelected) {
                  selectedSet.filterNot { it.equals(benefit, ignoreCase = true) }.toSet()
                } else {
                  selectedSet + benefit
                }
              },
              testTag = "select_benefit_chip_${benefit.lowercase().replace(" ", "_")}",
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = stringResource(R.string.select_benefit_hint),
          style = DiajakTheme.typography.body.copy(
            fontSize = 14.sp,
            lineHeight = 20.sp,
          ),
          color = DiajakTheme.colors.textSecondary,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(50.dp)
              .clip(fieldShape)
              .background(DiajakTheme.colors.background)
              .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = fieldShape)
              .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
          ) {
            BasicTextField(
              value = customInput,
              onValueChange = { customInput = it },
              singleLine = true,
              textStyle = DiajakTheme.typography.body,
              cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
              keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
              ),
              keyboardActions = KeyboardActions(
                onDone = { addCustomBenefit() },
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("select_benefit_custom_input"),
              decorationBox = { innerTextField ->
                Box(
                  modifier = Modifier.fillMaxWidth(),
                  contentAlignment = Alignment.CenterStart,
                ) {
                  if (customInput.isEmpty()) {
                    Text(
                      text = stringResource(R.string.select_benefit_custom_placeholder),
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

          Box(
            modifier = Modifier
              .height(48.dp)
              .softClickable(
                role = Role.Button,
                onClick = addCustomBenefit,
              )
              .clip(fieldShape)
              .background(DiajakTheme.colors.surfaceSoft)
              .padding(horizontal = 20.dp)
              .testTag("select_benefit_add_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.select_benefit_add_button),
              style = DiajakTheme.typography.changeButtonLabel,
              color = DiajakTheme.colors.textPrimary,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
