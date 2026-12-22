package com.example.memories.feature.feature_other.presentation.screens.developer_info

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.memories.LocalTheme
import com.example.memories.R
import com.example.memories.core.presentation.UiState
import com.example.memories.feature.feature_other.domain.model.GithubUserInfo
import com.example.memories.feature.feature_other.presentation.screens.developer_info.components.DeveloperInfoSkeleton
import com.example.memories.feature.feature_other.presentation.screens.developer_info.components.DeveloperLinks
import com.example.memories.feature.feature_other.presentation.screens.developer_info.components.DeveloperProfileCard
import com.example.memories.feature.feature_other.presentation.screens.developer_info.components.OfflineProfile
import com.example.memories.feature.feature_other.presentation.screens.developer_info.components.ProjectCard
import com.example.memories.feature.feature_other.presentation.screens.developer_info.components.SkeletonBlock
import com.example.memories.feature.feature_other.presentation.viewmodels.DeveloperScreenViewModel
import com.example.memories.ui.theme.CardDark
import com.example.memories.ui.theme.Fraunces
import com.example.memories.ui.theme.Ink
import com.example.memories.ui.theme.MemoriesTheme
import com.example.memories.ui.theme.OnClayTintDark
import com.example.memories.ui.theme.PaperText
import com.example.memories.ui.theme.PaperTextMuted

private const val DEVELOPER_NAME = "Tanmay"

@Composable
fun DeveloperInfoRoot(
    viewModel: DeveloperScreenViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LightStatusBarIcons()
    DeveloperInfoScreen(
        state = state,
        onBack = onBack,
        onRefresh = { viewModel.fetchUser(forceRefresh = true) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperInfoScreen(
    state: UiState<GithubUserInfo>,
    onRefresh: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    // The header stays dark in both themes, so it always uses the dark palette's text colors.
    val headerColor = if (LocalTheme.current) CardDark else Ink
    val hasError = state is UiState.Error

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                },
                actions = {
                    AnimatedVisibility(
                        visible = state is UiState.Success,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        IconButton(onClick = onRefresh) {
                            Icon(
                                painter = painterResource(R.drawable.ic_refresh),
                                contentDescription = "Refresh"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = headerColor,
                    navigationIconContentColor = PaperText,
                    actionIconContentColor = PaperText
                )
            )
        },
        bottomBar = {
            if (hasError) RetryButton(onClick = onRefresh)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            DeveloperHeader(
                name = when (state) {
                    is UiState.Loading -> null
                    is UiState.Success -> state.data.name ?: DEVELOPER_NAME
                    is UiState.Error -> DEVELOPER_NAME
                },
                bottomPadding = if (hasError) 30.dp else 56.dp,
                modifier = Modifier.background(headerColor)
            )
            Column(
                // Pulls the profile card up over the header.
                modifier = Modifier
                    .offset(y = if (hasError) 0.dp else (-40).dp)
                    .padding(horizontal = 22.dp)
            ) {
                when (state) {
                    is UiState.Loading -> DeveloperInfoSkeleton()

                    is UiState.Success -> {
                        DeveloperProfileCard(user = state.data)
                        Spacer(modifier = Modifier.height(20.dp))
                        ProjectCard()
                        Spacer(modifier = Modifier.height(20.dp))
                        DeveloperLinks()
                    }

                    is UiState.Error -> {
                        Spacer(modifier = Modifier.height(20.dp))
                        OfflineProfile(error = state.message, name = DEVELOPER_NAME)
                        Spacer(modifier = Modifier.height(20.dp))
                        DeveloperLinks()
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

/** Name and role on the dark band; a null [name] shows placeholders. */
@Composable
private fun DeveloperHeader(
    name: String?,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 8.dp, bottom = bottomPadding)
    ) {
        Text(
            text = "THE PERSON BEHIND IT",
            color = PaperTextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (name != null) {
            Text(
                text = name,
                color = PaperText,
                fontFamily = Fraunces,
                fontWeight = FontWeight.SemiBold,
                fontSize = 40.sp,
                lineHeight = 44.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Android Developer",
                color = OnClayTintDark,
                style = MaterialTheme.typography.titleSmall
            )
        } else {
            SkeletonBlock(width = 190.dp, height = 36.dp, color = PaperText.copy(alpha = 0.16f))
            Spacer(modifier = Modifier.height(20.dp))
            SkeletonBlock(width = 128.dp, height = 16.dp, color = PaperText.copy(alpha = 0.1f))
        }
    }
}

@Composable
private fun RetryButton(onClick: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 16.dp)
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_refresh),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Text(text = "Try again", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** Keeps the status bar icons light over the dark header, and restores them on leaving. */
@Composable
private fun LightStatusBarIcons() {
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(window) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val previous = controller.isAppearanceLightStatusBars
        controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = previous }
    }
}

private val previewUser = GithubUserInfo(
    id = 1,
    login = "Tanmayvaity",
    avatarUrl = null,
    profileUrl = null,
    location = "India",
    name = "Tanmay",
    bio = "Your GitHub bio goes here",
    createdAt = "2023-10-05T10:00:00Z"
)

@Preview
@Composable
private fun DeveloperInfoScreenPreview() {
    MemoriesTheme(darkTheme = false) {
        DeveloperInfoScreen(state = UiState.Success(previewUser))
    }
}

@Preview
@Composable
private fun DeveloperInfoLoadingPreview() {
    MemoriesTheme(darkTheme = false) {
        DeveloperInfoScreen(state = UiState.Loading)
    }
}

@Preview
@Composable
private fun DeveloperInfoOfflinePreview() {
    MemoriesTheme(darkTheme = false) {
        DeveloperInfoScreen(state = UiState.Error("No internet connection"))
    }
}
