package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Once a second it wets a few places around it, chosen by chance, so that it costs little however big the field is. */
public class SprinklerBlockEntity extends BlockEntity implements Described {
    /** In blocks to each side, and how far down. */
    public static final int RANGE = 4, DOWN = 2;
    /** In mB a second. */
    public static final int WATER = 10;
    private static final int SECOND = 20, PLACES = 8;
    /** One in so many crops that get wet grows, as if by a random tick. That makes them grow about twice as fast. */
    private static final int GROWS = 7;

    private final FluidTank tank = new FluidTank(FluidType.BUCKET_VOLUME, f -> f.is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    /** For pipes. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPRINKLER.get(), pos, state);
    }

    void serverTick(ServerLevel level) {
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), SECOND) != 0) {
            return;
        }
        boolean running = this.tank.getFluidAmount() >= WATER && !level.hasNeighborSignal(this.worldPosition);
        if (running != getBlockState().getValue(SprinklerBlock.RUNNING)) {
            level.setBlock(this.worldPosition, getBlockState().setValue(SprinklerBlock.RUNNING, running), Block.UPDATE_CLIENTS);
        }
        if (running) {
            this.tank.drain(WATER, IFluidHandler.FluidAction.EXECUTE);
            for (int i = 0; i < PLACES; i++) {
                water(level, this.worldPosition.offset(level.random.nextInt(2 * RANGE + 1) - RANGE, 0, level.random.nextInt(2 * RANGE + 1) - RANGE));
            }
        }
    }

    /** From here down to the first field. */
    void water(ServerLevel level, BlockPos top) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, top);
        for (int y = 0; chunk != null && y <= DOWN; y++) {
            BlockPos pos = top.below(y);
            BlockState state = chunk.getBlockState(pos);
            if (state.getBlock() instanceof BaseFireBlock) {
                level.removeBlock(pos, false);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.5F);
            } else if (state.getBlock() instanceof FarmBlock) {
                if (state.getValue(FarmBlock.MOISTURE) < FarmBlock.MAX_MOISTURE) {
                    level.setBlock(pos, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
                }
                BlockState crop = chunk.getBlockState(pos.above());
                if (crop.is(BlockTags.CROPS) && level.random.nextInt(GROWS) == 0) {
                    crop.randomTick(level, pos.above(), level.random);
                }
                return;
            } else if (!pos.equals(this.worldPosition) && !state.getCollisionShape(level, pos).isEmpty()) {
                return; // under a roof
            }
        }
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.sprinkler." + (this.level.hasNeighborSignal(this.worldPosition) ? "off" : this.tank.getFluidAmount() < WATER ? "empty" : "running"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.tank.writeToNBT(registries, tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag);
    }
}
