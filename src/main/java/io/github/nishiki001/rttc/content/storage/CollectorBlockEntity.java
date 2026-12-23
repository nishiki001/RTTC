package io.github.nishiki001.rttc.content.storage;

import net.minecraft.world.item.ItemStackLinkedSet;
import java.util.Set;
import io.github.nishiki001.rttc.content.gear.MagnetItem;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Once a second, whatever lies around goes into the inventories and pipes that touch it. It holds nothing itself. */
public class CollectorBlockEntity extends ElectricBlockEntity implements Described {
    /** To every side, and up and down. */
    public static final int RANGE = 6, HEIGHT = 3;
    /** For each stack that moves. */
    public static final int JOULES = 50;
    /** As much as it takes from the cable when it is empty. */
    private static final int WATTS = 400;
    private static final int INTERVAL = 20, MOST = 32;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    private final Neighbours<IItemHandler> inventories = new Neighbours<>(this, Capabilities.ItemHandler.BLOCK);

    public CollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COLLECTOR.get(), pos, state, new EnergyStore(MOST * JOULES, WATTS / 20.0));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0 && problem() == null) {
            collect(level);
        }
    }

    void collect(ServerLevel level) {
        if (!hasInventory(level)) {
            return;
        }
        int moved = 0;
        Set<ItemStack> noRoom = ItemStackLinkedSet.createTypeAndComponentsSet();
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(this.worldPosition).inflate(RANGE, HEIGHT, RANGE), item -> !item.hasPickUpDelay() && MagnetItem.mayMove(item))) {
            if (this.energy.energy() < JOULES || moved >= MOST) {
                return;
            }
            ItemStack stack = item.getItem();
            if (noRoom.contains(stack)) {
                continue;
            }
            ItemStack left = put(level, stack);
            if (!left.isEmpty()) {
                noRoom.add(left);
            }
            if (left.getCount() < stack.getCount()) {
                this.energy.use(JOULES);
                moved++;
                level.sendParticles(ParticleTypes.POOF, item.getX(), item.getY() + 0.2, item.getZ(), 2, 0.1, 0.1, 0.1, 0);
                if (left.isEmpty()) {
                    item.discard();
                } else {
                    item.setItem(left);
                }
            }
        }
    }

    private boolean hasInventory(ServerLevel level) {
        for (Direction side : Direction.values()) {
            if (this.inventories.at(level, side) != null) {
                return true;
            }
        }
        return false;
    }

    /** Returns what is left; the stack stays as it is. */
    private ItemStack put(ServerLevel level, ItemStack stack) {
        ItemStack left = stack.copy();
        for (Direction side : Direction.values()) {
            IItemHandler inventory = left.isEmpty() ? null : this.inventories.at(level, side);
            if (inventory != null) {
                left = ItemHandlerHelper.insertItemStacked(inventory, left, false);
            }
        }
        return left;
    }

    private String problem() {
        return this.level.hasNeighborSignal(this.worldPosition) ? "stopped" : this.energy.energy() < JOULES ? "no_power" : null;
    }

    @Override
    public Component describe() {
        String problem = problem();
        return Component.translatable("message.rttc.collector." + (problem == null ? "running" : problem));
    }
}
