package com.devcode.chartmaster

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.devcode.chartmaster.ai.AiAssistantViewModel
import com.devcode.chartmaster.ai.ChartTutorViewModel
import com.devcode.chartmaster.ai.configureAppCheck
import com.devcode.chartmaster.data.TextbookSeedData
import com.devcode.chartmaster.ui.AcademyViewModel
import com.devcode.chartmaster.ui.TextbookViewModel
import com.devcode.chartmaster.ui.screens.AcademyHubScreen
import com.devcode.chartmaster.ui.screens.AdvancedTaScreen
import com.devcode.chartmaster.ui.screens.AiAssistantScreen
import com.devcode.chartmaster.ui.screens.BookmarksScreen
import com.devcode.chartmaster.ui.screens.CategoriesScreen
import com.devcode.chartmaster.ui.screens.ChartLabScreen
import com.devcode.chartmaster.ui.screens.ChartReplayScreen
import com.devcode.chartmaster.ui.screens.ChartTutorScreen
import com.devcode.chartmaster.ui.screens.FundamentalsScreen
import com.devcode.chartmaster.ui.screens.GlossaryScreen
import com.devcode.chartmaster.ui.screens.JournalsScreen
import com.devcode.chartmaster.ui.screens.KnowledgeGraphScreen
import com.devcode.chartmaster.ui.screens.LearningPathsScreen
import com.devcode.chartmaster.ui.screens.LessonReaderScreen
import com.devcode.chartmaster.ui.screens.LibraryScreen
import com.devcode.chartmaster.ui.screens.LiquiditySweepPuzzleScreen
import com.devcode.chartmaster.ui.screens.MultiTimeframeScreen
import com.devcode.chartmaster.ui.screens.ProgressScreen
import com.devcode.chartmaster.ui.screens.QuizzesScreen
import com.devcode.chartmaster.ui.screens.RiskAcademyScreen
import com.devcode.chartmaster.ui.screens.SearchScreen
import com.devcode.chartmaster.ui.screens.SettingsScreen
import com.devcode.chartmaster.ui.screens.StrategyBuilderScreen
import com.devcode.chartmaster.ui.screens.StrategyCompareScreen
import com.devcode.chartmaster.ui.screens.StrategyDetailScreen
import com.devcode.chartmaster.ui.screens.StrategyLibraryScreen
import com.devcode.chartmaster.ui.screens.TextbookHomeScreen
import com.devcode.chartmaster.ui.theme.BeyondTheCandlesTheme
import com.devcode.chartmaster.ui.theme.ThemeMode

