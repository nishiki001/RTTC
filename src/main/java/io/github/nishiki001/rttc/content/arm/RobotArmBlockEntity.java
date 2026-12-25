package io.github.nishiki001.rttc.content.arm;

import io.github.nishiki001.rttc.content.belt.ConveyorBeltBlock;
import io.github.nishiki001.rttc.content.pipe.SortingCardItem;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** One stack at a time, from the first inventory or belt behind it to the first one in front. It only picks up what there is room for. */
public class RobotArmBlockEntity extends ElectricBlockEntity implements Described {
    /** In blocks, to each side. */
    public static final int REACH = 3;
    /** Half a turn takes this long, in ticks, and this much energy. */
    public static final int TURN = 20, JOULES = 200;
    /** While it turns. */
    public static final int WATTS = JOULES * 20 / TURN;
    private static final int WANTED = 5;
    /** How often it looks for something to do. More often at a belt, where things go by. */
    private static final int LOOK = 10, LOOK_AT_BELT = 4;
    private static final double BELT_TOP = 0.55;

    /** Where it can take or put things: an inventory, or a belt if that is null. */
    private record Place(BlockPos pos, @Nullable IItemHandler inventory) {}

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    /** Pictures of what it takes; without any it takes everything. */
    public final ItemStackHandler wanted = new ItemStackHandler(WANTED) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private ItemStack held = ItemStack.EMPTY;
    /** Whether it is in front or on its way there, and since when. */
    private boolean front;
    private long since = -TURN;
    /** How far it reaches out behind and in front, in blocks. */
    private int behind = 1, ahead = 1;
    private boolean atBelt;

