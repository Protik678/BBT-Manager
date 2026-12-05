package frb.axeron.manager.studio

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.google.gson.Gson
import com.google.gson.JsonParser
import frb.axeron.manager.data.PluginArchiveValidator
import frb.axeron.shared.AxeronApiConstant
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object ModuleStudioEngine {

    val VALID_MODULE_ID = Regex("^[a-zA-Z][a-zA-Z0-9._-]+$")
    private const val STUDIO_ROOT_DIR = "bbt_studio"

    fun workspaceRoot(context: Context): File =
        File(context.filesDir, STUDIO_ROOT_DIR).apply { mkdirs() }

    fun listProjects(context: Context): List<StudioProject> =
        listProjectsFromRoot(workspaceRoot(context))

    internal fun listProjectsFromRoot(root: File): List<StudioProject> {
        if (!root.isDirectory) return emptyList()
        return root.listFiles()
            ?.filter { it.isDirectory && File(it, "module.prop").isFile }
            ?.mapNotNull { dir -> loadProject(dir) }
            ?.sortedByDescending { it.lastModifiedMs }
            .orEmpty()
    }

    internal fun loadProject(dir: File): StudioProject? {
        val propFile = File(dir, "module.prop")
        if (!propFile.isFile) return null
        val props = Properties()
        runCatching { propFile.reader(Charsets.UTF_8).use { props.load(it) } }
        val spec = ModuleSpec(
            name = props.getProperty("name")?.trim().orEmpty().ifBlank { dir.name },
            id = props.getProperty("id")?.trim().orEmpty().ifBlank { dir.name },
            author = props.getProperty("author")?.trim().orEmpty(),
            version = props.getProperty("version")?.trim().orEmpty().ifBlank { "v1.0.0" },
            versionCode = props.getProperty("versionCode")?.trim()?.toIntOrNull() ?: 1,
            description = props.getProperty("description")?.trim().orEmpty(),
            minBbtVersion = (props.getProperty("axeronPlugin") ?: props.getProperty("bbtPlugin"))
                ?.trim()?.toIntOrNull() ?: AxeronApiConstant.server.VERSION_CODE.toInt(),
            executionMode = ExecutionModeSupport.fromId(props.getProperty("bbtMode")),
            iconSymbol = props.getProperty("bbtIcon")?.trim().orEmpty().ifBlank { "BBT" }
        )
        val files = dir.walkTopDown().filter { it.isFile }.toList()
        val lastMod = files.maxOfOrNull { it.lastModified() } ?: dir.lastModified()
        return StudioProject(spec = spec, projectDir = dir, fileCount = files.size, lastModifiedMs = lastMod)
    }

    fun createProject(
        context: Context,
        spec: ModuleSpec,
        template: ModuleTemplate
    ): Result<StudioProject> = createProjectInRoot(workspaceRoot(context), spec, template)

    internal fun createProjectInRoot(
        root: File,
        spec: ModuleSpec,
        template: ModuleTemplate
    ): Result<StudioProject> = runCatching {
        require(VALID_MODULE_ID.matches(spec.id)) {
            "Invalid Module ID '${spec.id}'. Use letters, digits, '.', '_' or '-' starting with a letter."
        }
        require(spec.name.isNotBlank()) { "Module Name cannot be empty." }
        require(spec.versionCode > 0) { "Version Code must be a positive integer." }

        val dir = File(root, spec.id)
        if (dir.exists()) {
            throw IllegalStateException("A module project with id '${spec.id}' already exists.")
        }
        dir.mkdirs()

        writeTextLf(File(dir, "module.prop"), buildModuleProp(spec))
        writeTextLf(File(dir, "customize.sh"), buildCustomizeSh(spec, template))
        writeTextLf(File(dir, "uninstall.sh"), buildUninstallSh(spec))

        when (template) {
            ModuleTemplate.BASIC -> {
                writeTextLf(File(dir, "service.sh"), buildServiceSh(spec))
            }
            ModuleTemplate.UTILITY -> {
                writeTextLf(File(dir, "action.sh"), buildActionSh(spec))
                val binDir = File(dir, "system/bin").apply { mkdirs() }
                writeTextLf(File(binDir, "${spec.id}-cli"), buildCliScript(spec))
            }
            ModuleTemplate.WEBUI -> {
                writeWebUiFiles(File(dir, "webroot"), spec, sysInfo = false)
            }
            ModuleTemplate.SYSINFO -> {
                writeTextLf(File(dir, "action.sh"), buildSysInfoActionSh(spec))
                writeWebUiFiles(File(dir, "webroot"), spec, sysInfo = true)
            }
            ModuleTemplate.QUICKSHELL_SCRIPT -> {
                writeTextLf(File(dir, "action.sh"), buildActionSh(spec))
                val binDir = File(dir, "system/bin").apply { mkdirs() }
                writeTextLf(File(binDir, spec.id), buildQuickShellHelper(spec))
            }
            ModuleTemplate.DEV_TEST -> {
                writeTextLf(File(dir, "post-fs-data.sh"), buildPostFsDataSh(spec))
                writeTextLf(File(dir, "service.sh"), buildServiceSh(spec))
                writeTextLf(File(dir, "action.sh"), buildActionSh(spec))
                writeTextLf(File(dir, "system.prop"), "# Example property (requires root to apply system-wide)\n# debug.bbt.sample=1\n")
                val binDir = File(dir, "system/bin").apply { mkdirs() }
                writeTextLf(File(binDir, "${spec.id}-cli"), buildCliScript(spec))
                writeWebUiFiles(File(dir, "webroot"), spec, sysInfo = true)
            }
        }

        loadProject(dir) ?: throw IllegalStateException("Failed to initialize module project")
    }

    fun importFromZip(context: Context, uri: Uri): Result<StudioProject> = runCatching {
        val report = PluginArchiveValidator.validate(context, uri)
        if (!report.valid) {
            throw IllegalArgumentException(report.errors.joinToString("\n"))
        }
        val root = workspaceRoot(context)
        var targetId = report.moduleId
        var targetDir = File(root, targetId)
        var suffix = 1
        while (targetDir.exists()) {
            targetId = "${report.moduleId}_$suffix"
            targetDir = File(root, targetId)
            suffix++
        }
        targetDir.mkdirs()

        val canonicalTarget = targetDir.canonicalFile
        context.contentResolver.openInputStream(uri)?.use { stream ->
            ZipInputStream(stream.buffered()).use { zis ->
                while (true) {
                    val entry = zis.nextEntry ?: break
                    if (!PluginArchiveValidator.isSafeZipEntryPath(entry.name, canonicalTarget)) {
                        throw SecurityException("Blocked unsafe ZIP entry: ${entry.name}")
                    }
                    val dest = File(canonicalTarget, entry.name).canonicalFile
                    if (entry.isDirectory) {
                        dest.mkdirs()
                    } else {
                        dest.parentFile?.mkdirs()
                        FileOutputStream(dest).use { out -> zis.copyTo(out) }
                    }
                    zis.closeEntry()
                }
            }
        } ?: throw IllegalStateException("Cannot open ZIP stream")

        loadProject(targetDir) ?: throw IllegalStateException("Imported ZIP did not contain valid module.prop")
    }

    fun validateProject(projectDir: File): ValidationResult {
        val issues = mutableListOf<ValidationIssue>()
        if (!projectDir.isDirectory) {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, ".", "Project directory does not exist"))
            return ValidationResult(false, issues)
        }

        val propFile = File(projectDir, "module.prop")
        if (!propFile.isFile) {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, "module.prop", "Missing required module.prop"))
            return ValidationResult(false, issues)
        }

        val props = Properties()
        runCatching { propFile.reader(Charsets.UTF_8).use { props.load(it) } }.onFailure {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, "module.prop", "Parse error: ${it.message}"))
        }

        val id = props.getProperty("id")?.trim().orEmpty()
        val name = props.getProperty("name")?.trim().orEmpty()
        val version = props.getProperty("version")?.trim().orEmpty()
        val versionCode = props.getProperty("versionCode")?.trim().orEmpty()
        val pluginVer = (props.getProperty("axeronPlugin") ?: props.getProperty("bbtPlugin"))?.trim().orEmpty()

        if (!VALID_MODULE_ID.matches(id)) {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, "module.prop", "Invalid id '$id'. Must match ^[a-zA-Z][a-zA-Z0-9._-]+$"))
        }
        if (name.isEmpty()) {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, "module.prop", "Missing 'name' property"))
        }
        if (version.isEmpty()) {
            issues.add(ValidationIssue(ValidationSeverity.WARNING, "module.prop", "Missing 'version' string (e.g. v1.0.0)"))
        }
        if (versionCode.toIntOrNull() == null || (versionCode.toIntOrNull() ?: 0) <= 0) {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, "module.prop", "'versionCode' must be a positive integer"))
        }
        val minApi = pluginVer.toIntOrNull()
        if (minApi == null) {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, "module.prop", "'axeronPlugin' must be an integer API version (e.g. ${AxeronApiConstant.server.VERSION_CODE})"))
        } else if (minApi > AxeronApiConstant.server.VERSION_CODE.toInt()) {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, "module.prop", "axeronPlugin=$minApi exceeds current manager API ${AxeronApiConstant.server.VERSION_CODE}"))
        }

        val allFiles = projectDir.walkTopDown().filter { it.isFile }.toList()
        val hasEntrypoint = listOf("customize.sh", "post-fs-data.sh", "service.sh", "action.sh", "system.prop")
            .any { File(projectDir, it).isFile } ||
            File(projectDir, "webroot/index.html").isFile ||
            File(projectDir, "system/bin").isDirectory

        if (!hasEntrypoint) {
            issues.add(ValidationIssue(ValidationSeverity.WARNING, ".", "No scripts, system/bin binaries, or webroot/index.html found"))
        }

        val webrootDir = File(projectDir, "webroot")
        if (webrootDir.isDirectory && !File(webrootDir, "index.html").isFile) {
            issues.add(ValidationIssue(ValidationSeverity.ERROR, "webroot", "webroot/ directory exists without index.html"))
        }

        allFiles.forEach { file ->
            val rel = file.relativeTo(projectDir).path.replace('\\', '/')
            if (rel.endsWith(".sh") || rel.startsWith("system/bin/")) {
                val raw = runCatching { file.readBytes() }.getOrNull()
                if (raw != null && raw.contains('\r'.code.toByte())) {
                    issues.add(ValidationIssue(ValidationSeverity.ERROR, rel, "Contains CRLF (\\r\\n) line endings; Android /system/bin/sh requires LF (\\n)"))
                }
                val text = raw?.toString(Charsets.UTF_8).orEmpty()
                if (text.isBlank()) {
                    issues.add(ValidationIssue(ValidationSeverity.WARNING, rel, "Script file is empty"))
                } else if (!text.startsWith("#!")) {
                    issues.add(ValidationIssue(ValidationSeverity.WARNING, rel, "Missing shebang (e.g. #!/system/bin/sh)"))
                }
            } else if (rel.endsWith(".json")) {
                val text = runCatching { file.readText(Charsets.UTF_8).trim() }.getOrDefault("")
                if (text.isNotEmpty()) {
                    val jsonOk = runCatching {
                        val parsed = JsonParser.parseString(text)
                        parsed.isJsonObject || parsed.isJsonArray
                    }.getOrDefault(false)
                    if (!jsonOk) {
                        issues.add(ValidationIssue(ValidationSeverity.ERROR, rel, "Invalid JSON syntax"))
                    }
                }
            }
        }

        return ValidationResult(
            valid = issues.none { it.severity == ValidationSeverity.ERROR },
            issues = issues
        )
    }

    fun buildModuleZip(projectDir: File, outputFile: File): Result<File> = runCatching {
        val validation = validateProject(projectDir)
        if (!validation.valid) {
            val firstErrors = validation.issues
                .filter { it.severity == ValidationSeverity.ERROR }
                .joinToString("; ") { "${it.file}: ${it.message}" }
            throw IllegalStateException("Validation failed: $firstErrors")
        }

        outputFile.parentFile?.mkdirs()
        val canonicalRoot = projectDir.canonicalFile
        ZipOutputStream(BufferedOutputStream(FileOutputStream(outputFile))).use { zos ->
            canonicalRoot.walkTopDown()
                .filter { it.isFile && !it.name.endsWith(".zip") }
                .sortedBy { it.relativeTo(canonicalRoot).path }
                .forEach { file ->
                    val rel = file.relativeTo(canonicalRoot).path.replace('\\', '/')
                    if (!PluginArchiveValidator.isSafeZipEntryPath(rel, canonicalRoot)) {
                        throw SecurityException("Unsafe relative path: $rel")
                    }
                    val entry = ZipEntry(rel).apply { time = file.lastModified() }
                    zos.putNextEntry(entry)
                    file.inputStream().use { it.copyTo(zos) }
                    zos.closeEntry()
                }
        }
        outputFile
    }

    fun exportZipToUri(context: Context, zipFile: File, destUri: Uri): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(destUri)?.use { out ->
            zipFile.inputStream().use { input -> input.copyTo(out) }
        } ?: throw IllegalStateException("Failed to open destination stream")
    }

    fun syntaxHighlight(code: String, fileName: String, isDark: Boolean): AnnotatedString {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        val commentColor = if (isDark) Color(0xFF6A9955) else Color(0xFF2E7D32)
        val keywordColor = if (isDark) Color(0xFF569CD6) else Color(0xFF005CC5)
        val stringColor = if (isDark) Color(0xFFCE9178) else Color(0xFFB35900)
        val keyColor = if (isDark) Color(0xFF9CDCFE) else Color(0xFF0550AE)
        val numberColor = if (isDark) Color(0xFFB5CEA8) else Color(0xFF098658)

        return buildAnnotatedString {
            append(code)
            when (ext) {
                "sh", "" -> {
                    applyRegex(code, Regex("(?m)#.*$"), SpanStyle(color = commentColor))
                    applyRegex(code, Regex("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'"), SpanStyle(color = stringColor))
                    applyRegex(
                        code,
                        Regex("\\b(if|then|else|elif|fi|for|while|do|done|case|esac|in|function|local|export|return|exit|echo|ui_print|abort|set_perm|set_perm_recursive|grep_prop|grep_get_prop)\\b"),
                        SpanStyle(color = keywordColor, fontWeight = FontWeight.SemiBold)
                    )
                    applyRegex(code, Regex("\\$[A-Za-z_][A-Za-z0-9_]*|\\$\\{[^}]+\\}"), SpanStyle(color = keyColor))
                }
                "js" -> {
                    applyRegex(code, Regex("(?m)//.*$|/\\*[\\s\\S]*?\\*/"), SpanStyle(color = commentColor))
                    applyRegex(code, Regex("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|`(?:\\\\.|[^`\\\\])*`"), SpanStyle(color = stringColor))
                    applyRegex(
                        code,
                        Regex("\\b(import|export|from|const|let|var|function|async|await|return|if|else|try|catch|throw|new|class|true|false|null|undefined)\\b"),
                        SpanStyle(color = keywordColor, fontWeight = FontWeight.SemiBold)
                    )
                    applyRegex(code, Regex("\\b\\d+(\\.\\d+)?\\b"), SpanStyle(color = numberColor))
                }
                "json" -> {
                    applyRegex(code, Regex("\"(?:\\\\.|[^\"\\\\])*\"(?=\\s*:)"), SpanStyle(color = keyColor, fontWeight = FontWeight.SemiBold))
                    applyRegex(code, Regex(":\\s*\"(?:\\\\.|[^\"\\\\])*\""), SpanStyle(color = stringColor))
                    applyRegex(code, Regex("\\b(true|false|null|\\d+(\\.\\d+)?)\\b"), SpanStyle(color = numberColor))
                }
                "prop", "properties" -> {
                    applyRegex(code, Regex("(?m)^#.*$"), SpanStyle(color = commentColor))
                    applyRegex(code, Regex("(?m)^[A-Za-z0-9._-]+(?==)"), SpanStyle(color = keyColor, fontWeight = FontWeight.SemiBold))
                }
                "html" -> {
                    applyRegex(code, Regex("<!--[\\s\\S]*?-->"), SpanStyle(color = commentColor))
                    applyRegex(code, Regex("</?[A-Za-z0-9-]+|/?\\s*>"), SpanStyle(color = keywordColor))
                    applyRegex(code, Regex("\"(?:\\\\.|[^\"\\\\])*\""), SpanStyle(color = stringColor))
                }
                "css" -> {
                    applyRegex(code, Regex("/\\*[\\s\\S]*?\\*/"), SpanStyle(color = commentColor))
                    applyRegex(code, Regex("[a-zA-Z-]+(?=\\s*:)"), SpanStyle(color = keyColor))
                    applyRegex(code, Regex(":[^;{}]+"), SpanStyle(color = stringColor))
                }
                "md" -> {
                    applyRegex(code, Regex("(?m)^#{1,6}\\s+.*$"), SpanStyle(color = keywordColor, fontWeight = FontWeight.Bold))
                    applyRegex(code, Regex("`[^`]+`"), SpanStyle(color = stringColor))
                }
            }
        }
    }

    private fun AnnotatedString.Builder.applyRegex(text: String, regex: Regex, style: SpanStyle) {
        regex.findAll(text).forEach { match ->
            addStyle(style, match.range.first, match.range.last + 1)
        }
    }

    private fun writeTextLf(file: File, content: String) {
        file.parentFile?.mkdirs()
        file.writeText(content.replace("\r\n", "\n"), Charsets.UTF_8)
    }

    private fun buildModuleProp(spec: ModuleSpec): String = buildString {
        appendLine("id=${spec.id}")
        appendLine("name=${spec.name}")
        appendLine("version=${spec.version}")
        appendLine("versionCode=${spec.versionCode}")
        appendLine("author=${spec.author.ifBlank { "BuildBetter Developer" }}")
        appendLine("description=${spec.description.ifBlank { "Created with BBT Module Studio" }}")
        appendLine("axeronPlugin=${spec.minBbtVersion}")
        appendLine("bbtMode=${spec.executionMode.id}")
        appendLine("bbtIcon=${spec.iconSymbol}")
    }

    private fun buildCustomizeSh(spec: ModuleSpec, template: ModuleTemplate): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("# BBT Manager / AxManager Plugin Installer")
        appendLine("ui_print \"Installing ${spec.name} (${spec.version})\"")
        appendLine("ui_print \"- Mode: ${spec.executionMode.label} | API: \$API (\$ARCH)\"")
        if (template == ModuleTemplate.UTILITY || template == ModuleTemplate.QUICKSHELL_SCRIPT || template == ModuleTemplate.DEV_TEST) {
            appendLine("[ -d \"\$MODPATH/system/bin\" ] && set_perm_recursive \"\$MODPATH/system/bin\" \"\$(id -u)\" \"\$(id -g)\" 0755 0755")
        }
        appendLine("ui_print \"- Setup complete\"")
    }

    private fun buildServiceSh(spec: ModuleSpec): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("MODDIR=\${0%/*}")
        appendLine("mkdir -p \"\$MODDIR/logs\"")
        appendLine("echo \"[\$(date '+%Y-%m-%d %H:%M:%S')] ${spec.id} service started (uid=\$(id -u))\" >> \"\$MODDIR/logs/service.log\"")
    }

    private fun buildPostFsDataSh(spec: ModuleSpec): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("MODDIR=\${0%/*}")
        appendLine("mkdir -p \"\$MODDIR/logs\"")
        appendLine("echo \"[\$(date '+%Y-%m-%d %H:%M:%S')] ${spec.id} post-fs-data ran\" >> \"\$MODDIR/logs/boot.log\"")
    }

    private fun buildActionSh(spec: ModuleSpec): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("MODDIR=\${0%/*}")
        appendLine("echo \"=== ${spec.name} (${spec.version}) ===\"")
        appendLine("echo \"ID: ${spec.id}\"")
        appendLine("echo \"Execution UID: \$(id)\"")
        appendLine("echo \"Device: \$(getprop ro.product.manufacturer) \$(getprop ro.product.model) (Android \$(getprop ro.build.version.release))\"")
    }

    private fun buildSysInfoActionSh(spec: ModuleSpec): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("echo \"=== ${spec.name} System Snapshot ===\"")
        appendLine("echo \"Model: \$(getprop ro.product.manufacturer) \$(getprop ro.product.model)\"")
        appendLine("echo \"Android: \$(getprop ro.build.version.release) (SDK \$(getprop ro.build.version.sdk))\"")
        appendLine("echo \"Kernel: \$(uname -r)\"")
        appendLine("echo \"Execution: \$(id)\"")
        appendLine("uptime")
    }

    private fun buildCliScript(spec: ModuleSpec): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("echo \"${spec.name} CLI (${spec.version}) running as \$(id -un) (uid=\$(id -u))\"")
    }

    private fun buildQuickShellHelper(spec: ModuleSpec): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("echo \"[${spec.id}] QuickShell helper ready\"")
        appendLine("echo \"Arguments: \$*\"")
    }

    private fun buildUninstallSh(spec: ModuleSpec): String = buildString {
        appendLine("#!/system/bin/sh")
        appendLine("MODDIR=\${0%/*}")
        appendLine("rm -rf \"\$MODDIR/logs\"")
    }

    private fun writeWebUiFiles(webroot: File, spec: ModuleSpec, sysInfo: Boolean) {
        webroot.mkdirs()
        writeTextLf(
            File(webroot, "index.html"),
            """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${spec.name}</title>
  <link rel="stylesheet" href="style.css" />
</head>
<body>
  <main class="card">
    <div class="badge">BBT WebUI</div>
    <h1>${spec.name}</h1>
    <p class="subtitle">${spec.id} • ${spec.version}</p>
    <div id="env" class="panel">Loading runtime info…</div>
    <button id="runBtn">Run ${if (sysInfo) "System Check" else "Sample Command"}</button>
    <pre id="output" class="output">Ready.</pre>
  </main>
  <script type="module" src="app.js"></script>
</body>
</html>
"""
        )
        writeTextLf(
            File(webroot, "style.css"),
            """:root { color-scheme: dark; }
body { margin: 0; font-family: system-ui, sans-serif; background: #0d1117; color: #e6edf3; padding: 20px; }
.card { max-width: 640px; margin: 0 auto; background: #161b22; border: 1px solid #30363d; border-radius: 16px; padding: 20px; }
.badge { display: inline-block; padding: 4px 10px; border-radius: 999px; background: #0ea5e922; color: #38bdf8; font-size: 12px; font-weight: 600; }
h1 { margin: 10px 0 4px; font-size: 22px; }
.subtitle { margin: 0 0 16px; color: #8b949e; font-size: 13px; }
.panel { background: #0d1117; border-radius: 10px; padding: 12px; font-size: 13px; margin-bottom: 14px; }
button { background: #38bdf8; color: #09131f; border: 0; border-radius: 10px; padding: 10px 16px; font-weight: 700; cursor: pointer; }
.output { background: #0d1117; border-radius: 10px; padding: 12px; font-family: monospace; font-size: 12px; white-space: pre-wrap; margin-top: 14px; }
"""
        )
        val cmd = if (sysInfo) "id; uname -a; df -h /data" else "id; echo 'Hello from BBT WebUI'"
        val quotedCmd = Gson().toJson(cmd)
        writeTextLf(
            File(webroot, "app.js"),
            """import { exec, getDeviceInfo, getExecutionMode, toast } from 'bbt://plugin.local/bbt.js';

const envEl = document.getElementById('env');
const outEl = document.getElementById('output');
const runBtn = document.getElementById('runBtn');

const device = getDeviceInfo();
const execMode = getExecutionMode();
envEl.textContent = `${'$'}{device.manufacturer || 'Android'} ${'$'}{device.model || ''} • Mode: ${'$'}{execMode.mode} (uid=${'$'}{execMode.uid})`;

runBtn.addEventListener('click', async () => {
  outEl.textContent = 'Running…';
  const res = await exec($quotedCmd);
  outEl.textContent = `[exit ${'$'}{res.errno}]\n${'$'}{res.stdout || ''}${'$'}{res.stderr ? '\n[stderr]\n' + res.stderr : ''}`;
  toast('Command finished: exit ' + res.errno);
});
"""
        )
    }
}
