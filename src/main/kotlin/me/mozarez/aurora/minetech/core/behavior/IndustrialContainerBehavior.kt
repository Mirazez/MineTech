package me.mozarez.aurora.minetech.core.behavior

import me.mozarez.aurora.minetech.core.controller.IndustrialContainerController
import me.mozarez.aurora.minetech.core.data.CapacityContainer
import net.momirealms.craftengine.bukkit.block.behavior.BukkitBlockBehavior
import net.momirealms.craftengine.core.block.BlockDefinition
import net.momirealms.craftengine.core.block.behavior.BlockBehaviorFactory
import net.momirealms.craftengine.core.block.behavior.EntityBlock
import net.momirealms.craftengine.core.block.entity.BlockEntity
import net.momirealms.craftengine.core.block.entity.BlockEntityController
import net.momirealms.craftengine.core.plugin.config.ConfigSection
import kotlin.properties.Delegates

class IndustrialContainerBehavior(blockDefinition: BlockDefinition, val capacityContainer: CapacityContainer) : BukkitBlockBehavior(blockDefinition), EntityBlock {
    private var controllerId by Delegates.notNull<Int>()

    override fun createBlockEntityController(blockEntity: BlockEntity): BlockEntityController {
        return IndustrialContainerController(blockEntity, this)
    }

    override fun initControllerId(id: Int) {
        controllerId = id
    }

    companion object {
        val FACTORY: BlockBehaviorFactory<IndustrialContainerBehavior> = Factory()

        private class Factory: BlockBehaviorFactory<IndustrialContainerBehavior> {
            override fun create(block: BlockDefinition, section: ConfigSection): IndustrialContainerBehavior {
                return IndustrialContainerBehavior(block, CapacityContainer.of(section.getSection("capacity")))
            }
        }
    }

}