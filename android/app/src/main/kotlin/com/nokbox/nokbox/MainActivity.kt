package com.nokbox.nokbox

import com.ryanheise.audioservice.AudioServiceActivity
import android.net.Uri
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import java.io.File
import java.io.FileOutputStream

class MainActivity : AudioServiceActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "com.nokbox/media_import")
            .setMethodCallHandler { call, result ->
                if (call.method != "copyContentUri") {
                    result.notImplemented()
                    return@setMethodCallHandler
                }

                val uriValue = call.argument<String>("uri")
                val targetValue = call.argument<String>("targetPath")
                if (uriValue.isNullOrBlank() || targetValue.isNullOrBlank()) {
                    result.error("invalid_arguments", "A content URI and target path are required.", null)
                    return@setMethodCallHandler
                }

                try {
                    val input = contentResolver.openInputStream(Uri.parse(uriValue))
                        ?: throw IllegalStateException("Android could not open the selected document.")
                    val target = File(targetValue)
                    target.parentFile?.mkdirs()
                    input.use { source ->
                        FileOutputStream(target).use { output -> source.copyTo(output) }
                    }
                    result.success(target.length())
                } catch (error: Exception) {
                    result.error("content_copy_failed", error.message ?: error.javaClass.simpleName, null)
                }
            }
    }
}
