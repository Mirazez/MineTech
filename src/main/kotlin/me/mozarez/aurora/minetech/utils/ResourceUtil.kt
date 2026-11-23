package me.mozarez.aurora.minetech.utils

import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.nio.file.Files
import java.util.jar.JarFile
import kotlin.io.path.Path
import kotlin.io.path.invariantSeparatorsPathString
import kotlin.io.path.pathString

internal class ResourceUtil {

    fun saveResourceFolder(plugin: JavaPlugin, internalPathString: String, savePathString: String = plugin.dataPath.pathString)  {
        val internalPath = Path(internalPathString); val savePath = Path(savePathString)
        try {
            JarFile(File(this.javaClass.protectionDomain.codeSource.location.toURI())).use { jarFile ->
                jarFile.entries().asSequence().filter { it.name.startsWith(internalPath.invariantSeparatorsPathString) }.forEach { entry ->
                    val path = Path(savePath.invariantSeparatorsPathString, entry.name.substringAfter(internalPath.parent.invariantSeparatorsPathString))
                    Files.createDirectories(path.parent)
                    if (File(path.invariantSeparatorsPathString).exists()) return@forEach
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