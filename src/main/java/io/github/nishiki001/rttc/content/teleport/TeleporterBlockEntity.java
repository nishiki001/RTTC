package io.github.nishiki001.rttc.content.teleport;

import io.github.nishiki001.rttc.content.electric.FlashPayload;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import java.util.Set;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A player on it, or a redstone signal, starts the countdown; then everyone and everything on it goes at once, for one price. The other one needs no energy to receive.
 * After that both have to be empty for a moment, or people would go back and forth all the time.
 */
public class TeleporterBlockEntity extends ElectricBlockEntity implements Described, Linkable {
    /** In W: the longest way takes 10 s to charge. */
    public static final int WATTS = 50_000;
    /** In J: for every jump, and for each block of the way. To another dimension it is always the most. */
    public static final int LEAST = 50_000, PER_BLOCK = 50, MOST = 500_000;
    private static final int LOOK_INTERVAL = 5;
    /** So many looks until it goes. */
    private static final int COUNTDOWN = 6;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, this.energy, true);
    @Nullable
    private GlobalPos target;
    private int countdown;
    private boolean ready; // not after a jump, until nobody is on it any more

    public TeleporterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TELEPORTER.get(), pos, state, new EnergyStore(MOST, WATTS / 20.0));
        this.energy.setOpen(false);
    }

    /** Null to forget it. */
    @Override
    public void setTarget(@Nullable GlobalPos target) {
        this.target = target;
        this.energy.setOpen(target != null);
        setChanged();
    }

    @Nullable
    @Override
    public GlobalPos target() {
        return this.target;
    }

    @Override
    public boolean fits(Linkable other) {
        return other instanceof TeleporterBlockEntity;
    }

    private GlobalPos here() {
        return GlobalPos.of(this.level.dimension(), this.worldPosition);
    }

    static int cost(GlobalPos from, GlobalPos to) {
        return !from.dimension().equals(to.dimension()) ? MOST : (int) Math.min(MOST, LEAST + PER_BLOCK * Math.sqrt(from.pos().distSqr(to.pos())));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), LOOK_INTERVAL) != 0) {
            return;
        }
        boolean charged = this.target != null && this.energy.energy() >= cost(here(), this.target);
        if (getBlockState().getValue(TeleporterBlock.LIT) != charged) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(TeleporterBlock.LIT, charged));
        }
        if (this.target == null || this.ready && !charged) {
            this.countdown = 0;
            return;
        }
        List<Entity> there = level.getEntitiesOfClass(Entity.class, new AABB(this.worldPosition.above()), this::canGo);
        if (there.isEmpty()) {
            this.ready = true;
            this.countdown = 0;
        } else if (this.ready && (there.stream().anyMatch(e -> e instanceof Player) || level.hasNeighborSignal(this.worldPosition))) {
            Vec3 top = Vec3.atBottomCenterOf(this.worldPosition.above());
            level.sendParticles(ParticleTypes.PORTAL, top.x, top.y + 0.5, top.z, 30, 0.3, 0.5, 0.3, 0.5);
            level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.6F, 0.7F + 0.15F * this.countdown);
            if (++this.countdown >= COUNTDOWN) {
                this.countdown = 0;
                jump(level, there);
            }
        } else {
            this.countdown = 0;
        }
    }

    /** Not who only leans over from next to it. Minecarts belong to trains, and riders to what they ride. */
    private boolean canGo(Entity entity) {
        return entity.blockPosition().equals(this.worldPosition.above()) && entity.isAlive() && !entity.isSpectator() && !entity.isPassenger() && !entity.isVehicle() && (entity instanceof LivingEntity || entity instanceof ItemEntity);
    }

    private void jump(ServerLevel level, List<Entity> there) {
        this.ready = false;
        ServerLevel other = level.getServer().getLevel(this.target.dimension());
        BlockPos to = this.target.pos();
        // loads the place, as a portal does
        if (other == null || !(other.getBlockEntity(to) instanceof TeleporterBlockEntity receiver) || !here().equals(receiver.target)) { // or it has been replaced since
            setTarget(null);
            tell(there, "message.rttc.teleporter.gone");
            return;
        }
        if (!isClear(other, to)) {
            tell(there, "message.rttc.teleporter.blocked");
            return;
        }
        this.energy.use(cost(here(), this.target));
        setChanged();
        receiver.ready = false;
        keepLoaded(other, to);
        flash(level, this.worldPosition);
        for (Entity entity : there) {
            Vec3 offset = entity.position().subtract(Vec3.atLowerCornerOf(this.worldPosition));
            entity.teleportTo(other, to.getX() + offset.x, to.getY() + offset.y, to.getZ() + offset.z, Set.of(), entity.getYRot(), entity.getXRot());
        }
        flash(other, to);
    }

    /** For whoever comes with a {@link RecallDeviceItem}. False if something is in the way. */
    boolean receive(Player player) {
        ServerLevel level = (ServerLevel) this.level;
        if (!isClear(level, this.worldPosition)) {
            return false;
        }
        this.ready = false; // not back at once
        keepLoaded(level, this.worldPosition);
        flash((ServerLevel) player.level(), player.blockPosition().below());
        player.stopRiding();
        player.resetFallDistance();
        Vec3 top = Vec3.atBottomCenterOf(this.worldPosition.above());
        player.teleportTo(level, top.x, top.y, top.z, Set.of(), player.getYRot(), player.getXRot());
        flash(level, this.worldPosition);
        return true;
    }

    private static boolean isClear(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty() && level.getBlockState(pos.above(2)).getCollisionShape(level, pos.above(2)).isEmpty();
    }

    private static void keepLoaded(ServerLevel level, BlockPos pos) {
        level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(pos), 3, pos);
    }

    private static void tell(List<Entity> there, String message) {
        there.forEach(e -> {
            if (e instanceof Player player) {
                player.displayClientMessage(Component.translatable(message), true);
            }
        });
    }

    private static void flash(ServerLevel level, BlockPos pos) {
        Vec3 top = Vec3.atBottomCenterOf(pos.above());
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI * (0.25 + 0.5 * i);
            Vec3 corner = top.add(0.7 * Math.cos(angle), 0, 0.7 * Math.sin(angle));
            FlashPayload.send(level, corner, corner.add(0, 2.2, 0), FlashPayload.Look.LIGHTNING);
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, top.x, top.y + 1, top.z, 40, 0.3, 0.6, 0.3, 0.1);
        level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1, 0.8F);
    }

    @Override
    public Component describe() {
        if (this.target == null) {
            return Component.translatable("message.rttc.teleporter.not_linked");
        }
        BlockPos to = this.target.pos();
        return Component.translatable("message.rttc.teleporter.linked", to.getX(), to.getY(), to.getZ(), (int) this.energy.energy() / 1000, cost(here(), this.target) / 1000);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.target != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.target).ifSuccess(t -> tag.put("target", t));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.target = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("target")).result().orElse(null);
        this.energy.setOpen(this.target != null);
    }
}
