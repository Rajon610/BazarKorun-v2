package com.example.util

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

private const val TAG_IN_APP_UPDATE = "InAppUpdate"

@Composable
fun InAppUpdateHost(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val appUpdateManager = remember(context) {
        runCatching { AppUpdateManagerFactory.create(context.applicationContext) }.getOrNull()
    }

    var isUpdateReadyToInstall by remember { mutableStateOf(false) }
    var hasStartedFlexibleFlow by remember { mutableStateOf(false) }

    val updateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        Log.d(TAG_IN_APP_UPDATE, "In-app update flow resultCode=${result.resultCode}")
    }

    val checkForUpdates: (allowNewPrompt: Boolean) -> Unit = remember(appUpdateManager) {
        { allowNewPrompt ->
            val manager = appUpdateManager
            if (manager != null) {
                manager.appUpdateInfo.addOnSuccessListener { info ->
                    when {
                        info.installStatus() == InstallStatus.DOWNLOADED -> {
                            isUpdateReadyToInstall = true
                        }
                        info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                            runCatching {
                                manager.startUpdateFlowForResult(
                                    info,
                                    updateLauncher,
                                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                                )
                            }.onFailure { err ->
                                Log.w(TAG_IN_APP_UPDATE, "Resume immediate update failed", err)
                            }
                        }
                        allowNewPrompt &&
                            !hasStartedFlexibleFlow &&
                            info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                            val options = when {
                                info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) ->
                                    AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE) ->
                                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build()
                                else -> null
                            }
                            if (options != null) {
                                hasStartedFlexibleFlow = true
                                runCatching {
                                    manager.startUpdateFlowForResult(info, updateLauncher, options)
                                }.onFailure { err ->
                                    Log.w(TAG_IN_APP_UPDATE, "Start update flow failed", err)
                                }
                            }
                        }
                    }
                }.addOnFailureListener { err ->
                    // Expected on sideloaded debug builds or devices without Google Play Store
                    Log.d(TAG_IN_APP_UPDATE, "Play update check unavailable: ${err.message}")
                }
            }
        }
    }

    DisposableEffect(appUpdateManager) {
        val manager = appUpdateManager
        val listener = InstallStateUpdatedListener { state ->
            if (state.installStatus() == InstallStatus.DOWNLOADED) {
                isUpdateReadyToInstall = true
            }
        }
        manager?.registerListener(listener)
        onDispose {
            manager?.unregisterListener(listener)
        }
    }

    LaunchedEffect(appUpdateManager) {
        checkForUpdates(true)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        checkForUpdates(false)
    }

    Box(modifier = modifier.fillMaxSize()) {
        content()

        AnimatedVisibility(
            visible = isUpdateReadyToInstall,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("in_app_update_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "অ্যাপের নতুন আপডেট প্রস্তুত",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "স্বয়ংক্রিয়ভাবে আপডেট সম্পন্ন করতে রিস্টার্ট করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            isUpdateReadyToInstall = false
                            appUpdateManager?.completeUpdate()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("in_app_update_restart_button")
                    ) {
                        Text("আপডেট করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
