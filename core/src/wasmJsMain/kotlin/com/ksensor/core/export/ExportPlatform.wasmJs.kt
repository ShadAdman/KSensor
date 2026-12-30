package com.ksensor.core.export

actual fun writeExportToFile(path: String, content: String): Result<String> =
    Result.failure(UnsupportedOperationException("File export is not supported on WasmJS"))

actual fun copyExportToClipboard(content: String): Result<Unit> =
    Result.failure(UnsupportedOperationException("Clipboard export is not supported on WasmJS"))
