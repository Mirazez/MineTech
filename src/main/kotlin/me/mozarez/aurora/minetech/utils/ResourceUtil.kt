package me.mozarez.aurora.minetech.utils

import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.jar.JarFile
import kotlin.io.path.Path
import kotlin.io.path.pathString

internal class ResourceUtil {

    fun saveResourceFolder(plugin: JavaPlugin, path: String, to: String = plugin.dataPath.pathString) = saveResourceFolder(plugin, Path(path), Path(to))
    fun saveResourceFolder(plugin: JavaPlugin, path: Path  , to: Path   = plugin.dataPath)  {
        try {
            JarFile(File(this.javaClass.protectionDomain.codeSource.location.toURI())).use { jarFile ->
                jarFile.entries().asSequence().filter { it.name.replace('/', '\\').startsWith(path.pathString) }.forEach { entry ->
                    val path = Path(to.pathString, entry.name.replace('/', '\\').substringAfter(path.parent.pathString))
                    if (File(path.pathString).exists()) return@forEach
                    Files.createDirectories(path.parent)
                    jarFile.getInputStream(entry).use { inputStream ->
                        Files.copy(inputStream, path)
                    }
                }
            }
        } catch (exception: Exception) {
            exception.printStackTrace()
        }
    }

}