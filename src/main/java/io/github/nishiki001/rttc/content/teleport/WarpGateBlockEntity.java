package io.github.nishiki001.rttc.content.teleport;

import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.content.road.Hitch;
import io.github.nishiki001.rttc.content.road.Trailer;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Two of them are one door. It opens while a player is near either end and one of the two has power, and whatever walks or drives into one end comes out at the
 * front of the other, turned the same way. The end where the player is keeps the other one loaded, like a portal; with nobody near, neither does anything.
 */
public class WarpGateBlockEntity extends ElectricBlockEntity implements Described, Linkable, TerminalOwner {
    /** What it takes while it is open, and how fast it charges. */
    public static final int WATTS = 500_000, CHARGE = 2_000_000;
    /** In J. It only opens with so much in one of the two, so that it doesn't close again at once. */
    public static final int CAPACITY = 40_000_000, START = 2_000_000;
    /** How often it looks for players: a closed one, and one that is open, which also pays then. */
    private static final int CLOSED = 20, OPEN = 5;
    private static final int LOOK = 100, HUM = 60;
    /** How long the other end stays open after this one has last asked it to. */
    private static final int HOLD = 3 * OPEN;
    private static final double NEAR = 16;
    /** How close to the middle of the ring somebody on foot goes over, and something fast. */
    private static final double SLOW_REACH = 0.4, FAST_REACH = 1;
    /** From the middle of the ring to whatever comes out. */
    private static final double OUT = 1.6;

    private final MultiblockWatch watch = new MultiblockWatch(WarpGateBlock.PATTERN, this::findTerminals);
    private boolean whole;
    private int terminals;
    @Nullable
    private GlobalPos target;
    /** The other end wants it open until then. */
    private long heldUntil = Long.MIN_VALUE;

