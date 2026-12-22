package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.AirSupply;
import io.github.nishiki001.rttc.kinetic.Stokable;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Uses steam only while the fire in front of it burns. */
public class SteamBlowerBlockEntity extends BlockEntity {
    private final SteamSupply steam = new SteamSupply(this);
    private final AirSupply air = new AirSupply();
    private boolean burning;

    public SteamBlowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_BLOWER.get(), pos, state);
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        Direction facing = getBlockState().getValue(SteamBlowerBlock.FACING);
        this.steam.look(level, this.worldPosition.relative(facing.getOpposite()));
        Stokable target = this.air.target(level, this.worldPosition, facing);
        this.burning = target != null && target.isBurning();
        boolean blowing = this.burning && this.steam.use();
        if (blowing) {
            target.blast();
        }
        if (getBlockState().getValue(SteamBlowerBlock.BLOWING) != blowing) {
            level.setBlock(this.worldPosition, getBlockState().setValue(SteamBlowerBlock.BLOWING, blowing), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    Component status() {
        Component problem = this.air.problem();
        if (problem == null) {
            problem = this.steam.problem();
        }
        return problem != null ? problem : Component.translatable(this.burning ? "message.rttc.steam_blower.blowing" : "message.rttc.bellows.unlit");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.steam.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.steam.load(tag);
    }
}
