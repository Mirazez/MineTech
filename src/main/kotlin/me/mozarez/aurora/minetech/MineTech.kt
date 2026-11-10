package me.mozarez.aurora.minetech

import me.mozarez.aurora.minetech.api.EnergyApi
import me.mozarez.aurora.minetech.core.energy.EnergyManager
import org.bukkit.plugin.java.JavaPlugin

class MineTech : JavaPlugin() {

    companion object {
        internal lateinit var instance      : MineTech      private set

        private lateinit var energyManager  : EnergyManager
    }

    fun getEnergyManager(): EnergyApi = energyManager as EnergyApi

    override fun onLoad() {
        instance = this
        saveDefaultConfig()
        energyManager = EnergyManager().also { it.start() }
    }

    override fun onEnable() {

    }

    override fun onDisable() {
        energyManager.stop()
    }
}
