package com.ccnpguide.ebook.ui

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ccnpguide.ebook.ui.components.PaywallSheet
import com.ccnpguide.ebook.ui.screens.BookmarksNotesScreen
import com.ccnpguide.ebook.ui.screens.LibraryScreen
import com.ccnpguide.ebook.ui.screens.QuickRefScreen
import com.ccnpguide.ebook.ui.screens.QuizHubScreen
import com.ccnpguide.ebook.ui.screens.QuizSessionScreen
import com.ccnpguide.ebook.ui.screens.ReaderScreen
import com.ccnpguide.ebook.ui.theme.EmeraldUnlocked
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CcnpApp(viewModel: CcnpViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isFullScreenRoute = currentDestination?.hasRoute<ReaderRoute>() == true ||
        currentDestination?.hasRoute<QuizSessionRoute>() == true

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val billingMsg = uiState.razorpayState.statusMessage ?: uiState.billingState.statusMessage
    LaunchedEffect(billingMsg, uiState.showPaywallSheet) {
        if (!billingMsg.isNullOrBlank() && !uiState.showPaywallSheet) {
            snackbarHostState.showSnackbar(billingMsg)
            viewModel.clearBillingMessage()
        }
    }

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = if (isFullScreenRoute) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (!isFullScreenRoute) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = "CCNP Guide",
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        actions = {
                            if (uiState.isFullUnlocked) {
                                Surface(
                                    color = EmeraldUnlocked.copy(alpha = 0.14f),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.padding(end = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Full access unlocked",
                                        tint = EmeraldUnlocked,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = viewModel::openPaywall,
                                    modifier = Modifier.testTag("topbar_unlock_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LockOpen,
                                        contentDescription = "Unlock full combo for ₹149",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            },
            bottomBar = {
                if (!isFullScreenRoute && !useNavigationRail) {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute<LibraryRoute>() == true,
                            onClick = { navigateTopLevel(LibraryRoute) },
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = "Library"
                                )
                            },
                            label = { Text("Library") },
                            modifier = Modifier.testTag("nav_library")
                        )
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute<QuizRoute>() == true,
                            onClick = { navigateTopLevel(QuizRoute) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Quiz,
                                    contentDescription = "Chapter Quizzes"
                                )
                            },
                            label = { Text("Quiz") },
                            modifier = Modifier.testTag("nav_quiz")
                        )
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute<QuickRefRoute>() == true,
                            onClick = { navigateTopLevel(QuickRefRoute) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Terminal,
                                    contentDescription = "CLI Reference"
                                )
                            },
                            label = { Text("CLI Ref") },
                            modifier = Modifier.testTag("nav_reference")
                        )
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute<BookmarksRoute>() == true,
                            onClick = { navigateTopLevel(BookmarksRoute) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmarks,
                                    contentDescription = "Bookmarks and Notes"
                                )
                            },
                            label = { Text("Bookmarks") },
                            modifier = Modifier.testTag("nav_notes")
                        )
                    }
                }
            }
        ) { innerPadding ->
            val appliedPadding = if (isFullScreenRoute) PaddingValues(0.dp) else innerPadding
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(appliedPadding)
            ) {
                if (!isFullScreenRoute && useNavigationRail) {
                    NavigationRail {
                        NavigationRailItem(
                            selected = currentDestination?.hasRoute<LibraryRoute>() == true,
                            onClick = { navigateTopLevel(LibraryRoute) },
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = "Library"
                                )
                            },
                            label = { Text("Library") },
                            modifier = Modifier.testTag("nav_library")
                        )
                        NavigationRailItem(
                            selected = currentDestination?.hasRoute<QuizRoute>() == true,
                            onClick = { navigateTopLevel(QuizRoute) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Quiz,
                                    contentDescription = "Chapter Quizzes"
                                )
                            },
                            label = { Text("Quiz") },
                            modifier = Modifier.testTag("nav_quiz")
                        )
                        NavigationRailItem(
                            selected = currentDestination?.hasRoute<QuickRefRoute>() == true,
                            onClick = { navigateTopLevel(QuickRefRoute) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Terminal,
                                    contentDescription = "CLI Reference"
                                )
                            },
                            label = { Text("CLI Ref") },
                            modifier = Modifier.testTag("nav_reference")
                        )
                        NavigationRailItem(
                            selected = currentDestination?.hasRoute<BookmarksRoute>() == true,
                            onClick = { navigateTopLevel(BookmarksRoute) },
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmarks,
                                    contentDescription = "Bookmarks and Notes"
                                )
                            },
                            label = { Text("Bookmarks") },
                            modifier = Modifier.testTag("nav_notes")
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = LibraryRoute,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable<LibraryRoute> {
                            LibraryScreen(
                                uiState = uiState,
                                onOpenPage = { pageIndex ->
                                    navController.navigate(ReaderRoute(pageIndex))
                                },
                                onStartQuiz = { chapterId ->
                                    navController.navigate(QuizSessionRoute(chapterId))
                                },
                                onSelectBook = viewModel::selectLibraryBook,
                                onSearchChange = viewModel::updateSearchQuery,
                                onToggleChapterDone = viewModel::toggleChapterCompleted,
                                onOpenPaywall = viewModel::openPaywall
                            )
                        }
                        composable<QuizRoute> {
                            QuizHubScreen(
                                uiState = uiState,
                                onStartQuiz = { chapterId ->
                                    navController.navigate(QuizSessionRoute(chapterId))
                                },
                                onOpenPaywall = viewModel::openPaywall
                            )
                        }
                        composable<QuickRefRoute> {
                            QuickRefScreen(
                                isFullUnlocked = uiState.isFullUnlocked,
                                onOpenPage = { pageIndex ->
                                    navController.navigate(ReaderRoute(pageIndex))
                                },
                                onOpenPaywall = viewModel::openPaywall,
                                onShowMessage = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                        composable<BookmarksRoute> {
                            BookmarksNotesScreen(
                                uiState = uiState,
                                onOpenPage = { pageIndex ->
                                    navController.navigate(ReaderRoute(pageIndex))
                                },
                                onRemoveBookmark = viewModel::toggleBookmark,
                                onSaveNote = viewModel::saveNote,
                                onDeleteNote = viewModel::deleteNote,
                                onOpenPaywall = viewModel::openPaywall
                            )
                        }
                        composable<ReaderRoute> { entry ->
                            val route = entry.toRoute<ReaderRoute>()
                            ReaderScreen(
                                initialPageIndex = route.pageIndex,
                                uiState = uiState,
                                onRenderPage = viewModel::renderPdfPage,
                                onPageChanged = viewModel::updateLastReadPage,
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onSaveNote = viewModel::saveNote,
                                onCycleTheme = viewModel::cycleReaderTheme,
                                onToggleChapterDone = viewModel::toggleChapterCompleted,
                                onOpenPaywall = viewModel::openPaywall,
                                onRestorePurchase = viewModel::restorePurchase
                            )
                        }
                        composable<QuizSessionRoute> { entry ->
                            val route = entry.toRoute<QuizSessionRoute>()
                            QuizSessionScreen(
                                chapterId = route.chapterId,
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onOpenPdfPage = { pageIndex ->
                                    navController.navigate(ReaderRoute(pageIndex))
                                },
                                onOpenPaywall = viewModel::openPaywall,
                                onQuizCompleted = viewModel::recordQuizResult
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showPaywallSheet) {
        PaywallSheet(
            billingState = uiState.billingState,
            razorpayState = uiState.razorpayState,
            isFullUnlocked = uiState.isFullUnlocked,
            isPendingPurchase = uiState.isPendingPurchase,
            onDismiss = viewModel::dismissPaywall,
            onRazorpayBuyClick = {
                val activity = context as? Activity
                if (activity != null) {
                    viewModel.purchaseViaRazorpay(activity)
                }
            },
            onGooglePlayBuyClick = {
                val activity = context as? Activity
                if (activity != null) {
                    viewModel.purchaseFullCombo(activity)
                }
            },
            onRestoreClick = viewModel::restorePurchase
        )
    }
}
