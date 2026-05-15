package com.nammapustaka

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.nammapustaka.navigation.AppNavHost
import com.nammapustaka.notifications.OverdueNotificationWorker
import com.nammapustaka.ui.screens.LoginScreen
import com.nammapustaka.ui.theme.BgColor
import com.nammapustaka.ui.theme.NammaPustakaTheme
import com.nammapustaka.viewmodel.LibraryViewModel

class MainActivity : ComponentActivity() {

    private val vm: LibraryViewModel by viewModels()

    // Permission launcher for Android 13+
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            // Schedule daily overdue notification at 8 AM
            OverdueNotificationWorker.schedule(this)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request notification permission & schedule
        setupNotifications()
        // Test notification instantly
        val testRequest = androidx.work.OneTimeWorkRequestBuilder<
                com.nammapustaka.notifications.OverdueNotificationWorker>()
            .build()
        androidx.work.WorkManager.getInstance(this).enqueue(testRequest)

        setContent {
            NammaPustakaTheme {
                Surface(
                    Modifier.fillMaxSize().background(BgColor)
                ) {
                    val session by vm.session.collectAsState()

                    if (session == null) {
                        LoginScreen { role, credential, name, className ->
                            vm.login(role, credential, name, className)
                        }
                    } else {
                        AppNavHost(
                            session  = session!!,
                            vm       = vm,
                            onLogout = { vm.logout() }
                        )
                    }
                }
            }
        }
    }

    private fun setupNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ needs explicit permission
            when {
                ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    OverdueNotificationWorker.schedule(this)
                }
                else -> {
                    notificationPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                }
            }
        } else {
            // Android 12 and below — no permission needed
            OverdueNotificationWorker.schedule(this)
        }
    }
}