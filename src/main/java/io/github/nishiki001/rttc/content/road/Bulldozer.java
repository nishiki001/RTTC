package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.farming.Trees;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.CargoHold;
import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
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
public class Bulldozer extends RoadCar implements HasCustomInventoryScreen {
    public static final float WIDTH = 1.9F, HEIGHT = 1.8F;
    private static final EntityDataAccessor<Boolean> BLADE = SynchedEntityData.defineId(Bulldozer.class, EntityDataSerializers.BOOLEAN);
    private static final ItemStack TOOL = new ItemStack(Items.IRON_PICKAXE);
    private static final int ROWS = 3;
    /** Blocks a tick: 5 and 2.4 a second. */
    static final double FAST = 0.25, WORKING = 0.12;
    /** Ticks from one look at the ground to the next; and how far in front of its middle it looks, and to each side, in steps small enough to miss no block. */
    private static final int WORK_INTERVAL = 4;
    private static final double NEAR = 1, FAR = 2, SIDE = 1.4, STEP = 0.45;
    /** Blocks above the floor. */
    private static final int HIGH = 3;
    /** Degrees; whoever looks down further wants to go down. */
    private static final float DOWN = 40;

    public final CargoHold cargo = new CargoHold(this, ROWS * 9);
    /** Where the lowest blocks are that it takes, while the blade is down. */
    private int grade;
    private boolean wasPressed, full;
    /** Logs that turned out to belong to a building, since the blade went down; and whether this look has already asked about one. */
    private final LongSet built = new LongOpenHashSet();
    private boolean asked;
    /** On the client: 0 is up and 1 is down. */
    private float blade, oldBlade;

