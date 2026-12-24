package io.github.nishiki001.rttc.content.cannon;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.machine.TakeOnly;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** What was shot is in here from the first moment, so nothing gets lost on the way: the pod in the sky is only drawn. */
public class SupplyPodBlockEntity extends BlockEntity implements Panelled, Described {
    /** In ticks: until it is there, and how much of that it can be seen falling. */
    public static final int FLIGHT = 120, FALL = 40;

    final ItemStackHandler items = new ItemStackHandler(SupplyCannonBlockEntity.LOAD) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    public final IItemHandler outlet = new TakeOnly(this.items, 0, SupplyCannonBlockEntity.LOAD);
    /** In ticks, until it lands. Both sides count. */
    private int left = FLIGHT;

    public SupplyPodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SUPPLY_POD.get(), pos, state);
    }

    void tick() {
        this.left = Math.max(0, this.left - 1);
        if (this.level instanceof ServerLevel level) {
            setChanged();
            if (this.left == 0) {
                land(level);
            }
        }
    }

    private void land(ServerLevel level) {
        double x = this.worldPosition.getX() + 0.5, y = this.worldPosition.getY(), z = this.worldPosition.getZ() + 0.5;
        level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(SupplyPodBlock.LANDED, true));
        level.playSound(null, this.worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 3, 0.7F);
        level.playSound(null, this.worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1, 0.5F);
        level.sendParticles(ParticleTypes.EXPLOSION, x, y + 0.5, z, 6, 1, 0.3, 1, 0);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.3, z, 40, 1.2, 0.1, 1.2, 0.03);
        level.sendParticles(ParticleTypes.LAVA, x, y + 1, z, 20, 0.5, 0.2, 0.5, 0);
    }

    /** On the client: how much of the fall it has still before it, from 1 to 0. More than 1 while it can't be seen. */
    public float height(float partialTick) {
        return (this.left - partialTick) / FALL;
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.supply_pod." + (this.left > 0 ? "coming" : "landed"), (this.left + 19) / 20);
    }

    @Override
    public void panel(Panel panel) {
        for (int slot = 0; slot < this.items.getSlots(); slot++) {
            panel.out(this.items, slot);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        tag.putInt("left", this.left);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
        this.left = tag.contains("left") ? tag.getInt("left") : FLIGHT;
    }

    /** For somebody who comes along while it falls. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("left", this.left);
        return tag;
    }
}
