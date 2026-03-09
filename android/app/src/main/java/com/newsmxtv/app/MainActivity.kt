package com.newsmxtv.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.google.firebase.messaging.FirebaseMessaging
import com.newsmxtv.app.data.local.TokenStorage
import com.newsmxtv.app.data.remote.NotificationsApi
import com.newsmxtv.app.ui.navigation.AppNavHost
import com.newsmxtv.app.ui.navigation.Routes
import com.newsmxtv.app.ui.theme.NewsMxTvTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var tokenStorage: TokenStorage
    @Inject lateinit var notificationsApi: NotificationsApi

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        askNotificationPermission()
        registerFcmToken()

        val startDestination = if (tokenStorage.hasTokens()) Routes.HOME else Routes.LOGIN
        val deepLinkSlug = intent?.getStringExtra("articleSlug")

        setContent {
            NewsMxTvTheme {
                val navController = rememberNavController()
                AppNavHost(
                    navController = navController,
                    startDestination = startDestination,
                )
                // Navegar al articulo si viene de una notificacion
                if (deepLinkSlug != null && tokenStorage.hasTokens()) {
                    navController.navigate(Routes.articleDetail(deepLinkSlug))
                }
            }
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun registerFcmToken() {
        if (!tokenStorage.hasTokens()) return
        FirebaseMessaging.getInstance().token.addOnSuccessListener { fcmToken ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    notificationsApi.registerDevice(
                        mapOf("token" to fcmToken, "platform" to "android")
                    )
                } catch (_: Exception) { }
            }
        }
    }
}
