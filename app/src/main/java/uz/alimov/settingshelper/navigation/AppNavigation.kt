package uz.alimov.settingshelper.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.koin.androidx.compose.koinViewModel
import uz.alimov.settingshelper.model.AppToast
import uz.alimov.settingshelper.ui.components.CustomToastHost
import uz.alimov.settingshelper.ui.screens.AnimationScalesScreen
import uz.alimov.settingshelper.ui.screens.HomeScreen
import uz.alimov.settingshelper.ui.screens.animations.AnimationScalesEffect
import uz.alimov.settingshelper.ui.screens.animations.AnimationScalesIntent
import uz.alimov.settingshelper.ui.screens.animations.AnimationScalesViewModel
import uz.alimov.settingshelper.ui.screens.home.HomeScreenEffect
import uz.alimov.settingshelper.ui.screens.home.HomeScreenIntent
import uz.alimov.settingshelper.ui.screens.home.HomeViewModel
import uz.alimov.settingshelper.ui.theme.ElementSizes

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object AnimationScales : Screen("animation_scales")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    onLockRequested: () -> Unit,
    homeViewModel: HomeViewModel = koinViewModel(),
    animationScalesViewModel: AnimationScalesViewModel = koinViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    val toastList = remember { mutableStateListOf<AppToast>() }

    fun enqueueToast(toast: AppToast) {
        if (toastList.size >= 3) {
            toastList.removeAt(0)
        }
        toastList.add(toast)
    }

    LaunchedEffect(Unit) {
        homeViewModel.effect.collect { effect ->
            when (effect) {
                is HomeScreenEffect.ShowToast -> {
                    enqueueToast(AppToast(message = effect.message, isError = effect.isError, icon = effect.icon))
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        animationScalesViewModel.effect.collect { effect ->
            when (effect) {
                is AnimationScalesEffect.ShowToast -> {
                    enqueueToast(AppToast(message = effect.message, isError = effect.isError, icon = effect.icon))
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    when (currentRoute) {
                        Screen.Home.route -> {
                            Column {
                                Text(
                                    text = "Settings Helper",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Quick Settings Shortcuts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Screen.AnimationScales.route -> {
                            Text(
                                text = "Animation Scales",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (currentRoute != Screen.Home.route) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (currentRoute == Screen.Home.route) {
                                homeViewModel.processIntent(HomeScreenIntent.RefreshData)
                            } else {
                                animationScalesViewModel.processIntent(AnimationScalesIntent.RefreshData)
                            }
                            enqueueToast(AppToast("Refreshed status", isError = false))
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onLockRequested) {
                        Icon(Icons.Default.Lock, contentDescription = "Lock App")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
                exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut() },
                popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 3 }) + fadeIn() },
                popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
            ) {
                composable(Screen.Home.route) {
                    val homeState by homeViewModel.uiState.collectAsState()
                    HomeScreen(
                        state = homeState,
                        onIntent = homeViewModel::processIntent,
                        onNavigateToAnimationScales = { navController.navigate(Screen.AnimationScales.route) }
                    )
                }
                composable(Screen.AnimationScales.route) {
                    val scalesState by animationScalesViewModel.uiState.collectAsState()
                    AnimationScalesScreen(
                        state = scalesState,
                        onIntent = animationScalesViewModel::processIntent
                    )
                }
            }

            CustomToastHost(
                toasts = toastList,
                onDismiss = { toastToRemove -> toastList.remove(toastToRemove) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = ElementSizes.toastBottomPadding)
            )
        }
    }
}
