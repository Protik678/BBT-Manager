package frb.axeron.manager.ui.webui.interfaces

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Toast
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import frb.axeron.api.Axeron
import frb.axeron.api.AxeronPluginService
import frb.axeron.manager.BuildConfig
import frb.axeron.server.PluginInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import java.io.File

/**
 * BBT-specific WebUI JavaScript bridge (`window.BBT`).
 * Only bound to isolated plugin origins inside WebUIActivity; validates plugin identity
 * and tags all spawned commands with [plugin.prop.id] for lifecycle tracking.
 */
class BbtWebInterface(
    private val context: Context,
    private val webView: WebView,
    private val modDir: File,
    private val plugin: PluginInfo
) {
    private val pluginBin: String
        get() = "${modDir.absolutePath}/system/bin"

    private val scope: CoroutineScope =
        (context as? LifecycleOwner)?.lifecycleScope ?: CoroutineScope(SupervisorJob())

    private fun isValidPluginIdentity(): Boolean {
        val id = plugin.prop.id
        return id.isNotBlank() && id == modDir.name && modDir.isDirectory
    }

    private fun buildCommand(command: String, options: String?): String = buildString {
        val opts = if (options.isNullOrBlank()) JSONObject() else JSONObject(options)
        val cwd = opts.optString("cwd")
        if (!TextUtils.isEmpty(cwd)) {
            append("cd ").append(cwd).append(';')
        }
        append("export PATH=").append(pluginBin).append(":\$PATH;")
        opts.optJSONObject("env")?.let { env ->
            env.keys().forEach { key ->
                if (Regex("^[A-Za-z_][A-Za-z0-9_]*$").matches(key)) {
                    append("export ").append(key).append('=').append(env.optString(key)).append(';')
                }
            }
        }
        append(command)
    }

    @JavascriptInterface
    fun exec(command: String, options: String?, callbackFunc: String) {
        if (!isValidPluginIdentity()) {
            val js = "(function(){try{${callbackFunc}(-1,'','Invalid plugin identity');}catch(e){}})();"
            webView.post { webView.evaluateJavascript(js, null) }
            return
        }
        if (!Regex("^[A-Za-z_][A-Za-z0-9_]*$").matches(callbackFunc)) return

        val finalCommand = buildCommand(command, options)
        scope.launch(Dispatchers.IO) {
            val result = AxeronPluginService.execWithIO(
                cmd = finalCommand,
                useBusybox = false,
                hideStderr = false,
                pluginId = plugin.prop.id
            )
            val jsCode = "(function() { try { ${callbackFunc}(${result.code}, ${
                JSONObject.quote(result.out)
            }, ${JSONObject.quote(result.err)}); } catch(e) { console.error(e); } })();"
            webView.post { webView.evaluateJavascript(jsCode, null) }
        }
    }

    @JavascriptInterface
    fun execSync(command: String, options: String?): String {
        if (!isValidPluginIdentity()) {
            return JSONObject().put("errno", -1).put("stdout", "").put("stderr", "Invalid plugin identity").toString()
        }
        val finalCommand = buildCommand(command, options)
        val result = runBlocking(Dispatchers.IO) {
            AxeronPluginService.execWithIO(
                cmd = finalCommand,
                useBusybox = false,
                hideStderr = false,
                pluginId = plugin.prop.id
            )
        }
        return JSONObject()
            .put("errno", result.code)
            .put("stdout", result.out)
            .put("stderr", result.err)
            .toString()
    }

    @JavascriptInterface
    fun getDeviceInfo(): String = JSONObject()
        .put("manufacturer", Build.MANUFACTURER)
        .put("model", Build.MODEL)
        .put("device", Build.DEVICE)
        .put("androidVersion", Build.VERSION.RELEASE)
        .put("sdkInt", Build.VERSION.SDK_INT)
        .put("abi", Build.SUPPORTED_ABIS.firstOrNull().orEmpty())
        .put("bbtVersionName", BuildConfig.VERSION_NAME)
        .put("bbtVersionCode", BuildConfig.VERSION_CODE)
        .toString()

    @JavascriptInterface
    fun getPluginInfo(): String = JSONObject()
        .put("id", plugin.prop.id)
        .put("name", plugin.prop.name)
        .put("version", plugin.prop.version)
        .put("versionCode", plugin.prop.versionCode)
        .put("author", plugin.prop.author)
        .put("enabled", plugin.enabled)
        .put("hasWebUi", plugin.hasWebUi)
        .put("hasActionScript", plugin.hasActionScript)
        .toString()

    @JavascriptInterface
    fun getExecutionMode(): String {
        val running = runCatching { Axeron.pingBinder() }.getOrDefault(false)
        val info = if (running) runCatching { Axeron.getAxeronInfo() }.getOrNull() else null
        return JSONObject()
            .put("running", running)
            .put("isRoot", info?.isRoot() == true)
            .put("uid", info?.serverInfo?.uid ?: -1)
            .put("mode", if (info?.isRoot() == true) "root" else if (running) "shell" else "stopped")
            .toString()
    }

    @JavascriptInterface
    fun toast(msg: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }
}
