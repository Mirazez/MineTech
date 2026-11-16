package me.mozarez.aurora.minetech.core.controller

import me.mozarez.aurora.minetech.core.behavior.IndustrialContainerBehavior
import net.momirealms.craftengine.core.block.entity.BlockEntity
import net.momirealms.craftengine.core.block.entity.BlockEntityController
import net.momirealms.craftengine.core.util.Key
import net.momirealms.craftengine.libraries.nbt.CompoundTag

private const val DATA_TAG = "minetech:industrial_container"

@Suppress("unused")
class IndustrialContainerController(blockEntity: BlockEntity, val behavior: IndustrialContainerBehavior) : BlockEntityController(blockEntity) {
    private val energies = HashMap(behavior.capacityContainer.energyCapacityMap).mapValues { 0L }.toMutableMap()
    private val fluids   = HashMap(behavior.capacityContainer.fluidCapacityMap) .mapValues { 0L }.toMutableMap()

    fun getEnergy(key: Key) = energies[key] ?: 0L
    fun setEnergy(key: Key, amount: Long) {
        energies[key] ?: return
        energies[key] = amount.coerceIn(0L, behavior.capacityContainer.energyCapacityMap[key])
        blockEntity.world.blockEntityChanged(blockEntity.pos)
    }

    fun getFluid(key: Key) = fluids[key] ?: 0L
    fun setFluid(key: Key, amount: Long) {
        fluids[key] ?: return
        fluids[key] = amount.coerceIn(0L, behavior.capacityContainer.fluidCapacityMap[key])
        blockEntity.world.blockEntityChanged(blockEntity.pos)
    }

    override fun loadCustomData(data: CompoundTag) {
        val tag = data.getCompound(DATA_TAG) ?: return
        for ((id, amountTag) in (tag.tags ?: return)) {
            energies[Key.of(id)] = amountTag.asString.toLongOrNull()?.coerceIn(0L, Long.MAX_VALUE) ?: 0L
        }
    }

    override fun saveCustomData(data: CompoundTag) {
        val tag = CompoundTag()
        for ((id, amount) in energies) {
            tag.putLong(id.asString(), amount)
        }
        data.put(DATA_TAG, tag)
    }
}