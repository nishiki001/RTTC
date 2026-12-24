package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.machine.CargoHold;
import io.github.nishiki001.rttc.mixin.LivingEntityAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;

/** For one, with a hold, and with a tool that the driver lowers by jumping. While that is down and it drives forward, it works. */
public abstract class WorkVehicle extends RoadCar implements HasCustomInventoryScreen {
    private static final EntityDataAccessor<Boolean> DOWN = SynchedEntityData.defineId(WorkVehicle.class, EntityDataSerializers.BOOLEAN);
    private static final int SLOTS = 27;
    /** Ticks from one look at the ground to the next. */
    private static final int WORK_INTERVAL = 4;

    public final CargoHold cargo = new CargoHold(this, SLOTS);
    private boolean wasPressed;
    /** On the client: 0 is up and 1 is down. */
    private float tool, oldTool;

    protected WorkVehicle(EntityType<? extends WorkVehicle> type, Level level, DyeColor colour) {
        super(type, level);
        setColour(colour);
    }

    /** The driver has jumped. Returns what they are told. */
    abstract Component jumped(ServerPlayer driver);

    /** One look at everything that the tool reaches. */
    abstract void work(ServerLevel level, ServerPlayer driver);

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DOWN, false);
    }

    protected final boolean isDown() {
        return this.entityData.get(DOWN);
    }

    protected final void setDown(boolean down) {
        this.entityData.set(DOWN, down);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            this.oldTool = this.tool;
            this.tool = Mth.approach(this.tool, isDown() ? 1 : 0, 0.15F);
        } else if (getControllingPassenger() instanceof ServerPlayer driver) {
            boolean pressed = ((LivingEntityAccessor) driver).rttc$isJumping();
            if (pressed && !this.wasPressed) {
                driver.displayClientMessage(jumped(driver), true);
            }
            this.wasPressed = pressed;
            if (isDown() && isFuelled() && !isInWater() && driver.mayBuild() && driver.zza > 0 && this.tickCount % WORK_INTERVAL == 0) {
                work((ServerLevel) level(), driver);
            }
        } else if (isDown()) {
            setDown(false);
        }
    }

    /** How far down its tool is, from 0 to 1. */
    public float tool(float partialTick) {
        return Mth.lerp(partialTick, this.oldTool, this.tool);
    }

    @Override
    protected int seats() {
        return 1;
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
