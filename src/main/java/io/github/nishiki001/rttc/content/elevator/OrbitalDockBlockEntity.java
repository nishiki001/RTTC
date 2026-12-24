package io.github.nishiki001.rttc.content.elevator;

import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.teleport.Linkable;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Loads and unloads the lanes of its elevator while the tunnel is open. */
public class OrbitalDockBlockEntity extends SkyStationBlockEntity {
    public OrbitalDockBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ORBITAL_DOCK.get(), pos, state);
    }

    @Override
    public boolean fits(Linkable other) {
        return other instanceof SpaceElevatorBlockEntity && Planet.of(this.level) != null;
    }

    @Override
    protected boolean run(ServerLevel level) {
        SkyLanes.Lane lane = !this.sky || target() == null ? null : SkyLanes.of(level.getServer()).existing(target());
        if (lane == null || !lane.isOpen(level.getGameTime())) {
            return false;
        }
        if (ItemHatchBlockEntity.move(lane.up, this.received, LOAD) + ItemHatchBlockEntity.move(this.sending, lane.down, LOAD) > 0) {
            flash(level);
        }
        return true;
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.orbital_dock." + (target() == null ? Planet.of(this.level) == null ? "not_here" : "not_linked" : !this.whole ? "incomplete"
                : !this.sky ? "no_sky" : getBlockState().getValue(SkyStationBlock.LIT) ? "open" : "closed"));
    }
}
