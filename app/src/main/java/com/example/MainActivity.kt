package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.screens.IntroScreen
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.CollageScreen
import com.example.utils.SoundManager
import com.example.ui.screens.GalleryScreen
import com.example.data.DatabaseProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        SoundManager.init(this)
        DatabaseProvider.init(this)
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ComicAppNavHost()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        SoundManager.release()
    }
}

@Composable
fun ComicAppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "intro",
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(500)
            ) + fadeIn(tween(500))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(500)
            ) + fadeOut(tween(500))
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(500)
            ) + fadeIn(tween(500))
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(500)
            ) + fadeOut(tween(500))
        }
    ) {
        composable("intro") { IntroScreen(navController) }
        composable(
            route = "camera?layout={layout}",
            arguments = listOf(
                androidx.navigation.navArgument("layout") { 
                    type = androidx.navigation.NavType.StringType
                    defaultValue = "SINGLE" 
                }
            )
        ) { backStackEntry ->
            val layout = backStackEntry.arguments?.getString("layout") ?: "SINGLE"
            CameraScreen(navController, layout)
        }
        composable(
            route = "editor/{fileName}?layout={layout}",
            arguments = listOf(
                androidx.navigation.navArgument("layout") { 
                    type = androidx.navigation.NavType.StringType
                    defaultValue = "SINGLE" 
                }
            )
        ) { backStackEntry -> 
            val fileName = backStackEntry.arguments?.getString("fileName") ?: ""
            val layout = backStackEntry.arguments?.getString("layout") ?: "SINGLE"
            EditorScreen(navController, fileName, layout) 
        }
        composable("collage") { CollageScreen(navController) }
        composable("gallery") { GalleryScreen(navController) }
    }
}
