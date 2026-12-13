package com.example.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.core.ChiBiAppContainer
import com.example.core.Routes
import com.example.game.GameViewModel
import com.example.game.MainAppViewModel
import com.example.progress.AgeGroup
import com.example.progress.ProgressCatalog
import com.example.ui.screens.AnimalCollectionScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectionScreen
import com.example.ui.screens.ParentAreaScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StickerCollectionScreen
import com.example.ui.screens.VictoryScreen

@Composable
fun ChiBiSudokuApp(container: ChiBiAppContainer) {
    val navController = rememberNavController()
    val appViewModel: MainAppViewModel = viewModel(
        factory = MainAppViewModel.Factory(container.repository, container.soundManager)
    )
    val snapshot by appViewModel.snapshot.collectAsStateWithLifecycle()
    val lastVictory by appViewModel.lastVictory.collectAsStateWithLifecycle()
    var initialAgeGroupFilter by remember { mutableStateOf(AgeGroup.BEGINNER) }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                snapshot = snapshot,
                onPlayNow = { continueSaved, levelId ->
                    navController.navigate(Routes.gameRoute(levelId = levelId, continueSaved = continueSaved))
                },
                onOpenLevels = {
                    initialAgeGroupFilter = AgeGroup.BEGINNER
                    navController.navigate(Routes.LEVELS)
                },
                onOpenAnimals = { navController.navigate(Routes.ANIMALS) },
                onOpenStickers = { navController.navigate(Routes.STICKERS) },
                onOpenProgress = { navController.navigate(Routes.PROGRESS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenParentArea = { navController.navigate(Routes.PARENT) },
                onToggleNumberMode = { appViewModel.toggleNumberMode(it) }
            )
        }

        composable(Routes.LEVELS) {
            LevelSelectionScreen(
                snapshot = snapshot,
                initialAgeGroup = initialAgeGroupFilter,
                onSelectLevel = { level ->
                    navController.navigate(Routes.gameRoute(levelId = level.id, continueSaved = false))
                },
                onGenerateEndless = { group, tier ->
                    val endlessId = 10001 + snapshot.settings.endlessWins + (System.currentTimeMillis() % 500).toInt()
                    navController.navigate(
                        Routes.gameRoute(
                            levelId = endlessId,
                            continueSaved = false,
                            customGroup = group.code,
                            customTier = tier.name
                        )
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(
                navArgument("levelId") { type = NavType.IntType },
                navArgument("continueSaved") { type = NavType.BoolType },
                navArgument("customGroup") { type = NavType.StringType },
                navArgument("customTier") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId") ?: 1
            val continueSaved = backStackEntry.arguments?.getBoolean("continueSaved") ?: false
            val customGroup = backStackEntry.arguments?.getString("customGroup") ?: "NONE"
            val customTier = backStackEntry.arguments?.getString("customTier") ?: "EASY"

            val gameViewModel: GameViewModel = viewModel(
                factory = GameViewModel.Factory(container.repository, container.soundManager)
            )
            val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(levelId, continueSaved, customGroup, customTier) {
                gameViewModel.startOrResumeGame(levelId, continueSaved, customGroup, customTier)
            }

            GameScreen(
                uiState = uiState,
                onSelectCell = { gameViewModel.selectCell(it) },
                onSelectSymbol = { gameViewModel.selectSymbolFromPalette(it) },
                onUndo = { gameViewModel.undo() },
                onErase = { gameViewModel.clearSelectedCell() },
                onHint = { gameViewModel.requestHint() },
                onCheck = { gameViewModel.checkBoardManually() },
                onToggleMode = { gameViewModel.toggleMode(it) },
                onBack = { navController.popBackStack() },
                onVictory = { summary ->
                    appViewModel.publishVictory(summary)
                    navController.navigate(Routes.VICTORY) {
                        popUpTo(Routes.GAME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.VICTORY) {
            val summary = lastVictory
            if (summary != null) {
                val nextCurated = if (!summary.levelSpec.isEndlessGenerated) {
                    ProgressCatalog.levelById(summary.levelSpec.id + 1)
                } else null
                val hasNext = nextCurated != null || summary.levelSpec.isEndlessGenerated

                VictoryScreen(
                    summary = summary,
                    companionId = snapshot.settings.activeCompanionId,
                    effectsEnabled = snapshot.settings.effectsEnabled,
                    hasNextLevel = hasNext,
                    onNextLevel = {
                        val route = if (nextCurated != null) {
                            Routes.gameRoute(levelId = nextCurated.id, continueSaved = false)
                        } else {
                            Routes.gameRoute(
                                levelId = summary.levelSpec.id + 1,
                                continueSaved = false,
                                customGroup = summary.levelSpec.ageGroup.code,
                                customTier = summary.levelSpec.difficultyTier.name
                            )
                        }
                        navController.navigate(route) {
                            popUpTo(Routes.VICTORY) { inclusive = true }
                        }
                    },
                    onBackHome = {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    }
                )
            }
        }

        composable(Routes.ANIMALS) {
            AnimalCollectionScreen(
                snapshot = snapshot,
                onSelectCompanion = { appViewModel.selectCompanion(it) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.STICKERS) {
            StickerCollectionScreen(
                snapshot = snapshot,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PROGRESS) {
            ProgressScreen(
                snapshot = snapshot,
                onExploreZone = { group ->
                    initialAgeGroupFilter = group
                    navController.navigate(Routes.LEVELS)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                snapshot = snapshot,
                onSetSound = { appViewModel.setSoundEnabled(it) },
                onSetEffects = { appViewModel.setEffectsEnabled(it) },
                onSetNumberMode = { appViewModel.toggleNumberMode(it) },
                onSetSupportMode = { appViewModel.setSupportMode(it) },
                onOpenParentArea = { navController.navigate(Routes.PARENT) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PARENT) {
            ParentAreaScreen(
                snapshot = snapshot,
                onSetSupportMode = { appViewModel.setSupportMode(it) },
                onUnlockAllLevels = { appViewModel.unlockAllLevelsForParent() },
                onResetProgress = { appViewModel.resetAllProgress() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
