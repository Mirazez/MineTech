package me.mozarez.aurora.minetech.core.behavior

import me.mozarez.aurora.minetech.core.controller.ExtendedStorageBlockEntityController
import net.momirealms.craftengine.bukkit.api.BukkitAdaptor
import net.momirealms.craftengine.bukkit.block.behavior.BukkitBlockBehavior
import net.momirealms.craftengine.bukkit.plugin.BukkitCraftEngine
import net.momirealms.craftengine.bukkit.plugin.gui.BukkitInventory
import net.momirealms.craftengine.bukkit.util.BlockStateUtils
import net.momirealms.craftengine.bukkit.util.LocationUtils
import net.momirealms.craftengine.core.block.BlockDefinition
import net.momirealms.craftengine.core.block.ImmutableBlockState
import net.momirealms.craftengine.core.block.behavior.BlockBehaviorFactory
import net.momirealms.craftengine.core.block.behavior.EntityBlock
import net.momirealms.craftengine.core.block.behavior.WorldlyContainerHolder
import net.momirealms.craftengine.core.block.entity.BlockEntity
import net.momirealms.craftengine.core.block.property.Property
import net.momirealms.craftengine.core.entity.player.InteractionResult
import net.momirealms.craftengine.core.plugin.config.ConfigKeys
import net.momirealms.craftengine.core.plugin.config.ConfigSection
import net.momirealms.craftengine.core.plugin.context.PlayerOptionalContext
import net.momirealms.craftengine.core.sound.SoundData
import net.momirealms.craftengine.core.util.AdventureHelper
import net.momirealms.craftengine.core.util.MiscUtils
import net.momirealms.craftengine.core.world.context.UseOnContext
import net.momirealms.craftengine.libraries.antigrieflib.Flag
import net.momirealms.craftengine.proxy.bukkit.craftbukkit.inventory.CraftInventoryProxy
import net.momirealms.craftengine.proxy.minecraft.world.level.LevelProxy
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.Player
import kotlin.math.min
import kotlin.properties.Delegates
import java.util.function.Function as JFunction

