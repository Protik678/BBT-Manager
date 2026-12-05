package frb.axeron.manager.data

import android.content.Context
import android.net.Uri
import frb.axeron.shared.AxeronApiConstant
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.Properties
import java.util.zip.ZipInputStream

/**
 * Validates plugin ZIP archives before flashing:
 * - Rejects Zip Slip path traversal (`..`, absolute paths, backslashes, NUL bytes)
 * - Parses and validates `module.prop` (`id`, `name`, `version`, `versionCode`, `axeronPlugin`/`bbtPlugin`)
 * - Summarizes executable scripts and WebUI presence for explicit user consent
 */
object PluginArchiveValidator {

    private val VALID_ID = Regex("^[a-zA-Z][a-zA-Z0-9._-]+$")
    private const val MAX_PROP_BYTES = 64 * 1024

    data class Report(
        val valid: Boolean,
        val moduleId: String = "",
        val moduleName: String = "",
        val version: String = "",
        val versionCode: Int = 0,
        val minPluginVersion: Int = 0,
        val entryCount: Int = 0,
        val totalUncompressedBytes: Long = 0L,
        val scripts: List<String> = emptyList(),
        val hasWebUi: Boolean = false,
        val errors: List<String> = emptyList(),
        val warnings: List<String> = emptyList()
    )

    fun validate(context: Context, uri: Uri): Report = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            validateStream(stream, AxeronApiConstant.server.VERSION_CODE.toInt())
        } ?: Report(valid = false, errors = listOf("Unable to open ZIP archive stream"))
    }.getOrElse { err ->
        Report(valid = false, errors = listOf("Failed to read ZIP: ${err.message ?: err.javaClass.simpleName}"))
    }

    internal fun validateStream(
        input: InputStream,
        managerPluginVersion: Int = AxeronApiConstant.server.VERSION_CODE.toInt()
    ): Report {
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val scripts = mutableListOf<String>()
        var hasWebUi = false
        var entryCount = 0
        var totalBytes = 0L
        var modulePropBytes: ByteArray? = null

        val sandboxRoot = File("/virtual_plugin_root").canonicalFile
        ZipInputStream(input.buffered()).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                entryCount++
                val name = entry.name

                if (!isSafeZipEntryPath(name, sandboxRoot)) {
                    errors.add("Unsafe ZIP path traversal entry: '$name'")
                    zis.closeEntry()
                    continue
                }

                val normalized = name.trimStart('/')
                if (normalized == "module.prop" && !entry.isDirectory) {
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(4096)
                    var readTotal = 0
                    while (true) {
                        val n = zis.read(buf)
                        if (n <= 0) break
                        readTotal += n
                        if (readTotal <= MAX_PROP_BYTES) out.write(buf, 0, n)
                    }
                    modulePropBytes = out.toByteArray()
                } else if (!entry.isDirectory) {
                    val size = entry.size
                    if (size > 0) totalBytes += size
                }

                if (normalized in setOf(
                        "customize.sh",
                        "post-fs-data.sh",
                        "service.sh",
                        "action.sh",
                        "uninstall.sh"
                    )
                ) {
                    scripts.add(normalized)
                }
                if (normalized == "webroot/index.html") {
                    hasWebUi = true
                }
                zis.closeEntry()
            }
        }

        if (entryCount == 0) {
            errors.add("Archive is empty or not a valid ZIP file")
        }

        val props = Properties()
        if (modulePropBytes == null) {
            errors.add("Missing module.prop at archive root")
        } else {
            runCatching {
                props.load(modulePropBytes.inputStream().reader(Charsets.UTF_8))
            }.onFailure {
                errors.add("Malformed module.prop: ${it.message}")
            }
        }

        val id = props.getProperty("id")?.trim().orEmpty()
        val name = props.getProperty("name")?.trim().orEmpty()
        val version = props.getProperty("version")?.trim().orEmpty()
        val versionCodeStr = props.getProperty("versionCode")?.trim().orEmpty()
        val pluginApiStr = (props.getProperty("axeronPlugin") ?: props.getProperty("bbtPlugin"))?.trim().orEmpty()

        if (modulePropBytes != null) {
            if (!VALID_ID.matches(id)) {
                errors.add("Invalid module id '$id' (must match ^[a-zA-Z][a-zA-Z0-9._-]+$)")
            }
            if (name.isEmpty()) {
                errors.add("module.prop is missing 'name'")
            }
            if (versionCodeStr.toIntOrNull() == null) {
                warnings.add("module.prop versionCode is missing or non-numeric")
            }
            val minVer = pluginApiStr.toIntOrNull()
            if (minVer == null) {
                errors.add("module.prop must specify integer axeronPlugin version")
            } else if (minVer > managerPluginVersion) {
                errors.add("Requires plugin API >= $minVer (current: $managerPluginVersion)")
            }
        }

        if (scripts.isNotEmpty()) {
            warnings.add("Contains executable shell scripts (${scripts.joinToString(", ")}). Only install from trusted sources.")
        }

        return Report(
            valid = errors.isEmpty(),
            moduleId = id,
            moduleName = name,
            version = version,
            versionCode = versionCodeStr.toIntOrNull() ?: 0,
            minPluginVersion = pluginApiStr.toIntOrNull() ?: 0,
            entryCount = entryCount,
            totalUncompressedBytes = totalBytes,
            scripts = scripts,
            hasWebUi = hasWebUi,
            errors = errors,
            warnings = warnings
        )
    }

    internal fun isSafeZipEntryPath(entryName: String, canonicalRoot: File = File("/virtual_plugin_root").canonicalFile): Boolean {
        if (entryName.isEmpty() || entryName.contains('\u0000') || entryName.contains('\\')) return false
        if (entryName.startsWith("/")) return false
        val segments = entryName.split('/')
        if (segments.any { it == ".." }) return false
        val resolved = File(canonicalRoot, entryName).canonicalFile
        val rootPath = canonicalRoot.path
        val resPath = resolved.path
        return resPath == rootPath || resPath.startsWith(rootPath + File.separator)
    }
}
