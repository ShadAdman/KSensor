package com.ksensor.core.export

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File

actual fun writeExportToFile(path: String, content: String): Result<String> = runCatching {
    val file = File(path)
    file.parentFile?.mkdirs()
    file.writeText(content)
    file.absolutePath
}

actual fun copyExportToClipboard(content: String): Result<Unit> = runCatching {
    val clipboard = Toolkit.getDefaultToolkit().systemClipboard
    clipboard.setContents(StringSelection(content), null)
}
