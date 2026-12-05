package frb.axeron.manager.ui.screen.studio

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.FlashScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ModuleEditorScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import frb.axeron.manager.studio.ExecutionModeSupport
import frb.axeron.manager.studio.ModuleSpec
import frb.axeron.manager.studio.ModuleStudioEngine
import frb.axeron.manager.studio.ModuleTemplate
import frb.axeron.manager.studio.StudioProject
import frb.axeron.manager.ui.component.AxCard
import frb.axeron.manager.ui.component.AxOptionsSheet
import frb.axeron.manager.ui.component.AxTopAppBar
import frb.axeron.manager.ui.component.ConfirmResult
import frb.axeron.manager.ui.component.EmptyState
import frb.axeron.manager.ui.component.IconBadge
import frb.axeron.manager.ui.component.SectionHeader
import frb.axeron.manager.ui.component.StatusPill
import frb.axeron.manager.ui.component.rememberConfirmDialog
import frb.axeron.manager.ui.screen.FlashIt
import frb.axeron.manager.ui.util.LocalFloatingBarInset
import frb.axeron.manager.ui.viewmodel.ViewModelGlobal
import frb.axeron.server.PluginInstaller
import frb.axeron.shared.AxeronApiConstant
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>
@Composable
fun ModuleStudioScreen(
    navigator: DestinationsNavigator,
    viewModelGlobal: ViewModelGlobal
) {
    val studioVm = viewModelGlobal.moduleStudioViewModel
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val confirmDialog = rememberConfirmDialog()

    LaunchedEffect(Unit) {
        studioVm.refreshProjects()
    }

    LaunchedEffect(studioVm.statusMessage) {
        val msg = studioVm.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        studioVm.clearStatus()
    }

    var showCreateWizard by remember { mutableStateOf(false) }
    var preselectedTemplate by remember { mutableStateOf(ModuleTemplate.BASIC) }
    var showDocsSheet by remember { mutableStateOf(false) }
    var pendingExportProject by remember { mutableStateOf<StudioProject?>(null) }

    val importZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == RESULT_OK) {
            res.data?.data?.let { uri ->
                studioVm.importZip(uri) {
                    navigator.navigate(ModuleEditorScreenDestination)
                }
            }
        }
    }

    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == RESULT_OK) {
            res.data?.data?.let { uri -> studioVm.exportBuiltZip(uri) }
        }
        pendingExportProject = null
    }

    if (showCreateWizard) {
        ModuleCreationWizardSheet(
            initialTemplate = preselectedTemplate,
            onDismiss = { showCreateWizard = false },
            onCreate = { spec, template ->
                studioVm.createProject(spec, template) {
                    showCreateWizard = false
                    navigator.navigate(ModuleEditorScreenDestination)
                }
            }
        )
    }

    if (showDocsSheet) {
        ModuleDocsSheet(onDismiss = { showDocsSheet = false })
    }

    Scaffold(
        topBar = {
            AxTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "BBT Module Studio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Create, edit, validate & package plugins",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navigator.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDocsSheet = true }) {
                        Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = "Module Docs")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = paddingValues.calculateTopPadding() + 8.dp,
                bottom = paddingValues.calculateBottomPadding() + LocalFloatingBarInset.current + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AxCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(imageVector = Icons.Filled.Code)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Studio Workspace",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${studioVm.projects.size} module project(s) • AxManager/BBT ZIP compatible",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    preselectedTemplate = ModuleTemplate.BASIC
                                    showCreateWizard = true
                                }
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Create Module")
                            }
                            FilledTonalButton(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                        type = "application/zip"
                                        addCategory(Intent.CATEGORY_OPENABLE)
                                    }
                                    importZipLauncher.launch(intent)
                                }
                            ) {
                                Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Import ZIP")
                            }
                        }

                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { showDocsSheet = true }
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Module Specification & WebUI API Docs")
                        }
                    }
                }
            }

            item {
                SectionHeader("Starter Templates")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModuleTemplate.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { tpl ->
                                AxCard(
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        preselectedTemplate = tpl
                                        showCreateWizard = true
                                    }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = tpl.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = tpl.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                SectionHeader("Your Modules")
            }

            if (studioVm.projects.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Outlined.Extension,
                        title = "No modules yet",
                        subtitle = "Tap Create Module or pick a starter template above to generate a complete plugin project."
                    )
                }
            } else {
                items(studioVm.projects, key = { it.projectDir.absolutePath }) { project ->
                    StudioProjectCard(
                        project = project,
                        canTest = viewModelGlobal.activateViewModel.axeronInfo.isRunning(),
                        onOpen = {
                            studioVm.openProject(project)
                            navigator.navigate(ModuleEditorScreenDestination)
                        },
                        onValidate = {
                            studioVm.openProject(project)
                            val res = studioVm.runValidation()
                            val msg = if (res?.valid == true) {
                                "Valid (${res.warningCount} warning(s))"
                            } else {
                                "Invalid: ${res?.errorCount ?: 0} error(s)"
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        onBuildZip = {
                            studioVm.openProject(project)
                            studioVm.buildZip()
                        },
                        onExport = {
                            studioVm.openProject(project)
                            studioVm.buildZip { built ->
                                pendingExportProject = project
                                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                    addCategory(Intent.CATEGORY_OPENABLE)
                                    type = "application/zip"
                                    putExtra(Intent.EXTRA_TITLE, built.name)
                                }
                                exportZipLauncher.launch(intent)
                            }
                        },
                        onTest = {
                            studioVm.openProject(project)
                            studioVm.buildAndGetTestUri { uri ->
                                navigator.navigate(
                                    FlashScreenDestination(
                                        flashIt = FlashIt.FlashPlugins(listOf(PluginInstaller(uri, autoEnable = true)))
                                    )
                                )
                            }
                        },
                        onDelete = {
                            scope.launch {
                                val res = confirmDialog.awaitConfirm(
                                    title = "Delete Studio Project?",
                                    content = "Remove ${project.spec.name} (${project.spec.id}) from Module Studio workspace?",
                                    confirm = "Delete",
                                    dismiss = "Cancel"
                                )
                                if (res == ConfirmResult.Confirmed) {
                                    studioVm.deleteProject(project)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioProjectCard(
    project: StudioProject,
    canTest: Boolean,
    onOpen: () -> Unit,
    onValidate: () -> Unit,
    onBuildZip: () -> Unit,
    onExport: () -> Unit,
    onTest: () -> Unit,
    onDelete: () -> Unit
) {
    AxCard(onClick = onOpen) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(imageVector = Icons.Outlined.Extension)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = project.spec.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${project.spec.id} • ${project.spec.version} (${project.spec.versionCode}) • ${project.fileCount} files",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(
                    text = project.spec.executionMode.label,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (project.spec.description.isNotBlank()) {
                Text(
                    text = project.spec.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = onOpen,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit")
                }
                FilledTonalButton(
                    modifier = Modifier.weight(1f),
                    onClick = onBuildZip,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Build")
                }
                FilledTonalButton(
                    modifier = Modifier.weight(1f),
                    enabled = canTest,
                    onClick = onTest,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Test")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onValidate) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = "Validate")
                    }
                    IconButton(onClick = onExport) {
                        Icon(Icons.Filled.FileDownload, contentDescription = "Export ZIP")
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete project",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModuleCreationWizardSheet(
    initialTemplate: ModuleTemplate,
    onDismiss: () -> Unit,
    onCreate: (ModuleSpec, ModuleTemplate) -> Unit
) {
    var template by remember(initialTemplate) { mutableStateOf(initialTemplate) }
    var name by remember { mutableStateOf("My BBT Module") }
    var id by remember { mutableStateOf("my_bbt_module") }
    var author by remember { mutableStateOf("BuildBetter Developer") }
    var version by remember { mutableStateOf("v1.0.0") }
    var versionCodeText by remember { mutableStateOf("100") }
    var description by remember { mutableStateOf("Custom BBT Manager / AxManager compatible module.") }
    var minApiText by remember { mutableStateOf(AxeronApiConstant.server.VERSION_CODE.toString()) }
    var mode by remember(initialTemplate) { mutableStateOf(initialTemplate.defaultMode) }
    var iconSymbol by remember { mutableStateOf("BBT") }

    val idValid = ModuleStudioEngine.VALID_MODULE_ID.matches(id.trim())
    val verCode = versionCodeText.toIntOrNull()
    val minApi = minApiText.toIntOrNull()
    val canCreate = name.isNotBlank() && idValid && verCode != null && verCode > 0 && minApi != null && minApi > 0

    AxOptionsSheet(
        title = "Create Module",
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .height(420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Template", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModuleTemplate.entries.forEach { tpl ->
                    FilterChip(
                        selected = template == tpl,
                        onClick = {
                            template = tpl
                            mode = tpl.defaultMode
                        },
                        label = { Text(tpl.title, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = name,
                onValueChange = { name = it },
                label = { Text("Module Name") },
                singleLine = true
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = id,
                onValueChange = { id = it },
                label = { Text("Module ID (a-z, 0-9, ., _, -)") },
                isError = id.isNotEmpty() && !idValid,
                singleLine = true
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = author,
                onValueChange = { author = it },
                label = { Text("Author") },
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = version,
                    onValueChange = { version = it },
                    label = { Text("Version") },
                    singleLine = true
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = versionCodeText,
                    onValueChange = { if (it.all(Char::isDigit)) versionCodeText = it },
                    label = { Text("Version Code") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = minApiText,
                    onValueChange = { if (it.all(Char::isDigit)) minApiText = it },
                    label = { Text("Min API (axeronPlugin)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = iconSymbol,
                    onValueChange = { if (it.length <= 4) iconSymbol = it },
                    label = { Text("Icon Badge") },
                    singleLine = true
                )
            }

            Text("Supported Execution Mode", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ExecutionModeSupport.entries.forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = { mode = m },
                        label = { Text(m.label) }
                    )
                }
            }

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                minLines = 2
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(modifier = Modifier.weight(1f), onClick = onDismiss) {
                Text("Cancel")
            }
            Button(
                modifier = Modifier.weight(1f),
                enabled = canCreate,
                onClick = {
                    onCreate(
                        ModuleSpec(
                            name = name.trim(),
                            id = id.trim(),
                            author = author.trim(),
                            version = version.trim().ifBlank { "v1.0.0" },
                            versionCode = verCode ?: 1,
                            description = description.trim(),
                            minBbtVersion = minApi ?: AxeronApiConstant.server.VERSION_CODE.toInt(),
                            executionMode = mode,
                            iconSymbol = iconSymbol.trim().ifBlank { "BBT" }
                        ),
                        template
                    )
                }
            ) {
                Text("Create")
            }
        }
    }
}

@Composable
private fun ModuleDocsSheet(onDismiss: () -> Unit) {
    AxOptionsSheet(
        title = "BBT Module Documentation",
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .height(340.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "• Required: module.prop with id, name, version, versionCode, author, description, axeronPlugin=${AxeronApiConstant.server.VERSION_CODE}.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "• Lifecycle scripts: customize.sh (installer), post-fs-data.sh, service.sh (background), action.sh (manual trigger), uninstall.sh. All scripts must use LF (\\n) line endings.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "• Shell vs Root: Non-root ADB shell plugins run as UID 2000 under \$AXERONDIR/plugins/<id> and cannot modify read-only /system partitions. system/bin/ binaries are placed on PATH for QuickShell & WebUI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "• Process tracking: Background processes inherit AXERON_PLUGIN=<id> so BBT Manager / reignite stops them cleanly on disable or uninstall.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "• WebUI JS APIs: Serve webroot/index.html inside isolated origins (ax://plugin.local, bbt://plugin.local, https://mui.kernelsu.org). Import bbt://plugin.local/bbt.js, ax://axeron.js, or https://mui.kernelsu.org/kernelsu.js.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        Button(modifier = Modifier.fillMaxWidth(), onClick = onDismiss) {
            Text("Close")
        }
    }
}
