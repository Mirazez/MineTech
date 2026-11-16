package me.mozarez.aurora.minetech

import me.mozarez.aurora.minetech.api.EnergyApi
import me.mozarez.aurora.minetech.core.behavior.EnergyContainerBehavior
import me.mozarez.aurora.minetech.core.energy.EnergyManager
import net.momirealms.craftengine.core.block.behavior.BlockBehaviors
import net.momirealms.craftengine.core.util.Key
import org.bukkit.event.Listener
import org.bukkit.plugin.java.JavaPlugin

class MineTech : JavaPlugin() {

    companion object {
        internal lateinit var instance      : MineTech      private set

        private lateinit var energyManager  : EnergyManager
    }

    fun getEnergyManager(): EnergyApi = energyManager as EnergyApi

    override fun onLoad() {
        instance = this
        energyManager = EnergyManager().also { it.start() }

        registerBehaviors()
    }

    override fun onEnable() {
        registerListeners()
    }

    override fun onDisable() {
        energyManager.stop()
    }

    private fun registerBehaviors() {
        BlockBehaviors.register(Key.of("minetech", "energy_container"), EnergyContainerBehavior.FACTORY)
    }

    private fun registerListeners() {

    }

    private fun Listener.register() = server.pluginManager.registerEvents(this, this@MineTech)
}
