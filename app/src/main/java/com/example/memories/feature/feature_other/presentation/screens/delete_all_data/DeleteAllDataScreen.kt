package com.example.memories.feature.feature_other.presentation.screens.delete_all_data

import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.LocalTheme
import com.example.memories.R
import com.example.memories.core.presentation.UiState
import com.example.memories.core.presentation.components.GeneralAlertSheet
import com.example.memories.core.presentation.components.LoadingIndicator
import com.example.memories.core.presentation.components.shimmerEffect
import com.example.memories.core.util.hideWithCallback
import com.example.memories.feature.feature_other.domain.HiddenLockHelper
import com.example.memories.feature.feature_other.domain.model.DeleteAllDataSummary
import com.example.memories.feature.feature_other.domain.model.DeletionStatus
import com.example.memories.feature.feature_other.presentation.screens.components.HiddenLockPrompt
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSection
import com.example.memories.feature.feature_other.presentation.screens.components.SettingsSwitchRow
import com.example.memories.feature.feature_other.presentation.viewmodels.DeleteAllDataViewModel
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.SageDark
import com.example.memories.ui.theme.SageDeep
import com.example.memories.ui.theme.SageTint
import com.example.memories.ui.theme.SageTintDark

private const val DELETE_CONFIRMATION = "DELETE"

@Composable
fun DeleteAllDataRoot(
    onBack: () -> Unit,
    viewmodel: DeleteAllDataViewModel = hiltViewModel()
) {
    val summary by viewmodel.summary.collectAsStateWithLifecycle()
    val deletion by viewmodel.deletion.collectAsStateWithLifecycle()

    DeleteAllDataScreen(
        summary = summary,
        deletion = deletion,
        onBackClick = onBack,
        lockHelper = viewmodel.hiddenLockHelper,
        onIncludeHiddenChange = viewmodel::setIncludeHidden,
        onDeleteClick = viewmodel::deleteAllData,
        onReloadClick = viewmodel::reloadSummary
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteAllDataScreen(
    summary: UiState<DeleteAllDataSummary> = UiState.Loading,
    deletion: DeletionStatus = DeletionStatus.Idle,
    lockHelper: HiddenLockHelper? = null, // null only in previews
    onBackClick: () -> Unit = {},
    onIncludeHiddenChange: (Boolean) -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onReloadClick: () -> Unit = {}
) {
    var confirmationText by rememberSaveable { mutableStateOf("") }
    var showConfirmSheet by rememberSaveable { mutableStateOf(false) }
    var isAskingForLock by rememberSaveable { mutableStateOf(false) }
    val isDeleting = deletion is DeletionStatus.InProgress
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = isDeleting) {}

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Delete all data",
                        fontFamily = Fraunces,
                        fontSize = 25.sp
                    )
                },
                navigationIcon = {
                    if (deletion !is DeletionStatus.Success) {
                        IconButton(onClick = onBackClick, enabled = !isDeleting) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Go back"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (summary is UiState.Success) {
                DeleteAllDataActions(
                    deletion = deletion,
                    keepsHidden = summary.data.keepsHidden,
                    canDelete = confirmationText == DELETE_CONFIRMATION &&
                        !summary.data.isReloading,
                    onDelete = {
                        focusManager.clearFocus()
                        showConfirmSheet = true
                    },
                    onRetry = onDeleteClick,
                    onLeave = onBackClick
                )
            }
        },
        modifier = Modifier.imePadding()
    ) { innerPadding ->
        when (summary) {
            is UiState.Loading -> LoadingIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                text = "Checking your data"
            )

            is UiState.Error -> SummaryError(
                message = summary.message,
                onRetry = onReloadClick,
                modifier = Modifier.padding(innerPadding)
            )

            is UiState.Success -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 12.dp)
            ) {
                when (deletion) {
                    is DeletionStatus.Idle -> ConfirmContent(
                        summary = summary.data,
                        confirmationText = confirmationText,
                        onConfirmationTextChange = { confirmationText = it },
                        onIncludeHiddenChange = onIncludeHiddenChange
                    )

                    is DeletionStatus.InProgress -> DeletingContent(summary.data, deletion)
                    is DeletionStatus.Error -> FailedContent(summary.data, deletion)
                    is DeletionStatus.Success -> DoneContent(keepsHidden = summary.data.keepsHidden)
                }
            }
        }
    }

    if (showConfirmSheet && summary is UiState.Success) {
        ConfirmDeleteSheet(
            summary = summary.data,
            onDismiss = { showConfirmSheet = false },
            onConfirm = {
                if (summary.data.deletesHidden) isAskingForLock = true else onDeleteClick()
            }
        )
    }

    if (isAskingForLock && lockHelper != null) {
        HiddenLockPrompt(
            lockHelper = lockHelper,
            message = "Confirm it's you to delete your hidden memories too.",
            onUnlocked = {
                isAskingForLock = false
                onDeleteClick()
            },
            onCancel = { isAskingForLock = false }
        )
    }
}

