package io.github.nishiki001.rttc.content.fountain;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there for the water, on the client. */
public class FountainJetBlockEntity extends BlockEntity {
    /** Blocks a tick. */
    private static final float RISES = 0.7F, FALLS = 0.5F;
    private static final int LOOK = 10, MURMUR = 60;
    /** How far from the middle the drops come down, for a low jet and for each block more. */
    private static final float NARROW = 0.6F, WIDER = 0.1F;
    private float height = -1, before;
    /** Up to the next ceiling. */
    private int room;

    public FountainJetBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOUNTAIN_JET.get(), pos, state);
    }

    void clientTick() {
        int goal = FountainJetBlock.height(getBlockState());
        if (goal > 0 && (this.height <= 0 || Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), LOOK) == 0)) {
            this.room = room();
        }
        goal = Math.min(goal, this.room);
        if (this.height < 0) {
            this.height = goal; // it has just come into view
        }
        this.before = this.height;
        this.height = Mth.approach(this.height, goal, goal > this.height ? RISES : FALLS);
        if (this.height > 0) {
            splash();
        }
    }

    private int room() {
        BlockPos.MutableBlockPos pos = this.worldPosition.mutable();
        int room = 0;
        while (room < 15 && this.level.getBlockState(pos.move(0, 1, 0)).getCollisionShape(this.level, pos).isEmpty()) {
            room++;
        }
        return room;
    }

    private void splash() {
        RandomSource random = this.level.random;
        float angle = random.nextFloat() * Mth.TWO_PI, away = width(this.height);
        this.level.addParticle(ParticleTypes.SPLASH, this.worldPosition.getX() + 0.5 + Mth.cos(angle) * away, this.worldPosition.getY() + 0.95, this.worldPosition.getZ() + 0.5 + Mth.sin(angle) * away, 0, 0, 0);
        if (random.nextInt(MURMUR) == 0) {
            this.level.playLocalSound(this.worldPosition, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, 0.15F + this.height * 0.02F, 1 + random.nextFloat() * 0.4F, false);
        }
    }

    /** From the middle to where the drops come down. */
    public static float width(float height) {
        return NARROW + WIDER * height;
    }

    public float height(float partialTick) {
        return Math.max(0, Mth.lerp(partialTick, this.before, this.height));
    }
}
