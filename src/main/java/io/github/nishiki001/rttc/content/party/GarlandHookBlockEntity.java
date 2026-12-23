package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.rope.RopeEnd;
import io.github.nishiki001.rttc.rope.RopeLine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class GarlandHookBlockEntity extends RopeEnd {
    static final int MOST = 6, LONGEST = 24;
    /** Garlands hang loosely. */
    private static final double SAG = 0.08;

    public GarlandHookBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GARLAND_HOOK.get(), pos, state, MOST, LONGEST);
    }

    @Override
    protected boolean takes(ItemStack rope) {
        return rope.getItem() instanceof GarlandItem;
    }

    @Override
    public RopeLine line(BlockPos other) {
        return new RopeLine(Vec3.atCenterOf(this.worldPosition), Vec3.atCenterOf(other), SAG);
    }

    /** It is bright where lights hang. */
    @Override
    protected void ropesChanged() {
        BlockState state = getBlockState();
        boolean lit = ropes().stream().anyMatch(rope -> rope.item().getItem() instanceof GarlandItem garland && garland.shines());
        if (this.level != null && this.level.getBlockState(this.worldPosition).is(state.getBlock()) && state.getValue(GarlandHookBlock.LIT) != lit) {
            this.level.setBlock(this.worldPosition, state.setValue(GarlandHookBlock.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }
}