@Composable
private fun ConfirmContent(
    summary: DeleteAllDataSummary,
    confirmationText: String,
    onConfirmationTextChange: (String) -> Unit,
    onIncludeHiddenChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val isConfirmed = confirmationText == DELETE_CONFIRMATION

    Headline(
        icon = R.drawable.ic_delete,
        iconBackground = colors.error,
        iconColor = colors.onError,
        title = if (summary.keepsHidden) "Hidden memories stay" else "This removes everything",
        text = when {
            summary.keepsHidden -> "All ${summary.memoriesText} that aren't hidden, their photos " +
                "and videos, their tags and your recent searches."

            summary.deletesHidden -> "All ${summary.memoriesText}, their photos and videos, every " +
                "tag, your recent searches and your hidden memories."

            else -> "All ${summary.memoriesText}, their photos and videos, every tag and your " +
                "recent searches."
        },
        isLoading = summary.isReloading
    )
    DataRows(
        title = "What will be deleted",
        summary = summary,
        memoriesValue = summary.databaseBytes?.let { Formatter.formatShortFileSize(context, it) },
        mediaValue = Formatter.formatShortFileSize(context, summary.mediaBytes),
        isLoading = summary.isReloading
    )
    SettingsSection(modifier = Modifier.padding(top = 12.dp)) {
        SettingsSwitchRow(
            title = "Delete hidden memories too",
            description = when {
                summary.hiddenMemoryCount == 0 -> "You don't have any hidden memories"
                summary.includesHidden -> "Your ${summary.hiddenText} will be deleted"
                else -> "Your ${summary.hiddenText} will stay"
            },
            checked = summary.includesHidden,
            onCheckedChange = onIncludeHiddenChange,
            showDivider = false
        )
    }
    Row(
        modifier = Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .background(colors.errorContainer, RoundedCornerShape(16.dp))
            .padding(horizontal = 15.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_warning),
            contentDescription = null,
            tint = colors.onErrorContainer,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = "This cannot be undone.",
            fontSize = 13.sp,
            letterSpacing = 0.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onErrorContainer
        )
    }
    Text(
        text = buildAnnotatedString {
            append("Type ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.onSurface)) {
                append(DELETE_CONFIRMATION)
            }
            append(" to confirm")
        },
        fontSize = 13.sp,
        letterSpacing = 0.sp,
        fontWeight = FontWeight.Medium,
        color = colors.onSurfaceVariant,
        modifier = Modifier.padding(start = 2.dp, top = 16.dp, bottom = 8.dp)
    )
    val fieldDescription = stringResource(R.string.type_delete_to_confirm)
    OutlinedTextField(
        value = confirmationText,
        onValueChange = onConfirmationTextChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
        textStyle = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.8.sp
        ),
        trailingIcon = if (isConfirmed) {
            {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = colors.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else null,
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainerLow,
            unfocusedContainerColor = colors.surfaceContainerLow,
            focusedBorderColor = if (isConfirmed) colors.error else colors.onSurfaceVariant,
            unfocusedBorderColor = if (isConfirmed) colors.error else colors.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = fieldDescription }
    )
}

@Composable
private fun DeletingContent(summary: DeleteAllDataSummary, status: DeletionStatus.InProgress) {
    val colors = MaterialTheme.colorScheme
    // The worker hasn't counted the files yet while its total is 0.
    val total = if (status.totalMedia > 0) status.totalMedia else summary.mediaCount
    val progress = if (total > 0) status.deletedMedia.toFloat() / total else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Deleting",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurfaceVariant
        )
        Text(
            text = buildAnnotatedString {
                append("${(progress * 100).toInt()}")
                withStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 24.sp,
                        color = colors.onSurfaceVariant
                    )
                ) {
                    append(" %")
                }
            },
            fontFamily = Fraunces,
            fontWeight = FontWeight.SemiBold,
            fontSize = 56.sp,
            lineHeight = 64.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            text = "This may take a moment",
            fontSize = 13.sp,
            letterSpacing = 0.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )
        LinearProgressIndicator(
            progress = { progress },
            color = colors.error,
            trackColor = colors.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        )
    }
    DataRows(
        title = "Progress",
        summary = summary,
        memoriesValue = "Waiting",
        mediaValue = if (status.deletedMedia == total) "Deleted" else "${status.deletedMedia} of $total",
        tagsValue = "Waiting"
    )
}

