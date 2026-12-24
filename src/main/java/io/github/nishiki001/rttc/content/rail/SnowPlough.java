package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Runs in front of a train. While it rolls forwards, it throws snow, leaves, tall grass and whoever stands there off the track. It has no drive of its own. */
public class SnowPlough extends PaintedCart {
    /** Blocks a tick; slower than that it only stands in the snow. */
    private static final double SLOW = 0.05;
    /** From its middle to that of the place that it clears, and how high that is. */
    private static final double AHEAD = 1.6;
    private static final int HIGH = 3;
    /** Of a throw: to the side and up. */
    private static final double ASIDE = 0.6, UP = 0.35;

    /** Where it was a tick ago, and the place that it has cleared last. */
    @Nullable
    private Vec3 last;
    @Nullable
    private BlockPos cleared;

    public SnowPlough(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        Vec3 way = getDeltaMovement().multiply(1, 0, 1), moved = this.last == null ? Vec3.ZERO : position().subtract(this.last);
        this.last = position();
        if (way.lengthSqr() > SLOW * SLOW) { // a train turns its carts itself, and only its first one has a speed of its own
            way = way.normalize();
            follow(way, way);
        }
        Vec3 front = heading();
        if (moved.dot(front) > SLOW) {
            clear(level, front);
            throwAside(level, front);
        }
    }

    private void clear(ServerLevel level, Vec3 front) {
        BlockPos middle = BlockPos.containing(position().add(front.scale(AHEAD)));
        if (middle.equals(this.cleared)) {
            return;
        }
        this.cleared = middle;
        boolean snow = false;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, HIGH - 1, 1))) {
            BlockState state = level.isLoaded(pos) ? level.getBlockState(pos) : null;
            if (state != null && state.is(ModTags.PLOUGHED)) {
                List<ItemStack> drops = Digging.take(level, pos, state, ItemStack.EMPTY);
                if (drops != null) {
                    drops.forEach(stack -> Block.popResource(level, pos, stack));
                    snow |= state.is(BlockTags.SNOW);
                }
            }
        }
        if (snow) {
            Vec3 right = new Vec3(-front.z, 0, front.x), blade = position().add(front);
            for (int side = -1; side <= 1; side += 2) {
                Vec3 out = right.scale(side);
                for (int i = 0; i < 12; i++) { // with a count of 0 the rest is their speed
                    level.sendParticles(ParticleTypes.ITEM_SNOWBALL, blade.x + out.x * 0.8, blade.y + 0.3 + 0.08 * i, blade.z + out.z * 0.8, 0, out.x + front.x * 0.4, 0.6 + 0.05 * i, out.z + front.z * 0.4, 0.45);
                }
            }
            playSound(SoundEvents.SNOW_BREAK, 1, 0.7F);
        }
    }

    private void throwAside(ServerLevel level, Vec3 front) {
        Vec3 blade = position().add(front);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(blade, blade.add(0, 1.5, 0)).inflate(0.8, 0, 0.8), e -> !e.isPassenger() && !e.isSpectator())) {
            Vec3 right = new Vec3(-front.z, 0, front.x);
            double side = entity.position().subtract(position()).dot(right) < 0 ? -ASIDE : ASIDE;
            entity.setDeltaMovement(right.scale(side).add(front.scale(0.2)).add(0, UP, 0));
            entity.hurtMarked = true;
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        return result.consumesAction() ? result : turnWithWrench(player, hand);
    }

    /** Vanilla's own for passengers would pick up every animal on the way. */
    @Override
    public Type getMinecartType() {
        return Type.CHEST;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.SNOW_PLOUGH.get();
    }
}
