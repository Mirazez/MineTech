package me.mozarez.aurora.minetech.core.controller

import me.mozarez.aurora.minetech.core.behavior.EnergyContainerBehavior
import net.momirealms.craftengine.core.block.entity.BlockEntity
import net.momirealms.craftengine.core.block.entity.BlockEntityController
import net.momirealms.craftengine.libraries.nbt.CompoundTag

private const val DATA_TAG = "minetech:energy_container"

class EnergyContainerController(blockEntity: BlockEntity, val behavior: EnergyContainerBehavior) : BlockEntityController(blockEntity) {
    private val energyMap = HashMap(behavior.capacityMap).mapValues { 0.0 }.toMutableMap()

    fun getEnergy(id: String) = energyMap[id] ?: 0.0

    fun setEnergy(id: String, amount: Double) {
        energyMap[id] ?: return
        energyMap[id] = amount.coerceIn(0.0, behavior.capacityMap[id])
        blockEntity.world.blockEntityChanged(blockEntity.pos)
    }

    override fun loadCustomData(data: CompoundTag) {
        val tag = data.getCompound(DATA_TAG) ?: return
        for ((id, amountTag) in (tag.tags ?: return)) {
            energyMap[id] = amountTag.asString.toDoubleOrNull()?.coerceIn(0.0, Double.MAX_VALUE) ?: 0.0
        }
    }

    override fun saveCustomData(data: CompoundTag) {
        val tag = CompoundTag()
        for ((id, amount) in energyMap) {
            tag.putDouble(id, amount)
        }
        data.put(DATA_TAG, tag)
    }
}