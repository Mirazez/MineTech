package me.mozarez.aurora.minetech.core.controller

import me.mozarez.aurora.minetech.core.behavior.IndustrialContainerBehavior
import net.momirealms.craftengine.core.block.entity.BlockEntity
import net.momirealms.craftengine.core.block.entity.BlockEntityController
import net.momirealms.craftengine.core.util.Key
import net.momirealms.craftengine.libraries.nbt.CompoundTag

private const val DATA_TAG   = "minetech:industrial_container"
private const val ENERGY_TAG = "minetech:energy"
private const val FLUID_TAG  = "minetech:fluid"

@Suppress("unused")
class IndustrialContainerController(blockEntity: BlockEntity, val behavior: IndustrialContainerBehavior) : BlockEntityController(blockEntity) {
    private val energies = behavior.capacityContainer.energyCapacityMap.mapValues { 0L }.toMutableMap()
    private val fluids   = behavior.capacityContainer.fluidCapacityMap .mapValues { 0L }.toMutableMap()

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
        tag.getCompound(ENERGY_TAG)?.let { energies.fillFromCompoundTag(it) }
        tag.getCompound(FLUID_TAG) ?.let { fluids.fillFromCompoundTag(it) }
    }

    override fun saveCustomData(data: CompoundTag) {
        val energyTag = energies.toLongCompoundTag()
        val fluidTag  = fluids.toLongCompoundTag()
        val tag = CompoundTag().apply {
            put(ENERGY_TAG, energyTag)
            put(FLUID_TAG, fluidTag)
        }
        data.put(DATA_TAG, tag)
    }

    private fun Map<Key,Long>.toLongCompoundTag() : CompoundTag {
        val tag = CompoundTag()
        for ((key, value) in this) {
            tag.putLong(key.asString(), value)
        }
        return tag
    }

    private fun MutableMap<Key,Long>.fillFromCompoundTag(tag: CompoundTag) {
        for ((id, amountTag) in (tag.tags ?: return)) {
            val key = Key.of(id)
            val max = this[key] ?: continue
            this[Key.of(id)] = amountTag.asString.toLongOrNull()?.coerceIn(0L, max) ?: 0L
        }
    }
}