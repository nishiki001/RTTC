package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.content.fluid.TankItem;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** A copper tank on wheels. Broken, it keeps what is inside, like the tank. */
public class TankCart extends RailCart {
    public static final TankMaterial MATERIAL = TankMaterial.COPPER;
    /** As many different heights can be seen. */
    private static final int STEPS = 32;
    /** Only for the renderer, so it isn't sent for every drop. */
    private static final EntityDataAccessor<CompoundTag> SHOWN = SynchedEntityData.defineId(TankCart.class, EntityDataSerializers.COMPOUND_TAG);

    public final FluidTank tank = new FluidTank(MATERIAL.buckets * FluidType.BUCKET_VOLUME) {
        @Override
        protected void onContentsChanged() {
            show();
        }
    };
    private FluidStack shown = FluidStack.EMPTY; // on the server what was sent last, on the client what came

    public TankCart(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHOWN, new CompoundTag());
    }

    private static int step(FluidStack fluid) {
        return Mth.positiveCeilDiv(fluid.getAmount() * STEPS, MATERIAL.buckets * FluidType.BUCKET_VOLUME);
    }

    private void show() {
        FluidStack fluid = this.tank.getFluid();
        if (!this.level().isClientSide && (step(fluid) != step(this.shown) || !FluidStack.isSameFluidSameComponents(fluid, this.shown))) {
            this.shown = fluid.copy();
            this.entityData.set(SHOWN, (CompoundTag) fluid.saveOptional(registryAccess()));
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(SHOWN) && this.level().isClientSide) {
            this.shown = FluidStack.parseOptional(registryAccess(), this.entityData.get(SHOWN));
        }
    }

    /** For the renderer. */
    public FluidStack shown() {
        return this.shown;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        if (result.consumesAction()) {
            return result;
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean container = FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent();
        if (!container && !stack.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            if (container) {
                FluidUtil.interactWithFluidHandler(player, hand, this.tank);
            } else {
                player.displayClientMessage(TankItem.describe(this.tank.getFluid(), MATERIAL), true);
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    protected void readItem(ItemStack stack) {
        super.readItem(stack);
        this.tank.setFluid(stack.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).copy());
        show();
    }

    @Override
    protected void writeItem(ItemStack stack) {
        super.writeItem(stack);
        if (!this.tank.isEmpty()) {
            stack.set(ModDataComponents.FLUID.get(), SimpleFluidContent.copyOf(this.tank.getFluid()));
        }
    }

    @Override
    public BlockState getDefaultDisplayBlockState() {
        return ModBlocks.TANKS.get(MATERIAL).get().defaultBlockState();
    }

    @Override
    public int getDefaultDisplayOffset() {
        return 8;
    }

    @Override
    public Type getMinecartType() {
        return Type.CHEST;
    }

    @Override
    protected Item getDropItem() {
        return ModItems.TANK_CART.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.tank.writeToNBT(registryAccess(), tag);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.tank.readFromNBT(registryAccess(), tag);
        show();
    }
}
