package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Knows where it belongs, and has some air to spare. */
public class ReturnCapsuleBlockEntity extends BlockEntity {
    private static final int INTERVAL = 20;
    @Nullable
    private GlobalPos home;

    public ReturnCapsuleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RETURN_CAPSULE.get(), pos, state);
    }

    @Nullable
    GlobalPos home() {
        return this.home;
    }

    void setHome(GlobalPos home) {
        this.home = home;
        setChanged();
        AirSupplies.of((ServerLevel) this.level).supply(this.worldPosition, this.level.getGameTime());
    }

    void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            AirSupplies.of((ServerLevel) this.level).supply(this.worldPosition, this.level.getGameTime());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.home != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.home).ifSuccess(home -> tag.put("home", home));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.home = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("home")).result().orElse(null);
    }
}
