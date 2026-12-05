package frb.axeron.manager.studio

import java.io.File

enum class ExecutionModeSupport(val id: String, val label: String) {
    SHELL("shell", "Shell (ADB)"),
    ROOT("root", "Root"),
    BOTH("both", "Shell & Root");

    companion object {
        fun fromId(id: String?): ExecutionModeSupport =
            entries.firstOrNull { it.id.equals(id?.trim(), ignoreCase = true) } ?: BOTH
    }
}

enum class ModuleTemplate(
    val title: String,
    val subtitle: String,
    val defaultMode: ExecutionModeSupport
) {
    BASIC(
        title = "Basic Plugin",
        subtitle = "Minimal module.prop, customize.sh, service.sh, uninstall.sh",
        defaultMode = ExecutionModeSupport.BOTH
    ),
    UTILITY(
        title = "Utility Plugin",
        subtitle = "Ships a CLI binary in system/bin/ + action.sh trigger",
        defaultMode = ExecutionModeSupport.BOTH
    ),
    WEBUI(
        title = "WebUI Plugin",
        subtitle = "Interactive HTML/CSS/JS dashboard using bbt.js & ksu APIs",
        defaultMode = ExecutionModeSupport.BOTH
    ),
    SYSINFO(
        title = "System Information Plugin",
        subtitle = "Live device telemetry WebUI + diagnostic action.sh",
        defaultMode = ExecutionModeSupport.SHELL
    ),
    QUICKSHELL_SCRIPT(
        title = "QuickShell Script Plugin",
        subtitle = "Reusable shell script toolkit callable from QuickShell & action.sh",
        defaultMode = ExecutionModeSupport.BOTH
    ),
    DEV_TEST(
        title = "Developer Test Plugin",
        subtitle = "Complete lifecycle suite (post-fs-data, service, prop, bin, webroot)",
        defaultMode = ExecutionModeSupport.BOTH
    )
}

data class ModuleSpec(
    val name: String,
    val id: String,
    val author: String,
    val version: String,
    val versionCode: Int,
    val description: String,
    val minBbtVersion: Int,
    val executionMode: ExecutionModeSupport,
    val iconSymbol: String = "BBT"
)

data class StudioProject(
    val spec: ModuleSpec,
    val projectDir: File,
    val fileCount: Int,
    val lastModifiedMs: Long
)

enum class ValidationSeverity { ERROR, WARNING }

data class ValidationIssue(
    val severity: ValidationSeverity,
    val file: String,
    val message: String
)

data class ValidationResult(
    val valid: Boolean,
    val issues: List<ValidationIssue>
) {
    val errorCount: Int get() = issues.count { it.severity == ValidationSeverity.ERROR }
    val warningCount: Int get() = issues.count { it.severity == ValidationSeverity.WARNING }
}