@Composable
private fun FailedContent(summary: DeleteAllDataSummary, status: DeletionStatus.Error) {
    val colors = MaterialTheme.colorScheme
    val total = if (status.totalMedia > 0) status.totalMedia else summary.mediaCount
    val mediaLeft = total - status.deletedMedia

    Headline(
        icon = R.drawable.ic_warning,
        iconBackground = colors.errorContainer,
        iconColor = colors.onErrorContainer,
        title = "Couldn't delete everything",
        text = "Something went wrong partway through, so some of your data is still on this phone."
    )
    DataRows(
        title = "What happened",
        summary = summary,
        memoriesValue = "Not deleted",
        mediaValue = if (mediaLeft == 0) "Deleted" else "$mediaLeft left",
        tagsValue = "Not deleted",
        memoriesColor = colors.error,
        mediaColor = if (mediaLeft == 0) colors.onSurfaceVariant else colors.error,
        tagsColor = colors.error
    )
}

@Composable
private fun DoneContent(keepsHidden: Boolean) {
    val isDark = LocalTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(top = 116.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = if (isDark) SageTintDark else SageTint,
            contentColor = if (isDark) SageDark else SageDeep,
            modifier = Modifier.size(86.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Text(
            text = if (keepsHidden) "Memories deleted" else "All data deleted",
            fontFamily = Fraunces,
            fontSize = 30.sp,
            lineHeight = 35.sp,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 26.dp)
        )
        Text(
            text = if (keepsHidden) "Only your hidden memories are left."
            else "Memories is empty now, ready for a fresh start.",
            fontSize = 15.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 14.dp)
        )
    }
}

@Composable
private fun Headline(
    @DrawableRes icon: Int,
    iconBackground: Color,
    iconColor: Color,
    title: String,
    text: String,
    isLoading: Boolean = false
) {
    Column(modifier = Modifier.padding(horizontal = 2.dp)) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(iconBackground, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(23.dp)
            )
        }
        Text(
            text = title,
            fontFamily = Fraunces,
            fontSize = 27.sp,
            lineHeight = 31.sp,
            letterSpacing = 0.sp,
            modifier = Modifier
                .padding(top = 16.dp)
                .shimmerWhile(isLoading)
        )
        Text(
            text = text,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .padding(top = 8.dp)
                .shimmerWhile(isLoading)
        )
        Spacer(modifier = Modifier.height(20.dp))
    }
}

/** Covers the content with a shimmer of the same size. */
@Composable
private fun Modifier.shimmerWhile(isLoading: Boolean): Modifier =
    if (!isLoading) this
    else clip(RoundedCornerShape(8.dp))
        .shimmerEffect()
        .drawWithContent {} // draws nothing, so the outdated text stays hidden
        .clearAndSetSemantics {}

/** The three kinds of data with their size or status at the end. */
@Composable
private fun DataRows(
    title: String,
    summary: DeleteAllDataSummary,
    memoriesValue: String?,
    mediaValue: String,
    tagsValue: String? = null,
    memoriesColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    mediaColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    tagsColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    isLoading: Boolean = false
) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 2.dp, end = 2.dp, bottom = 10.dp)
            .semantics { heading() }
    )
    SettingsSection {
        DataRow(R.drawable.ic_memory, summary.memoriesText, memoriesValue, memoriesColor, isLoading)
        DataRow(R.drawable.ic_feed, summary.mediaText, mediaValue, mediaColor, isLoading)
        DataRow(
            icon = R.drawable.ic_tag,
            title = if (summary.deletesHidden) "${summary.tagsText}, ${summary.hiddenText}"
            else summary.tagsText,
            value = tagsValue,
            valueColor = tagsColor,
            isLoading = isLoading,
            showDivider = false
        )
    }
}

@Composable
private fun DataRow(
    @DrawableRes icon: Int,
    title: String,
    value: String?,
    valueColor: Color,
    isLoading: Boolean,
    showDivider: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(colors.secondaryContainer, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = colors.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .weight(1f)
                .wrapContentWidth(Alignment.Start)
                .shimmerWhile(isLoading)
        )
        value?.let {
            Text(
                text = it,
                fontSize = 13.sp,
                letterSpacing = 0.sp,
                fontWeight = FontWeight.SemiBold,
                color = valueColor,
                modifier = Modifier.shimmerWhile(isLoading)
            )
        }
    }
    if (showDivider) {
        HorizontalDivider(
            color = colors.outlineVariant,
            // Starts under the text: 15 padding + 38 tile + 13 gap.
            modifier = Modifier.padding(start = 66.dp)
        )
    }
}

