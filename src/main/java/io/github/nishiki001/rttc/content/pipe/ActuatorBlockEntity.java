package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Moves items and fluids with every stroke, through an extractor pipe at its mouth or by itself. The player chooses the force: twice the power moves twice as much. A faster shaft makes more
 * strokes. It only needs power while there is something to move, and a redstone signal stops it.
 */
public class ActuatorBlockEntity extends BlockEntity implements KineticMachine {
    /** At the lowest force, which doubles with each step. */
    public static final int POWER = 200, ITEMS = 4, MB = 500;
    public static final int FORCES = 5;
    /** Ticks for a stroke at 1 rad/s. */
    public static final int STROKE = 40;
    private static final int LOOK_INTERVAL = 10;

    private final Neighbours<IItemHandler> inventories = new Neighbours<>(this, Capabilities.ItemHandler.BLOCK, Capabilities.ItemHandler.ENTITY_AUTOMATION);
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK, Capabilities.FluidHandler.ENTITY);
    private final Spin crank = new Spin(18);
    private int force, progress;
    private boolean working;
    private long lastTick;

    public ActuatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ACTUATOR.get(), pos, state);
    }

    public int power() {
        return POWER << this.force;
    }

    void nextForce() {
        this.force = (this.force + 1) % FORCES;
        setChanged();
    }

    @Override
    public int demand() {
        return this.working && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? power() : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        ServerLevel level = (ServerLevel) this.level;
        Direction mouth = getBlockState().getValue(ActuatorBlock.FACING), end = mouth.getOpposite();
        Extractor pipe = extractor(level);
        if (pipe != null) {
            return pipe.problem(level);
        }
        boolean items = this.inventories.at(level, mouth) != null, fluids = this.tanks.at(level, mouth) != null;
        return !items && !fluids ? Component.translatable("message.rttc.actuator.no_source")
                : !(items && this.inventories.at(level, end) != null) && !(fluids && this.tanks.at(level, end) != null)
                ? Component.translatable("message.rttc.actuator.no_goal") : null;
    }

    @Nullable
    @Override
    public Component details() {
        return getBlockState().getValue(KineticPart.TURNING) ? describe() : null;
    }

    Component describe() {
        return Component.translatable("message.rttc.actuator.force", ITEMS << this.force, MB << this.force, power());
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        if (this.working) {
            KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
            this.progress += network == null ? 0 : network.speed();
            if (this.progress >= STROKE) {
                this.progress = 0;
                if (move(level, false)) {
                    level.playSound(null, this.worldPosition, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.08F, 1.4F);
                }
            }
        }
        if ((this.lastTick + (this.worldPosition.hashCode() & 0xFF)) % LOOK_INTERVAL == 0) { // also while it works, or it would hold up the others for nothing
            KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
            this.working = network != null && network.supply() > 0 && !level.hasNeighborSignal(this.worldPosition) && move(level, true);
        }
    }

    @Nullable
    private Extractor extractor(ServerLevel level) {
        BlockPos pos = this.worldPosition.relative(getBlockState().getValue(ActuatorBlock.FACING));
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        return chunk != null && chunk.getBlockEntity(pos) instanceof Extractor pipe ? pipe : null;
    }

    /** Returns whether anything moved, or could. */
    private boolean move(ServerLevel level, boolean simulate) {
        Extractor pipe = extractor(level);
        if (pipe != null) {
            return pipe.extract(level, this.force, simulate);
        }
        Direction mouth = getBlockState().getValue(ActuatorBlock.FACING), end = mouth.getOpposite();
        boolean moved = moveItems(level, this.worldPosition, this.inventories.at(level, mouth), this.inventories.at(level, end), ITEMS << this.force, simulate) > 0;
        return moved && simulate || moveFluid(this.tanks.at(level, mouth), this.tanks.at(level, end), MB << this.force, simulate) > 0 || moved;
    }

    /** Up to that many, and returns how many; simulated, it stops at the first that could. */
    static int moveItems(ServerLevel level, BlockPos pos, @Nullable IItemHandler from, @Nullable IItemHandler to, int most, boolean simulate) {
        int left = most;
        if (from == null || to == null) {
            return 0;
        }
        for (int slot = 0; slot < from.getSlots() && left > 0; slot++) {
            ItemStack offered = from.extractItem(slot, left, true);
            int fits = offered.isEmpty() ? 0 : offered.getCount() - ItemHandlerHelper.insertItemStacked(to, offered.copy(), true).getCount();
            if (fits <= 0) {
                continue;
            }
            if (simulate) {
                return fits;
            }
            ItemStack taken = from.extractItem(slot, fits, false);
            left -= taken.getCount();
            ItemStack rest = ItemHandlerHelper.insertItemStacked(to, taken, false);
            if (!rest.isEmpty()) { // somebody promised too much
                Block.popResource(level, pos, ItemHandlerHelper.insertItemStacked(from, rest, false));
            }
        }
        return most - left;
    }

    /** Up to that much, and returns how much. */
    static int moveFluid(@Nullable IFluidHandler from, @Nullable IFluidHandler to, int most, boolean simulate) {
        if (from == null || to == null) {
            return 0;
        }
        FluidStack offered = from.drain(most, FluidAction.SIMULATE);
        int fits = offered.isEmpty() ? 0 : to.fill(offered.copy(), FluidAction.SIMULATE);
        if (fits <= 0 || simulate) {
            return fits;
        }
        FluidStack taken = from.drain(offered.copyWithAmount(fits), FluidAction.EXECUTE);
        int left = taken.getAmount() - to.fill(taken.copy(), FluidAction.EXECUTE);
        if (left > 0) { // somebody promised too much
            from.fill(taken.copyWithAmount(left), FluidAction.EXECUTE);
        }
        return taken.getAmount() - left;
    }

    void clientTick() {
        this.crank.tick(getBlockState().getValue(KineticPart.TURNING));
    }

    /** How far the collar is pushed out, from 0 to 1, for the renderer. */
    public float stroke(float partialTick) {
        return 0.5F - 0.5F * Mth.cos(this.crank.angle(partialTick) * Mth.DEG_TO_RAD);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("force", this.force);
        tag.putInt("progress", this.progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.force = Mth.clamp(tag.getInt("force"), 0, FORCES - 1);
        this.progress = tag.getInt("progress");
    }
}
