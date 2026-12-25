package io.github.nishiki001.rttc.content.cavegas;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRegistries;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Finds {@link GasSeamBlock gas seams} the way villagers find their beds, so that nothing has to tick or scan, and sets them off. */
public final class CaveGas {
    public static final DeferredHolder<PoiType, PoiType> SEAM =
            ModRegistries.POI_TYPES.register("gas_seam", () -> new PoiType(Set.copyOf(ModBlocks.GAS_SEAM.get().getStateDefinition().getPossibleStates()), 0, 1));

    /** In blocks: how near a flame has to be, and how far the flash hurts. */
    static final int NEAR = 4, REACH = 8;
    private static final int INTERVAL = 10, BURNS = 40;
    /** In half hearts, beside the seam; none at the end of its reach. */
    private static final float HURTS = 10;

    private CaveGas() {}

    public static void init() {}

    /** Whoever carries a torch. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level() instanceof ServerLevel level && (level.getGameTime() + player.getId()) % INTERVAL == 0 && !player.isSpectator()
                && (player.getMainHandItem().is(ModTags.HELD_FLAMES) || player.getOffhandItem().is(ModTags.HELD_FLAMES))) {
            ignite(level, player.blockPosition().below()); // seams are in the floor
        }
    }

    /** Whoever strikes a light. */
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel level && event.getItemStack().is(ModTags.FIRE_LIGHTERS)) {
            ignite(level, event.getPos());
        }
    }

    /** The nearest seam that leaks. */
    static Optional<BlockPos> find(ServerLevel level, BlockPos from, int distance) {
        return level.getPoiManager().findClosest(poi -> poi.is(SEAM.getKey()), pos -> GasSeamBlock.leaks(level, pos), from, distance, PoiManager.Occupancy.ANY);
    }

    static void ignite(ServerLevel level, BlockPos flame) {
        List<BlockPos> seams = level.getPoiManager().getInRange(poi -> poi.is(SEAM.getKey()), flame, NEAR, PoiManager.Occupancy.ANY).map(PoiRecord::getPos).toList();
        for (BlockPos seam : seams) {
            BlockState state = level.getBlockState(seam);
            if (state.is(ModBlocks.GAS_SEAM) && state.getValue(GasSeamBlock.GATHERED) && GasSeamBlock.leaks(level, seam)) {
                flash(level, seam, state);
            }
        }
    }

    /** Hurts what is near, but never breaks a block. */
    private static void flash(ServerLevel level, BlockPos seam, BlockState state) {
        level.setBlockAndUpdate(seam, state.setValue(GasSeamBlock.GATHERED, false));
        level.scheduleTick(seam, state.getBlock(), GasSeamBlock.GATHERS);
        Vec3 at = Vec3.atBottomCenterOf(seam.above());
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 6, 1.5, 0.5, 1.5, 0);
        level.sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.5, at.z, 80, 1.5, 0.6, 1.5, 0.05);
        level.playSound(null, seam, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.5F, 1.4F);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, 2 * REACH, 2 * REACH, 2 * REACH), LivingEntity::isAlive)) {
            double far = Math.sqrt(victim.distanceToSqr(at));
            if (far < REACH && victim.hurt(level.damageSources().explosion(null, null), (float) (HURTS * (1 - far / REACH)))) {
                victim.igniteForTicks(BURNS);
            }
        }
    }

    /** A flame that stays there. */
    static boolean flameNear(ServerLevel level, BlockPos pos) {
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-NEAR, -NEAR, -NEAR), pos.offset(NEAR, NEAR, NEAR))) {
            if (level.isLoaded(near) && level.getBlockState(near).is(ModTags.OPEN_FLAMES)) {
                return true;
            }
        }
        return false;
    }
}
