package me.mozarez.aurora.minetech

import me.mozarez.aurora.minetech.api.EnergyApi
import me.mozarez.aurora.minetech.api.FluidApi
import me.mozarez.aurora.minetech.core.behavior.IndustrialContainerBehavior
import me.mozarez.aurora.minetech.core.managers.EnergyManager
import me.mozarez.aurora.minetech.core.managers.FluidManager
import net.momirealms.craftengine.core.block.behavior.BlockBehaviors
import net.momirealms.craftengine.core.util.Key
import org.bukkit.plugin.java.JavaPlugin

class MineTech : JavaPlugin() {

    companion object {
        internal lateinit var instance      : MineTech      private set

        private lateinit var energyManager  : EnergyManager
        private lateinit var fluidManager   : FluidManager
    }

    fun getEnergyManager(): EnergyApi = energyManager
    fun getFluidManager() : FluidApi  = fluidManager

    override fun onLoad() {
        instance = this
        energyManager = EnergyManager().also { it.start() }
        fluidManager  = FluidManager() .also { it.start() }

        registerBehaviors()
    }

    override fun onEnable() {
        registerListeners()
    }

    override fun onDisable() {
        energyManager.stop()
        fluidManager.stop()
    }

    private fun registerBehaviors() {
        BlockBehaviors.register(Key.of("minetech", "energy_container"), IndustrialContainerBehavior.FACTORY)
    }

    private fun registerListeners() {

    }
}
