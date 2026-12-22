package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.CableBlock;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Once a second it strikes the nearest monsters that it can see. It uses nothing while there are none. */
public class TeslaCoilBlockEntity extends BlockEntity implements ElectricBlock.Ticking {
    /** In J for each strike. */
    public static final int STRIKE = 5000;
    public static final int RANGE = 10, TARGETS = 3;
    private static final int INTERVAL = 20, DAMAGE = 10;

    final EnergyStore energy = new EnergyStore(STRIKE * TARGETS * 2, STRIKE * TARGETS / 20.0);
    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, this.energy, true);

    public TeslaCoilBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TESLA_COIL.get(), pos, state);
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) != 0) {
            return;
        }
        boolean on = !level.hasNeighborSignal(this.worldPosition)
                && TeslaCoilBlock.PATTERN.status(level, this.worldPosition, TeslaCoilBlock.FRONT) == MultiblockPattern.Status.FORMED;
        this.energy.setOpen(on);
        if (!on || this.energy.energy() < STRIKE) {
            return;
        }
        Vec3 ball = Vec3.atCenterOf(this.worldPosition.above(TeslaCoilBlock.HEIGHT));
        List<LivingEntity> monsters = level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(ball, 2 * RANGE, 2 * RANGE, 2 * RANGE),
                e -> e instanceof Enemy && e.isAlive() && !e.isInvulnerable());
        if (monsters.isEmpty()) {
            return;
        }
        monsters.sort(Comparator.comparingDouble(e -> e.distanceToSqr(ball)));
        int struck = 0;
        for (LivingEntity monster : monsters) {
            Vec3 at = monster.getBoundingBox().getCenter();
            if (struck < TARGETS && this.energy.energy() >= STRIKE && sees(level, ball, at)) {
                struck++;
                this.energy.use(STRIKE);
                monster.hurt(level.damageSources().source(CableBlock.SHOCK), DAMAGE);
                LightningPayload.send(level, ball, at);
            }
        }
        if (struck > 0) {
            setChanged();
            level.playSound(null, ball.x, ball.y, ball.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.5F, 1.7F + level.random.nextFloat() * 0.2F);
        }
    }

    /** From just outside of the ball. */
    private static boolean sees(ServerLevel level, Vec3 ball, Vec3 at) {
        Vec3 from = ball.add(at.subtract(ball).normalize().scale(0.9));
        return level.clip(new ClipContext(from, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    Component describe() {
        return this.level.hasNeighborSignal(this.worldPosition) ? Component.translatable("message.rttc.tesla_coil.off")
                : this.energy.energy() < STRIKE ? Component.translatable("message.rttc.tesla_coil.empty") : Component.translatable("message.rttc.tesla_coil.ready");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("energy", this.energy.energy());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.set(tag.getDouble("energy"));
    }
}
