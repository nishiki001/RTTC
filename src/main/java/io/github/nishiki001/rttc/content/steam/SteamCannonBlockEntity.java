package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.mischief.Explosives;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/** One stack and steam for two shots. Never ticks. */
public class SteamCannonBlockEntity extends BlockEntity {
    /** In mB: as much as an engine uses in 10 seconds. */
    public static final int SHOT = 200 * BoilerBlockEntity.MB, CAPACITY = 2 * SHOT;
    /** In blocks a tick. The air slows down the living much more. */
    private static final double SPEED = 2, SPEED_LIVING = 3.2;
    private static final double MUZZLE = 1.1; // from the middle of the block

    private final FluidTank tank = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.STEAM));
    /** For boilers and pipes. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    public final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public SteamCannonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_CANNON.get(), pos, state);
    }

    /** Returns what is wrong if it doesn't. Whoever stands on it goes first; explosives go one by one, everything else as a whole stack. */
    @Nullable
    Component fire(ServerLevel level, @Nullable Player gunner) {
        if (this.tank.getFluidAmount() < SHOT) {
            level.playSound(null, this.worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.1F, 2);
            return Component.translatable("message.rttc.steam_cannon.no_steam");
        }
        Vec3 way = SteamCannonBlock.way(getBlockState()), muzzle = Vec3.atCenterOf(this.worldPosition).add(way.scale(MUZZLE));
        List<Entity> riders = level.getEntities((Entity) null, new AABB(this.worldPosition.above()), e -> e instanceof LivingEntity && !e.isSpectator() && !e.isPassenger() && e.isAlive());
        if (!riders.isEmpty()) {
            riders.forEach(rider -> launch(rider, way.scale(SPEED_LIVING)));
        } else {
            ItemStack stack = this.items.getStackInSlot(0);
            if (stack.isEmpty()) {
                return Component.translatable("message.rttc.steam_cannon.empty");
            }
            if (!level.noCollision(AABB.ofSize(muzzle, 0.5, 0.5, 0.5))) {
                return Component.translatable("message.rttc.steam_cannon.blocked");
            }
            Entity charge = Explosives.light(level, muzzle, stack, gunner);
            if (charge != null) {
                this.items.extractItem(0, 1, false);
                charge.setDeltaMovement(way.scale(SPEED));
            } else {
                level.addFreshEntity(new ItemEntity(level, muzzle.x, muzzle.y, muzzle.z, this.items.extractItem(0, stack.getCount(), false), way.x * SPEED, way.y * SPEED, way.z * SPEED));
            }
        }
        this.tank.drain(SHOT, IFluidHandler.FluidAction.EXECUTE);
        level.playSound(null, this.worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.7F, 1.7F);
        level.sendParticles(ParticleTypes.CLOUD, muzzle.x, muzzle.y, muzzle.z, 20, 0.1, 0.1, 0.1, 0.15);
        return null;
    }

    /** Like with a wind charge, only the part of the fall below the cannon hurts a player. */
    private static void launch(Entity rider, Vec3 motion) {
        rider.setDeltaMovement(motion);
        rider.setOnGround(false);
        rider.resetFallDistance();
        rider.hurtMarked = true;
        if (rider instanceof Player player) {
            player.currentImpulseImpactPos = player.position();
            player.setIgnoreFallDamageFromCurrentImpulse(true);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.tank.writeToNBT(registries, tag);
        tag.put("items", this.items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
    }
}
