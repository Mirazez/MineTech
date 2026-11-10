package me.mozarez.aurora.minetech.core.controller

import me.mozarez.aurora.minetech.core.behavior.ExtendedStorageBlockBehavior
import net.momirealms.craftengine.bukkit.api.BukkitAdaptor
import net.momirealms.craftengine.bukkit.item.BukkitItemManager
import net.momirealms.craftengine.bukkit.util.BlockStateUtils
import net.momirealms.craftengine.bukkit.util.InventoryUtils
import net.momirealms.craftengine.bukkit.util.ItemStackUtils
import net.momirealms.craftengine.bukkit.util.LevelUtils
import net.momirealms.craftengine.bukkit.util.LocationUtils
import net.momirealms.craftengine.bukkit.world.BukkitWorld
import net.momirealms.craftengine.bukkit.world.WorldlyContainerHolder
import net.momirealms.craftengine.bukkit.world.inventory.BukkitWorldlyStorageContainer
import net.momirealms.craftengine.core.block.UpdateFlags
import net.momirealms.craftengine.core.block.entity.BlockEntity
import net.momirealms.craftengine.core.block.entity.BlockEntityController
import net.momirealms.craftengine.core.entity.player.Player
import net.momirealms.craftengine.core.plugin.CraftEngine
import net.momirealms.craftengine.core.plugin.config.Config
import net.momirealms.craftengine.core.world.Vec3d
import net.momirealms.craftengine.core.world.WorldPosition
import net.momirealms.craftengine.libraries.nbt.CompoundTag
import net.momirealms.craftengine.libraries.nbt.ListTag
import net.momirealms.craftengine.proxy.minecraft.world.level.LevelAccessorProxy
import org.bukkit.GameEvent
import org.bukkit.GameMode
import org.bukkit.World
import org.bukkit.entity.Entity
import org.bukkit.entity.HumanEntity
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.util.Vector
import java.util.Optional
import kotlin.math.max
import org.bukkit.entity.Player as BukkitPlayer

class ExtendedStorageBlockEntityController(blockEntity: BlockEntity, val behavior: ExtendedStorageBlockBehavior) : BlockEntityController(blockEntity) {

    private val holder = WorldlyContainerHolder(this::onPlayerClose) { WorldPosition(blockEntity.world.world, blockEntity.pos.x+0.5, blockEntity.pos.y+0.5, blockEntity.pos.z+0.5) }
    val inventory: Inventory? = CraftEngine.instance().platform().createContainer(ExtendedStorageBlockContainer(holder, behavior.rows*9, behavior.canPlaceItem, behavior.canTakeItem, blockEntity)) as Inventory?
    private var maxInteractionDistance: Double = 0.0
    private var openState = false

    override fun loadCustomData(tag: CompoundTag) {
        val dataTag = tag.getCompound(behavior.customDataKey)

        val dataVersion = tag.getInt("data_version", Config.itemDataFixerUpperFallbackVersion())
        val itemsTag = Optional.ofNullable(tag.getList("items")).orElseGet { ListTag() }
        inventory!!.storageContents = ItemStackUtils.parseBukkitItems(itemsTag, behavior.rows*9, dataVersion)
    }

    fun onPlayerOpen(player: Player) {
        if (!isValidContainer() || player.isSpectatorMode || !hasNoViewer(inventory!!.viewers)) return
        maxInteractionDistance = max(player.cachedInteractionRange, maxInteractionDistance)
        setOpen(player)
        LevelAccessorProxy.INSTANCE.`scheduleTick$0`(blockEntity.world.world.minecraftWorld(), LocationUtils.toBlockPos(blockEntity.pos), BlockStateUtils.getBlockOwner(blockEntity.blockState.customBlockState().minecraftState()), 5)
    }

    fun onPlayerClose(player: Player?) {
        if (player == null || player.isSpectatorMode || !isValidContainer()) return
        for (viewer in inventory!!.viewers) {
            if (viewer == player.platformPlayer()) continue
            return
        }
        maxInteractionDistance = 0.0
        setClose(player)
    }

    fun setOpen(player: Player?) {
        updateOpenBlockState(true)
        val world = blockEntity.world.world.platformWorld() as World
        LevelUtils.sendGameEvent(world, player as? Entity, GameEvent.CONTAINER_OPEN, Vector(blockEntity.pos.x, blockEntity.pos.y, blockEntity.pos.z))
        openState = false
        behavior.openSound?.let {
            blockEntity.world.world.playBlockSound(Vec3d.atCenterOf(blockEntity.pos), it)
        }
    }

    fun setClose(player: Player?) {
        updateOpenBlockState(false)
        val world = blockEntity.world.world.platformWorld() as World
        LevelUtils.sendGameEvent(world, player as? Entity, GameEvent.CONTAINER_CLOSE, Vector(blockEntity.pos.x, blockEntity.pos.y, blockEntity.pos.z))
        openState = false
        behavior.closeSound?.let {
            blockEntity.world.world.playBlockSound(Vec3d.atCenterOf(blockEntity.pos), it)
        }
    }

    fun hasNoViewer(viewers: List<HumanEntity>): Boolean = viewers.firstOrNull { it.gameMode != GameMode.SPECTATOR } != null

    fun isValidContainer() = super.blockEntity.isValid && this.inventory != null

    fun updateOpenBlockState(open: Boolean) {
        val state = blockEntity.world.getBlockStateAtIfLoaded(blockEntity.pos)
        if (state == null || !blockEntity.isValidBlockState(state)) return
        state.getProperty<Boolean>("open")?.let { property ->
            blockEntity.world.world.setBlockState(blockEntity.pos, state.with(property, open), UpdateFlags.UPDATE_ALL)
        }

    }

    fun checkOpeners(level: Any, pos: Any, blockState: Any) {
        if (!isValidContainer()) return

        var maxInteractionDistance = 0.0
        val viewers = inventory!!.viewers
        var validViewers = 0
        for (viewer in viewers) {
            if (viewer !is BukkitPlayer) continue
            BukkitAdaptor.adapt(viewer)?.let { serverPlayer ->
                maxInteractionDistance = max(serverPlayer.cachedInteractionRange, maxInteractionDistance)
                if (viewer.gameMode == GameMode.SPECTATOR) continue
                validViewers++
            }
        }
        val shouldOpen = validViewers != 0
        when {
            shouldOpen && !this.openState -> this.setOpen(null)
            !shouldOpen && this.openState -> this.setClose(null)
        }

        this.maxInteractionDistance = maxInteractionDistance
        if (!viewers.isEmpty()) {
            LevelAccessorProxy.INSTANCE.`scheduleTick$0`(level, pos, BlockStateUtils.getBlockOwner(blockState), 5)
        }
    }

    override fun onRemove() {
        InventoryUtils.close(inventory)
        val pos = Vec3d.atCenterOf(blockEntity.pos)
        for (stack in inventory!!.contents) {
            if (stack == null) continue

            blockEntity.world.world.dropItemNaturally(pos, BukkitItemManager.instance().wrap(stack))
        }
    }

    companion object {
        class ExtendedStorageBlockContainer(owner: InventoryHolder, size: Int, canPlaceItem: Boolean, canTakeItem: Boolean, val blockEntity: BlockEntity): BukkitWorldlyStorageContainer(owner, size, canPlaceItem, canTakeItem) {
            override fun setChanged() {
                blockEntity.world?.blockEntityChanged(blockEntity.pos)
            }
        }
    }

}