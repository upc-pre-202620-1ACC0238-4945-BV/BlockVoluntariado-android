package com.example.blockvoluntariado

import android.os.Bundle
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalContext
import com.example.blockvoluntariado.core.ui.theme.LocalAppearanceState
import com.example.blockvoluntariado.core.ui.theme.rememberAppearanceState
import com.example.blockvoluntariado.core.ui.theme.withStoredLanguage
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.blockvoluntariado.Main.NavigationShared.MainScreen
import com.example.blockvoluntariado.core.ui.theme.BlockVoluntariadoTheme
import com.example.blockvoluntariado.feature.authOnboarding.navigation.AuthNavGraphRoute
import com.example.blockvoluntariado.feature.authOnboarding.navigation.MainAppRoute
import com.example.blockvoluntariado.feature.authOnboarding.navigation.authNavGraph
import com.example.blockvoluntariado.feature.authOnboarding.navigation.LoginRoute
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.withStoredLanguage())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appearance = rememberAppearanceState(LocalContext.current)
            SideEffect {
                val bars = WindowCompat.getInsetsController(window, window.decorView)
                bars.isAppearanceLightStatusBars = !appearance.darkMode
                bars.isAppearanceLightNavigationBars = !appearance.darkMode
            }
            CompositionLocalProvider(LocalAppearanceState provides appearance) {
                BlockVoluntariadoTheme(darkTheme = appearance.darkMode) {
                val rootNavController = rememberNavController()

                NavHost(
                    navController = rootNavController,
                    startDestination = AuthNavGraphRoute
                ) {
                    authNavGraph(
                        navController = rootNavController,
                        onAuthSuccess = {
                            rootNavController.navigate(MainAppRoute) {
                                popUpTo(AuthNavGraphRoute) { inclusive = true }
                            }
                        }
                    )


                    composable<MainAppRoute> {

                        MainScreen(
                            onLogout = {

                                rootNavController.navigate(LoginRoute) {

                                    popUpTo(MainAppRoute) {
                                        inclusive = true
                                    }

                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                }
                }
            }
        }
    }
}
