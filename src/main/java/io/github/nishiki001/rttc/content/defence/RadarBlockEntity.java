package io.github.nishiki001.rttc.content.defence;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Looks around once a second. */
public class RadarBlockEntity extends ElectricBlockEntity implements Described {
    /** How far to the sides, and up and down: what is in a cave deep below is nobody's business. */
    public static final int RANGE = 32, HEIGHT = 8;
    public static final int WATTS = 200;
    private static final int SECOND = 20, MOST = 48, STRONGEST = 15;
    /** One dot: x, z and whether it is a monster. */
    public static final int NUMBERS = 3;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    private boolean running;
    private byte[] dots = new byte[0];
    private int signal, monsters, nearest;

    public RadarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RADAR.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), SECOND) == 0) {
            look(level);
        }
    }

    void look(ServerLevel level) {
        boolean running = this.energy.energy() >= WATTS;
        byte[] dots = new byte[0];
        this.monsters = 0;
        this.nearest = 0;
        if (running) {
            this.energy.use(WATTS);
            dots = dots(level);
        }
        if (running != this.running || !Arrays.equals(dots, this.dots)) {
            this.running = running;
            this.dots = dots;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        int signal = this.monsters == 0 ? 0 : Mth.clamp(STRONGEST - STRONGEST * this.nearest / RANGE, 1, STRONGEST);
        if (signal != this.signal) {
            this.signal = signal;
            setChanged();
            level.updateNeighborsAt(this.worldPosition, getBlockState().getBlock());
        }
    }

    /** Monsters and players, the closest first. Whoever sneaks or is invisible isn't seen. */
    private byte[] dots(ServerLevel level) {
        Vec3 here = Vec3.atCenterOf(this.worldPosition);
        List<LivingEntity> around = level.getEntitiesOfClass(LivingEntity.class, new AABB(this.worldPosition).inflate(RANGE, HEIGHT, RANGE),
                e -> (e instanceof Enemy || e instanceof Player player && !player.isSpectator()) && e.isAlive() && !e.isInvisible() && !e.isShiftKeyDown() && far(e, here) <= RANGE);
        around.sort(Comparator.comparingDouble(e -> far(e, here)));
        byte[] dots = new byte[NUMBERS * Math.min(MOST, around.size())];
        for (int i = 0; i < around.size(); i++) {
            LivingEntity entity = around.get(i);
            boolean monster = entity instanceof Enemy;
            if (monster && this.monsters++ == 0) {
                this.nearest = (int) far(entity, here);
            }
            if (i < MOST) {
                dots[NUMBERS * i] = (byte) Math.round(entity.getX() - here.x);
                dots[NUMBERS * i + 1] = (byte) Math.round(entity.getZ() - here.z);
                dots[NUMBERS * i + 2] = (byte) (monster ? 1 : 0);
            }
        }
        return dots;
    }

    private static double far(LivingEntity entity, Vec3 here) {
        return Math.hypot(entity.getX() - here.x, entity.getZ() - here.z);
    }

    int signal() {
        return this.signal;
    }

    public boolean isRunning() {
        return this.running;
    }

    /** {@link #NUMBERS} for each. */
    public byte[] dots() {
        return this.dots;
    }

    @Override
    public Component describe() {
        return !this.running ? Component.translatable("message.rttc.radar.no_power")
                : this.monsters == 0 ? Component.translatable("message.rttc.radar.nothing")
                : Component.translatable("message.rttc.radar.monsters", this.monsters, this.nearest);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("running", this.running);
        tag.putByteArray("dots", this.dots);
        return tag;
    }

    /** What it saw isn't saved, it looks again within a second. But the signal is, or the redstone beside it would never hear that it is over. */
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("signal", this.signal);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.running = tag.getBoolean("running");
        this.dots = tag.getByteArray("dots");
        this.signal = tag.getInt("signal");
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
