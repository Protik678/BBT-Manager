package frb.axeron.manager.ui.screen

import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderDelete
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import frb.axeron.manager.ui.component.AxTopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.AppearanceScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DeveloperScreenDestination
import com.ramcosta.composedestinations.generated.destinations.FlashScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ModuleStudioScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ProcessManagerScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SettingsEditorScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import frb.axeron.manager.BuildConfig
import frb.axeron.manager.R
import frb.axeron.manager.data.BuildBetterMetadata
import frb.axeron.manager.ui.util.ClipboardUtil
import frb.axeron.manager.ui.component.AxCard
import frb.axeron.manager.ui.component.AxCardShape
import frb.axeron.manager.ui.component.AxPanelShape
import frb.axeron.manager.ui.component.ConfirmResult
import frb.axeron.manager.ui.component.IconBadge
import frb.axeron.manager.ui.component.SectionHeader
import frb.axeron.manager.ui.component.SettingsDivider
import frb.axeron.manager.ui.component.SettingsGroup
import frb.axeron.manager.ui.component.SettingsRow
import frb.axeron.manager.ui.component.StatusPill
import frb.axeron.manager.ui.component.rememberConfirmDialog
import frb.axeron.manager.ui.util.LocalFloatingBarInset
import frb.axeron.manager.ui.viewmodel.ViewModelGlobal
import frb.axeron.shared.AxeronApiConstant
import frb.axeron.shared.PathHelper
import frb.axeron.server.ServerConstants
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>
@Composable
fun SettingsScreen(navigator: DestinationsNavigator, viewModelGlobal: ViewModelGlobal) {
    val activateViewModel = viewModelGlobal.activateViewModel
    val settings = viewModelGlobal.settingsViewModel
//    val privilegeViewModel = viewModelGlobal.privilegeViewModel
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    var showDevDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showQuickSettings by remember { mutableStateOf(false) }
    val confirmDialog = rememberConfirmDialog()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val context = LocalContext.current
    if (showQuickSettings) {
        QuickSettingsSheet(onDismissRequest = { showQuickSettings = false })
    }

    DeveloperInfo(
        showDevDialog
    ) {
        showDevDialog = false
    }

    if (showResetDialog) {
        ResetBottomSheet(
            onDismissRequest = { showResetDialog = false },
            isRoot = activateViewModel.axeronInfo.isRoot(),
            onReset = { rootMode, both ->
                showResetDialog = false
                navigator.navigate(FlashScreenDestination(FlashIt.FlashUninstall(rootMode, both)))
            }
        )
    }

    Scaffold(
        topBar = {
            AxTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.settings),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                actions = {
                    IconButton(
                        modifier = Modifier.padding(end = 5.dp),
                        onClick = {
                            showDevDialog = true
                        })
                    {
                        Icon(Icons.Outlined.Info, null)
                    }
                }
            )
        }
    ) { paddingValues ->

        val axeronRunning = activateViewModel.axeronInfo.isRunning()

        Column(
            modifier = Modifier
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                // Padding inside the scroll lets content pass under the fading top bar.
                .padding(
                    top = paddingValues.calculateTopPadding() + 8.dp,
                    bottom = paddingValues.calculateBottomPadding() + LocalFloatingBarInset.current + 16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {

            SettingsSectionHeader(stringResource(R.string.settings_section_environment))
            SettingsGroup {
                if (axeronRunning) {
                    val context = LocalContext.current
                    // Older Shizuku clients (e.g. old ZArchiver) refuse to connect unless the real
                    // Shizuku app is installed. Re-checked on resume: the user may install it meanwhile.
                    var shizukuAppInstalled by remember { mutableStateOf(isShizukuAppInstalled(context)) }
                    val lifecycleOwner = LocalLifecycleOwner.current
                    DisposableEffect(lifecycleOwner) {
                        val observer = object : androidx.lifecycle.DefaultLifecycleObserver {
                            override fun onResume(owner: androidx.lifecycle.LifecycleOwner) {
                                activateViewModel.checkShizukuIntercept()
                                activateViewModel.checkStopPluginsWithServer()
                                activateViewModel.checkStealth(context)
                                shizukuAppInstalled = isShizukuAppInstalled(context)
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose {
                            lifecycleOwner.lifecycle.removeObserver(observer)
                        }
                    }
                    SettingsRow(
                        iconVector = Icons.Outlined.VisibilityOff,
                        label = stringResource(R.string.stealth),
                        description = stringResource(R.string.stealth_desc),
                        detail = stringResource(R.string.stealth_detail),
                        checked = activateViewModel.isStealth,
                        onSwitchChange = { activateViewModel.updateStealth(context, it) }
                    )
                    SettingsRow(
                        iconPainter = painterResource(R.drawable.ic_bbt_logo),
                        label = stringResource(R.string.axeron_permission),
                        description = if (activateViewModel.isShizukuActive && !shizukuAppInstalled) {
                            stringResource(R.string.axeron_permission_desc) + "\n\n" +
                                    stringResource(R.string.axeron_permission_shizuku_missing)
                        } else {
                            stringResource(R.string.axeron_permission_desc)
                        },
                        checked = activateViewModel.isShizukuActive,
                        onSwitchChange = { activateViewModel.setShizukuIntercept(it) },
                        showDivider = true
                    )
                    SettingsRow(
                        iconVector = Icons.Outlined.PowerSettingsNew,
                        label = stringResource(R.string.stop_plugins_with_server),
                        description = stringResource(R.string.stop_plugins_with_server_desc),
                        detail = stringResource(R.string.stop_plugins_with_server_detail),
                        checked = activateViewModel.isStopPluginsWithServer,
                        onSwitchChange = { activateViewModel.updateStopPluginsWithServer(it) },
                        showDivider = true
                    )
                }

                SettingsRow(
                    iconVector = Icons.Filled.Terminal,
                    label = stringResource(R.string.prefer_system_binaries),
                    description = stringResource(R.string.prefer_system_binaries_desc),
                    checked = settings.isPreferSystemBinariesEnabled,
                    onSwitchChange = { settings.setPreferSystemBinaries(it) },
                    showDivider = axeronRunning
                )
            }

            SettingsSectionHeader(stringResource(R.string.settings_section_general))
            SettingsGroup {
                SettingsRow(
                    iconVector = Icons.Filled.RestartAlt,
                    label = stringResource(R.string.active_on_boot),
                    description = stringResource(R.string.active_on_boot_desc),
                    checked = settings.isActivateOnBootEnabled,
                    onSwitchChange = { settings.setActivateOnBoot(it) }
                )

                SettingsRow(
                    iconVector = Icons.Filled.Refresh,
                    label = stringResource(R.string.ignite_when_relog),
                    description = stringResource(R.string.ignite_when_relog_desc),
                    checked = settings.isIgniteWhenRelogEnabled,
                    onSwitchChange = { settings.setIgniteWhenRelog(it) },
                    showDivider = true
                )
            }

            if (axeronRunning) {
                SettingsSectionHeader(stringResource(R.string.settings_section_maintenance))
                SettingsGroup {
                    SettingsRow(
                        iconVector = Icons.Filled.FolderDelete,
                        label = stringResource(R.string.reset_path),
                        description = stringResource(R.string.reset_path_desc),
                        onClick = { showResetDialog = true }
                    )
                }
            }

            SettingsSectionHeader(stringResource(R.string.settings_section_more))
            SettingsGroup {
                if (axeronRunning) {
                    SettingsRow(
                        iconVector = Icons.Filled.Edit,
                        label = stringResource(R.string.settings_editor),
                        onClick = { navigator.navigate(SettingsEditorScreenDestination) },
                        trailing = {
                            IconButton(onClick = { showQuickSettings = true }) {
                                Icon(
                                    Icons.Outlined.Bolt,
                                    contentDescription = stringResource(R.string.quick_settings),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                    SettingsRow(
                        iconVector = Icons.Filled.Memory,
                        label = stringResource(R.string.process_manager),
                        onClick = { navigator.navigate(ProcessManagerScreenDestination) },
                        showDivider = true
                    )
                }

                SettingsRow(
                    iconVector = Icons.Filled.Code,
                    label = "BBT Module Studio",
                    description = "Create, edit, validate and build plugin ZIPs",
                    onClick = { navigator.navigate(ModuleStudioScreenDestination) },
                    showDivider = axeronRunning
                )

                SettingsRow(
                    iconVector = Icons.Filled.Palette,
                    label = stringResource(R.string.appearance),
                    onClick = { navigator.navigate(AppearanceScreenDestination) },
                    showDivider = true
                )

                SettingsRow(
                    iconVector = Icons.Filled.BugReport,
                    label = stringResource(R.string.developer),
                    onClick = { navigator.navigate(DeveloperScreenDestination) },
                    showDivider = true
                )

                SettingsRow(
                    iconVector = Icons.Filled.RestartAlt,
                    label = "Reset App Settings",
                    description = "Restore theme, accent, startup, and developer preferences",
                    onClick = {
                        scope.launch {
                            val res = confirmDialog.awaitConfirm(
                                title = "Reset App Settings?",
                                content = "All BBT Manager appearance, startup, and developer preferences will return to defaults.",
                                confirm = "Reset",
                                dismiss = "Cancel"
                            )
                            if (res == ConfirmResult.Confirmed) {
                                settings.resetAllSettings()
                                android.widget.Toast.makeText(context, "Settings reset to defaults", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    showDivider = true
                )

                SettingsRow(
                    iconVector = Icons.Outlined.Info,
                    label = stringResource(R.string.settings_about, BuildBetterMetadata.APP_NAME),
                    description = "${BuildBetterMetadata.BRAND_NAME} · ${BuildBetterMetadata.DEVELOPER_DISPLAY}",
                    onClick = { showDevDialog = true },
                    showDivider = true
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    SectionHeader(
        text = text,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperInfo(
    showDialog: Boolean,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    fun openSafe(url: String, fallbackCopy: String? = null) {
        val opened = runCatching { uriHandler.openUri(url) }.isSuccess
        if (!opened && fallbackCopy != null) {
            ClipboardUtil.put(context, fallbackCopy)
            Toast.makeText(context, "Copied: $fallbackCopy", Toast.LENGTH_SHORT).show()
        }
    }

    if (showDialog) {
        ModalBottomSheet(
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            onDismissRequest = onDismissRequest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(84.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_bbt_logo),
                            contentDescription = BuildBetterMetadata.APP_NAME,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = BuildBetterMetadata.APP_NAME,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${BuildBetterMetadata.BRAND_NAME} · v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }

                Surface(
                    shape = AxPanelShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Developer & Brand Info",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        AboutDetailRow("Application", BuildBetterMetadata.APP_NAME)
                        AboutDetailRow("Brand", BuildBetterMetadata.BRAND_NAME)
                        AboutDetailRow("Developer", BuildBetterMetadata.DEVELOPER_DISPLAY)
                        AboutDetailRow("Developer Type", BuildBetterMetadata.DEVELOPER_TYPE)
                        AboutDetailRow("Country", BuildBetterMetadata.COUNTRY)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                        AboutLinkRow(
                            icon = Icons.Outlined.Email,
                            label = "Email",
                            value = BuildBetterMetadata.EMAIL,
                            onClick = {
                                openSafe(BuildBetterMetadata.EMAIL_URI, BuildBetterMetadata.EMAIL)
                            }
                        )
                    }
                }

                Surface(
                    shape = AxPanelShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Official Links & Support",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        AboutLinkRow(
                            icon = Icons.Outlined.Public,
                            label = "Official Website",
                            value = BuildBetterMetadata.WEBSITE_URL,
                            onClick = { openSafe(BuildBetterMetadata.WEBSITE_URL) }
                        )
                        AboutLinkRow(
                            iconPainter = painterResource(id = R.drawable.ic_github),
                            label = "GitHub",
                            value = "github.com/Protik678",
                            onClick = { openSafe(BuildBetterMetadata.GITHUB_URL) }
                        )
                        AboutLinkRow(
                            iconPainter = painterResource(id = R.drawable.ic_telegram),
                            label = "Telegram Channel",
                            value = "t.me/BuildBetters",
                            onClick = { openSafe(BuildBetterMetadata.TELEGRAM_CHANNEL_URL) }
                        )
                        AboutLinkRow(
                            icon = Icons.Outlined.SupportAgent,
                            label = "Telegram Support",
                            value = "t.me/BuildBetterDEV",
                            onClick = { openSafe(BuildBetterMetadata.TELEGRAM_SUPPORT_URL) }
                        )
                        AboutLinkRow(
                            icon = Icons.Outlined.PlayCircleOutline,
                            label = "YouTube Channel",
                            value = "youtube.com/@bbtweaks",
                            onClick = { openSafe(BuildBetterMetadata.YOUTUBE_URL) }
                        )
                        AboutLinkRow(
                            icon = Icons.Outlined.Coffee,
                            label = "Support / Buy Me a Coffee",
                            value = "buymeacoffee.com/bbtmikey",
                            onClick = { openSafe(BuildBetterMetadata.BUY_ME_A_COFFEE_URL) }
                        )
                    }
                }

                Surface(
                    shape = AxPanelShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Credits & Open Source Licenses",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Built on AxManager (Apache License 2.0) by FahrezRB, incorporating components from Shizuku (RikkaApps, Apache 2.0), Magisk BusyBox & resetprop (topjohnwu, GPL v2/v3), and KernelSU WebUI APIs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { openSafe(BuildBetterMetadata.UPSTREAM_AXMANAGER_URL) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_github),
                                    contentDescription = "Upstream AxManager",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("AxManager")
                            }

                            FilledTonalButton(
                                onClick = { openSafe(BuildBetterMetadata.UPSTREAM_SHIZUKU_URL) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_github),
                                    contentDescription = "Shizuku",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Shizuku")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutDetailRow(label: String, value: String) {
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
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun AboutLinkRow(
    icon: ImageVector? = null,
    iconPainter: androidx.compose.ui.graphics.painter.Painter? = null,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(AxPanelShape)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        } else if (iconPainter != null) {
            Icon(
                painter = iconPainter,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun isShizukuAppInstalled(context: Context): Boolean = try {
    context.packageManager.getPackageInfo(ServerConstants.SHIZUKU_MANAGER_APPLICATION_ID, 0)
    true
} catch (_: PackageManager.NameNotFoundException) {
    false
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResetBottomSheet(
    onDismissRequest: () -> Unit,
    isRoot: Boolean,
    onReset: (rootMode: Boolean, both: Boolean) -> Unit
) {
    val error = MaterialTheme.colorScheme.error
    val rootPath = PathHelper.getWorkingPath(true, AxeronApiConstant.folder.PARENT).absolutePath
    val shellPath = PathHelper.getWorkingPath(false, AxeronApiConstant.folder.PARENT).absolutePath

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hero, in the same style as the other destructive sheets: what this does.
            Surface(
                shape = AxCardShape,
                color = error.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, error.copy(alpha = 0.18f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 18.dp, horizontal = 16.dp)
                ) {
                    Surface(shape = CircleShape, color = error, modifier = Modifier.size(56.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.RestartAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.reset_path),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.reset_path_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Root and shell keep separate folders, so each can be reset on its own.
            // Only a root server can reach the root folder; shell mode resets its own.
            if (isRoot) {
                ResetOptionItem(
                    icon = Icons.Outlined.AdminPanelSettings,
                    title = stringResource(R.string.reset_root),
                    paths = listOf(rootPath),
                    current = true,
                    onClick = { onReset(true, false) }
                )
            }
            ResetOptionItem(
                icon = Icons.Default.Terminal,
                title = stringResource(if (isRoot) R.string.reset_shell else R.string.reset),
                paths = listOf(shellPath),
                current = !isRoot,
                onClick = { onReset(false, false) }
            )
            if (isRoot) {
                ResetOptionItem(
                    icon = Icons.Outlined.Layers,
                    title = stringResource(R.string.reset_both),
                    paths = listOf(rootPath, shellPath),
                    onClick = { onReset(true, true) }
                )
            }
        }
    }
}

/** One reset target: its icon, name, the folder(s) it wipes, and a mark on the current mode. */
@Composable
fun ResetOptionItem(
    icon: ImageVector,
    title: String,
    paths: List<String>,
    onClick: () -> Unit,
    current: Boolean = false
) {
    val error = MaterialTheme.colorScheme.error
    Surface(
        onClick = onClick,
        shape = AxPanelShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            1.dp,
            if (current) error.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 8.dp)
        ) {
            IconBadge(imageVector = icon, tint = error)
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (current) {
                        Spacer(Modifier.width(8.dp))
                        StatusPill(text = stringResource(R.string.reset_current_mode), color = error)
                    }
                }
                paths.forEach { path ->
                    Text(
                        text = path,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
