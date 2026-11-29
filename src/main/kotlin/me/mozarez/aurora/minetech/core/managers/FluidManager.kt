package me.mozarez.aurora.minetech.core.managers

import me.mozarez.aurora.minetech.MineTech.Companion.instance
import me.mozarez.aurora.minetech.api.FluidApi
import net.momirealms.craftengine.core.pack.Pack
import net.momirealms.craftengine.core.plugin.config.ConfigKeys
import net.momirealms.craftengine.core.plugin.config.ConfigSection
import net.momirealms.craftengine.core.plugin.config.IdSectionConfigParser
import net.momirealms.craftengine.core.plugin.config.lifecycle.LoadingStage
import net.momirealms.craftengine.core.util.Key
import java.awt.Color
import java.nio.file.Path

data class Fluid(val id: String, val display: String, val color: Int)

internal class FluidManager : FluidApi {

    private val fluids = mutableMapOf<Key, Fluid>()

    override fun getInternalFluid(fluidId: String) = getFluid(wrapToId(instance.name, fluidId))!!
    override fun getFluid(fluidId: Key): Fluid? = fluids[fluidId]

    fun register(namespace: String, fluid: Fluid) {
        val id = wrapToId(namespace, fluid.id)
        fluids[id] = fluid
    }

    fun unregister(key: Key) {
        fluids.remove(key)
    }

    fun start() {

    }

    fun stop() {
        fluids.keys.forEach { key -> unregister(key) }
    }

    private fun wrapToId(pluginName: String, fluidId: String) = Key(pluginName.lowercase(), fluidId.lowercase())

    fun getParser() = lazy { object : IdSectionConfigParser() {
        override fun type() = Key("minetech", "fluid")
        override fun sectionId(): Array<out String> =  ConfigKeys.of("fluid(s)")

        override fun loadingStage() = LoadingStage("fluids")
        override fun count() = fluids.keys.count()

        override fun parseSection(pack: Pack, path: Path, id: Key, section: ConfigSection) {
            val display = section.getNonNullString("display")
            val color   = Color.decode(section.getNonNullString("color")).rgb
            register(id.namespace, Fluid(id.value, display, color))
        }
    } }.value

}