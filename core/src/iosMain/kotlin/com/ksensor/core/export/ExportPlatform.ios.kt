package com.ksensor.core.export

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.writeToFile
import platform.UIKit.UIPasteboard

@OptIn(ExperimentalForeignApi::class)
actual fun writeExportToFile(path: String, content: String): Result<String> = runCatching {
    val nsString = NSString.create(string = content)
    val success = nsString.writeToFile(
        path = path,
        atomically = true,
        encoding = NSUTF8StringEncoding,
        error = null
    )
    if (!success) {
        error("Failed to write export file to $path")
    }
    path
}

actual fun copyExportToClipboard(content: String): Result<Unit> = runCatching {
    UIPasteboard.generalPasteboard.string = content
}