@Composable
private fun DeleteAllDataActions(
    deletion: DeletionStatus,
    keepsHidden: Boolean,
    canDelete: Boolean,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    onLeave: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val isDeleting = deletion is DeletionStatus.InProgress
    val deleteColors = ButtonDefaults.buttonColors(
        containerColor = colors.error,
        contentColor = colors.onError,
        disabledContainerColor = if (isDeleting) colors.error.copy(alpha = 0.75f) else colors.surfaceVariant,
        disabledContentColor = if (isDeleting) colors.onError else colors.onSurfaceVariant.copy(alpha = 0.6f)
    )
    Surface(color = colors.background) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (deletion) {
                is DeletionStatus.Idle -> MainButton(
                    text = if (keepsHidden) "Delete all except hidden" else "Delete everything",
                    onClick = onDelete,
                    colors = deleteColors,
                    enabled = canDelete
                )

                is DeletionStatus.InProgress ->
                    MainButton("Deleting…", {}, deleteColors, enabled = false, isLoading = true)

                is DeletionStatus.Error -> MainButton("Try again", onRetry, deleteColors)
                is DeletionStatus.Success -> MainButton("Done", onLeave)
            }
            if (deletion !is DeletionStatus.Success) {
                OutlinedButton(
                    onClick = onLeave,
                    enabled = !isDeleting,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(text = stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun MainButton(
    text: String,
    onClick: () -> Unit,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = colors,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = LocalContentColor.current,
                strokeWidth = 2.dp,
                modifier = Modifier
                    .padding(end = 9.dp)
                    .size(16.dp)
            )
        }
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfirmDeleteSheet(
    summary: DeleteAllDataSummary,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    GeneralAlertSheet(
        title = if (summary.keepsHidden) "Delete all except hidden?" else "Delete all data?",
        content = "All ${summary.memoriesText} and their ${summary.mediaText} will be removed. " +
            (if (summary.keepsHidden) "Your ${summary.hiddenText} will stay. " else "") +
            "This cannot be undone.",
        state = sheetState,
        onDismiss = { sheetState.hideWithCallback(scope, onDismiss) },
        onConfirm = {
            sheetState.hideWithCallback(scope) {
                onDismiss()
                onConfirm()
            }
        }
    )
}

@Composable
private fun SummaryError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onRetry, shape = RoundedCornerShape(18.dp)) {
            Text(text = "Try again")
        }
    }
}

private val DeleteAllDataSummary.memoriesText get() = count(memoryCount, "memory", "memories")
private val DeleteAllDataSummary.mediaText get() = count(mediaCount, "photo or video", "photos and videos")
private val DeleteAllDataSummary.tagsText get() = count(tagCount, "tag", "tags")
private val DeleteAllDataSummary.hiddenText
    get() = count(hiddenMemoryCount, "hidden memory", "hidden memories")

private fun count(number: Int, one: String, many: String) = "$number ${if (number == 1) one else many}"

private val previewSummary = DeleteAllDataSummary(
    includesHidden = true,
    memoryCount = 128,
    hiddenMemoryCount = 6,
    mediaCount = 342,
    tagCount = 14,
    databaseBytes = 4_000_000L,
    mediaBytes = 888_000_000L
)

@PreviewLightDark
@Composable
private fun DeleteAllDataScreenPreview() {
    MemoriesTheme {
        DeleteAllDataScreen(summary = UiState.Success(previewSummary))
    }
}

@PreviewLightDark
@Composable
private fun DeleteAllDataKeepHiddenPreview() {
    MemoriesTheme {
        DeleteAllDataScreen(
            summary = UiState.Success(
                previewSummary.copy(
                    includesHidden = false,
                    memoryCount = 122,
                    mediaCount = 330,
                    tagCount = 11,
                    databaseBytes = null,
                    mediaBytes = 851_000_000L
                )
            )
        )
    }
}

@PreviewLightDark
@Composable
private fun DeleteAllDataReloadingPreview() {
    MemoriesTheme {
        DeleteAllDataScreen(
            summary = UiState.Success(
                previewSummary.copy(includesHidden = false, isReloading = true)
            )
        )
    }
}

@PreviewLightDark
@Composable
private fun DeleteAllDataDeletingPreview() {
    MemoriesTheme {
        DeleteAllDataScreen(
            summary = UiState.Success(previewSummary),
            deletion = DeletionStatus.InProgress(deletedMedia = 243, totalMedia = 342)
        )
    }
}

@PreviewLightDark
@Composable
private fun DeleteAllDataFailedPreview() {
    MemoriesTheme {
        DeleteAllDataScreen(
            summary = UiState.Success(previewSummary),
            deletion = DeletionStatus.Error(deletedMedia = 216, totalMedia = 342)
        )
    }
}

@PreviewLightDark
@Composable
private fun DeleteAllDataDonePreview() {
    MemoriesTheme {
        DeleteAllDataScreen(
            summary = UiState.Success(previewSummary),
            deletion = DeletionStatus.Success
        )
    }
}
