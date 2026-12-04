package com.example.ui.profile

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AppPageHeader
import com.example.ui.components.CircleIconButton
import com.example.ui.components.softClickable
import com.example.ui.map.BackChevronIcon
import com.example.ui.theme.DiajakTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun EditProfileScreen(
  initialName: String,
  initialCity: String,
  initialAbout: String,
  initialPhotoUri: String? = null,
  onBackClick: () -> Unit,
  onSaveClick: (name: String, city: String, about: String, photoUri: String?) -> Unit,
  modifier: Modifier = Modifier,
  bottomBar: @Composable () -> Unit = {},
) {
  var nameDraft by rememberSaveable(initialName) { mutableStateOf(initialName) }
  var cityDraft by rememberSaveable(initialCity) { mutableStateOf(initialCity) }
  var aboutDraft by rememberSaveable(initialAbout) { mutableStateOf(initialAbout) }
  var photoUriDraft by rememberSaveable(initialPhotoUri) { mutableStateOf(initialPhotoUri) }

  val context = LocalContext.current
  val photoBitmap by rememberDecodedProfileBitmap(context = context, uriString = photoUriDraft)

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      photoUriDraft = uri.toString()
    }
  }

  val initialChar = remember(nameDraft) {
    nameDraft.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "A"
  }

  BackHandler(onBack = onBackClick)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = DiajakTheme.colors.background,
    contentWindowInsets = WindowInsets(0),
    topBar = {
      AppPageHeader(
        title = stringResource(R.string.edit_profile_title),
        modifier = Modifier.statusBarsPadding(),
        centerTitle = true,
        leadingContent = {
          CircleIconButton(
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBackClick,
            modifier = Modifier.testTag("edit_profile_back_button"),
          ) {
            BackChevronIcon(
              tint = DiajakTheme.colors.textPrimary,
              size = 20.dp,
            )
          }
        },
      )
    },
    bottomBar = bottomBar,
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
          .padding(bottom = DiajakTheme.spacing.screenBottom),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier = Modifier
              .size(DiajakTheme.sizes.avatarLarge)
              .clip(CircleShape)
              .background(DiajakTheme.colors.accent),
            contentAlignment = Alignment.Center,
          ) {
            if (photoBitmap != null) {
              Image(
                bitmap = photoBitmap!!,
                contentDescription = stringResource(R.string.edit_profile_title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              Text(
                text = initialChar,
                style = DiajakTheme.typography.pageTitle.copy(
                  fontSize = 40.sp,
                  lineHeight = 44.sp,
                ),
                color = DiajakTheme.colors.onAccent,
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier
              .height(40.dp)
              .softClickable(
                role = Role.Button,
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
              )
              .clip(DiajakTheme.radius.buttonAndFieldShape)
              .background(DiajakTheme.colors.surfaceSoft)
              .padding(horizontal = 18.dp)
              .testTag("edit_profile_add_photo_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            CameraOutlineIcon(
              tint = DiajakTheme.colors.textPrimary,
              size = 20.dp,
            )
            Text(
              text = stringResource(R.string.edit_profile_add_photo),
              style = DiajakTheme.typography.changeButtonLabel,
              color = DiajakTheme.colors.textPrimary,
              maxLines = 1,
            )
          }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DiajakTheme.spacing.screenHorizontal),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          EditProfileSingleLineField(
            label = stringResource(R.string.edit_profile_label_name),
            value = nameDraft,
            onValueChange = { nameDraft = it },
            testTag = "edit_profile_name_input",
          )

          EditProfileSingleLineField(
            label = stringResource(R.string.edit_profile_label_city),
            value = cityDraft,
            onValueChange = { cityDraft = it },
            testTag = "edit_profile_city_input",
          )

          EditProfileMultilineField(
            label = stringResource(R.string.edit_profile_label_about),
            value = aboutDraft,
            placeholder = stringResource(R.string.edit_profile_about_placeholder),
            onValueChange = { aboutDraft = it },
            testTag = "edit_profile_about_input",
          )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DiajakTheme.spacing.screenHorizontal)
            .height(DiajakTheme.sizes.primaryButtonHeight)
            .softClickable(
              role = Role.Button,
              onClick = {
                val finalName = nameDraft.trim().ifEmpty { initialName }
                val finalCity = cityDraft.trim().ifEmpty { initialCity }
                val finalAbout = aboutDraft.trim()
                onSaveClick(finalName, finalCity, finalAbout, photoUriDraft)
              },
            )
            .clip(DiajakTheme.radius.buttonAndFieldShape)
            .background(DiajakTheme.colors.darkPrimary)
            .testTag("edit_profile_save_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.edit_profile_save),
            style = DiajakTheme.typography.primaryButtonLabel.copy(
              color = DiajakTheme.colors.onDarkPrimary,
            ),
          )
        }
      }
    }
  }
}

@Composable
private fun EditProfileSingleLineField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  testTag: String,
) {
  val fieldShape = RoundedCornerShape(DiajakTheme.radius.buttonAndField)
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = DiajakTheme.typography.caption.copy(fontSize = 14.sp),
      color = DiajakTheme.colors.textPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(fieldShape)
        .background(DiajakTheme.colors.background)
        .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = fieldShape)
        .padding(horizontal = 16.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = DiajakTheme.typography.body,
        cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        modifier = Modifier
          .fillMaxWidth()
          .testTag(testTag),
      )
    }
  }
}

@Composable
private fun EditProfileMultilineField(
  label: String,
  value: String,
  placeholder: String,
  onValueChange: (String) -> Unit,
  testTag: String,
) {
  val fieldShape = RoundedCornerShape(DiajakTheme.radius.buttonAndField)
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = DiajakTheme.typography.caption.copy(fontSize = 14.sp),
      color = DiajakTheme.colors.textPrimary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 120.dp)
        .clip(fieldShape)
        .background(DiajakTheme.colors.background)
        .border(width = DiajakTheme.sizes.hairline, color = DiajakTheme.colors.border, shape = fieldShape)
        .padding(16.dp),
      contentAlignment = Alignment.TopStart,
    ) {
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = false,
        textStyle = DiajakTheme.typography.body,
        cursorBrush = SolidColor(DiajakTheme.colors.textPrimary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 88.dp)
          .testTag(testTag),
        decorationBox = { innerTextField ->
          Box(modifier = Modifier.fillMaxWidth()) {
            if (value.isEmpty()) {
              Text(
                text = placeholder,
                style = DiajakTheme.typography.body,
                color = Color(0xFF9A9A9A),
              )
            }
            innerTextField()
          }
        },
      )
    }
  }
}

@Composable
internal fun rememberDecodedProfileBitmap(
  context: Context,
  uriString: String?,
): androidx.compose.runtime.State<ImageBitmap?> {
  val bitmapState = remember(uriString) { mutableStateOf<ImageBitmap?>(null) }
  LaunchedEffect(uriString) {
    if (uriString.isNullOrBlank()) {
      bitmapState.value = null
      return@LaunchedEffect
    }
    bitmapState.value = withContext(Dispatchers.IO) {
      runCatching {
        val uri = Uri.parse(uriString)
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val maxDim = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
        var sampleSize = 1
        while (maxDim / sampleSize > 512) {
          sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream, null, decodeOptions)?.asImageBitmap()
        }
      }.getOrNull()
    }
  }
  return bitmapState
}