    public Bulldozer(EntityType<? extends Bulldozer> type, Level level) {
        super(type, level);
        setColour(DyeColor.YELLOW);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BLADE, false);
    }

    boolean isBladeDown() {
        return this.entityData.get(BLADE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            this.oldBlade = this.blade;
            this.blade = Mth.approach(this.blade, isBladeDown() ? 1 : 0, 0.15F);
        } else if (getControllingPassenger() instanceof ServerPlayer driver) {
            boolean pressed = ((LivingEntityAccessor) driver).rttc$isJumping();
            if (pressed && !this.wasPressed) {
                driver.displayClientMessage(Component.translatable("message.rttc.bulldozer." + moveBlade(driver.getXRot() > DOWN)), true);
            }
            this.wasPressed = pressed;
            if (isBladeDown() && isFuelled() && !isInWater() && driver.mayBuild() && driver.zza > 0 && this.tickCount % WORK_INTERVAL == 0) {
                work((ServerLevel) level(), driver);
            }
        } else if (isBladeDown()) {
            this.entityData.set(BLADE, false);
        }
    }

    /** Down to the floor, one block deeper, or up again. Returns which. */
    String moveBlade(boolean deeper) {
        int floor = floor();
        this.built.clear();
        playSound(SoundEvents.PISTON_EXTEND, 0.4F, 0.6F);
        if (!isBladeDown()) {
            this.entityData.set(BLADE, true);
            this.grade = floor;
        } else if (!deeper) {
            this.entityData.set(BLADE, false);
            return "up";
        }
        if (deeper) {
            this.grade = floor - 1; // twice before it has got there is still one
            return "deeper";
        }
        return "down";
    }

    private int floor() {
        return Mth.floor(getY() + 0.5);
    }

    /** One look at everything in front of the blade. */
    void work(ServerLevel level, ServerPlayer driver) {
        int floor = floor();
        if (floor < this.grade || floor > this.grade + 1) { // it has driven down or up something
            this.grade = floor;
        }
        boolean wasFull = this.full;
        this.full = false;
        this.asked = false;
        LongSet seen = new LongOpenHashSet();
        Vec3 ahead = heading(), right = new Vec3(-ahead.z, 0, ahead.x);
        for (double far = NEAR; far <= FAR; far += STEP) {
            for (double side = -SIDE; side <= SIDE; side += STEP) {
                Vec3 at = position().add(ahead.scale(far)).add(right.scale(side));
                BlockPos pos = BlockPos.containing(at.x, this.grade, at.z);
                if (!seen.add(pos.asLong()) || !level.isLoaded(pos)) {
                    continue;
                }
                for (int y = floor + HIGH - 1; y >= this.grade; y--) {
                    dig(level, pos.atY(y), driver);
                }
                fill(level, pos.below(), driver);
            }
        }
        for (double side = -SIDE; side <= SIDE && floor == this.grade; side += STEP) {
            BlockPos pos = BlockPos.containing(position().add(ahead.scale(-NEAR)).add(right.scale(side)).with(Direction.Axis.Y, floor - 1));
            if (seen.add(pos.asLong())) {
                pave(level, pos, driver);
            }
        }
        if (this.full && !wasFull) {
            driver.displayClientMessage(Component.translatable("message.rttc.bulldozer.full"), true);
        }
    }

    private void dig(ServerLevel level, BlockPos pos, ServerPlayer driver) {
        BlockState state = level.getBlockState(pos);
        boolean log = state.is(BlockTags.LOGS);
        if (state.isAir() || !log && !state.is(ModTags.BULLDOZED) || !Digging.isDiggable(level, pos, state)) {
            return;
        }
        if (!log) {
            take(level, pos, driver);
        } else if (!this.asked && !this.full && !this.built.contains(pos.asLong())) {
            this.asked = true;
            BlockPos trunk = pos;
            while (trunk.getY() > this.grade && level.getBlockState(trunk.below()).is(BlockTags.LOGS)) {
                trunk = trunk.below();
            }
            LongList tree = Trees.find(level, trunk);
            if (tree.isEmpty()) {
                this.built.add(pos.asLong());
            }
            for (int i = 0; i < tree.size() && !this.full; i++) {
                take(level, BlockPos.of(tree.getLong(i)), driver);
            }
        }
    }

    /** Into the hold, if there is room. */
    private void take(ServerLevel level, BlockPos pos, ServerPlayer driver) {
        BlockState state = level.getBlockState(pos);
        if (Block.getDrops(state, level, pos, null, driver, TOOL).stream().allMatch(this.cargo::canAddItem)) {
            dig(level, pos, state, driver);
        } else {
            this.full = true;
        }
    }

    /** Returns whether it is gone. What has no room falls down. */
    private boolean dig(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer driver) {
        List<ItemStack> drops = Digging.take(level, pos, state, TOOL, driver);
        if (drops != null) {
            drops.stream().map(this.cargo::addItem).forEach(this::spawnAtLocation);
        }
        return drops != null;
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
        if (dig(level, pos, state, driver) && Digging.place(level, pos, ModBlocks.ASPHALT.get().defaultBlockState(), driver)) {
            this.cargo.removeItemType(ModItems.ASPHALT.get(), 1);
        }
    }

    /** With the first stone or earth there is. */
    private void fill(ServerLevel level, BlockPos pos, ServerPlayer driver) {
        if (!level.getBlockState(pos).canBeReplaced() || !level.mayInteract(driver, pos)) {
            return;
        }
        for (int slot = 0; slot < this.cargo.getContainerSize(); slot++) {
            ItemStack stack = this.cargo.getItem(slot);
            if (stack.is(ModTags.BORE_FILLING) && stack.getItem() instanceof BlockItem item) {
                BlockState state = item.getBlock().defaultBlockState();
                if (level.isUnobstructed(state, pos, CollisionContext.empty()) && Digging.place(level, pos, state, driver)) {
                    this.cargo.removeItem(slot, 1);
                }
                return;
            }
        }
    }

    public float blade(float partialTick) {
        return Mth.lerp(partialTick, this.oldBlade, this.blade);
    }

    @Override
    protected double top() {
        return isBladeDown() ? WORKING : FAST;
    }

    /** With the blade down it must not climb what it is about to take away. */
    @Override
    public float maxUpStep() {
        return isBladeDown() ? 0.6F : 1;
    }

    @Override
    protected int seats() {
        return 1;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
        return new Vec3(0, 0.5, -0.45).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** Sneaking, a player looks into the hold; the driver does with the key for the inventory. */
    @Override
    protected void look(Player player) {
        openCustomInventoryScreen(player);
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory, this.cargo), getDisplayName()));
        player.displayClientMessage(status(), true);
    }

    @Override
    public void remove(RemovalReason reason) {
        this.cargo.onRemove(reason);
        super.remove(reason);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.BULLDOZER.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.cargo.save(tag, registryAccess());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.cargo.load(tag, registryAccess());
    }
}