private object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val CHART_LAB = "chart_lab"
    const val ACADEMY = "academy"
    const val AI_TUTOR = "ai_tutor"
    const val AI_ASSISTANT = "ai_assistant"

    const val CATEGORIES = "categories"
    const val SEARCH = "search"
    const val BOOKMARKS = "bookmarks"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val LESSON = "lesson/{imageId}"
    fun lesson(imageId: String) = "lesson/$imageId"

    const val STRATEGIES = "strategies"
    const val STRATEGY_DETAIL = "strategy/{strategyId}"
    fun strategy(strategyId: String) = "strategy/$strategyId"
    const val STRATEGY_BUILDER = "strategy_builder"
    const val ADVANCED_TA = "advanced_ta"
    const val MULTI_TIMEFRAME = "multi_timeframe"
    const val FUNDAMENTALS = "fundamentals"
    const val RISK_ACADEMY = "risk_academy"
    const val KNOWLEDGE_GRAPH = "knowledge_graph"
    const val LEARNING_PATHS = "learning_paths"
    const val QUIZZES = "quizzes"
    const val CHART_REPLAY = "chart_replay"
    const val STRATEGY_COMPARE = "strategy_compare"
    const val BACKTESTING = "backtesting"
    const val TRADE_JOURNAL = "trade_journal"
    const val GLOSSARY = "glossary"
    const val LIQUIDITY_PUZZLES = "liquidity_puzzles"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topNavItems = listOf(
    TopNavItem(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TopNavItem(Routes.LIBRARY, "Library", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_library"),
    TopNavItem(Routes.CHART_LAB, "Lab", Icons.Filled.Draw, Icons.Outlined.Draw, "nav_chart_lab"),
    TopNavItem(Routes.ACADEMY, "Academy", Icons.Filled.School, Icons.Outlined.School, "nav_academy"),
    TopNavItem(Routes.AI_TUTOR, "AI Tutor", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai_tutor"),
    TopNavItem(Routes.AI_ASSISTANT, "Ask AI", Icons.Filled.Chat, Icons.Outlined.Chat, "nav_ai_assistant")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure Firebase App Check before setContent, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val vm: TextbookViewModel = viewModel(factory = TextbookViewModel.Factory(context))
            val academyVm: AcademyViewModel = viewModel(factory = AcademyViewModel.Factory(context))
            val tutorVm: ChartTutorViewModel = viewModel()
            val assistantVm: AiAssistantViewModel = viewModel()

            val themeMode by vm.themeMode.collectAsStateWithLifecycle()
            val useDark = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            DisposableEffect(useDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            BeyondTheCandlesTheme(themeMode = themeMode) {
                BeyondTheCandlesApp(
                    vm = vm,
                    academyVm = academyVm,
                    tutorVm = tutorVm,
                    themeMode = themeMode
                )
            }
        }
    }
}

@Composable
private fun BeyondTheCandlesApp(
    vm: TextbookViewModel,
    academyVm: AcademyViewModel,
    tutorVm: ChartTutorViewModel,
    themeMode: ThemeMode
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showPrimaryNav = currentRoute in topNavItems.map { it.route }

    val allLessons by vm.allLessons.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val searchStatus by vm.searchStatus.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()
    val libraryQuery by vm.libraryQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val selectedStatus by vm.selectedStatus.collectAsStateWithLifecycle()

    val backtestEntries by academyVm.backtestEntries.collectAsStateWithLifecycle()
    val tradeEntries by academyVm.tradeEntries.collectAsStateWithLifecycle()
    val quizResults by academyVm.quizResults.collectAsStateWithLifecycle()
    val customStrategies by academyVm.customStrategies.collectAsStateWithLifecycle()

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showPrimaryNav && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showPrimaryNav && useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        TextbookHomeScreen(
                            lessons = allLessons,
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onToggleBookmark = vm::toggleBookmark,
                            onOpenLibrary = { navigateTab(Routes.LIBRARY) },
                            onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                            onOpenAcademy = { navigateTab(Routes.ACADEMY) },
                            onOpenAiTutor = { navigateTab(Routes.AI_TUTOR) },
                            onOpenSearch = { navController.navigate(Routes.SEARCH) },
                            onOpenProgress = { navController.navigate(Routes.PROGRESS) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                        )
                    }

                    composable(Routes.LIBRARY) {
                        LibraryScreen(
                            lessons = allLessons,
                            query = libraryQuery,
                            selectedCategory = selectedCategory,
                            selectedStatus = selectedStatus,
                            onQueryChange = vm::updateLibraryQuery,
                            onCategorySelect = vm::selectCategory,
                            onStatusSelect = vm::selectStatus,
                            onClearFilters = vm::clearLibraryFilters,
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onToggleBookmark = vm::toggleBookmark
                        )
                    }

                    composable(Routes.CHART_LAB) {
                        ChartLabScreen(
                            academyVm = academyVm,
                            allLessons = allLessons
                        )
                    }

                    composable(Routes.ACADEMY) {
                        AcademyHubScreen(
                            journalCount = backtestEntries.size + tradeEntries.size,
                            customStrategyCount = customStrategies.size,
                            quizAttempts = quizResults.size,
                            onOpenStrategies = { navController.navigate(Routes.STRATEGIES) },
                            onOpenStrategyBuilder = { navController.navigate(Routes.STRATEGY_BUILDER) },
                            onOpenChartLab = { navigateTab(Routes.CHART_LAB) },
                            onOpenAdvancedTa = { navController.navigate(Routes.ADVANCED_TA) },
                            onOpenMultiTimeframe = { navController.navigate(Routes.MULTI_TIMEFRAME) },
                            onOpenFundamentals = { navController.navigate(Routes.FUNDAMENTALS) },
                            onOpenRiskAcademy = { navController.navigate(Routes.RISK_ACADEMY) },
                            onOpenKnowledgeGraph = { navController.navigate(Routes.KNOWLEDGE_GRAPH) },
                            onOpenLearningPaths = { navController.navigate(Routes.LEARNING_PATHS) },
                            onOpenQuizzes = { navController.navigate(Routes.QUIZZES) },
                            onOpenReplay = { navController.navigate(Routes.CHART_REPLAY) },
                            onOpenCompare = { navController.navigate(Routes.STRATEGY_COMPARE) },
                            onOpenBacktesting = { navController.navigate(Routes.BACKTESTING) },
                            onOpenTradeJournal = { navController.navigate(Routes.TRADE_JOURNAL) },
                            onOpenGlossary = { navController.navigate(Routes.GLOSSARY) },
                            onOpenLiquidityPuzzles = { navController.navigate(Routes.LIQUIDITY_PUZZLES) },
                            onOpenAiTutor = { navigateTab(Routes.AI_TUTOR) },
                            onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                            onOpenSearch = { navController.navigate(Routes.SEARCH) },
                            onOpenBookmarks = { navController.navigate(Routes.BOOKMARKS) }
                        )
                    }

                    composable(Routes.LIQUIDITY_PUZZLES) {
                        LiquiditySweepPuzzleScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.AI_TUTOR) {
                        ChartTutorScreen(tutorViewModel = tutorVm)
                    }

                    composable(Routes.AI_ASSISTANT) {
                        AiAssistantScreen(assistantViewModel = assistantVm)
                    }

                    composable(Routes.BOOKMARKS) {
                        BookmarksScreen(
                            lessons = allLessons,
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onToggleBookmark = vm::toggleBookmark,
                            onBrowseLibrary = { navigateTab(Routes.LIBRARY) }
                        )
                    }

                    composable(Routes.CATEGORIES) {
                        CategoriesScreen(
                            lessons = allLessons,
                            onSelectCategory = { cat ->
                                vm.selectCategory(cat)
                                vm.selectStatus(null)
                                vm.updateLibraryQuery("")
                                navigateTab(Routes.LIBRARY)
                            }
                        )
                    }

                    composable(Routes.SEARCH) {
                        SearchScreen(
                            query = searchQuery,
                            results = searchResults,
                            searchStatus = searchStatus,
                            onQueryChange = vm::updateSearchQuery,
                            onSearchStatusChange = vm::setSearchStatus,
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onToggleBookmark = vm::toggleBookmark
                        )
                    }

                    composable(Routes.PROGRESS) {
                        ProgressScreen(
                            lessons = allLessons,
                            onBack = { navController.popBackStack() },
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onToggleBookmark = vm::toggleBookmark
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            themeMode = themeMode,
                            totalLessons = allLessons.size,
                            needsReviewCount = TextbookSeedData.needsReviewCount(allLessons),
                            onSelectTheme = vm::setThemeMode,
                            onResetProgress = vm::resetAllProgress,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.LESSON,
                        arguments = listOf(navArgument("imageId") { type = NavType.StringType })
                    ) { entry ->
                        val imageId = entry.arguments?.getString("imageId").orEmpty()
                        LessonReaderScreen(
                            imageId = imageId,
                            allLessons = allLessons,
                            onBack = { navController.popBackStack() },
                            onMarkViewed = vm::markViewed,
                            onToggleBookmark = vm::toggleBookmark,
                            onToggleCompleted = vm::toggleCompleted,
                            onMarkReviewed = vm::markReviewed,
                            onOpenLesson = { nextId ->
                                navController.navigate(Routes.lesson(nextId)) {
                                    popUpTo(Routes.LESSON) { inclusive = true }
                                }
                            },
                            onOpenChartLab = { navigateTab(Routes.CHART_LAB) }
                        )
                    }

                    composable(Routes.STRATEGIES) {
                        StrategyLibraryScreen(
                            onOpenStrategy = { id -> navController.navigate(Routes.strategy(id)) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.STRATEGY_DETAIL,
                        arguments = listOf(navArgument("strategyId") { type = NavType.StringType })
                    ) { entry ->
                        val strategyId = entry.arguments?.getString("strategyId").orEmpty()
                        StrategyDetailScreen(
                            strategyId = strategyId,
                            allLessons = allLessons,
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.STRATEGY_BUILDER) {
                        StrategyBuilderScreen(
                            savedStrategies = customStrategies,
                            onSave = academyVm::saveCustomStrategy,
                            onDelete = academyVm::deleteCustomStrategy,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.ADVANCED_TA) {
                        AdvancedTaScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.MULTI_TIMEFRAME) {
                        MultiTimeframeScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.FUNDAMENTALS) {
                        FundamentalsScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.RISK_ACADEMY) {
                        RiskAcademyScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.KNOWLEDGE_GRAPH) {
                        KnowledgeGraphScreen(
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onOpenStrategy = { id -> navController.navigate(Routes.strategy(id)) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.LEARNING_PATHS) {
                        LearningPathsScreen(
                            onOpenLesson = { id -> navController.navigate(Routes.lesson(id)) },
                            onOpenStrategy = { id -> navController.navigate(Routes.strategy(id)) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.QUIZZES) {
                        QuizzesScreen(
                            pastResults = quizResults,
                            onSaveResult = academyVm::recordQuizResult,
                            onClearHistory = academyVm::clearQuizResults,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.CHART_REPLAY) {
                        ChartReplayScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.STRATEGY_COMPARE) {
                        StrategyCompareScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.BACKTESTING) {
                        JournalsScreen(
                            backtestEntries = backtestEntries,
                            tradeEntries = tradeEntries,
                            onAddEntry = academyVm::addJournalEntry,
                            onDeleteEntry = academyVm::deleteJournalEntry,
                            onBack = { navController.popBackStack() },
                            initialTab = 0
                        )
                    }

                    composable(Routes.TRADE_JOURNAL) {
                        JournalsScreen(
                            backtestEntries = backtestEntries,
                            tradeEntries = tradeEntries,
                            onAddEntry = academyVm::addJournalEntry,
                            onDeleteEntry = academyVm::deleteJournalEntry,
                            onBack = { navController.popBackStack() },
                            initialTab = 1
                        )
                    }

                    composable(Routes.GLOSSARY) {
                        GlossaryScreen(onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
