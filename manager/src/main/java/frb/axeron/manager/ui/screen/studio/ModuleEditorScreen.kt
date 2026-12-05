package frb.axeron.manager.ui.screen.studio

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.FlashScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import frb.axeron.manager.studio.ModuleStudioEngine
import frb.axeron.manager.studio.ValidationSeverity
import frb.axeron.manager.ui.component.AxCard
import frb.axeron.manager.ui.component.AxOptionsSheet
import frb.axeron.manager.ui.component.AxPanelShape
import frb.axeron.manager.ui.component.AxTopAppBar
import frb.axeron.manager.ui.component.StatusPill
import frb.axeron.manager.ui.screen.FlashIt
import frb.axeron.manager.ui.viewmodel.ViewModelGlobal
import frb.axeron.server.PluginInstaller
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>
@Composable
fun ModuleEditorScreen(
    navigator: DestinationsNavigator,
    viewModelGlobal: ViewModelGlobal
) {
    val studioVm = viewModelGlobal.moduleStudioViewModel
    val context = LocalContext.current
    val project = studioVm.activeProject
    val isDark = when (viewModelGlobal.settingsViewModel.getAppThemeId) {
        1 -> true
        2 -> false
        else -> isSystemInDarkTheme()
    }

    LaunchedEffect(studioVm.statusMessage) {
        val msg = studioVm.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        studioVm.clearStatus()
    }

    var showFileTree by remember { mutableStateOf(false) }
    var showSearchReplace by remember { mutableStateOf(false) }
    var showValidationSheet by remember { mutableStateOf(false) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var fileToRename by remember { mutableStateOf<File?>(null) }

    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == RESULT_OK) {
            res.data?.data?.let { uri -> studioVm.exportBuiltZip(uri) }
        }
    }

    if (project == null) {
        Scaffold(
            topBar = {
                AxTopAppBar(
                    title = { Text("Module Editor") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No module project selected.")
            }
        }
        return
    }

    if (showNewFileDialog) {
        var newPath by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            title = { Text("Create File") },
            text = {
                OutlinedTextField(
                    value = newPath,
                    onValueChange = { newPath = it },
                    label = { Text("Relative path (e.g. webroot/util.js)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    studioVm.createNewFile(newPath)
                    showNewFileDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false }) { Text("Cancel") }
            }
        )
    }

    fileToRename?.let { target ->
        val relOld = target.relativeTo(project.projectDir).path.replace('\\', '/')
        var newName by remember(target) { mutableStateOf(relOld) }
        AlertDialog(
            onDismissRequest = { fileToRename = null },
            title = { Text("Rename File") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("New relative path") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    studioVm.renameFile(target, newName)
                    fileToRename = null
                }) { Text("Rename") }
            },
            dismissButton = {
                TextButton(onClick = { fileToRename = null }) { Text("Cancel") }
            }
        )
    }

    if (showFileTree) {
        AxOptionsSheet(
            title = "Project Files (${studioVm.projectFiles.size})",
            onDismissRequest = { showFileTree = false }
        ) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    showFileTree = false
                    showNewFileDialog = true
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("New File")
            }

            LazyColumn(
                modifier = Modifier.height(320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(studioVm.projectFiles, key = { it.absolutePath }) { file ->
                    val rel = file.relativeTo(project.projectDir).path.replace('\\', '/')
                    val selected = file == studioVm.activeFile
                    AxCard(
                        onClick = {
                            if (studioVm.isDirty) studioVm.saveCurrentFile()
                            studioVm.openFile(file)
                            showFileTree = false
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rel,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (file.name != "module.prop") {
                                IconButton(onClick = {
                                    showFileTree = false
                                    fileToRename = file
                                }) {
                                    Icon(
                                        Icons.Filled.DriveFileRenameOutline,
                                        contentDescription = "Rename",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { studioVm.deleteFile(file) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showValidationSheet) {
        val result = studioVm.validationResult ?: studioVm.runValidation()
        AxOptionsSheet(
            title = "Module Validation",
            onDismissRequest = { showValidationSheet = false }
        ) {
            if (result == null || result.issues.isEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("All checks passed! Ready to build ZIP.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(result.issues) { issue ->
                        val isError = issue.severity == ValidationSeverity.ERROR
                        AxCard {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${if (isError) "ERROR" else "WARN"} • ${issue.file}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                                )
                                Text(
                                    text = issue.message,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { studioVm.runValidation() }
                ) { Text("Re-validate") }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = { showValidationSheet = false }
                ) { Text("Close") }
            }
        }
    }

    Scaffold(
        topBar = {
            AxTopAppBar(
                title = {
                    Column {
                        Text(
                            text = project.spec.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val relActive = studioVm.activeFile?.relativeTo(project.projectDir)?.path
                            ?.replace('\\', '/') ?: "No file"
                        Text(
                            text = relActive + if (studioVm.isDirty) " •" else "",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (studioVm.isDirty) studioVm.saveCurrentFile()
                        navigator.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { studioVm.undo() }, enabled = studioVm.canUndo) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                    }
                    IconButton(onClick = { studioVm.redo() }, enabled = studioVm.canRedo) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                    }
                    IconButton(onClick = { showSearchReplace = !showSearchReplace }) {
                        Icon(Icons.Filled.Search, contentDescription = "Search & Replace")
                    }
                    IconButton(onClick = { showFileTree = true }) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = "Files")
                    }
                    IconButton(onClick = { studioVm.saveCurrentFile() }, enabled = studioVm.isDirty) {
                        Icon(Icons.Filled.Save, contentDescription = "Save")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val v = studioVm.validationResult
                    OutlinedButton(
                        onClick = {
                            studioVm.runValidation()
                            showValidationSheet = true
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            if (v?.valid == false) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (v?.valid == false) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (v == null) "Validate" else "${v.errorCount}E/${v.warningCount}W",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            studioVm.buildZip { built ->
                                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                    addCategory(Intent.CATEGORY_OPENABLE)
                                    type = "application/zip"
                                    putExtra(Intent.EXTRA_TITLE, built.name)
                                }
                                exportZipLauncher.launch(intent)
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export", style = MaterialTheme.typography.labelMedium)
                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { studioVm.buildZip() },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Build ZIP", style = MaterialTheme.typography.labelMedium)
                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        enabled = viewModelGlobal.activateViewModel.axeronInfo.isRunning(),
                        onClick = {
                            studioVm.buildAndGetTestUri { uri ->
                                navigator.navigate(
                                    FlashScreenDestination(
                                        flashIt = FlashIt.FlashPlugins(listOf(PluginInstaller(uri, autoEnable = true)))
                                    )
                                )
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Test", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // File tabs strip
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(studioVm.projectFiles, key = { it.absolutePath }) { file ->
                    val rel = file.relativeTo(project.projectDir).path.replace('\\', '/')
                    FilterChip(
                        selected = file == studioVm.activeFile,
                        onClick = {
                            if (studioVm.isDirty) studioVm.saveCurrentFile()
                            studioVm.openFile(file)
                        },
                        label = {
                            Text(
                                text = rel,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    )
                }
            }

            // Search & Replace panel
            AnimatedVisibility(showSearchReplace) {
                var query by remember { mutableStateOf("") }
                var replaceWith by remember { mutableStateOf("") }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = AxPanelShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                modifier = Modifier.weight(1f),
                                value = query,
                                onValueChange = { query = it },
                                label = { Text("Find") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                modifier = Modifier.weight(1f),
                                value = replaceWith,
                                onValueChange = { replaceWith = it },
                                label = { Text("Replace") },
                                singleLine = true
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val matchCount = remember(query, studioVm.editorText) {
                                if (query.isEmpty()) 0
                                else Regex.escape(query).toRegex().findAll(studioVm.editorText).count()
                            }
                            StatusPill(
                                text = "$matchCount matches",
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { studioVm.replaceNext(query, replaceWith) }) {
                                Text("Replace")
                            }
                            TextButton(onClick = {
                                val count = studioVm.replaceAll(query, replaceWith)
                                Toast.makeText(context, "Replaced $count occurrences", Toast.LENGTH_SHORT).show()
                            }) {
                                Text("Replace All")
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            // Code Editor with line number gutter + syntax highlighting
            val text = studioVm.editorText
            val lines = remember(text) { text.split('\n') }
            val activeFileName = studioVm.activeFile?.name.orEmpty()
            val highlightTransformation = remember(activeFileName, isDark) {
                VisualTransformation { raw ->
                    TransformedText(
                        ModuleStudioEngine.syntaxHighlight(raw.text, activeFileName, isDark),
                        OffsetMapping.Identity
                    )
                }
            }
            val verticalScroll = rememberScrollState()
            val horizontalScroll = rememberScrollState()

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .verticalScroll(verticalScroll)
            ) {
                // Line-number gutter
                Column(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    lines.indices.forEach { idx ->
                        Text(
                            text = "${idx + 1}",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }

                // Editable syntax-highlighted monospace surface
                BasicTextField(
                    value = text,
                    onValueChange = studioVm::onEditorTextChange,
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(horizontalScroll)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    visualTransformation = highlightTransformation
                )
            }
        }
    }
}
