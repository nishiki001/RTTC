package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.cultivator.Plan;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Its plough makes a field, 5 blocks wide, and sows what is in the hold. Over a field that is ripe it brings in the harvest and sows the same again. */
public class Tractor extends WorkVehicle {
    public static final float WIDTH = 1.5F, HEIGHT = 1.6F;
    /** Of its large wheels, in blocks. */
    public static final double RADIUS = 0.65;
    /** Blocks a tick: 9 a second anywhere, and 4 while it works. */
    private static final double FAST = 0.45, PLOUGHING = 0.2;
    /** What the plough reaches, from the middle of the tractor. */
    private static final double SIDE = 2.45, BEHIND = -2.3, AHEAD = -0.9;

    public Tractor(EntityType<? extends Tractor> type, Level level) {
        super(type, level, DyeColor.RED, LARGE);
    }

    @Override
    Component switchTool(ServerPlayer driver) {
        setDown(!isDown());
        playSound(SoundEvents.PISTON_EXTEND, 0.4F, 0.8F);
        return Component.translatable("message.rttc.tractor." + (isDown() ? "down" : "up"));
    }

    @Override
    void work(ServerLevel level, ServerPlayer driver) {
        strip(level, SIDE, BEHIND, AHEAD, pos -> tend(level, pos.above(), driver));
    }

    /** From the top down to the ground, which may be a step higher or lower than where it stands. */
    private void tend(ServerLevel level, BlockPos top, ServerPlayer driver) {
        for (int down = 0; down <= 3; down++) {
            BlockPos pos = top.below(down);
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof CropBlock crop) {
                if (crop.isMaxAge(state)) {
                    Item seed = crop.getCloneItemStack(level, pos, state).getItem();
                    if (reap(level, pos, state, driver)) {
                        sow(level, pos, seed, driver);
                    }
                }
                return;
            }
            if (state.is(Blocks.FARMLAND) || state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK)) {
                if (down > 0) {
                    plough(level, pos, state, driver);
                }
                return;
            }
            if (!state.canBeReplaced() || !state.getFluidState().isEmpty()) {
                return;
            }
        }
    }

    /** Weeds go into the hold, too: there may be seeds in them. */
    private void plough(ServerLevel level, BlockPos ground, BlockState state, ServerPlayer driver) {
        BlockPos above = ground.above();
        BlockState weeds = level.getBlockState(above);
        if (!weeds.isAir() && !reap(level, above, weeds, driver)) {
            return;
        }
        if (!state.is(Blocks.FARMLAND)) {
            if (!Digging.place(level, ground, Blocks.FARMLAND.defaultBlockState(), driver)) {
                return;
            }
            level.playSound(null, ground, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 0.4F, 0.8F);
        }
        sow(level, above, null, driver);
    }

    private boolean reap(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer driver) {
        List<ItemStack> harvest = Digging.take(level, pos, state, ItemStack.EMPTY, driver);
        if (harvest == null) {
            return false;
        }
        for (ItemStack stack : harvest) {
            spawnAtLocation(this.cargo.addItem(stack)); // what has no room falls off
        }
        return true;
    }

    /** The first seeds in the hold, or only these. */
    private void sow(ServerLevel level, BlockPos pos, @Nullable Item only, ServerPlayer driver) {
        for (int slot = 0; slot < this.cargo.getContainerSize(); slot++) {
            ItemStack stack = this.cargo.getItem(slot);
            if (stack.getItem() instanceof BlockItem seed && seed.getBlock() instanceof CropBlock crop && (only == null || seed == only) && Plan.of(seed) == Plan.CROPS) {
                BlockState planted = crop.defaultBlockState();
                if (planted.canSurvive(level, pos) && Digging.place(level, pos, planted, driver)) {
                    this.cargo.removeItem(slot, 1);
                    return;
                }
            }
        }
    }

    @Override
    protected double top() {
        return isDown() ? PLOUGHING : FAST;
    }

    @Override
    protected double radius() {
        return RADIUS;
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(0.2, 2.1, 0.75);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, 0.95, -0.5).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.TRACTOR.get();
    }
}
