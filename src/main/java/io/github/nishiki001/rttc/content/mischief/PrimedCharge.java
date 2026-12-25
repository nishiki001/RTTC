package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import org.jetbrains.annotations.Nullable;

/** A lit {@link ChargeBlock}. Shears cut its fuse. */
public class PrimedCharge extends PrimedTnt {
    @Nullable
    private LivingEntity lighter; // vanilla's owner can only be set in a constructor for vanilla's own type

    public PrimedCharge(EntityType<? extends PrimedCharge> type, Level level) {
        super(type, level);
    }

    PrimedCharge(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity lighter, int fuse) {
        this(ModEntities.PRIMED_CHARGE.get(), level);
        setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        this.xo = getX();
        this.yo = getY();
        this.zo = getZ();
        setBlockState(state);
        setFuse(fuse);
        this.lighter = lighter;
    }

    @Nullable
    @Override
    public LivingEntity getOwner() {
        return this.lighter;
    }

    @Override
    public void tick() {
        super.tick();
        if (!isRemoved() && this.level() instanceof ServerLevel level && getBlockState().getBlock() instanceof ChargeBlock block) {
            block.countDown(level, this);
        }
    }

    @Override
    protected void explode() {
        if (this.level() instanceof ServerLevel level && getBlockState().getBlock() instanceof ChargeBlock block) {
            block.explode(level, this);
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack shears = player.getItemInHand(hand);
        if (!shears.canPerformAction(ItemAbilities.SHEARS_DISARM) || getBlockState().getBlock() instanceof ChargeBlock block && !block.canBeDisarmed(this)) {
            return super.interact(player, hand);
        }
        if (!this.level().isClientSide && isAlive()) {
            discard();
            spawnAtLocation(getBlockState().getBlock());
            shears.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            playSound(SoundEvents.SHEEP_SHEAR);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public void restoreFrom(Entity entity) {
        super.restoreFrom(entity);
        if (entity instanceof PrimedCharge charge) {
            this.lighter = charge.lighter;
        }
    }
}
