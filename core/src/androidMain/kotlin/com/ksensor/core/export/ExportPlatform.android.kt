package com.ksensor.core.export

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.ksensor.core.context.KSensorContext
import java.io.File

actual fun writeExportToFile(path: String, content: String): Result<String> = runCatching {
    val file = File(path)
    file.parentFile?.mkdirs()
    file.writeText(content)
    file.absolutePath
}

actual fun copyExportToClipboard(content: String): Result<Unit> = runCatching {
    val context = KSensorContext.get()
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        ?: error("ClipboardManager unavailable on Android")
    clipboard.setPrimaryClip(ClipData.newPlainText("KSensor Export", content))
}
