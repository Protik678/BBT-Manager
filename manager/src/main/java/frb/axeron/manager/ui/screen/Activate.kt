package frb.axeron.manager.ui.screen

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import frb.axeron.manager.ui.component.AxPanelShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Adb
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import androidx.compose.material3.VerticalDivider
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import frb.axeron.adb.AdbPairingService
import frb.axeron.adb.util.AdbEnvironment
import frb.axeron.adb.util.DeveloperSettings
import frb.axeron.manager.data.BuildBetterMetadata
import frb.axeron.manager.data.SettingsAccess
import frb.axeron.api.core.AxeronSettings
import frb.axeron.api.core.Starter
import frb.axeron.manager.R
import frb.axeron.manager.adb.ActivationLog
import frb.axeron.manager.adb.AdbStateInfo
import frb.axeron.manager.adb.OtgActivator
import frb.axeron.manager.ui.component.AxCard
import frb.axeron.manager.ui.component.AxOptionsSheet
import frb.axeron.manager.ui.component.AxTopAppBar
import frb.axeron.manager.ui.component.ConfirmResult
import frb.axeron.manager.ui.component.IconBadge
import frb.axeron.manager.ui.component.SectionHeader
import frb.axeron.manager.ui.component.StatusPill
import frb.axeron.manager.ui.component.axPanel
import frb.axeron.manager.ui.component.rememberConfirmDialog
import frb.axeron.manager.ui.component.rememberReigniteSheet
import frb.axeron.manager.ui.util.ClipboardUtil
import frb.axeron.manager.ui.viewmodel.ActivateViewModel
import frb.axeron.manager.ui.viewmodel.ActivateViewModel.ConnectionStage
import frb.axeron.manager.ui.viewmodel.SettingsViewModel
import frb.axeron.manager.ui.viewmodel.ViewModelGlobal
import frb.axeron.server.Mode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.compatibility.DeviceCompatibility

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>
@Composable
fun ActivateScreen(navigator: DestinationsNavigator, viewModelGlobal: ViewModelGlobal) {
    val activateViewModel = viewModelGlobal.activateViewModel
    val settingsViewModel = viewModelGlobal.settingsViewModel
    val axeronInfo = activateViewModel.axeronInfo
    val context = LocalContext.current

    // One output sheet for every activation method on this screen.
    val runner = rememberActivationRunner()

    // Close automatically only when an activation done here brings the server up. Opening this
    // screen while the server already runs (from the Home status card) must not bounce back.
    var sawInactive by remember {
        mutableStateOf(!(axeronInfo.isRunning() && !axeronInfo.isNeedUpdate()))
    }
    // Hoisted so the auto-pop can wait for it: on an OTG *target* the server comes up while the
    // sheet is open, and its success countdown should be seen first.
    var otgSheetOpen by remember { mutableStateOf(false) }
    var logsSheetOpen by remember { mutableStateOf(false) }
    var troubleshootSheetOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        activateViewModel.refreshDiagnostics(context)
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        DisposableEffect(Unit) {
            val stopMdns = activateViewModel.observeMdnsPorts(context)
            onDispose { stopMdns() }
        }
    }

    // While a sheet is open (incl. its success countdown) the pop waits for it to close.
    LaunchedEffect(axeronInfo, runner.visible, otgSheetOpen, logsSheetOpen, troubleshootSheetOpen) {
        val ready = axeronInfo.isRunning() && !axeronInfo.isNeedUpdate()
        if (!ready) {
            sawInactive = true
        } else if (sawInactive && !runner.visible && !otgSheetOpen && !logsSheetOpen && !troubleshootSheetOpen) {
            navigator.popBackStack()
        }
    }

    // ADB-over-TCP can be switched on/off while this screen is open (TCP mode, OTG, Stop TCP,
    // a PC's `adb tcpip`), so re-read the port instead of sampling it once.
    val tcpPort by produceState(AdbEnvironment.getAdbTcpPort()) {
        while (true) {
            delay(2000)
            activateViewModel.refreshDiagnostics(context)
            value = withContext(Dispatchers.IO) { AdbEnvironment.getAdbTcpPort() }
        }
    }

    if (logsSheetOpen) {
        ActivationLogViewerSheet(onDismiss = { logsSheetOpen = false })
    }
    if (troubleshootSheetOpen) {
        ActivationTroubleshootSheet(
            activateViewModel = activateViewModel,
            tcpPort = tcpPort,
            onDismiss = { troubleshootSheetOpen = false }
        )
    }

    Scaffold(
        topBar = {
            AxTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.activate),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navigator.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                // Padding inside the scroll lets content pass under the fading top bar.
                .padding(
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    bottom = paddingValues.calculateBottomPadding() + 16.dp
                )
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (DeviceCompatibility.isMiui()) {
                val notifStyle = Settings.System.getInt(
                    context.contentResolver,
                    "status_bar_notification_style",
                    1
                )
                if (notifStyle != 1) MiuiNotificationWarning()
            }

            SettingsAccessCard()

            ConnectionOverviewCard(
                activateViewModel = activateViewModel,
                tcpPort = tcpPort,
                runner = runner,
                onViewLogs = { logsSheetOpen = true },
                onTroubleshoot = { troubleshootSheetOpen = true },
                onRefreshPlugins = { viewModelGlobal.pluginViewModel.fetchModuleList() }
            )

            ActivateSectionHeader(stringResource(R.string.activate_section_this_device))
            // Always shown: it also holds the TCP mode/port settings, which matter before TCP is on.
            TcpDebuggingCard(activateViewModel, settingsViewModel, tcpPort, runner)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WirelessDebuggingCard(activateViewModel, runner)
            }
            RootCard(activateViewModel, runner)

            ActivateSectionHeader(stringResource(R.string.activate_section_other_device))
            OtgCard(showSheet = otgSheetOpen, onShowSheetChange = { otgSheetOpen = it })
            ComputerCard()
        }
    }
}

