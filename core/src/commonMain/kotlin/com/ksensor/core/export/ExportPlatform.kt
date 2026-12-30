package com.ksensor.core.export

/**
 * Writes exported content to the file system at [path].
 * Returns the resolved path on success, or a failure if file I/O is unsupported or fails.
 */
expect fun writeExportToFile(path: String, content: String): Result<String>

/**
 * Copies exported text content to the platform clipboard.
 * Returns [Unit] on success, or a failure if clipboard access is unsupported or fails.
 */
expect fun copyExportToClipboard(content: String): Result<Unit>
