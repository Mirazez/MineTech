package me.mozarez.aurora.minetech.core.data

import net.momirealms.craftengine.core.plugin.config.ConfigSection
import net.momirealms.craftengine.core.util.Key

data class CapacityContainer(
    val energyCapacityMap: Map<Key, Long>,
    val fluidCapacityMap: Map<Key, Long>
) {
    companion object {
        fun of(configSection: ConfigSection): CapacityContainer {
            val energiesMap = HashMap<Key, Long>()
            val fluidsMap   = HashMap<Key, Long>()

            fillMap(configSection, "energies", energiesMap)
            fillMap(configSection, "fluids", fluidsMap)

            return CapacityContainer(energiesMap, fluidsMap)
        }

        private fun fillMap(configSection: ConfigSection, sectionKey: String, map: MutableMap<Key, Long>) {
            val section = configSection.getSection(sectionKey) ?: return
            for ((key, value) in section.values()) {
                map[Key.of(key)] = value.toString().toLongOrNull() ?: continue
            }
        }
    }
}
