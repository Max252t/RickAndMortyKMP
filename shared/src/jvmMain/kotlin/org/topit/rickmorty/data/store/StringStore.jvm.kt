package org.topit.rickmorty.data.store

import androidx.compose.runtime.Composable
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

@Composable
actual fun rememberStringStore(): StringStore = DesktopStore

private object DesktopStore : StringStore {
    private val directory = Path.of(System.getProperty("user.home"), ".rickmorty")

    private fun file(key: String): Path {
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
        return directory.resolve(digest.toHexString())
    }

    override fun read(key: String): String? = runCatching { Files.readString(file(key)) }.getOrNull()

    override fun write(key: String, value: String) {
        runCatching {
            Files.createDirectories(directory)
            val temp = Files.createTempFile(directory, "write-", ".tmp")
            try {
                Files.writeString(temp, value)
                Files.move(temp, file(key), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } finally {
                Files.deleteIfExists(temp)
            }
        }
    }
}
