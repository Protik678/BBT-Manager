package frb.axeron.manager.studio

import frb.axeron.manager.data.PluginArchiveValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileInputStream

class ModuleStudioEngineTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun allSixTemplatesValidateAndBuildValidZips() {
        val root = tempFolder.newFolder("studio")
        val outDir = tempFolder.newFolder("zips")

        ModuleTemplate.entries.forEachIndexed { idx, template ->
            val spec = ModuleSpec(
                name = "Test ${template.title}",
                id = "test_tpl_$idx",
                author = "BBT",
                version = "v1.0.0",
                versionCode = 100 + idx,
                description = "Template verification",
                minBbtVersion = 30000,
                executionMode = template.defaultMode
            )
            val created = ModuleStudioEngine.createProjectInRoot(root, spec, template)
            assertTrue("Create failed for $template: ${created.exceptionOrNull()}", created.isSuccess)
            val project = created.getOrThrow()

            val validation = ModuleStudioEngine.validateProject(project.projectDir)
            assertTrue("Validation failed for $template: ${validation.issues}", validation.valid)

            val zipFile = File(outDir, "${spec.id}.zip")
            val built = ModuleStudioEngine.buildModuleZip(project.projectDir, zipFile)
            assertTrue("Build failed for $template: ${built.exceptionOrNull()}", built.isSuccess)
            assertTrue(zipFile.length() > 0L)

            val archiveReport = FileInputStream(zipFile).use {
                PluginArchiveValidator.validateStream(it, managerPluginVersion = 30000)
            }
            assertTrue("Archive invalid for $template: ${archiveReport.errors}", archiveReport.valid)
        }
    }

    @Test
    fun validatorRejectsCrlfInShellScriptsAndInvalidJson() {
        val root = tempFolder.newFolder("bad_studio")
        val spec = ModuleSpec(
            name = "Bad Script Mod",
            id = "bad_script_mod",
            author = "BBT",
            version = "v1.0.0",
            versionCode = 1,
            description = "Test",
            minBbtVersion = 30000,
            executionMode = ExecutionModeSupport.SHELL
        )
        val project = ModuleStudioEngine.createProjectInRoot(root, spec, ModuleTemplate.BASIC).getOrThrow()
        File(project.projectDir, "service.sh").writeBytes("#!/system/bin/sh\r\necho hi\r\n".toByteArray())
        File(project.projectDir, "config.json").writeText("{bad json")

        val validation = ModuleStudioEngine.validateProject(project.projectDir)
        assertFalse(validation.valid)
        assertTrue(validation.issues.any { it.file == "service.sh" && it.message.contains("CRLF") })
        assertTrue(validation.issues.any { it.file == "config.json" && it.message.contains("JSON") })
    }
}
