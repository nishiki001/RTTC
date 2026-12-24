package io.github.nishiki001.rttc.content.defence;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The server says whether it shines and at whom; where the beam points meanwhile is only looks, and each player's own game works that out. */
public class SearchlightBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 200, RANGE = 48;
    /** Ticks between two looks, and how long a mark stays. */
    private static final int LOOK = 10, MARK = 30;
    private static final int JOULES = WATTS * LOOK / 20;
    /** Of the lamp, above the bottom of the block. */
    public static final double HEIGHT = 10 / 16.0;
    /** From its middle to the outside of the block. */
    private static final double OUTSIDE = 0.8;
    private static final int NOBODY = -1;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    private int target = NOBODY;

    public SearchlightBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SEARCHLIGHT.get(), pos, state, new EnergyStore(WATTS * 10, WATTS / 10.0));
    }

    public boolean isLit() {
        return getBlockState().getValue(SearchlightBlock.LIT);
    }

    /** Who it shines at, if they are there. */
    @Nullable
    public Entity target() {
        return this.target == NOBODY ? null : this.level.getEntity(this.target);
    }

    private Vec3 lamp() {
        return Vec3.atBottomCenterOf(this.worldPosition).add(0, HEIGHT, 0);
    }

    /** Night, or under a roof. */
    private boolean isDark() {
        return !this.level.isDay() || !this.level.canSeeSky(this.worldPosition.above());
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), LOOK) != 0) {
            return;
        }
        boolean lit = this.energy.energy() >= JOULES && !level.hasNeighborSignal(this.worldPosition) && isDark();
        LivingEntity found = lit ? find(level) : null;
        if (lit) {
            this.energy.use(JOULES);
        }
        if (found != null) {
            found.addEffect(new MobEffectInstance(MobEffects.GLOWING, MARK, 0, false, false));
        }
        int id = found == null ? NOBODY : found.getId();
        if (lit != isLit()) {
            level.setBlock(this.worldPosition, getBlockState().setValue(SearchlightBlock.LIT, lit), Block.UPDATE_CLIENTS);
        }
        if (id != this.target) {
            this.target = id;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Nullable
    private LivingEntity find(ServerLevel level) {
        Vec3 lamp = lamp();
        for (LivingEntity monster : Targets.near(level, lamp, RANGE)) {
            Vec3 at = monster.getBoundingBox().getCenter();
            if (Targets.sees(level, lamp.add(at.subtract(lamp).normalize().scale(OUTSIDE)), at)) {
                return monster;
            }
        }
        return null;
    }

    @Override
    public Component describe() {
        String is = this.target != NOBODY ? "found" : isLit() ? "searches" : this.level.hasNeighborSignal(this.worldPosition) ? "off" : this.energy.energy() < JOULES ? "no_power" : "day";
        return Component.translatable("message.rttc.searchlight." + is);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("target", this.target);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** The target only comes from {@link #getUpdateTag}; it is never saved. */
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.target = tag.contains("target") ? tag.getInt("target") : NOBODY;
    }
}
