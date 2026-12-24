package com.example.memories

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.BottomAppBarScrollBehavior
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.memories.navigation.AppNavHost
import com.example.memories.navigation.AppScreen
import com.example.memories.navigation.TOP_LEVEL_DESTINATIONS
import com.example.memories.navigation.TopLevelDestination
import com.example.memories.navigation.TopLevelNavigation
import com.example.memories.ui.theme.Ink
import kotlin.math.roundToInt


@OptIn(ExperimentalMaterial3Api::class)
@Preview()
@Composable
fun AppNav(navController: NavHostController = rememberNavController()) {

    var isBottomBarVisible by remember { mutableStateOf(true) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isCameraOpen = currentDestination?.hasRoute<AppScreen.Camera>() == true
    val scrollBehavior = BottomAppBarDefaults.exitAlwaysScrollBehavior()
    val nestedScrollState = scrollBehavior.nestedScrollConnection

    val topLevelNavigation = remember(navController) { TopLevelNavigation(navController) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            modifier = Modifier.nestedScroll(nestedScrollState),
            // Shows behind the system bars, which the camera keeps dark in both themes
            containerColor = if (isCameraOpen) Ink else MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            Box {
                AppNavHost(
                    modifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                    navController = navController,
                    onBottomBarVisibilityChange = { visibility ->
                        isBottomBarVisible = visibility
                        if (visibility) {
                            scrollBehavior.state.heightOffset = 0f
                            scrollBehavior.state.contentOffset = 0f
                        }
                    },
                )
                AnimatedVisibility(
                    visible = isBottomBarVisible,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    enter = slideInVertically(
                        initialOffsetY = { it } // starts below → moves UP
                    ),
                    exit = slideOutVertically(
                        targetOffsetY = { it } // moves DOWN → exits below
                    )
                ) {
                    BottomNavBar(
                        navigateToTopLevelDestination = topLevelNavigation::navigateTo,
                        currentDestination = currentDestination,
                        scrollBehavior = scrollBehavior
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewLightDark
@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    navigateToTopLevelDestination: (TopLevelDestination) -> Unit = {},
    currentDestination: NavDestination? = null,
    scrollBehavior: BottomAppBarScrollBehavior = BottomAppBarDefaults.exitAlwaysScrollBehavior(),
) {
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier = modifier
            // Measured with the gaps around the card, so scrolling hides all of it
            .onSizeChanged { scrollBehavior.state.heightOffsetLimit = -it.height.toFloat() }
            .offset { IntOffset(0, -scrollBehavior.state.heightOffset.roundToInt()) }
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
            .shadow(8.dp, shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .fillMaxWidth()
            .height(68.dp)
            .padding(8.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TOP_LEVEL_DESTINATIONS.forEach { item ->
            BottomNavTab(
                item = item,
                selected = currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true,
                onClick = { navigateToTopLevelDestination(item) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavTab(
    item: TopLevelDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.primary.copy(alpha = 0f)
    )
    val content by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant
    )
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(item.resource),
            contentDescription = if (selected) null else item.name,
            tint = content,
            modifier = Modifier.size(22.dp)
        )
        if (selected) {
            Text(
                text = item.name,
                color = content,
                maxLines = 1,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}
