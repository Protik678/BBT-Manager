package frb.axeron.manager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class PluginArchiveValidatorTest {

    private fun buildZip(entries: List<Pair<String, String>>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            entries.forEach { (name, content) ->
                zos.putNextEntry(ZipEntry(name))
                zos.write(content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
        return out.toByteArray()
    }

    @Test
    fun acceptsValidPluginZip() {
        val zip = buildZip(
            listOf(
                "module.prop" to "id=demo_plugin\nname=Demo Plugin\nversion=v1.0.0\nversionCode=100\naxeronPlugin=30000\n",
                "customize.sh" to "#!/system/bin/sh\nui_print hi\n",
                "webroot/index.html" to "<h1>Hi</h1>"
            )
        )
        val report = PluginArchiveValidator.validateStream(ByteArrayInputStream(zip), managerPluginVersion = 30000)
        assertTrue(report.valid)
        assertEquals("demo_plugin", report.moduleId)
        assertTrue(report.hasWebUi)
        assertEquals(listOf("customize.sh"), report.scripts)
    }

    @Test
    fun rejectsZipSlipTraversal() {
        val zip = buildZip(
            listOf(
                "module.prop" to "id=demo_plugin\nname=Demo\nversionCode=1\naxeronPlugin=30000\n",
                "../../evil.sh" to "echo pwn"
            )
        )
        val report = PluginArchiveValidator.validateStream(ByteArrayInputStream(zip), managerPluginVersion = 30000)
        assertFalse(report.valid)
        assertTrue(report.errors.any { it.contains("traversal", ignoreCase = true) })
    }

    @Test
    fun rejectsBackslashAndLeadingSlash() {
        assertFalse(PluginArchiveValidator.isSafeZipEntryPath("/etc/passwd"))
        assertFalse(PluginArchiveValidator.isSafeZipEntryPath("dir\\file.sh"))
        assertFalse(PluginArchiveValidator.isSafeZipEntryPath("a/../../b"))
        assertTrue(PluginArchiveValidator.isSafeZipEntryPath("webroot/app.js"))
    }

    @Test
    fun rejectsIncompatiblePluginApiVersion() {
        val zip = buildZip(
            listOf(
                "module.prop" to "id=future_mod\nname=Future\nversionCode=1\naxeronPlugin=99999\n"
            )
        )
        val report = PluginArchiveValidator.validateStream(ByteArrayInputStream(zip), managerPluginVersion = 30000)
        assertFalse(report.valid)
        assertTrue(report.errors.any { it.contains("99999") })
    }
}
