package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** While its deck is down it cuts the grass under itself, 3 blocks wide, and makes a {@link LawnBlock} of the ground. It leaves flowers alone. */
public class Mower extends WorkVehicle {
    public static final float WIDTH = 1.2F, HEIGHT = 1.2F;
    private static final ItemStack TOOL = new ItemStack(Items.SHEARS);
    /** Blocks a tick: 7 and 4.4 a second. */
    private static final double FAST = 0.35, MOWING = 0.22;
    /** From its middle to that of a block: to each side, behind and ahead. The last two together are more than it drives from one look to the next. */
    private static final double SIDE = 1.45, BEHIND = -0.6, AHEAD = 1.2;
    private static final int REACH = 2;

    public Mower(EntityType<? extends Mower> type, Level level) {
        super(type, level, DyeColor.GREEN, SMALL);
    }

    @Override
    Component switchTool(ServerPlayer driver) {
        setDown(!isDown());
        playSound(SoundEvents.PISTON_EXTEND, 0.4F, 1.2F);
        return Component.translatable("message.rttc.mower." + (isDown() ? "down" : "up"));
    }

    @Override
    void work(ServerLevel level, ServerPlayer driver) {
        Vec3 ahead = heading();
        int floor = Mth.floor(getY() + 0.5);
        BlockState lawn = ModBlocks.LAWN.get().defaultBlockState().setValue(LawnBlock.DARK, LawnBlock.isDark(Direction.fromYRot(getYRot())));
        BlockPos middle = BlockPos.containing(getX(), floor, getZ());
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-REACH, 0, -REACH), middle.offset(REACH, 0, REACH))) {
            double x = pos.getX() + 0.5 - getX(), z = pos.getZ() + 0.5 - getZ(), far = x * ahead.x + z * ahead.z;
            if (Math.abs(x * ahead.z - z * ahead.x) <= SIDE && far >= BEHIND && far <= AHEAD && level.isLoaded(pos)) {
                mow(level, pos.above(), lawn, driver);
            }
        }
    }

    /** From the top down to the ground, which may be a step higher or lower than where it stands. */
    private void mow(ServerLevel level, BlockPos top, BlockState lawn, ServerPlayer driver) {
        for (int down = 0; down <= 3; down++) {
            BlockPos pos = top.below(down);
            BlockState state = level.getBlockState(pos);
            if (state.is(ModTags.MOWN)) {
                List<ItemStack> cuttings = Digging.take(level, pos, state, TOOL, driver);
                if (cuttings != null) {
                    cuttings.forEach(this.cargo::addItem); // what has no room stays on the lawn, too small to see
                }
            } else if (state.is(Blocks.GRASS_BLOCK) && !state.getValue(SnowyDirtBlock.SNOWY) || state.is(ModBlocks.LAWN) && state != lawn) {
                Digging.place(level, pos, lawn, driver);
                return;
            } else if (!state.getCollisionShape(level, pos).isEmpty() || !state.getFluidState().isEmpty()) {
                return;
            }
        }
    }

    @Override
    protected double top() {
        return isDown() ? MOWING : FAST;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, 0.6, -0.4).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.MOWER.get();
    }
}
