package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Carries one block with everything in it: the driver jumps to pick it up, and again to set it down. It stacks them up to {@link #STACK} high. Only what is in {@link ModTags#FORKLIFT}. */
public class Forklift extends RoadCar {
    public static final float WIDTH = 1.2F, HEIGHT = 1.9F;
    /** The block on its fork, turned as if it drove north; air for none. */
    private static final EntityDataAccessor<BlockState> CARRIED = SynchedEntityData.defineId(Forklift.class, EntityDataSerializers.BLOCK_STATE);
    /** Blocks a tick: 7 a second. */
    private static final double FAST = 0.35;
    private static final int STACK = 3;
    /** Where it looks for the place in front of it, from its middle. */
    private static final double NEAR = 1.2, FAR = 2, STEP = 0.2;

    /** What the block knows. */
    private CompoundTag contents = new CompoundTag();
    /** On the client: 0 is down and 1 is up. */
    private float fork, oldFork;

    public Forklift(EntityType<? extends Forklift> type, Level level) {
        super(type, level);
        setColour(DyeColor.YELLOW);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CARRIED, Blocks.AIR.defaultBlockState());
    }

    public BlockState carried() {
        return this.entityData.get(CARRIED);
    }

    private void carry(BlockState state, CompoundTag contents) {
        this.entityData.set(CARRIED, state);
        this.contents = contents;
    }

    @Override
    protected void jumped(ServerPlayer driver) {
        if (!driver.mayBuild()) {
            return;
        }
        if (!isFuelled()) {
            driver.displayClientMessage(status(), true);
            return;
        }
        ServerLevel level = (ServerLevel) level();
        String said;
        if (carried().isAir()) {
            said = pickUp(level, driver) ? null : "nothing";
        } else {
            said = setDown(level, driver) ? null : "no_room";
        }
        if (said == null) {
            playSound(SoundEvents.PISTON_EXTEND, 0.4F, 0.8F);
        } else {
            driver.displayClientMessage(Component.translatable("message.rttc.forklift." + said), true);
        }
    }

    /** The first place ahead that it doesn't stand in itself, on its own height. */
    private BlockPos ahead() {
        BlockPos pos = blockPosition();
        for (double far = NEAR; far <= FAR; far += STEP) {
            Vec3 at = position().add(heading().scale(far));
            pos = BlockPos.containing(at.x, getY() + 0.5, at.z);
            if (!new AABB(pos).intersects(getBoundingBox())) {
                return pos;
            }
        }
        return pos;
    }

    /** The topmost one of a stack. */
    private boolean pickUp(ServerLevel level, ServerPlayer driver) {
        BlockPos floor = ahead();
        for (int up = STACK - 1; up >= 0; up--) {
            BlockPos pos = floor.above(up);
            BlockState state = level.getBlockState(pos);
            if (!state.is(ModTags.FORKLIFT)) {
                continue;
            }
            if (!Digging.isAllowed(level, pos, state, driver)) {
                return false;
            }
            BlockEntity block = level.getBlockEntity(pos);
            CompoundTag contents = block == null ? new CompoundTag() : block.saveWithoutMetadata(level.registryAccess());
            level.removeBlockEntity(pos); // first, or it would drop what is in it
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            carry(alone(state).rotate(turn(Direction.fromYRot(getYRot()), Direction.NORTH)), contents);
            return true;
        }
        return false;
    }

    private boolean setDown(ServerLevel level, ServerPlayer driver) {
        BlockPos floor = ahead();
        BlockState state = carried().rotate(turn(Direction.NORTH, Direction.fromYRot(getYRot())));
        for (int up = 0; up < STACK; up++) {
            BlockPos pos = floor.above(up);
            if (!level.getBlockState(pos).canBeReplaced()) {
                continue;
            }
            boolean free = level.getEntities(this, new AABB(pos), entity -> entity.blocksBuilding).isEmpty() && state.canSurvive(level, pos);
            if (!free || !Digging.place(level, pos, state, driver)) {
                return false;
            }
            if (level.getBlockEntity(pos) instanceof BlockEntity block) {
                block.loadWithComponents(this.contents, level.registryAccess());
                block.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
            carry(Blocks.AIR.defaultBlockState(), new CompoundTag());
            return true;
        }
        return false;
    }

    /** Without what ties it to its old place. */
    private static BlockState alone(BlockState state) {
        return state.trySetValue(BlockStateProperties.CHEST_TYPE, ChestType.SINGLE).trySetValue(BlockStateProperties.WATERLOGGED, false).trySetValue(BlockStateProperties.OPEN, false);
    }

    private static Rotation turn(Direction from, Direction to) {
        return Rotation.values()[Math.floorMod(to.get2DDataValue() - from.get2DDataValue(), 4)];
    }

    /** Nobody can break it while it carries something, so nothing gets lost. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (carried().isAir() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        if (source.getEntity() instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.rttc.forklift.loaded", carried().getBlock().getName()), true);
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            this.oldFork = this.fork;
            this.fork = Mth.approach(this.fork, carried().isAir() ? 0 : 1, 0.1F);
        }
    }

    /** How far up its fork is, from 0 to 1. */
    public float fork(float partialTick) {
        return Mth.lerp(partialTick, this.oldFork, this.fork);
    }

    @Override
    protected double top() {
        return FAST;
    }

    @Override
    protected int seats() {
        return 1;
    }

    @Override
    protected Vec3 exhaust() {
        return new Vec3(0.3, 1, -0.9);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, 0.6, -0.25).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.FORKLIFT.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!carried().isAir()) {
            tag.put("carried", NbtUtils.writeBlockState(carried()));
            tag.put("contents", this.contents);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        carry(NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), tag.getCompound("carried")), tag.getCompound("contents"));
    }
}
