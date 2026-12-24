package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Lies there until its owner hits it. Then it rolls, bounces off walls, and falls into a hole if it isn't too fast. */
public class GolfBall extends PlayersBall {
    public static final float SIZE = 0.2F;
    /** Blocks from the hole to where one has to begin. */
    static final double SHORTEST = 4;
    /** What is left of its speed after each tick on a green, on ice, in sand, anywhere else, and in the air. */
    private static final double GREEN = 0.98, LAWN = 0.97, ICE = 0.99, SAND = 0.8, GROUND = 0.96, AIR = 0.99;
    private static final double SLIPPERY = 0.9, SLOWEST = 0.008;
    /** What is left when it hits a wall or the ground, and how fast it must fall to jump. */
    private static final double WALL = 0.75, FLOOR = 0.4, JUMPS = 0.15;
    /** A fast one has hardly sunk into the hole when it reaches the other edge. So deep it still jumps out, and with what is left of its speed. */
    private static final double LIP = 0.1, JUMPS_OUT = 0.8;
    private static final double SAME = 1.0E-5;
    /** Lying still it only looks now and then whether the ground is still there. */
    private static final int LOOK_INTERVAL = 20;
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(GolfBall.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(GolfBall.class, EntityDataSerializers.OPTIONAL_UUID);

    private int strokes;
    /** Where this hole began, and where the last stroke did. */
    private Vec3 start = Vec3.ZERO, before = Vec3.ZERO;

    public GolfBall(EntityType<?> type, Level level) {
        super(type, level);
    }

    GolfBall(Level level, Player player, Vec3 at, ItemStack item) {
        this(ModEntities.GOLF_BALL.get(), level);
        belongTo(player);
        this.entityData.set(OWNER, Optional.of(player.getUUID()));
        this.entityData.set(ITEM, item.copyWithCount(1));
        this.start = at;
        this.before = at;
        setPos(at);
    }

    /** The closest of this player's balls, or null. */
    @Nullable
    static GolfBall of(Player player, double reach) {
        return player.level().getEntitiesOfClass(GolfBall.class, player.getBoundingBox().inflate(reach), ball -> ball.isOf(player)).stream()
                .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
    }

    private boolean isOf(Player player) {
        return this.entityData.get(OWNER).filter(player.getUUID()::equals).isPresent();
    }

    public ItemStack item() {
        return this.entityData.get(ITEM);
    }

    int strokes() {
        return this.strokes;
    }

    boolean isStill() {
        return onGround() && getDeltaMovement().equals(Vec3.ZERO);
    }

    void hit(Vec3 motion) {
        this.before = position();
        this.strokes++;
        setDeltaMovement(motion);
        setOnGround(false);
        this.hasImpulse = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (isStill() && this.tickCount % LOOK_INTERVAL != 0) {
            return;
        }
        Vec3 from = position(), way = getDeltaMovement().subtract(0, GRAVITY, 0);
        move(MoverType.SELF, way);
        Vec3 moved = position().subtract(from);
        boolean wallX = Math.abs(moved.x - way.x) > SAME, wallZ = Math.abs(moved.z - way.z) > SAME;
        if ((wallX || wallZ) && Math.ceil(getY()) - getY() < LIP && level().getBlockState(blockPosition()).is(ModBlocks.GOLF_HOLE)) {
            setPos(getX(), Math.ceil(getY()), getZ());
            move(MoverType.SELF, new Vec3(way.x - moved.x, 0, way.z - moved.z));
            setDeltaMovement(way.x * JUMPS_OUT, 0, way.z * JUMPS_OUT);
            return;
        }
        double left = onGround() ? roll(getBlockStateOn()) : AIR;
        double x = way.x * (wallX ? -WALL : left), z = way.z * (wallZ ? -WALL : left);
        double y = !this.verticalCollision ? way.y : way.y < -JUMPS ? -way.y * FLOOR : 0;
        boolean stops = y == 0 && onGround() && x * x + z * z < SLOWEST * SLOWEST;
        setDeltaMovement(stops ? Vec3.ZERO : new Vec3(x, y, z));
        if (level().isClientSide) {
            return;
        }
        if (wallX || wallZ) {
            level().playSound(null, this, SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 0.3F, 1.8F);
        }
        if (isInWater() || isInLava() || getY() < level().getMinBuildHeight()) {
            playAgain();
        } else if (onGround() && this.strokes > 0 && level().getBlockEntity(blockPosition()) instanceof GolfHoleBlockEntity hole) {
            sink(hole);
        }
    }

    private static double roll(BlockState ground) {
        return ground.is(ModBlocks.GOLF_GREEN) || ground.is(ModBlocks.GOLF_HOLE) ? GREEN : ground.is(ModBlocks.LAWN) ? LAWN : ground.is(BlockTags.SAND) ? SAND : ground.getBlock().getFriction() > SLIPPERY ? ICE : GROUND;
    }

    /** It is lost, so it lies where it was, for one more stroke. */
    private void playAgain() {
        setDeltaMovement(Vec3.ZERO);
        setPos(this.before);
        this.strokes++;
        if (player() != null) {
            player().displayClientMessage(Component.translatable("message.rttc.golf.lost", this.strokes), true);
            player().playNotifySound(SoundEvents.PLAYER_SPLASH, SoundSource.PLAYERS, 0.4F, 1.4F);
        }
    }

    private void sink(GolfHoleBlockEntity hole) {
        ItemStack ball = item().copy();
        if (this.start.distanceTo(position()) < SHORTEST) {
            if (player() != null) {
                player().displayClientMessage(Component.translatable("message.rttc.golf.too_close", (int) SHORTEST), true);
            }
        } else {
            GolfRound round = ball.getOrDefault(ModDataComponents.GOLF_ROUND, GolfRound.NONE).with(this.strokes);
            ball.set(ModDataComponents.GOLF_ROUND, round);
            hole.sink(player(), this.strokes, round);
        }
        goBack(ball);
    }

    /** An empty hand picks it up. If its owner isn't here, anybody can. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!player.getItemInHand(hand).isEmpty() || !isOf(player) && player() != null) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide) {
            goBack(item().copy());
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public ItemStack getPickResult() {
        return ModItems.GOLF_BALL.toStack();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ITEM, ItemStack.EMPTY);
        builder.define(OWNER, Optional.empty());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        ItemStack item = ItemStack.parseOptional(registryAccess(), tag.getCompound("item"));
        this.entityData.set(ITEM, item.isEmpty() ? ModItems.GOLF_BALL.toStack() : item);
        this.entityData.set(OWNER, tag.hasUUID("owner") ? Optional.of(tag.getUUID("owner")) : Optional.empty());
        this.strokes = tag.getInt("strokes");
        this.start = place(tag, "start");
        this.before = place(tag, "before");
    }

    private Vec3 place(CompoundTag tag, String name) {
        return Vec3.CODEC.parse(NbtOps.INSTANCE, tag.get(name)).result().orElse(position());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("item", item().saveOptional(registryAccess()));
        tag.putInt("strokes", this.strokes);
        tag.put("start", Vec3.CODEC.encodeStart(NbtOps.INSTANCE, this.start).getOrThrow());
        tag.put("before", Vec3.CODEC.encodeStart(NbtOps.INSTANCE, this.before).getOrThrow());
    }
}
