package frb.axeron.manager.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import frb.axeron.manager.BuildConfig
import frb.axeron.manager.studio.ModuleSpec
import frb.axeron.manager.studio.ModuleStudioEngine
import frb.axeron.manager.studio.ModuleTemplate
import frb.axeron.manager.studio.StudioProject
import frb.axeron.manager.studio.ValidationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ModuleStudioViewModel(application: Application) : AndroidViewModel(application) {

    var projects by mutableStateOf<List<StudioProject>>(emptyList())
        private set

    var activeProject by mutableStateOf<StudioProject?>(null)
        private set

    var projectFiles by mutableStateOf<List<File>>(emptyList())
        private set

    var activeFile by mutableStateOf<File?>(null)
        private set

    var editorText by mutableStateOf("")
        private set

    var isDirty by mutableStateOf(false)
        private set

    private val undoStack = mutableStateListOf<String>()
    private val redoStack = mutableStateListOf<String>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    var validationResult by mutableStateOf<ValidationResult?>(null)
        private set

    var lastBuiltZip by mutableStateOf<File?>(null)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    var isBusy by mutableStateOf(false)
        private set

    init {
        refreshProjects()
    }

    fun clearStatus() {
        statusMessage = null
    }

    fun refreshProjects() {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                ModuleStudioEngine.listProjects(getApplication())
            }
            projects = loaded
            activeProject?.let { current ->
                activeProject = loaded.firstOrNull { it.projectDir == current.projectDir }
            }
        }
    }

    fun createProject(
        spec: ModuleSpec,
        template: ModuleTemplate,
        onCreated: (StudioProject) -> Unit = {}
    ) {
        viewModelScope.launch {
            isBusy = true
            val res = withContext(Dispatchers.IO) {
                ModuleStudioEngine.createProject(getApplication(), spec, template)
            }
            isBusy = false
            res.onSuccess { project ->
                refreshProjects()
                openProject(project)
                statusMessage = "Created ${project.spec.name} (${project.spec.id})"
                onCreated(project)
            }.onFailure { err ->
                statusMessage = err.message ?: "Failed to create module"
            }
        }
    }

    fun importZip(uri: Uri, onImported: (StudioProject) -> Unit = {}) {
        viewModelScope.launch {
            isBusy = true
            val res = withContext(Dispatchers.IO) {
                ModuleStudioEngine.importFromZip(getApplication(), uri)
            }
            isBusy = false
            res.onSuccess { project ->
                refreshProjects()
                openProject(project)
                statusMessage = "Imported ${project.spec.name} (${project.spec.id})"
                onImported(project)
            }.onFailure { err ->
                statusMessage = "Import failed: ${err.message}"
            }
        }
    }

    fun deleteProject(project: StudioProject) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                project.projectDir.deleteRecursively()
            }
            if (activeProject?.projectDir == project.projectDir) {
                activeProject = null
                activeFile = null
                projectFiles = emptyList()
                editorText = ""
            }
            refreshProjects()
            statusMessage = "Deleted project ${project.spec.id}"
        }
    }

    fun openProject(project: StudioProject) {
        activeProject = project
        lastBuiltZip = null
        refreshFileTree()
        val defaultFile = File(project.projectDir, "module.prop").takeIf { it.isFile }
            ?: projectFiles.firstOrNull()
        if (defaultFile != null) openFile(defaultFile)
        runValidation()
    }

    fun refreshFileTree() {
        val dir = activeProject?.projectDir ?: return
        val files = dir.walkTopDown()
            .filter { it.isFile && !it.name.endsWith(".zip") }
            .sortedBy { it.relativeTo(dir).path.replace('\\', '/') }
            .toList()
        projectFiles = files
    }

    fun openFile(file: File) {
        if (!file.isFile) return
        activeFile = file
        editorText = runCatching { file.readText(Charsets.UTF_8) }.getOrDefault("")
        undoStack.clear()
        redoStack.clear()
        isDirty = false
    }

    fun onEditorTextChange(newText: String) {
        if (newText == editorText) return
        undoStack.add(editorText)
        if (undoStack.size > 100) undoStack.removeAt(0)
        redoStack.clear()
        editorText = newText
        isDirty = true
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        redoStack.add(editorText)
        editorText = undoStack.removeAt(undoStack.lastIndex)
        isDirty = true
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        undoStack.add(editorText)
        editorText = redoStack.removeAt(redoStack.lastIndex)
        isDirty = true
    }

    fun replaceNext(query: String, replacement: String): Boolean {
        if (query.isEmpty()) return false
        val idx = editorText.indexOf(query, ignoreCase = false)
        if (idx < 0) return false
        onEditorTextChange(editorText.replaceRange(idx, idx + query.length, replacement))
        return true
    }

    fun replaceAll(query: String, replacement: String): Int {
        if (query.isEmpty()) return 0
        val count = Regex.escape(query).toRegex().findAll(editorText).count()
        if (count > 0) {
            onEditorTextChange(editorText.replace(query, replacement))
        }
        return count
    }

    fun saveCurrentFile() {
        val file = activeFile ?: return
        val content = editorText.replace("\r\n", "\n")
        file.writeText(content, Charsets.UTF_8)
        editorText = content
        isDirty = false
        runValidation()
        refreshProjects()
        statusMessage = "Saved ${file.name}"
    }

    fun createNewFile(relativePath: String) {
        val root = activeProject?.projectDir ?: return
        val clean = relativePath.trim().trimStart('/').replace('\\', '/')
        if (clean.isEmpty() || clean.contains("..")) {
            statusMessage = "Invalid relative file path"
            return
        }
        val target = File(root, clean)
        val canonicalRoot = root.canonicalFile
        val canonicalTarget = target.canonicalFile
        if (!canonicalTarget.path.startsWith(canonicalRoot.path + File.separator)) {
            statusMessage = "Path escapes project directory"
            return
        }
        if (canonicalTarget.exists()) {
            statusMessage = "File already exists: $clean"
            return
        }
        canonicalTarget.parentFile?.mkdirs()
        val initial = if (clean.endsWith(".sh")) "#!/system/bin/sh\n" else ""
        canonicalTarget.writeText(initial, Charsets.UTF_8)
        refreshFileTree()
        openFile(canonicalTarget)
        runValidation()
    }

    fun renameFile(file: File, newRelativePath: String) {
        val root = activeProject?.projectDir ?: return
        val clean = newRelativePath.trim().trimStart('/').replace('\\', '/')
        if (clean.isEmpty() || clean.contains("..") || file.name == "module.prop") {
            statusMessage = "Cannot rename to '$newRelativePath'"
            return
        }
        val target = File(root, clean).canonicalFile
        if (!target.path.startsWith(root.canonicalFile.path + File.separator)) {
            statusMessage = "Path escapes project directory"
            return
        }
        target.parentFile?.mkdirs()
        if (file.renameTo(target)) {
            refreshFileTree()
            if (activeFile == file) openFile(target)
            runValidation()
            statusMessage = "Renamed to $clean"
        } else {
            statusMessage = "Rename failed"
        }
    }

    fun deleteFile(file: File) {
        if (file.name == "module.prop") {
            statusMessage = "module.prop is required and cannot be deleted"
            return
        }
        if (file.delete()) {
            refreshFileTree()
            if (activeFile == file) {
                projectFiles.firstOrNull()?.let(::openFile)
            }
            runValidation()
            statusMessage = "Deleted ${file.name}"
        }
    }

    fun runValidation(): ValidationResult? {
        val dir = activeProject?.projectDir ?: return null
        val res = ModuleStudioEngine.validateProject(dir)
        validationResult = res
        return res
    }

    fun buildZip(onBuilt: (File) -> Unit = {}) {
        val project = activeProject ?: return
        if (isDirty) saveCurrentFile()
        viewModelScope.launch {
            isBusy = true
            val outDir = File(getApplication<Application>().cacheDir, "studio_builds")
            val outZip = File(outDir, "${project.spec.id}-${project.spec.version}.zip")
            val res = withContext(Dispatchers.IO) {
                ModuleStudioEngine.buildModuleZip(project.projectDir, outZip)
            }
            isBusy = false
            res.onSuccess { built ->
                lastBuiltZip = built
                runValidation()
                statusMessage = "Built ${built.name} (${built.length()} bytes)"
                onBuilt(built)
            }.onFailure { err ->
                runValidation()
                statusMessage = err.message ?: "Build failed"
            }
        }
    }

    fun exportBuiltZip(destUri: Uri) {
        val project = activeProject ?: return
        viewModelScope.launch {
            val zip = lastBuiltZip ?: run {
                val outDir = File(getApplication<Application>().cacheDir, "studio_builds")
                val outZip = File(outDir, "${project.spec.id}-${project.spec.version}.zip")
                withContext(Dispatchers.IO) {
                    ModuleStudioEngine.buildModuleZip(project.projectDir, outZip).getOrNull()
                }
            }
            if (zip == null) {
                statusMessage = "Fix validation errors before exporting ZIP"
                return@launch
            }
            lastBuiltZip = zip
            val res = withContext(Dispatchers.IO) {
                ModuleStudioEngine.exportZipToUri(getApplication(), zip, destUri)
            }
            statusMessage = res.fold(
                onSuccess = { "Exported ${zip.name}" },
                onFailure = { "Export failed: ${it.message}" }
            )
        }
    }

    fun buildAndGetTestUri(onReady: (Uri) -> Unit) {
        buildZip { zip ->
            val app = getApplication<Application>()
            val uri = FileProvider.getUriForFile(
                app,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                zip
            )
            onReady(uri)
        }
    }
}
