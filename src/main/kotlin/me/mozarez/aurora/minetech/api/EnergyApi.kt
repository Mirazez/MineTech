package me.mozarez.aurora.minetech.api

import me.mozarez.aurora.minetech.MineTech.Companion.instance
import me.mozarez.aurora.minetech.core.energy.Energy
import org.bukkit.plugin.java.JavaPlugin

interface EnergyApi {

    companion object {
        fun get(): EnergyApi = instance.getEnergyManager()
    }

    fun getInternalEnergy(energyId: String)             : Energy
    fun getEnergy(pluginName: String, energyId: String) : Energy?

    fun register(plugin: JavaPlugin, energy: Energy)
    fun unregister(plugin: JavaPlugin, energy: Energy)

}