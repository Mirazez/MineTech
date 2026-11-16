package me.mozarez.aurora.minetech.core.managers

import me.mozarez.aurora.minetech.MineTech.Companion.instance
import me.mozarez.aurora.minetech.api.EnergyApi
import net.momirealms.craftengine.core.util.Key
import org.bukkit.plugin.java.JavaPlugin

data class Energy(val id: String, val display: String)

class EnergyManager : EnergyApi {

    private val energies = mutableMapOf<Key, Energy>()

    override fun getInternalEnergy(energyId: String) = getEnergy(wrapToId(instance.name, energyId))!!
    override fun getEnergy(energyId: Key): Energy? = energies[energyId]

    override fun register(plugin: JavaPlugin, energy: Energy) {
        val id = wrapToId(plugin.name, energy.id)
        if (!energies.containsKey(id)) {
            energies[id] = energy.also {
                instance.componentLogger.debug("Energy {} is successfully registered!", id)
            }
            return
        }
        throw IllegalArgumentException("Energy with id $id is already registered.")
    }

    override fun unregister(plugin: JavaPlugin, energy: Energy) {
        val id = wrapToId(plugin.name, energy.id)
        if (energies.remove(id) == null) {
            throw IllegalArgumentException("Energy with id $id was not registered.")
        }
    }

    fun start() {
        registerDefaultEnergies()
    }

    fun stop() {

    }

    private fun registerDefaultEnergies() {
        listOf(
            Energy("energy_units", "EU"),
            Energy("kinetic_units", "KU"),
            Energy("heat_units", "HU")
        ).forEach {
            register(instance, it)
        }
    }

    private fun wrapToId(pluginName: String, energyId: String) = Key(pluginName.lowercase(), energyId.lowercase())
}