    public WarpGateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WARP_GATE.get(), pos, state, new EnergyStore(CAPACITY, CHARGE / 20.0));
        this.energy.setOpen(false);
    }

    @Nullable
    @Override
    public GlobalPos target() {
        return this.target;
    }

    @Override
    public void setTarget(@Nullable GlobalPos target) {
        this.target = target;
        this.energy.setOpen(target != null);
        setChanged();
    }

    @Override
    public boolean fits(Linkable other) {
        return other instanceof WarpGateBlockEntity;
    }

    private Direction facing() {
        return getBlockState().getValue(WarpGateBlock.FACING);
    }

    public boolean isOpen() {
        return getBlockState().getValue(WarpGateBlock.LIT);
    }

    private Vec3 middle() {
        return WarpGateBlock.middle(this.worldPosition, facing());
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = Math.floorMod(level.getGameTime() + (this.worldPosition.hashCode() & 0xFF), 24000L);
        if (time % (isOpen() ? OPEN : CLOSED) == 0) {
            look(level, time);
        }
        if (isOpen()) {
            if (time % HUM == 0) {
                Vec3 middle = middle();
                level.playSound(null, middle.x, middle.y + WarpGateBlock.TO_MIDDLE, middle.z, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.4F, 1.4F);
            }
            passAll(level);
        }
    }

    private void look(ServerLevel level, long time) {
        Vec3 middle = middle();
        boolean near = this.target != null && level.hasNearbyAlivePlayer(middle.x, middle.y, middle.z, NEAR), held = isHeld();
        if (time % (near || held ? CLOSED : LOOK) == 0) {
            check(level);
        }
        if (!this.whole || this.target == null || !near && !held) {
            open(false);
            return;
        }
        if (held) { // the other end does the rest
            return;
        }
        ServerLevel there = level.getServer().getLevel(this.target.dimension());
        if (there == null) {
            open(false);
            return;
        }
        BlockPos to = this.target.pos();
        there.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(to), 3, to);
        if (!there.areEntitiesLoaded(ChunkPos.asLong(to))) {
            open(false);
            return;
        }
        if (!(there.getBlockEntity(to) instanceof WarpGateBlockEntity other) || !GlobalPos.of(level.dimension(), this.worldPosition).equals(other.target)) {
            setTarget(null); // it is gone, or belongs to another one now
            open(false);
            return;
        }
        if (time % CLOSED == 0 && !other.whole) {
            other.check(there);
        }
        boolean opens = other.whole && (pay(isOpen()) || other.pay(isOpen()));
        if (opens) {
            other.heldUntil = there.getGameTime() + HOLD;
            other.open(true);
        }
        open(opens);
    }

    private void check(ServerLevel level) {
        this.whole = this.watch.now(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
    }

    private boolean isHeld() {
        return this.level.getGameTime() < this.heldUntil;
    }

    /** For the time until the next look. */
    private boolean pay(boolean isOpen) {
        double price = WATTS / 20.0 * OPEN;
        if (this.energy.energy() < (isOpen ? price : START)) {
            return false;
        }
        this.energy.use(price);
        setChanged();
        return true;
    }

    private void open(boolean open) {
        if (isOpen() != open) {
            Vec3 middle = middle();
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(WarpGateBlock.LIT, open));
            this.level.playSound(null, middle.x, middle.y + WarpGateBlock.TO_MIDDLE, middle.z, open ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2, 0.6F);
        }
    }

    private void passAll(ServerLevel level) {
        Vec3 middle = middle(), front = Vec3.atLowerCornerOf(facing().getNormal());
        double wide = WarpGateBlock.RADIUS;
        AABB inside = new AABB(middle, middle.add(0, WarpGateBlock.HIGH, 0)).inflate(Math.abs(front.z) * wide + FAST_REACH, 0, Math.abs(front.x) * wide + FAST_REACH);
        List<Entity> entities = level.getEntitiesOfClass(Entity.class, inside, WarpGateBlockEntity::canGo);
        if (entities.isEmpty()) {
            return;
        }
        ServerLevel there = this.target == null ? null : level.getServer().getLevel(this.target.dimension());
        if (there == null || !there.areEntitiesLoaded(ChunkPos.asLong(this.target.pos())) || !(there.getBlockEntity(this.target.pos()) instanceof WarpGateBlockEntity other) || !other.isOpen()) {
            return;
        }
        for (Entity entity : entities) {
            Vec3 at = entity.position().subtract(middle);
            double depth = at.dot(front), reach = entity instanceof VehicleEntity || entity instanceof LivingEntity flying && flying.isFallFlying() ? FAST_REACH : SLOW_REACH;
            if (Math.abs(depth) <= reach && Math.abs(at.dot(front.yRot(Mth.HALF_PI))) <= wide && !pass(level, there, other, entity, at.subtract(front.scale(depth)), depth < 0)) {
                if (entity.getControllingPassenger() instanceof Player || entity instanceof Player) {
                    Player player = entity instanceof Player self ? self : (Player) entity.getControllingPassenger();
                    player.displayClientMessage(Component.translatable("message.rttc.warp_gate.blocked"), true);
                }
            }
        }
    }

    /** Trains belong on rails, and trailers go with what pulls them. */
    private static boolean canGo(Entity entity) {
        return entity.isAlive() && !entity.isSpectator() && !entity.isPassenger() && (entity instanceof LivingEntity || entity instanceof ItemEntity || entity instanceof VehicleEntity)
                && !(entity instanceof AbstractMinecart) && !(entity instanceof Trailer);
    }

    /** aside: from the middle of the ring, along it and up. fromBehind: which side it has come in from. False if there is no room for it. */
    private boolean pass(ServerLevel level, ServerLevel there, WarpGateBlockEntity other, Entity entity, Vec3 aside, boolean fromBehind) {
        Direction in = fromBehind ? facing() : facing().getOpposite();
        float turn = other.facing().toYRot() - in.toYRot();
        Vec3 out = other.middle().add(Vec3.atLowerCornerOf(other.facing().getNormal()).scale(OUT + entity.getBbWidth() / 2));
        Vec3 to = out.add(aside.yRot(-turn * Mth.DEG_TO_RAD));
        if (!hasRoom(there, entity, to)) {
            to = out;
            if (!hasRoom(there, entity, to)) {
                return false;
            }
        }
        List<Hitch.Towed> trailers = Hitch.towedBy(entity);
        flash(level, entity.position());
        Entity arrived = send(entity, level, there, to, turn);
        for (Hitch.Towed towed : trailers) { // still in the ring, right behind it
            to = to.subtract(Vec3.directionFromRotation(0, entity.getYRot() + (level == there ? 0 : turn)).scale(towed.behind()));
            send(towed.trailer(), level, there, to, turn);
        }
        flash(there, arrived == null ? to : arrived.position());
        return true;
    }

    /** For whoever comes with a {@link RecallDeviceItem}. False if something is in the way, or the ring isn't whole. */
    boolean receive(ServerLevel level, Player player) {
        check(level);
        Vec3 to = middle().add(Vec3.atLowerCornerOf(facing().getNormal()).scale(OUT));
        if (!this.whole || !hasRoom(level, player, to)) {
            return false;
        }
        flash((ServerLevel) player.level(), player.position());
        player.stopRiding();
        player.resetFallDistance();
        player.teleportTo(level, to.x, to.y, to.z, Set.of(), facing().toYRot(), player.getXRot());
        flash(level, to);
        return true;
    }

    private static boolean hasRoom(ServerLevel level, Entity entity, Vec3 to) {
        return level.noCollision(entity, entity.getBoundingBox().move(to.subtract(entity.position())).deflate(1e-3));
    }

    @Nullable
    private static Entity send(Entity entity, ServerLevel from, ServerLevel there, Vec3 to, float turn) {
        float yaw = Mth.wrapDegrees(entity.getYRot() + turn);
        Vec3 motion = entity.getDeltaMovement().yRot(-turn * Mth.DEG_TO_RAD);
        if (from != there) {
            return entity.changeDimension(new DimensionTransition(there, to, motion, yaw, entity.getXRot(), DimensionTransition.DO_NOTHING));
        }
        entity.teleportTo(there, to.x, to.y, to.z, Set.of(), yaw, entity.getXRot());
        entity.setDeltaMovement(motion);
        if (entity.getControllingPassenger() instanceof ServerPlayer driver) {
            driver.connection.send(new ClientboundMoveVehiclePacket(entity)); // the driver's game moves it, and has to know
        }
        for (Entity passenger : entity.getIndirectPassengers()) {
            if (passenger instanceof ServerPlayer player) { // looks the same way out as in
                player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot() + turn, player.getXRot(), RelativeMovement.ROTATION);
            }
        }
        return entity;
    }

    private static void flash(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y + 1, at.z, 40, 0.4, 0.7, 0.4, 0.1);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.7F, 0.6F);
    }

    private void findTerminals() {
        this.terminals = 0;
        WarpGateBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (part.optional() && this.level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            }
        });
    }

    @Nullable
    @Override
    public EnergyStore terminalStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role terminalRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int terminals() {
        return this.terminals;
    }

    @Override
    public double mostThroughTerminals() {
        return CHARGE / 20.0;
    }

    @Override
    public Component describe() {
        String key = "message.rttc.warp_gate.";
        if (this.target == null) {
            return Component.translatable(key + "not_linked");
        }
        BlockPos to = this.target.pos();
        return Component.translatable(key + (isOpen() ? "open" : this.energy.energy() < START ? "no_power" : "waits"), to.getX(), to.getY(), to.getZ());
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
