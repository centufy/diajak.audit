package com.example.ui.creator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.theme.DiajakTheme

@Composable
fun CreatorTabPlaceholderScreen(
  title: String,
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      AppPageHeader(
        title = title,
        modifier = Modifier.statusBarsPadding(),
      )
    },
    bottomBar = bottomBar,
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(DiajakTheme.colors.background)
        .padding(innerPadding)
        .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = stringResource(R.string.creator_placeholder_subtitle, title),
        style = DiajakTheme.typography.body.copy(
          color = DiajakTheme.colors.textSecondary,
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier.widthIn(max = DiajakTheme.sizes.maxContentWidth),
      )
    }
  }
}
