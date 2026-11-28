package com.probabilitylab.app.presentation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.LabBackground
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.WindowInfo
import com.probabilitylab.app.core.window.WindowWidthClass
import com.probabilitylab.app.core.window.widthClassFor
import com.probabilitylab.app.presentation.common.route
import com.probabilitylab.app.presentation.home.HomeScreen
import com.probabilitylab.app.presentation.analytics.AnalyticsScreen
import com.probabilitylab.app.presentation.cards.CardsScreen
import com.probabilitylab.app.presentation.casino.CasinoScreen
import com.probabilitylab.app.presentation.dice.DiceScreen
import com.probabilitylab.app.presentation.random.RandomNumberScreen
import com.probabilitylab.app.presentation.settings.SettingsScreen
import com.probabilitylab.app.presentation.wheel.WheelScreen
import com.probabilitylab.app.presentation.lab.LabScreen
import com.probabilitylab.app.presentation.navigation.LabBottomNavigation
import com.probabilitylab.app.presentation.navigation.LabSideNavigation
import com.probabilitylab.app.presentation.navigation.Routes

/**
 * Root shell. Compact windows get a bottom bar, medium windows a rail and expanded windows a
 * permanent side navigation. The content destination is always allowed to reflow because the
 * window class is provided through a CompositionLocal rather than a fixed layout.
 */
@Composable
fun ProbabilityLabRoot(app: ProbabilityLabApplication) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val info = remember(maxWidth, maxHeight) {
            WindowInfo(
                width = maxWidth,
                height = maxHeight,
                widthClass = widthClassFor(maxWidth),
                isLandscape = maxWidth > maxHeight
            )
        }
        CompositionLocalProvider(LocalWindowInfo provides info) {
            LabBackground(Modifier.fillMaxSize()) {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val route = backStackEntry?.destination?.route ?: Routes.HOME
                val topLevel = route in Routes.topLevel
                val compact = info.widthClass == WindowWidthClass.COMPACT

                val navigateTopLevel: (String) -> Unit = { target ->
                    navController.navigate(target) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                when {
                    topLevel && compact -> Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.systemBars.only(
                            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                        ),
                        bottomBar = { LabBottomNavigation(route, navigateTopLevel) }
                    ) { innerPadding ->
                        AppNavHost(navController, app, Modifier.fillMaxSize().padding(innerPadding))
                    }

                    topLevel -> Row(Modifier.fillMaxSize()) {
                        LabSideNavigation(route, navigateTopLevel)
                        AppNavHost(
                            navController,
                            app,
                            Modifier
                                .weight(1f)
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                        )
                    }

                    else -> AppNavHost(
                        navController,
                        app,
                        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                    )
                }
            }
        }
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController,
    app: ProbabilityLabApplication,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
        enterTransition = { fadeIn(tween(220)) },
        exitTransition = { fadeOut(tween(150)) }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                app = app,
                onOpenExperiment = { type -> navController.navigate(type.route()) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) }
            )
        }
        composable(Routes.LAB) {
            LabScreen(
                app = app,
                onOpenExperiment = { type -> navController.navigate(type.route()) }
            )
        }
        composable(Routes.ANALYTICS) {
            AnalyticsScreen(app = app)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(app = app, onBack = { navController.popBackStack() })
        }
        composable(Routes.WHEEL) {
            WheelScreen(app = app, onBack = { navController.popBackStack() })
        }
        composable(Routes.DICE) {
            DiceScreen(app = app, onBack = { navController.popBackStack() })
        }
        composable(Routes.CARDS) {
            CardsScreen(app = app, onBack = { navController.popBackStack() })
        }
        composable(Routes.RANDOM_NUMBER) {
            RandomNumberScreen(app = app, onBack = { navController.popBackStack() })
        }
        composable(Routes.CASINO) {
            CasinoScreen(app = app, onBack = { navController.popBackStack() })
        }
    }
}
