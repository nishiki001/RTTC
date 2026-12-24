package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.farming.Trees;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Slow, for one, and with a blade. While that is down it makes a level way 3 blocks wide: it takes away the ground in front of it and fills
 * holes in the floor with what it has taken. Asphalt in its hold goes on the way behind it. It leaves alone what somebody has built.
 */
public class Bulldozer extends EarthMover {
    public static final float WIDTH = 1.9F, HEIGHT = 1.8F;
    /** Blocks a tick: 5 and 2.4 a second. */
    static final double FAST = 0.25, WORKING = 0.12;
    /** How far in front of its middle it looks, and to each side, in steps small enough to miss no block. */
    private static final double NEAR = 1, FAR = 2, SIDE = 1.4, STEP = 0.45;
    /** Blocks above the floor. */
    private static final int HIGH = 3;

    public Bulldozer(EntityType<? extends Bulldozer> type, Level level) {
        super(type, level, SMALL);
    }

    /** Everything in front of the blade. */
    @Override
    void sweep(ServerLevel level, ServerPlayer driver) {
        int floor = floor();
        LongSet seen = new LongOpenHashSet();
        Vec3 ahead = heading(), right = new Vec3(-ahead.z, 0, ahead.x);
        for (double far = NEAR; far <= FAR; far += STEP) {
            for (double side = -SIDE; side <= SIDE; side += STEP) {
                Vec3 at = position().add(ahead.scale(far)).add(right.scale(side));
                BlockPos pos = BlockPos.containing(at.x, grade(), at.z);
                if (!seen.add(pos.asLong()) || !level.isLoaded(pos)) {
                    continue;
                }
                for (int y = floor + HIGH - 1; y >= grade(); y--) {
                    dig(level, pos.atY(y), driver);
                }
                fill(level, pos.below(), driver);
            }
        }
        for (double side = -SIDE; side <= SIDE && floor == grade(); side += STEP) {
            BlockPos pos = BlockPos.containing(position().add(ahead.scale(-NEAR)).add(right.scale(side)).with(Direction.Axis.Y, floor - 1));
            if (seen.add(pos.asLong())) {
                pave(level, pos, driver);
            }
        }
    }

    /** Asphalt behind it, if it has some, instead of the ground. */
    private void pave(ServerLevel level, BlockPos pos, ServerPlayer driver) {
        if (!level.isLoaded(pos)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (this.cargo.countItem(ModItems.ASPHALT.get()) == 0 || !state.isCollisionShapeFullBlock(level, pos) || !Digging.isDiggable(level, pos, state)
                || !state.is(ModTags.BULLDOZED) && !state.getBlock().asItem().getDefaultInstance().is(ModTags.BORE_FILLING)) {
            return;
        }
        if (remove(level, pos, state, driver) && Digging.place(level, pos, ModBlocks.ASPHALT.get().defaultBlockState(), driver)) {
            this.cargo.removeItemType(ModItems.ASPHALT.get(), 1);
        }
    }

    @Override
    protected double top() {
        return isDown() ? WORKING : FAST;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, 0.5, -0.45).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.BULLDOZER.get();
    }
}
