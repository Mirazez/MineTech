package me.mozarez.aurora.minetech.core.managers

import me.mozarez.aurora.minetech.MineTech.Companion.energyManager
import me.mozarez.aurora.minetech.MineTech.Companion.instance
import me.mozarez.aurora.minetech.api.EnergyApi
import net.momirealms.craftengine.core.pack.Pack
import net.momirealms.craftengine.core.plugin.config.ConfigKeys
import net.momirealms.craftengine.core.plugin.config.ConfigSection
import net.momirealms.craftengine.core.plugin.config.IdSectionConfigParser
import net.momirealms.craftengine.core.plugin.config.lifecycle.LoadingStage
import net.momirealms.craftengine.core.util.Key
import java.nio.file.Path

data class Energy(val id: String, val display: String)

internal class EnergyManager : EnergyApi {

    private val energies = mutableMapOf<Key, Energy>()

    override fun getInternalEnergy(energyId: String) = getEnergy(wrapToId(instance.name, energyId))!!
    override fun getEnergy(energyId: Key): Energy? = energies[energyId]

    fun register(namespace: String, energy: Energy) {
        val id = wrapToId(namespace, energy.id)
        energies[id] = energy // CraftEngine provides deduplication
    }

    fun unregister(key: Key) {
        energies.remove(key)
    }

    fun start() {

    }

    fun stop() {
        energies.keys.forEach { key -> unregister(key) }
    }

    private fun wrapToId(pluginName: String, energyId: String) = Key(pluginName.lowercase(), energyId.lowercase())

    fun getParser() = lazy { object : IdSectionConfigParser() {
        override fun type() = Key("minetech", "energy")
        override fun sectionId(): Array<out String> = ConfigKeys.of("energ(y|ies)")

        override fun loadingStage() = LoadingStage("energies")
        override fun count() = energies.keys.count()

        override fun parseSection(pack: Pack, path: Path, id: Key, section: ConfigSection) {
            val display = section.getNonNullString("display")
            energyManager.register(id.namespace, Energy(id.value, display))
        }
    } }.value
}