/** Whether the app can write Secure/Global and System settings by itself, in one line. */
@Composable
private fun SettingsAccessCard() {
    val context = LocalContext.current
    val access by produceState(
        SettingsAccess.canWriteSecure(context) to SettingsAccess.canWriteSystem(context)
    ) {
        while (true) {
            delay(2000)
            value = SettingsAccess.canWriteSecure(context) to SettingsAccess.canWriteSystem(context)
        }
    }

    AxCard {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AccessItem(R.string.activate_access_secure, access.first, Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(20.dp))
            AccessItem(R.string.activate_access_system, access.second, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AccessItem(@StringRes label: Int, granted: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = stringResource(label), style = MaterialTheme.typography.bodyMedium)
        StatusPill(
            text = stringResource(
                if (granted) R.string.activate_access_granted else R.string.activate_access_missing
            ),
            color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun ActivateSectionHeader(text: String) {
    SectionHeader(text = text, modifier = Modifier.padding(top = 8.dp))
}

/** Shared frame for every activation method: icon badge, title and description, then actions. */
@Composable
private fun ActivationMethodCard(
    icon: ImageVector,
    title: String,
    description: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    headerTrailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    AxCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(imageVector = icon, tint = tint)
                Spacer(Modifier.width(12.dp))
                Text(
                    modifier = Modifier.weight(1f),
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (headerTrailing != null) {
                    Spacer(Modifier.width(8.dp))
                    headerTrailing()
                }
            }
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

/** Row of up to two equal-width actions: a tonal secondary one and a filled primary one. */
@Composable
private fun ActionRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
private fun ActionLabel(icon: ImageVector, text: String) {
    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(8.dp))
    Text(text = text, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun MiuiNotificationWarning() {
    ActivationMethodCard(
        icon = Icons.Outlined.NotificationsActive,
        title = stringResource(R.string.notification_warn_miui_2),
        description = stringResource(R.string.notification_warn_miui),
        tint = MaterialTheme.colorScheme.error
    )
}

/**
 * A starter that ran isn't proof of success: only call it done once the server binds back,
 * otherwise report a failure that points at the log.
 */
private suspend fun ActivateViewModel.awaitServer(
    success: String,
    timeout: String,
    timeoutMs: Long = 10_000
): ActivationStatus {
    ActivationLog.info("Waiting for the BBT Manager server to connect…")
    awaitRunning(timeoutMs)
    val up = activateStatus is ActivateViewModel.ActivateStatus.Running ||
            activateStatus is ActivateViewModel.ActivateStatus.NeedExtraStep
    return if (up) {
        ActivationLog.success("BBT Manager server connected")
        ActivationStatus.Success(success)
    } else {
        ActivationLog.error("No connection from the BBT Manager server after ${timeoutMs / 1000} s")
        ActivationStatus.Failed(timeout)
    }
}

/**
 * ADB over TCP in one card: the TCP mode switch next to the title, the port while TCP mode is on,
 * and connect/stop actions while adbd actually listens on TCP ([tcpPort] > 0).
 */
@Composable
fun TcpDebuggingCard(
    activateViewModel: ActivateViewModel,
    settings: SettingsViewModel,
    tcpPort: Int,
    runner: ActivationRunner
) {
    val context = LocalContext.current
    val tcpTitle = stringResource(R.string.tcp_debugging)
    val stopTitle = stringResource(R.string.activation_tcp_stop)
    val success = stringResource(R.string.activate_success)
    val timeout = stringResource(R.string.activation_server_timeout)

    // Connect over adbd's current TCP port; startAdbClient moves adbd to the configured port
    // first when they differ, then runs the starter.
    val connectTcp: () -> Unit = {
        runner.run(tcpTitle) {
            try {
                val ai = activateViewModel.startAdbTcp(context)
                if (ai is AdbStateInfo.Success) {
                    activateViewModel.awaitServer(success, timeout)
                } else {
                    ActivationStatus.Failed(ai.message)
                }
            } finally {
                activateViewModel.setTryToActivate(false)
            }
        }
    }

    // A config change applies at once: adbd on TCP at another port gets switched over and the
    // server restarted on it, instead of waiting for the next activation.
    val applyIfPortDiffers: () -> Unit = {
        val configured = settings.tcpPortInt
        if (settings.isTcpModeEnabled && tcpPort > 0 && configured != null && configured != tcpPort) connectTcp()
    }

    ActivationMethodCard(
        icon = Icons.Outlined.Adb,
        title = tcpTitle,
        description = stringResource(R.string.tcp_mode_desc) +
                if (tcpPort > 0) "\n" + stringResource(R.string.tcp_port_value, tcpPort) else "",
        headerTrailing = {
            Switch(
                checked = settings.isTcpModeEnabled,
                onCheckedChange = {
                    settings.setTcpMode(it)
                    applyIfPortDiffers()
                }
            )
        }
    ) {
        AnimatedVisibility(settings.isTcpModeEnabled) {
            TcpPortField(settings, tcpPort, onApply = applyIfPortDiffers)
        }

        // TCP is up but TCP mode is off: the next wireless activation switches adbd back to USB.
        AnimatedVisibility(!settings.isTcpModeEnabled && tcpPort > 0) {
            TcpWillStopNotice()
        }

        if (tcpPort > 0) ActionRow {
            FilledTonalButton(
                modifier = Modifier.weight(1f),
                onClick = {
                    runner.run(stopTitle) {
                        var outcome: AdbStateInfo? = null
                        activateViewModel.stopAdbTcp(context) { outcome = it }
                        when (val ai = outcome) {
                            is AdbStateInfo.Success -> ActivationStatus.Success(ai.message)
                            null -> ActivationStatus.Failed("No result")
                            else -> ActivationStatus.Failed(ai.message)
                        }
                    }
                }
            ) {
                ActionLabel(Icons.Filled.Stop, stringResource(R.string.stop_tcp_debugging))
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = connectTcp
            ) {
                // Restart icon when adbd listens on a different port than the configured one.
                ActionLabel(
                    if (tcpPort != AxeronSettings.getTcpPort()) Icons.Filled.RestartAlt
                    else Icons.Filled.PlayArrow,
                    stringResource(R.string.connect_tcp_debugging)
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.R)
@Composable
fun WirelessDebuggingCard(activateViewModel: ActivateViewModel, runner: ActivationRunner) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val wirelessTitle = stringResource(R.string.activate_by_wireless)
    val success = stringResource(R.string.activate_success)
    val timeout = stringResource(R.string.activation_server_timeout)
    val pairingStarted = stringResource(R.string.activation_pairing_started)

    /** One wireless attempt; from the Start button a failure falls back to pairing. */
    fun startWireless(pairOnFailure: Boolean) = runner.run(wirelessTitle) {
        try {
            when (val ai = activateViewModel.startAdbWireless(context)) {
                is AdbStateInfo.Success -> {
                    context.startService(AdbPairingService.stopIntent(context))
                    activateViewModel.awaitServer(success, timeout)
                }

                is AdbStateInfo.Failed -> if (pairOnFailure) {
                    ActivationLog.info("Not paired yet? Starting the pairing service — follow its notification")
                    activateViewModel.startPairingService(context)
                    // The attempt goes on in the notification, which starts the server itself:
                    // its outcome is this one's, so wait for the server as long as it can pair.
                    // Other methods aren't held back meanwhile.
                    activateViewModel.setTryToActivate(false)
                    activateViewModel.awaitServer(
                        success,
                        "${ai.message}\n$pairingStarted",
                        AdbPairingService.LIFETIME_MS
                    )
                } else {
                    ActivationStatus.Failed(ai.message)
                }

                else -> ActivationStatus.Failed(ai.message)
            }
        } finally {
            activateViewModel.setTryToActivate(false)
        }
    }

    LaunchedEffect(Unit) {
        activateViewModel.updateNotificationState(context)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        activateViewModel.updateNotificationState(context) // re-check after returning
    }

    val launcherDeveloper = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        scope.launch {
            delay(500)
            if (activateViewModel.axeronInfo.isRunning()) {
                activateViewModel.setTryToActivate(false)
                return@launch
            }
            startWireless(pairOnFailure = false)
        }
    }

    val dialogDeveloper = rememberConfirmDialog()
    val uriHandler = LocalUriHandler.current
    val stepByStepUrl = BuildBetterMetadata.WEBSITE_WIRELESS_GUIDE_URL

    var showManualPairing by remember { mutableStateOf(false) }
    var pairingCode by remember { mutableStateOf("") }
    var pairingPortText by remember { mutableStateOf("") }
    var connectPortText by remember { mutableStateOf("") }

    LaunchedEffect(activateViewModel.detectedPairingPort) {
        val p = activateViewModel.detectedPairingPort
        if (p > 0 && pairingPortText.isBlank()) {
            pairingPortText = p.toString()
        }
    }
    LaunchedEffect(activateViewModel.detectedConnectPort) {
        val c = activateViewModel.detectedConnectPort
        if (c > 0 && connectPortText.isBlank()) {
            connectPortText = c.toString()
        }
    }

    LaunchedEffect(activateViewModel.devSettings) {
        if (activateViewModel.devSettings) {
            val flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_NO_HISTORY or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS

            val candidates = DeveloperSettings.candidates(flags)
            val opened = candidates.any { runCatching { launcherDeveloper.launch(it) }.isSuccess }
            if (!opened) {
                Toast.makeText(context, "Tidak dapat membuka pengaturan", Toast.LENGTH_SHORT).show()
            }
            activateViewModel.setLaunchDevSettings(false)
        }
    }

    val title = stringResource(R.string.enable_wireless_debugging)
    val content = stringResource(R.string.enable_wireless_debugging_msg)
    val confirm = stringResource(R.string.open_developer_opt)
    val cancel = stringResource(R.string.cancel)
    val neutral = stringResource(R.string.step_by_step)

    ActivationMethodCard(
        icon = Icons.Outlined.Wifi,
        title = stringResource(R.string.activate_by_wireless),
        description = stringResource(R.string.activate_by_wireless_desc)
    ) {
        ActionRow {
            FilledTonalButton(
                modifier = Modifier.weight(1f),
                onClick = {
                    scope.launch {
                        when (
                            dialogDeveloper.awaitConfirm(
                                title = title,
                                content = content,
                                confirm = confirm,
                                dismiss = cancel,
                                neutral = neutral
                            )
                        ) {
                            ConfirmResult.Confirmed -> activateViewModel.setLaunchDevSettings(true)
                            ConfirmResult.Neutral -> uriHandler.openUri(stepByStepUrl)
                            else -> Unit
                        }
                    }
                }
            ) {
                ActionLabel(Icons.AutoMirrored.Filled.OpenInNew, stringResource(R.string.instruction))
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    if (!activateViewModel.isNotificationEnabled) {
                        launcher.launch(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                        )
                    } else {
                        startWireless(pairOnFailure = true)
                    }
                }
            ) {
                if (!activateViewModel.isNotificationEnabled) {
                    ActionLabel(Icons.Filled.Notifications, stringResource(R.string.enable_notification))
                } else {
                    ActionLabel(Icons.Filled.PlayArrow, stringResource(R.string.start_pairing))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Manual Pair & Connect (Code + Port)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(onClick = { showManualPairing = !showManualPairing }) {
                Icon(
                    imageVector = if (showManualPairing) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Toggle manual pairing"
                )
            }
        }

        AnimatedVisibility(showManualPairing) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Open Developer options -> Wireless debugging -> Pair device with pairing code, then enter the 6-digit code and port below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = pairingCode,
                        onValueChange = { v ->
                            if (v.all { it.isDigit() } && v.length <= 6) pairingCode = v
                        },
                        label = { Text("6-digit Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = pairingPortText,
                        onValueChange = { v ->
                            if (v.all { it.isDigit() } && v.length <= 5) pairingPortText = v
                        },
                        label = { Text("Pairing Port") },
                        placeholder = {
                            if (activateViewModel.detectedPairingPort > 0) {
                                Text(activateViewModel.detectedPairingPort.toString())
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = connectPortText,
                    onValueChange = { v ->
                        if (v.all { it.isDigit() } && v.length <= 5) connectPortText = v
                    },
                    label = { Text("Connection Port (optional if auto-detected)") },
                    placeholder = {
                        if (activateViewModel.detectedConnectPort > 0) {
                            Text("Detected: ${activateViewModel.detectedConnectPort}")
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                ActionRow {
                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = pairingCode.length == 6 && (pairingPortText.toIntOrNull() in 1024..65535),
                        onClick = {
                            val pPort = pairingPortText.toIntOrNull() ?: -1
                            val cPort = connectPortText.toIntOrNull()
                            runner.run("Wireless Pairing & Activation") {
                                val outcome = activateViewModel.pairAndConnectManual(
                                    context = context,
                                    pairingPort = pPort,
                                    pairingCode = pairingCode,
                                    connectPort = cPort
                                )
                                if (outcome is AdbStateInfo.Success) {
                                    activateViewModel.awaitServer(success, timeout)
                                } else {
                                    ActivationStatus.Failed(outcome.message)
                                }
                            }
                        }
                    ) {
                        ActionLabel(Icons.Filled.PlayArrow, "Pair & Start")
                    }

                    FilledTonalButton(
                        modifier = Modifier.weight(1f),
                        enabled = (connectPortText.toIntOrNull() in 1024..65535),
                        onClick = {
                            val cPort = connectPortText.toIntOrNull() ?: -1
                            runner.run("Connect ADB Port $cPort") {
                                val outcome = activateViewModel.connectToPortManual(context, cPort)
                                if (outcome is AdbStateInfo.Success) {
                                    activateViewModel.awaitServer(success, timeout)
                                } else {
                                    ActivationStatus.Failed(outcome.message)
                                }
                            }
                        }
                    ) {
                        ActionLabel(Icons.Outlined.Adb, "Connect Port")
                    }
                }
            }
        }
    }
}

@Composable
fun RootCard(activateViewModel: ActivateViewModel, runner: ActivationRunner) {
    val rootTitle = stringResource(R.string.activate_by_root)
    val failed = stringResource(R.string.failed_to_start)
    val success = stringResource(R.string.activate_success)
    val timeout = stringResource(R.string.activation_server_timeout)

    fun start(asShell: Boolean) = runner.run(rootTitle) {
        try {
            val state = if (asShell) activateViewModel.startRootAsShell()
            else activateViewModel.startRoot()
            when (state) {
                ActivateViewModel.ACTIVATE_SUCCESS -> activateViewModel.awaitServer(success, timeout)
                else -> ActivationStatus.Failed(failed)
            }
        } finally {
            activateViewModel.setTryToActivate(false)
        }
    }

    // Themed HTML (the old TextView ignored dark mode); the link stays tappable.
    val linkColor = MaterialTheme.colorScheme.primary
    val description = AnnotatedString.fromHtml(
        stringResource(
            R.string.activate_by_root_msg,
            "<b><a href=\"https://dontkillmyapp.com/\">Don't kill my app!</a></b>"
        ),
        linkStyles = TextLinkStyles(style = SpanStyle(color = linkColor))
    )

    AxCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(imageVector = Icons.Outlined.Security)
                Spacer(Modifier.width(12.dp))
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.activate_by_root),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ActionRow {
                FilledTonalButton(modifier = Modifier.weight(1f), onClick = { start(asShell = true) }) {
                    ActionLabel(Icons.Outlined.Terminal, stringResource(R.string.start_as_shell))
                }
                Button(modifier = Modifier.weight(1f), onClick = { start(asShell = false) }) {
                    ActionLabel(Icons.Filled.PlayArrow, stringResource(R.string.start))
                }
            }
        }
    }
}

@Composable
private fun OtgCard(showSheet: Boolean, onShowSheetChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val supported = remember { OtgActivator.isUsbHostSupported(context) }
    if (showSheet) {
        OtgActivationSheet(onDismissRequest = { onShowSheetChange(false) })
    }

    // Always available: a phone without USB host can still be the target.
    ActivationMethodCard(
        icon = Icons.Outlined.Usb,
        title = stringResource(R.string.activate_by_otg),
        description = stringResource(R.string.activate_by_otg_desc) +
                if (supported) "" else "\n" + stringResource(R.string.otg_target_only)
    ) {
        Button(modifier = Modifier.fillMaxWidth(), onClick = { onShowSheetChange(true) }) {
            ActionLabel(Icons.Filled.PlayArrow, stringResource(R.string.otg_open))
        }
    }
}

@Composable
fun ComputerCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dialogDeveloper = rememberConfirmDialog()
    val uriHandler = LocalUriHandler.current

    val shareLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { }

    val title = stringResource(R.string.view_command)
    val content = stringResource(R.string.view_command_message, Starter.adbCommand)
    val confirm = stringResource(R.string.copy)
    val dismiss = stringResource(R.string.cancel)
    val neutral = stringResource(R.string.send)
    val share = stringResource(R.string.share_command)
    val copied = stringResource(R.string.copied)

    ActivationMethodCard(
        icon = Icons.Outlined.Computer,
        title = stringResource(R.string.activate_by_computer),
        description = stringResource(R.string.activate_by_computer_desc)
    ) {
        ActionRow {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { uriHandler.openUri(BuildBetterMetadata.WEBSITE_ACTIVATE_URL) }
            ) {
                ActionLabel(Icons.AutoMirrored.Filled.OpenInNew, "Web Activate")
            }

            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    scope.launch {
                        when (
                            dialogDeveloper.awaitConfirm(
                                title = title,
                                content = content,
                                markdown = true,
                                confirm = confirm,
                                dismiss = dismiss,
                                neutral = neutral
                            )
                        ) {
                            ConfirmResult.Confirmed -> {
                                if (ClipboardUtil.put(context, Starter.adbCommand)) {
                                    Toast.makeText(context, copied, Toast.LENGTH_SHORT).show()
                                }
                            }

                            ConfirmResult.Neutral -> shareLauncher.launch(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, Starter.adbCommand)
                                    },
                                    share
                                )
                            )

                            else -> Unit
                        }
                    }
                }
            ) {
                ActionLabel(Icons.Outlined.Code, title)
            }
        }
    }
}

/**
 * The TCP mode port (moved here from Settings); its switch lives in the TCP card's header.
 * [onApply] runs after a save, and from the restart icon, to move adbd to the saved port.
 */
@Composable
private fun TcpPortField(settings: SettingsViewModel, activeTcpPort: Int, onApply: () -> Unit) {
    val focusManager = LocalFocusManager.current
    val reactivateToApply = stringResource(R.string.reactive_to_apply)

    var tcpPortText by remember { mutableStateOf(settings.tcpPortInt.toString()) }
    var isFocused by remember { mutableStateOf(false) }

    val portInt = tcpPortText.toIntOrNull()
    val isError = tcpPortText.isNotEmpty() && (portInt == null || portInt !in 1024..65535)

    TextField(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused },
        value = tcpPortText,
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() } && newValue.length <= 5) {
                tcpPortText = newValue
            }
        },
        label = { Text(stringResource(R.string.tcp_port)) },
        supportingText = if (isError) {
            {
                Text(
                    text = stringResource(R.string.invalid_port),
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else null,
        isError = isError,
        trailingIcon = {
            if (isFocused) {
                IconButton(
                    enabled = !isError && portInt != null,
                    onClick = {
                        portInt?.let {
                            settings.setTcpPort(it)
                            focusManager.clearFocus()
                            onApply()
                        }
                    }
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save TCP port")
                }
            } else if (activeTcpPort > 0 && settings.tcpPortInt != activeTcpPort) {
                // adbd still listens on the old port (the switch failed or was left): retry it.
                IconButton(onClick = onApply) {
                    Icon(Icons.Default.RestartAlt, contentDescription = reactivateToApply)
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = AxPanelShape,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}

/** Shown while TCP is up with TCP mode off: wireless activation will switch adbd back to USB. */
@Composable
private fun TcpWillStopNotice() {
    val tint = MaterialTheme.colorScheme.tertiary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .axPanel(tint.copy(alpha = 0.18f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.tcp_will_stop_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ConnectionOverviewCard(
    activateViewModel: ActivateViewModel,
    tcpPort: Int,
    runner: ActivationRunner,
    onViewLogs: () -> Unit,
    onTroubleshoot: () -> Unit,
    onRefreshPlugins: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reigniteSheet = rememberReigniteSheet()
    val axeronInfo = activateViewModel.axeronInfo
    val isRunning = axeronInfo.isRunning()
    val stage = activateViewModel.connectionStage

    val stageColor = when (stage) {
        ConnectionStage.SERVER_RUNNING,
        ConnectionStage.CONNECTED -> MaterialTheme.colorScheme.primary
        ConnectionStage.PAIRING,
        ConnectionStage.CONNECTING,
        ConnectionStage.STARTING_SERVER -> MaterialTheme.colorScheme.tertiary
        ConnectionStage.DISCONNECTED -> MaterialTheme.colorScheme.onSurfaceVariant
        ConnectionStage.CONNECTION_LOST,
        ConnectionStage.ACTIVATION_FAILED -> MaterialTheme.colorScheme.error
    }

    val executionModeText = when {
        !isRunning -> "Inactive"
        axeronInfo.serverInfo.getMode() == Mode.ROOT -> "Root (UID ${axeronInfo.serverInfo.uid})"
        else -> "ADB Shell (UID ${axeronInfo.serverInfo.uid})"
    }

    val adbConnectionText = when {
        tcpPort > 0 -> "TCP :$tcpPort"
        activateViewModel.detectedConnectPort > 0 -> "Wireless :${activateViewModel.detectedConnectPort}"
        isRunning -> "Active"
        else -> "Disconnected"
    }

    val wirelessText = when {
        Build.VERSION.SDK_INT < Build.VERSION_CODES.R -> "Android 11+ required"
        activateViewModel.isWirelessDebuggingEnabled ->
            if (activateViewModel.isWifiConnected) "Enabled (Wi-Fi connected)" else "Enabled (No Wi-Fi)"
        else -> "Disabled"
    }

    val shutdownTitle = stringResource(R.string.server_shutdown)
    val restartTitle = stringResource(R.string.server_restart)
    val successText = stringResource(R.string.activate_success)
    val timeoutText = stringResource(R.string.activation_server_timeout)

    AxCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(imageVector = Icons.Outlined.PowerSettingsNew, tint = stageColor)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Privilege & Connection Status",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL} • Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(text = stage.label, color = stageColor)
            }

            activateViewModel.lastErrorMessage?.takeIf {
                stage == ConnectionStage.ACTIVATION_FAILED || stage == ConnectionStage.CONNECTION_LOST
            }?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                DiagnosticRow("Wireless Debugging", wirelessText)
                DiagnosticRow("Pairing Status", activateViewModel.pairingState.label)
                DiagnosticRow("ADB Connection", adbConnectionText)
                DiagnosticRow(
                    "Server Status",
                    if (isRunning) "Running (PID ${axeronInfo.serverInfo.pid})" else "Stopped"
                )
                DiagnosticRow("Execution Mode", executionModeText)
                DiagnosticRow(
                    "Root Availability",
                    when (activateViewModel.rootAvailable) {
                        true -> "Detected (su available)"
                        false -> "Not detected (Shell mode)"
                        null -> "Checking…"
                    }
                )
            }

            ActionRow {
                if (!isRunning) {
                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = !activateViewModel.tryActivate,
                        onClick = {
                            runner.run("Start BBT Server") {
                                when {
                                    tcpPort > 0 -> {
                                        val ai = activateViewModel.startAdbTcp(context)
                                        if (ai is AdbStateInfo.Success) {
                                            activateViewModel.awaitServer(successText, timeoutText)
                                        } else {
                                            ActivationStatus.Failed(ai.message)
                                        }
                                    }
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                                            activateViewModel.isWirelessDebuggingEnabled -> {
                                        val ai = activateViewModel.startAdbWireless(context)
                                        if (ai is AdbStateInfo.Success) {
                                            activateViewModel.awaitServer(successText, timeoutText)
                                        } else {
                                            ActivationStatus.Failed(ai.message)
                                        }
                                    }
                                    activateViewModel.rootAvailable == true -> {
                                        val code = activateViewModel.startRoot()
                                        if (code == ActivateViewModel.ACTIVATE_SUCCESS) {
                                            activateViewModel.awaitServer(successText, timeoutText)
                                        } else {
                                            ActivationStatus.Failed("Root start failed")
                                        }
                                    }
                                    else -> {
                                        ActivationStatus.Failed(
                                            "Enable Wireless Debugging (or connect TCP/USB) and pair/start below."
                                        )
                                    }
                                }
                            }
                        }
                    ) {
                        ActionLabel(Icons.Filled.PlayArrow, "Start Server")
                    }
                } else {
                    FilledTonalButton(
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        onClick = {
                            scope.launch {
                                reigniteSheet.run(shutdownTitle) {
                                    activateViewModel.shutdownServer(it)
                                }
                            }
                        }
                    ) {
                        ActionLabel(Icons.Filled.Stop, "Stop Server")
                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            scope.launch {
                                val ok = reigniteSheet.run(restartTitle) {
                                    activateViewModel.restartServer(it)
                                }
                                if (ok) onRefreshPlugins()
                            }
                        }
                    ) {
                        ActionLabel(Icons.Filled.RestartAlt, "Restart Server")
                    }
                }
            }

            ActionRow {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onViewLogs
                ) {
                    ActionLabel(Icons.Outlined.Terminal, "View Logs")
                }
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onTroubleshoot
                ) {
                    ActionLabel(Icons.Outlined.Build, "Troubleshoot")
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActivationLogViewerSheet(onDismiss: () -> Unit) {
    val lines by ActivationLog.lines.collectAsState()
    AxOptionsSheet(
        title = "Activation Logs",
        onDismissRequest = onDismiss
    ) {
        if (lines.isEmpty()) {
            Text(
                text = "No activation logs recorded in this session yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            ActivationLogPanel(
                lines = lines,
                modifier = Modifier.height(300.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (lines.isNotEmpty()) {
                CopyLogButton(lines = lines, modifier = Modifier.weight(1f))
            }
            Button(modifier = Modifier.weight(1f), onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    }
}

@Composable
private fun ActivationTroubleshootSheet(
    activateViewModel: ActivateViewModel,
    tcpPort: Int,
    onDismiss: () -> Unit
) {
    AxOptionsSheet(
        title = "Connection Troubleshooting",
        onDismissRequest = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "1. Reboot Recovery: Android stops adbd and resets Wireless Debugging after a reboot. Re-enable Wireless Debugging and tap Start Server (or re-pair if the key prompt was cleared).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "2. Pairing Code vs Connection Port: The 6-digit pairing dialog uses a temporary pairing port. Once paired, Wireless Debugging connects over the main connection port shown on the Wireless debugging screen.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "3. Network Changes: Switching Wi-Fi networks disables Wireless Debugging on Android 11+. Reconnect Wi-Fi and re-enable Wireless Debugging.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "4. OEM Notification / Background Limits (MIUI/HyperOS/ColorOS): If inline notification pairing fails, use the in-app 'Manual Pair & Connect (Code + Port)' form inside the Wireless Debugging card.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Current state: Wi-Fi=${activateViewModel.isWifiConnected}, WirelessADB=${activateViewModel.isWirelessDebuggingEnabled}, TCPPort=${if (tcpPort > 0) tcpPort else "off"}, Root=${activateViewModel.rootAvailable == true}.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Button(modifier = Modifier.fillMaxWidth(), onClick = onDismiss) {
            Text(stringResource(R.string.close))
        }
    }
}
