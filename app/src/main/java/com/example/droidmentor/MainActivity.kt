package com.example.droidmentor

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.droidmentor.ui.screens.About
import com.example.droidmentor.ui.screens.AllChats
import com.example.droidmentor.ui.screens.ChatScreen
import com.example.droidmentor.ui.screens.Easter
import com.example.droidmentor.ui.screens.Settings
import com.example.droidmentor.ui.screens.Sidebar
import com.example.droidmentor.ui.theme.DroidMentorTheme
import com.example.droidmentor.ui.viewmodels.AllChatsViewModel
import com.example.droidmentor.ui.viewmodels.SettingsViewModel
import com.example.droidmentor.ui.viewmodels.ChatViewModel
import com.example.droidmentor.ui.viewmodels.SidebarViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {
    private val dependencies: DependenciesContainer by lazy {
        application as DependenciesContainer
    }

    @SuppressLint("RestrictedApi")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        var firstTheme = ""
        runBlocking {
            firstTheme = dependencies.settingsRepository.theme.first()
        }
        setContent {
            DroidMentorTheme(
                initialTheme = firstTheme,
                dependencies.settingsRepository
            ) {
                val navController = rememberNavController()

                /*
                // PRINTS THE CURRENT NAVSTACK
                LaunchedEffect(navController) {
                    navController.currentBackStack.collect { entries ->
                        val routes = entries.mapNotNull { it.destination.route }
                        Log.d("NavStack", routes.joinToString(" -> "))
                    }
                }*/

                NavHost(
                    navController,
                    startDestination = Navigation.NewChat.route,
                    modifier = Modifier.background(MaterialTheme.colorScheme.background),
                    ) {
                    composable(
                        Navigation.NewChat.route) {
                        val vm: ChatViewModel = viewModel(
                            factory = ChatViewModel.factory(
                                chatRepository = dependencies.chatRepository,
                                clipboard = dependencies.clipboardManager,
                                msgRepository = dependencies.msgRepository,
                                aiService = dependencies.aiService,
                                dataStoreRepo = dependencies.settingsRepository
                            )
                        )
                        ChatScreen(
                            viewModel = vm,
                            onOpenSidebar = {
                                navController.navigate(Navigation.Sidebar.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(Navigation.Chat.route, arguments = listOf(
                        navArgument(Navigation.CHAT_ID_KEY) {
                            type = NavType.StringType
                        }
                    )) { backStackEntry ->
                        val index = backStackEntry.arguments?.getString(Navigation.CHAT_ID_KEY) ?: return@composable
                        val vm: ChatViewModel = viewModel(
                            factory = ChatViewModel.factory(
                                chatRepository = dependencies.chatRepository,
                                clipboard = dependencies.clipboardManager,
                                msgRepository = dependencies.msgRepository,
                                aiService = dependencies.aiService,
                                dataStoreRepo = dependencies.settingsRepository
                            )
                        )
                        ChatScreen(
                            viewModel = vm,
                            onOpenSidebar = {
                                navController.navigate(Navigation.Sidebar.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(Navigation.AllChats.route) {
                        val vm: AllChatsViewModel = viewModel(
                            factory = AllChatsViewModel.factory(
                                chatRepository = dependencies.chatRepository
                            )
                        )

                        AllChats(
                            viewModel = vm,
                            onOpenSidebar = {
                                navController.navigate(Navigation.Sidebar.route) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenNewChat = {
                                navController.navigate(Navigation.NewChat.route) {
                                    popUpTo(Navigation.NewChat.route) {
                                        inclusive = true
                                    }
                                }
                            },
                            onOpenChat = { id ->
                                navController.navigate(Navigation.Chat.createRoute(id)) {
                                    popUpTo(Navigation.NewChat.route)
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(
                        Navigation.Sidebar.route,
                        enterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { -it },
                                animationSpec = tween(durationMillis = 700)
                            )},
                        exitTransition = { slideOutHorizontally(
                            targetOffsetX  = { -it },
                            animationSpec = tween(durationMillis = 700)
                        )}) {

                        val vm: SidebarViewModel = viewModel(
                            factory = SidebarViewModel.factory(
                                chatRepository = dependencies.chatRepository
                            )
                        )

                        Sidebar(
                            viewModel = vm,
                            onCloseSidebar = {
                                navController.safePopBackStack()
                            },
                            onOpenNewChat = {
                                navController.navigate(Navigation.NewChat.route) {
                                    popUpTo(Navigation.NewChat.route) {
                                        inclusive = true
                                    }
                                }
                            },
                            onOpenSettings = {
                                navController.navigate(Navigation.Settings.route) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAllChats = {
                                navController.navigate(Navigation.AllChats.route) {
                                    popUpTo(Navigation.NewChat.route)
                                    launchSingleTop = true
                                }
                            },
                            onOpenChat = { id ->
                                navController.navigate(Navigation.Chat.createRoute(id)) {
                                    popUpTo(Navigation.NewChat.route)
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(Navigation.About.route) {
                        About(
                            onBack = {
                                navController.safePopBackStack()
                            }
                        )
                    }
                    composable(
                        Navigation.Settings.route,
                        enterTransition = { slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(700)
                        )},
                        exitTransition = { slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = tween(700)
                            )
                        }) {

                        Settings(
                            viewModel = viewModel(
                                factory = SettingsViewModel.factory(
                                    settingsRepository = dependencies.settingsRepository,
                                    aiService = dependencies.aiService
                                )
                            ),
                            onBack = {
                                navController.safePopBackStack()
                            },
                            onEasterEgg = {
                                navController.navigate(Navigation.Easter.route) {
                                    launchSingleTop = true
                                }
                            },
                            onOpenAbout = {
                                navController.navigate(Navigation.About.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable(
                        Navigation.Easter.route,
                        enterTransition = { scaleIn(tween(1000)) },
                        exitTransition = { scaleOut(tween(1000)) }) {
                        Easter(
                            settingsRepo = dependencies.settingsRepository,
                            onBack = {
                                navController.safePopBackStack()
                            }
                        )
                    }
                }

            }
        }
    }
}
