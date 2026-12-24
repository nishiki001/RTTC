package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Needs no fuel, only somebody who pedals, and has room for a friend on the back. */
public class Bicycle extends WheeledVehicle {
    public static final float WIDTH = 0.8F, HEIGHT = 1.1F;
    /** Of its wheels, in blocks. */
    public static final double RADIUS = 0.42;
    /** Blocks a tick: 11 a second on hard ground and 6.5 anywhere else. */
    static final double HARD = 0.55, SOFT = 0.325;
    /** For each block; running costs three times as much. */
    private static final float TIRING = 0.03F;
    private static final double SEAT = 0.65, SADDLE = -0.2, CARRIER = -0.75;

    /** On the server: where it was a tick ago. The driver's game moves it between two ticks, so xo doesn't tell. */
    @Nullable
    private Vec3 last;

    public Bicycle(EntityType<? extends Bicycle> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            if (this.last != null && getControllingPassenger() instanceof Player driver && driver.zza != 0) {
                driver.causeFoodExhaustion((float) (TIRING * Math.min(1, position().subtract(this.last).horizontalDistance())));
            }
            this.last = position();
        }
    }

    @Override
    protected boolean runs() {
        return !isInWater();
    }

    /** Stone, planks and paths are hard enough. */
    @Override
    protected double top() {
        BlockState below = level().getBlockState(getBlockPosBelowThatAffectsMyMovement());
        return below.is(BlockTags.MINEABLE_WITH_PICKAXE) || below.is(BlockTags.PLANKS) || below.is(Blocks.DIRT_PATH) ? HARD : SOFT;
    }

    @Override
    protected double radius() {
        return RADIUS;
    }

    @Override
    public SoundEvent horn() {
        return SoundEvents.NOTE_BLOCK_BELL.value();
    }

    /** Colour or a seat. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (paint(player, player.getItemInHand(hand))) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        return level().isClientSide ? InteractionResult.SUCCESS : player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, SEAT, getPassengers().indexOf(entity) == 1 ? CARRIER : SADDLE).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.BICYCLE.get();
    }
}
