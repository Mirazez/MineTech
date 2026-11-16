package me.mozarez.aurora.minetech.core.behavior

import me.mozarez.aurora.minetech.core.controller.EnergyContainerController
import net.momirealms.craftengine.bukkit.block.behavior.BukkitBlockBehavior
import net.momirealms.craftengine.core.block.BlockDefinition
import net.momirealms.craftengine.core.block.ImmutableBlockState
import net.momirealms.craftengine.core.block.behavior.BlockBehaviorFactory
import net.momirealms.craftengine.core.block.behavior.EntityBlock
import net.momirealms.craftengine.core.block.entity.BlockEntity
import net.momirealms.craftengine.core.block.entity.BlockEntityController
import net.momirealms.craftengine.core.entity.player.InteractionHand
import net.momirealms.craftengine.core.entity.player.InteractionResult
import net.momirealms.craftengine.core.plugin.config.ConfigSection
import net.momirealms.craftengine.core.world.context.UseOnContext
import kotlin.properties.Delegates

class EnergyContainerBehavior(blockDefinition: BlockDefinition, val capacityMap: Map<String,Double>) : BukkitBlockBehavior(blockDefinition), EntityBlock {
    private var controllerId by Delegates.notNull<Int>()

    override fun createBlockEntityController(blockEntity: BlockEntity): BlockEntityController {
        return EnergyContainerController(blockEntity, this)
    }

    override fun initControllerId(id: Int) {
        controllerId = id
    }

    override fun useWithoutItem(context: UseOnContext, state: ImmutableBlockState): InteractionResult {
        val blockEntity = context.level.storageWorld().getBlockEntityAtIfLoaded(context.clickedPos) ?: return InteractionResult.FAIL
        blockEntity.controller.let(EnergyContainerController::class.java) { controller ->
            val mnoj = if (context.player?.getItemInHand(InteractionHand.MAIN_HAND)?.id()?.value?.contains("pickaxe", true) == true) 1 else -1
            controller.setEnergy("minetech:energy_units", controller.getEnergy("minetech:energy_units")+100*mnoj)
        }
        return InteractionResult.SUCCESS_AND_CANCEL
    }

    companion object {
        val FACTORY: BlockBehaviorFactory<EnergyContainerBehavior> = Factory()

        private class Factory: BlockBehaviorFactory<EnergyContainerBehavior> {
            override fun create(block: BlockDefinition, section: ConfigSection): EnergyContainerBehavior {
                val map = section.getSection("capacity").values()
                val capacityMap = mutableMapOf<String,Double>()
                for ((key, value) in map) {
                    capacityMap[key] = value.toString().toDoubleOrNull() ?: continue
                }
                return EnergyContainerBehavior(block, capacityMap)
            }
        }
    }

}