class ExtendedStorageBlockBehavior(
    blockDefinition: BlockDefinition,
    val containerTitle: String,
    val rows: Int,
    val openSound: SoundData?,
    val closeSound: SoundData?,
    val hasAnalogOutputSignal: Boolean,
    val canPlaceItem: Boolean,
    val canTakeItem: Boolean,
    val openProperty: Property<Boolean>?,
    val customDataKey: String
): BukkitBlockBehavior(blockDefinition), EntityBlock, WorldlyContainerHolder {
    private var controlledId by Delegates.notNull<Int>()

    override fun createBlockEntityController(blockEntity: BlockEntity) = ExtendedStorageBlockEntityController(blockEntity, this)

    override fun initControllerId(id: Int) { controlledId = id }

    override fun useWithoutItem(context: UseOnContext, state: ImmutableBlockState): InteractionResult {
        val world = context.level.storageWorld()
        context.player?.let { player ->
            val blockPos = context.clickedPos
            val location = Location(context.level.platformWorld() as World, blockPos.x().toDouble(), blockPos.y().toDouble(), blockPos.z().toDouble())
            val bukkitPlayer = player.platformPlayer() as Player
            if (!BukkitCraftEngine.instance().antiGriefProvider().test(bukkitPlayer, Flag.OPEN_CONTAINER, location)) return@let
            val blockEntity = world.getBlockEntityAtIfLoaded(blockPos) ?: return InteractionResult.FAIL
            blockEntity.controller.let(ExtendedStorageBlockEntityController::class.java, controlledId) { controller ->
                controller.onPlayerOpen(player)
                BukkitInventory(controller.inventory).open(player, AdventureHelper.deserialize(containerTitle, PlayerOptionalContext.of(player)))
            }
        }
        return InteractionResult.SUCCESS_AND_CANCEL
    }

    override fun affectNeighborsAfterRemoval(thisBlock: Any, args: Array<out Any?>) {
        val (blockState, level, pos) = args
        LevelProxy.INSTANCE.updateNeighborsAt(level, pos, BlockStateUtils.getBlockOwner(blockState))
    }

    override fun tick(thisBlock: Any, args: Array<out Any>) {
        val (blockState, world, blockPos) = args
        val pos = LocationUtils.fromBlockPos(blockPos)
        val bukkitWorld = LevelProxy.INSTANCE.getWorld(world)
        val ceWorld = BukkitAdaptor.adapt(bukkitWorld).storageWorld()
        val blockEntity = ceWorld.getBlockEntityAtIfLoaded(pos) ?: return
        blockEntity.controller.let(ExtendedStorageBlockEntityController::class.java, controlledId) { controller ->
            controller.checkOpeners(world, blockPos, blockState)
        }
    }

    override fun getAnalogOutputSignal(thisBlock: Any, args: Array<out Any>): Int {
        if (!hasAnalogOutputSignal) return 0
        val (_, world, blockPos) = args
        val pos = LocationUtils.fromBlockPos(blockPos)
        val bukkitWorld = LevelProxy.INSTANCE.getWorld(world)
        val ceWorld = BukkitAdaptor.adapt(bukkitWorld).storageWorld()
        val blockEntity = ceWorld.getBlockEntityAtIfLoaded(pos) ?: return 0
        return blockEntity.controller.let(ExtendedStorageBlockEntityController::class.java, controlledId, JFunction { controller ->
            val inventory = controller.inventory ?: return@JFunction 0
            var signal = 0F
            for (i in 0..<inventory.size) {
                inventory.getItem(i)?.let { item ->
                    signal += (item.amount.toFloat() / min(inventory.maxStackSize, item.maxStackSize))
                }
            }
            signal /= inventory.size
            return@JFunction MiscUtils.lerpDiscrete(signal, 0, 15)
        })
    }

    override fun getContainer(thisBlock: Any, args: Array<out Any>): Any? {
        val (_, world, blockPosArg) = args
        val ceWorld = BukkitAdaptor.adapt(LevelProxy.INSTANCE.getWorld(world)).storageWorld()
        val blockPos = LocationUtils.fromBlockPos(blockPosArg)
        val blockEntity = ceWorld.getBlockEntityAtIfLoaded(blockPos) ?: return null
        return blockEntity.controller.let(ExtendedStorageBlockEntityController::class.java, controlledId, JFunction { controller ->
            return@JFunction CraftInventoryProxy.INSTANCE.getInventory(controller.inventory)
        })
    }

    companion object {
        private class Factory : BlockBehaviorFactory<ExtendedStorageBlockBehavior> {
            private companion object {
                val HAS_SIGNAL   = ConfigKeys.of("has_signal")
                val ALLOW_INPUT  = ConfigKeys.of("allow_input")
                val ALLOW_OUTPUT = ConfigKeys.of("allow_output")
                val DATA_KEY     = ConfigKeys.of("data_key")
            }

            override fun create(block: BlockDefinition, section: ConfigSection): ExtendedStorageBlockBehavior {
                val soundSection = section.getSection("sounds")

                var openSound: SoundData? = null
                var closeSound: SoundData? = null

                if (soundSection != null) {
                    openSound = soundSection.getValue("open") { value ->
                        SoundData.fromConfig(
                            value,
                            SoundData.SoundValue.FIXED_0_5,
                            SoundData.SoundValue.RANGED_0_9_1
                        )
                    }

                    closeSound = soundSection.getValue("close") { value ->
                        SoundData.fromConfig(
                            value,
                            SoundData.SoundValue.FIXED_0_5,
                            SoundData.SoundValue.RANGED_0_9_1
                        )
                    }
                }

                return ExtendedStorageBlockBehavior(
                    block,
                    section.getString("title", "<lang:container.chest>"),
                    section.getInt("rows", 1),
                    openSound,
                    closeSound,
                    section.getBoolean(HAS_SIGNAL, true),
                    section.getBoolean(ALLOW_INPUT, true),
                    section.getBoolean(ALLOW_OUTPUT, true),
                    BlockBehaviorFactory.getOptionalProperty(block, "open", Boolean::class.java),
                    section.getValue(DATA_KEY, { it.getAsNonEmptyString() }, "craftengine:simple_storage")
                )
            }
        }
    }
}