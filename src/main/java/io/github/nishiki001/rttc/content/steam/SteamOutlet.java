package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.fluid.TankBlock;
import io.github.nishiki001.rttc.content.pipe.FluidPassage;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Where a machine without a tick of its own stands on something that makes steam, like a whistle on a boiler: it gets its steam by itself. Pipes and tanks get none, they need an extractor. */
public final class SteamOutlet {
    private static final int INTERVAL = 10, MOST = 200 * BoilerBlockEntity.MB;

    private final BlockEntity source;
    private final IFluidHandler steam;
    @Nullable
    private BlockCapabilityCache<IFluidHandler, Direction> above;

    public SteamOutlet(BlockEntity source, IFluidHandler steam) {
        this.source = source;
        this.steam = steam;
    }

    /** Every tick; pos is the place above the opening. */
    public void serve(ServerLevel level, BlockPos pos) {
        if (Math.floorMod(level.getGameTime() + HashCommon.mix(this.source.getBlockPos().asLong()), INTERVAL) != 0) {
            return;
        }
        if (this.above == null || !this.above.pos().equals(pos)) {
            this.above = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, level, pos, Direction.DOWN, () -> !this.source.isRemoved(), () -> {});
        }
        IFluidHandler machine = this.above.getCapability();
        if (machine != null && !(machine instanceof FluidPassage) && !(level.getBlockState(pos).getBlock() instanceof TankBlock)) {
            TankAccess.move(this.steam, machine, MOST, false);
        }
    }
}
