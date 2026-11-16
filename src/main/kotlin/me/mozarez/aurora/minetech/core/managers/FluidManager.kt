package me.mozarez.aurora.minetech.core.managers

import me.mozarez.aurora.minetech.MineTech.Companion.instance
import me.mozarez.aurora.minetech.api.FluidApi
import net.momirealms.craftengine.core.util.Key
import org.bukkit.plugin.java.JavaPlugin

data class Fluid(val id: String, val color: Int)

class FluidManager : FluidApi {

    private val fluids = mutableMapOf<Key, Fluid>()

    override fun getInternalFluid(fluidId: String) = getFluid(wrapToId(instance.name, fluidId))!!
    override fun getFluid(fluidId: Key): Fluid? = fluids[fluidId]

    override fun register(plugin: JavaPlugin, fluid: Fluid) {
        val id = wrapToId(plugin.name, fluid.id)
        if (!fluids.containsKey(id)) {
            fluids[id] = fluid.also {
                instance.componentLogger.debug("Fluid {} is successfully registered!", id)
            }
            return
        }
        throw IllegalArgumentException("Fluid with id $id is already registered.")
    }

    override fun unregister(plugin: JavaPlugin, fluid: Fluid) {
        val id = wrapToId(plugin.name, fluid.id)
        if (fluids.remove(id) == null) {
            throw IllegalArgumentException("Fluid with id $id was not registered.")
        }
    }

    fun start() {
        registerDefaultFluids()
    }

    fun stop() {

    }

    private fun registerDefaultFluids() {
        listOf(
            Fluid("water", 0x3F76E4),
            Fluid("lava" , 0xD45A12)
        ).forEach {
            register(instance, it)
        }
    }

    private fun wrapToId(pluginName: String, fluidId: String) = Key(pluginName.lowercase(), fluidId.lowercase())
}