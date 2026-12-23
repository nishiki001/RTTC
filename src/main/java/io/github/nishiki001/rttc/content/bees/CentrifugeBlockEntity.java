package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CentrifugeBlockEntity extends ProcessorBlockEntity<CentrifugingRecipe> implements Panelled {
    public static final int POWER = 200;
    public static final int TICKS = 100; // 5 s
    /** Wax, honey and what only some combs have. */
    public static final int OUTPUTS = 3;

    /** How many frames for combs turn in it. */
    public static final int FRAMES = 6;
    private static final int TURN = 15; // degrees a tick

    private final Spin spin = new Spin(TURN);
    /** The combs in the frames, one in each. All that clients know. */
    private ItemStack shown = ItemStack.EMPTY;

    public CentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CENTRIFUGE.get(), pos, state, ModRecipes.CENTRIFUGING.get(), POWER, TICKS, 1, OUTPUTS, SoundEvents.HONEY_BLOCK_SLIDE);
    }

    void clientTick(BlockState state) {
        this.spin.tick(state.getValue(KineticPart.TURNING));
    }

    /** In degrees. */
    public float angle(float partialTick) {
        return this.spin.angle(partialTick);
    }

    public ItemStack shown() {
        return this.shown;
    }

    private ItemStack inFrames() {
        ItemStack combs = getItem(INPUT);
        return combs.copyWithCount(Math.min(FRAMES, combs.getCount()));
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.level != null && !this.level.isClientSide && !ItemStack.matches(this.shown, inFrames())) {
            this.shown = inFrames();
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.shown = tag.contains("shown") ? ItemStack.parseOptional(registries, tag.getCompound("shown")) : inFrames();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("shown", this.shown.saveOptional(registries));
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
