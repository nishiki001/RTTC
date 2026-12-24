package io.github.nishiki001.rttc.content.fabricator;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.content.electric.CopyingRecipe;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Copies what lies in it, again and again, out of electricity: every round costs the same, so more power means more of them. Nothing that burns can be copied, so it never pays for itself. */
public class MatterFabricatorBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 1_000_000;
    /** In J, for one round. */
    public static final int COPY = 4_000_000;
    /** With all its power. */
    public static final int TICKS = COPY / (WATTS / 20);
    static final int SAMPLE = 0, SLOTS = 10;
    private static final int HUM = 80;

    private final RecipeManager.CachedCheck<SingleRecipeInput, CopyingRecipe> recipes = RecipeManager.createCheck(ModRecipes.COPYING.get());
    /** What one round makes, or nothing. */
    private ItemStack result = ItemStack.EMPTY;
    /** On the client: when it last heard of it. */
    private long heard;

    public MatterFabricatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MATTER_FABRICATOR.get(), pos, state, MatterFabricatorBlock.PATTERN, WATTS, SAMPLE + 1, SLOTS - SAMPLE - 1);
    }

    @Override
    protected int inputLimit() {
        return 1;
    }

    @Override
    protected double round() {
        return COPY;
    }

    private BlockPos middle() {
        return MatterFabricatorBlock.middle(this.worldPosition, facing());
    }

    @Override
    protected void startedOrStopped(ServerLevel level, boolean works) {
        level.playSound(null, middle(), works ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5F, 0.7F);
    }

    @Override
    protected void whileWorking(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            show();
        }
        if (time % HUM == 0) {
            level.playSound(null, middle(), SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.5F, 1.4F);
        }
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        ItemStack sample = this.items.getStackInSlot(SAMPLE);
        ItemStack before = this.result;
        this.result = sample.isEmpty() ? ItemStack.EMPTY
                : this.recipes.getRecipeFor(new SingleRecipeInput(sample), level).map(r -> r.value().getResultItem(level.registryAccess()).copy()).orElse(ItemStack.EMPTY);
        if (!ItemStack.matches(before, this.result)) {
            show();
        }
        return !this.result.isEmpty() && ItemHandlerHelper.insertItemStacked(this.outputs, this.result.copy(), true).isEmpty();
    }

    @Override
    protected void finish(ServerLevel level) {
        ItemHandlerHelper.insertItemStacked(this.outputs, this.result.copy(), false);
        level.playSound(null, middle(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.BLOCKS, 0.7F, 1.5F);
        show();
    }

    /** To everybody near it. */
    private void show() {
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public ItemStack sample() {
        return this.items.getStackInSlot(SAMPLE);
    }

    /** On the client, how much of the next copy there is, from 0 to 1. */
    public float progress(float partialTick) {
        double since = isLit() ? Math.min(this.level.getGameTime() - this.heard + partialTick, 2 * SECOND) : 0;
        return (float) Math.clamp((this.done + since * this.rate) / COPY, 0, 1);
    }

    @Override
    public Component describe() {
        String key = "message.rttc.matter_fabricator";
        if (sample().isEmpty()) {
            return Component.translatable(key + ".empty");
        }
        if (this.result.isEmpty()) {
            return Component.translatable(key + ".nothing", sample().getHoverName());
        }
        return describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.in(this.items, SAMPLE);
        for (int slot = SAMPLE + 1; slot < SLOTS; slot++) {
            panel.out(this.items, slot);
        }
        panel.progress(() -> this.done / COPY);
    }

    /** Pipes only take the copies. */
    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return super.itemsBehind(hatch) == null ? null : this.outlet;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (!tag.contains("items")) { // what is sent to a client
            this.items.setStackInSlot(SAMPLE, ItemStack.parseOptional(registries, tag.getCompound("sample")));
            this.rate = tag.getDouble("rate");
            this.heard = this.level == null ? 0 : this.level.getGameTime();
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("sample", sample().saveOptional(registries));
        tag.putDouble("done", this.done);
        tag.putDouble("rate", this.rate);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
