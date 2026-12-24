package io.github.nishiki001.rttc.content.factory;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/** The airship is only drawn, where the client has let it up to. */
public class SkySignBlockEntity extends LetteredBlockEntity {
    /** Blocks a tick. */
    private static final float SPEED = 0.2F;
    private float height = -1, lastHeight = -1;

    public SkySignBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SKY_SIGN.get(), pos, state, "HELLO");
    }

    /** Only on the client. */
    void clientTick(BlockState state) {
        int target = SkySignBlock.height(state);
        this.lastHeight = this.height;
        this.height = this.height < 0 ? target : Mth.approach(this.height, target, SPEED);
    }

    /** Of the rope, in blocks. */
    public float height(float partialTick) {
        return this.lastHeight < 0 ? SkySignBlock.height(getBlockState()) : Mth.lerp(partialTick, this.lastHeight, this.height);
    }
}
