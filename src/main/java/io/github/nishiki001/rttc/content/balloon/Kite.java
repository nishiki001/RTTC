package io.github.nishiki001.rttc.content.balloon;

import io.github.nishiki001.rttc.content.kinetic.Wind;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModEntities;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

/**
 * Flies as long as its player holds the {@link KiteItem}, like the hook of a fishing rod, so it is never saved and never lost. It tells what a windmill
 * would make up there.
 */
public class Kite extends OnString {
    public static final float SIZE = 0.8F;
    /** Blocks of string: this much more each time, up to the last one, and then from the beginning. */
    static final int STEP = 8, LONGEST = 32;
    private static final double TOO_LONG = LONGEST + 24, OUT = 0.6, UP = 0.8; // of the string
    private static final double PULL = 0.03, DRAG = 0.8, FALL = 0.04;
    private static final int TELLS = 20;
    /** In a thunderstorm lightning comes about once in so many ticks. */
    private static final int LIGHTNING = 1200, SHOCK = 8;
    /** Goes into the batteries of whoever holds the string, in J. */
    static final int CHARGE = 50_000;
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(Kite.class, EntityDataSerializers.INT);
    private int string = STEP;

    public Kite(EntityType<? extends Kite> type, Level level) {
        super(type, level);
    }

    static Kite fly(Player player, ItemStack stack) {
        Kite kite = new Kite(ModEntities.KITE.get(), player.level());
        kite.setPos(player.getEyePosition().add(0, 0.5, 0));
        kite.entityData.set(COLOUR, KiteItem.colour(stack));
        player.level().addFreshEntity(kite);
        kite.setLeashedTo(player, true);
        return kite;
    }

    /** The one that this player holds, if any. */
    @Nullable
    static Kite of(Player player) {
        return player.level().getEntitiesOfClass(Kite.class, player.getBoundingBox().inflate(TOO_LONG), kite -> kite.getLeashHolder() == player).stream().findFirst().orElse(null);
    }

    /** Returns how much string it has now. */
    int letOut() {
        this.string = this.string % LONGEST + STEP;
        return this.string;
    }

    @Override
    protected double tooLong() {
        return TOO_LONG;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COLOUR, KiteItem.RED);
    }

    public int colour() {
        return this.entityData.get(COLOUR);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            return;
        }
        if (!(getLeashHolder() instanceof Player player) || !player.isAlive() || player.level() != level() || !player.isHolding(stack -> stack.getItem() instanceof KiteItem)) {
            discard();
            return;
        }
        boolean wind = Wind.blows(level());
        Vec3 motion = getDeltaMovement().scale(DRAG), way = place(player).subtract(position());
        if (wind) {
            motion = motion.add(way.scale(PULL));
        } else { // comes down, and is dragged along
            double tight = position().distanceTo(player.position()) - this.string;
            motion = motion.add(0, -FALL, 0).add(tight > 0 ? player.position().subtract(position()).normalize().scale(tight * PULL) : Vec3.ZERO);
        }
        setDeltaMovement(motion);
        move(MoverType.SELF, motion);
        if (this.tickCount % TELLS == 0) {
            player.displayClientMessage(wind ? Component.translatable("message.rttc.kite.wind", getBlockY(), Wind.usual(getBlockY())) : Component.translatable("message.rttc.kite.no_wind"), true);
        }
        if (level().isThundering() && this.random.nextInt(LIGHTNING) == 0 && level().isRainingAt(blockPosition())) {
            strike(player);
        }
    }

    /** Where the wind would like to have it. It comes from all sides in the course of two days, and is never quite still. */
    private Vec3 place(Player player) {
        long time = level().getGameTime();
        double from = Mth.TWO_PI * (time % 48000) / 48000 + 0.12 * Math.sin(time % 6283 / 25.0), up = UP + 0.04 * Math.sin(time % 6283 / 16.0);
        return player.getEyePosition().add(this.string * OUT * Math.cos(from), this.string * up, this.string * OUT * Math.sin(from));
    }

    /** Franklin's experiment. */
    void strike(Player player) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level());
        bolt.moveTo(position());
        bolt.setVisualOnly(true); // no fire
        level().addFreshEntity(bolt);
        int left = CHARGE;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && left > 0; slot++) {
            left -= EnergyItem.charge(player.getInventory().getItem(slot), left);
        }
        player.hurt(damageSources().lightningBolt(), SHOCK);
        discard();
    }

    @Nullable
    @Override
    public Entity changeDimension(DimensionTransition transition) {
        return null; // stays with its player
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}
}