    public RobotArmBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROBOT_ARM.get(), pos, state, new EnergyStore(JOULES * 4, WATTS / 20.0));
    }

    public ItemStack held() {
        return this.held;
    }

    /** From 0, behind, to 1, in front. */
    public double way(float partialTick) {
        double way = Mth.clamp((this.level.getGameTime() - this.since + partialTick) / TURN, 0, 1), smooth = way * way * (3 - 2 * way);
        return this.front ? smooth : 1 - smooth;
    }

    /** In blocks, on the way from behind to in front. */
    public double reach(double way) {
        return Mth.lerp(way, this.behind, this.ahead);
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long here = level.getGameTime() - this.since - TURN;
        if (here < 0 || here % (this.atBelt ? LOOK_AT_BELT : LOOK) != 0 || this.energy.energy() < JOULES) {
            return;
        }
        if (this.front) {
            if (!this.held.isEmpty()) {
                putDown(level);
            }
            if (this.held.isEmpty()) {
                turn(level, false);
            }
        } else {
            if (this.held.isEmpty() && !level.hasNeighborSignal(this.worldPosition)) {
                pickUp(level);
            }
            if (!this.held.isEmpty()) {
                turn(level, true);
            }
        }
    }

    private void turn(ServerLevel level, boolean front) {
        this.energy.use(JOULES);
        this.front = front;
        this.since = level.getGameTime();
        setChanged();
        level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        level.playSound(null, this.worldPosition, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.12F, 1.7F);
    }

    @Nullable
    private Place place(ServerLevel level, Direction side) {
        for (int i = 1; i <= REACH; i++) {
            BlockPos pos = this.worldPosition.relative(side, i);
            if (BlockNetworks.loadedChunk(level, pos) == null) {
                return null;
            }
            IItemHandler inventory = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side.getOpposite());
            if (inventory != null || level.getBlockState(pos).getBlock() instanceof ConveyorBeltBlock) {
                return new Place(pos, inventory);
            }
        }
        return null;
    }

    private static List<ItemEntity> on(ServerLevel level, BlockPos belt) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(belt), ItemEntity::isAlive);
    }

    private boolean wants(ItemStack stack) {
        boolean any = true;
        for (int slot = 0; slot < WANTED; slot++) {
            ItemStack picture = this.wanted.getStackInSlot(slot);
            if (SortingCardItem.stands(picture, stack)) {
                return true;
            }
            any &= picture.isEmpty();
        }
        return any && !stack.isEmpty();
    }

    /** How many of them can be put down there now. */
    private static int room(ServerLevel level, Place to, ItemStack stack) {
        return to.inventory == null ? on(level, to.pos).isEmpty() ? stack.getCount() : 0 : stack.getCount() - ItemHandlerHelper.insertItemStacked(to.inventory, stack.copy(), true).getCount();
    }

    private void pickUp(ServerLevel level) {
        Direction facing = getBlockState().getValue(RobotArmBlock.FACING);
        Place from = place(level, facing.getOpposite()), to = from == null ? null : place(level, facing);
        this.atBelt = from != null && from.inventory == null;
        if (to == null) {
            return;
        }
        this.behind = from.pos.distManhattan(this.worldPosition);
        this.ahead = to.pos.distManhattan(this.worldPosition);
        if (from.inventory == null) {
            for (ItemEntity item : on(level, from.pos)) {
                ItemStack stack = item.getItem();
                int room = wants(stack) ? room(level, to, stack) : 0;
                if (room > 0) {
                    this.held = stack.copyWithCount(room);
                    if (room == stack.getCount()) {
                        item.discard();
                    } else {
                        item.setItem(stack.copyWithCount(stack.getCount() - room));
                    }
                    return;
                }
            }
            return;
        }
        for (int slot = 0; slot < from.inventory.getSlots(); slot++) {
            ItemStack stack = from.inventory.extractItem(slot, from.inventory.getStackInSlot(slot).getMaxStackSize(), true);
            int room = wants(stack) ? room(level, to, stack) : 0;
            if (room > 0) {
                this.held = from.inventory.extractItem(slot, room, false);
                return;
            }
        }
    }

    private void putDown(ServerLevel level) {
        Place to = place(level, getBlockState().getValue(RobotArmBlock.FACING));
        int room = to == null ? 0 : room(level, to, this.held);
        if (room == 0) {
            return;
        }
        if (to.inventory == null) {
            Vec3 at = Vec3.atBottomCenterOf(to.pos);
            level.addFreshEntity(new ItemEntity(level, at.x, at.y + BELT_TOP, at.z, this.held, 0, 0, 0));
            this.held = ItemStack.EMPTY;
        } else {
            this.held = ItemHandlerHelper.insertItemStacked(to.inventory, this.held, false);
        }
        setChanged();
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.pictures(this.wanted, Component.translatable("gui.rttc.robot_arm.wanted"));
    }

    @Override
    public Component describe() {
        ServerLevel level = (ServerLevel) this.level;
        Direction facing = getBlockState().getValue(RobotArmBlock.FACING);
        String state = this.energy.energy() < JOULES ? "no_power" : place(level, facing.getOpposite()) == null ? "nothing_behind" : place(level, facing) == null ? "nothing_ahead"
                : level.getGameTime() - this.since < TURN ? "works" : !this.held.isEmpty() ? "full" : level.hasNeighborSignal(this.worldPosition) ? "stopped" : "waits";
        return Component.translatable("message.rttc.robot_arm." + state, REACH);
    }

    private CompoundTag shown(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("held", this.held.saveOptional(registries));
        tag.putBoolean("front", this.front);
        tag.putLong("since", this.since);
        tag.putByte("behind", (byte) this.behind);
        tag.putByte("ahead", (byte) this.ahead);
        return tag;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.merge(shown(registries));
        tag.put("wanted", this.wanted.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.held = ItemStack.parseOptional(registries, tag.getCompound("held"));
        this.front = tag.getBoolean("front");
        this.since = tag.getLong("since");
        this.behind = Math.max(1, tag.getByte("behind"));
        this.ahead = Math.max(1, tag.getByte("ahead"));
        if (tag.contains("wanted")) {
            this.wanted.deserializeNBT(registries, tag.getCompound("wanted"));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return shown(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
