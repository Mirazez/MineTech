package me.mozarez.aurora.minetech

import me.mozarez.aurora.minetech.api.EnergyApi
import me.mozarez.aurora.minetech.api.FluidApi
import me.mozarez.aurora.minetech.core.behavior.IndustrialContainerBehavior
import me.mozarez.aurora.minetech.core.managers.EnergyManager
import me.mozarez.aurora.minetech.core.managers.FluidManager
import me.mozarez.aurora.minetech.utils.ResourceUtil
import net.momirealms.craftengine.core.block.behavior.BlockBehaviors
import net.momirealms.craftengine.core.plugin.CraftEngine
import net.momirealms.craftengine.core.util.Key
import org.bukkit.configuration.MemorySection
import org.bukkit.plugin.java.JavaPlugin

class MineTech : JavaPlugin() {

    companion object {
        internal lateinit var instance      : MineTech      private set

        internal lateinit var energyManager  : EnergyManager
        internal lateinit var fluidManager   : FluidManager
    }

    fun getEnergyManager(): EnergyApi = energyManager
    fun getFluidManager() : FluidApi  = fluidManager

    override fun onLoad() {
        instance = this
        saveDefaultConfig()
        saveDefaultAssets()

        energyManager = EnergyManager().also { it.start() }
        fluidManager  = FluidManager() .also { it.start() }

        CraftEngine.instance().packManager().apply {
            registerConfigSectionParser(energyManager.getParser())
            registerConfigSectionParser(fluidManager.getParser())
        }


        registerBehaviors()
    }

    override fun onEnable() {
        registerListeners()
    }

    override fun onDisable() {
        energyManager.stop()
        fluidManager.stop()

        CraftEngine.instance().packManager().apply {
            unregisterConfigSectionParser(energyManager.getParser())
            unregisterConfigSectionParser(fluidManager.getParser())
        }
    }

    private fun registerBehaviors() {
        BlockBehaviors.register(Key.of("minetech", "industrial_container"), IndustrialContainerBehavior.FACTORY)
    }

    private fun registerListeners() {

    }

    @Suppress("UNCHECKED_CAST")
    private fun saveDefaultAssets() {
        val resourceUtil = ResourceUtil()
        (config["assets"] as? MemorySection)?.getValues(false)?.forEach { (key, value) ->
            val id = "minetech-${key.substringAfter("generate-")}"
            if (value as? Boolean == true) {
                resourceUtil.saveResourceFolder(this, "packs/$id", "plugins/CraftEngine/resources").also {
                    "Default pack $id saved to CraftEngine".logInfo()
                }
            }
        }
    }

    private fun String.logInfo() {
        componentLogger.info(this)
    }
}
