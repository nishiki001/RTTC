package io.github.nishiki001.rttc.content.fabricator;

import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.content.electric.CopyingRecipe;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** Copies what lies in it, again and again, out of electricity: every round costs the same, so more power means more of them. Nothing that burns can be copied, so it never pays for itself. */
public class MatterFabricatorBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, TerminalOwner, Described {
    public static final int WATTS = 1_000_000;
    /** In J, for one round. */
    public static final int COPY = 4_000_000;
    /** With all its power. */
    public static final int TICKS = COPY / (WATTS / 20);
    static final int SAMPLE = 0, SLOTS = 10;
    private static final int LOOK = 100, SECOND = 20, HUM = 80, FADE = 40, STACKS = 4;

    private final RecipeManager.CachedCheck<SingleRecipeInput, CopyingRecipe> recipes = RecipeManager.createCheck(ModRecipes.COPYING.get());
    /** What it copies, then the copies. */
    public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            MatterFabricatorBlockEntity.this.changed = true;
            setChanged();
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == SAMPLE ? 1 : super.getSlotLimit(slot);
        }
    };
    private final RangedWrapper copies = new RangedWrapper(this.items, SAMPLE + 1, SLOTS);
    private final MultiblockWatch watch = new MultiblockWatch(MatterFabricatorBlock.PATTERN, this::findHatches);
    /** Whether its slots have to be looked at again. */
    private boolean changed = true;
    private boolean whole, room;
    private int terminals;
    /** What one round makes, or nothing. */
    private ItemStack result = ItemStack.EMPTY;
    /** In J, for the round that it is at, and how much of that came in the last tick. */
    private double done, rate;
    private long lastWork = Long.MIN_VALUE / 2;
    /** On the client: when it last heard of it. */
    private long heard;

    public MatterFabricatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MATTER_FABRICATOR.get(), pos, state, new EnergyStore(WATTS / 10.0, WATTS / 20.0));
    }

    private Direction facing() {
        return getBlockState().getValue(MatterFabricatorBlock.FACING);
    }

    private void findHatches() {
        this.terminals = 0;
        ServerLevel level = (ServerLevel) this.level;
        MatterFabricatorBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            } else if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
            }
        });
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = Math.floorMod(level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), (long) LOOK * HUM);
        boolean lit = getBlockState().getValue(MatterFabricatorBlock.LIT);
        if (this.changed) {
            lookInside(level);
        }
        boolean wants = !this.result.isEmpty() && this.room;
        this.energy.setOpen(wants);
        if (this.whole && time % SECOND == 0) {
            push(level);
        }
        if (!lit && (!wants || this.energy.energy() == 0)) {
            if (time % LOOK == 0) {
                this.whole = this.watch.now(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
            }
            return;
        }
        this.whole = this.watch.whileRunning(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
        if (this.whole && wants) {
            work(level);
        }
        boolean works = this.whole && wants && level.getGameTime() - this.lastWork < FADE;
        BlockPos middle = MatterFabricatorBlock.middle(this.worldPosition, facing());
        if (works != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(MatterFabricatorBlock.LIT, works));
            level.playSound(null, middle, works ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5F, 0.7F);
        } else if (works && time % SECOND == 0) {
            show();
            if (time % HUM == 0) {
                level.playSound(null, middle, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.5F, 1.4F);
            }
        }
    }

    private void lookInside(ServerLevel level) {
        this.changed = false;
        ItemStack sample = this.items.getStackInSlot(SAMPLE);
        ItemStack before = this.result;
        this.result = sample.isEmpty() ? ItemStack.EMPTY
                : this.recipes.getRecipeFor(new SingleRecipeInput(sample), level).map(r -> r.value().getResultItem(level.registryAccess()).copy()).orElse(ItemStack.EMPTY);
        this.room = ItemHandlerHelper.insertItemStacked(this.copies, this.result.copy(), true).isEmpty();
        if (!ItemStack.matches(before, this.result)) {
            show();
        }
    }

    private void work(ServerLevel level) {
        double joules = this.energy.use(Math.min(WATTS / 20.0, COPY - this.done));
        if (joules <= 0) {
            return;
        }
        this.rate = joules;
        this.lastWork = level.getGameTime();
        this.done += this.rate;
        setChanged();
        if (this.done >= COPY - 0.5) {
            this.done = 0;
            ItemHandlerHelper.insertItemStacked(this.copies, this.result.copy(), false);
            level.playSound(null, MatterFabricatorBlock.middle(this.worldPosition, facing()), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.BLOCKS, 0.7F, 1.5F);
            show();
        }
    }

    private void push(ServerLevel level) {
        MatterFabricatorBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (part.optional() && level.getBlockEntity(pos) instanceof ItemHatchBlockEntity hatch) {
                hatch.push(level, inventory -> ItemHatchBlockEntity.move(this.copies, inventory, STACKS) > 0);
            }
        });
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
        double since = getBlockState().getValue(MatterFabricatorBlock.LIT) ? Math.min(this.level.getGameTime() - this.heard + partialTick, 2 * SECOND) : 0;
        return (float) Math.clamp((this.done + since * this.rate) / COPY, 0, 1);
    }

    @Override
    public Component describe() {
        String key = "message.rttc.matter_fabricator.";
        if (sample().isEmpty()) {
            return Component.translatable(key + "empty");
        }
        if (this.result.isEmpty()) {
            return Component.translatable(key + "nothing", sample().getHoverName());
        }
        if (!this.room) {
            return Component.translatable("message.rttc.kinetic.blocked");
        }
        if (this.terminals == 0) {
            return Component.translatable(key + "no_terminal");
        }
        return getBlockState().getValue(MatterFabricatorBlock.LIT) ? Component.translatable(key + "running", Math.round(this.rate * 20 / 1000)) : Component.translatable(key + "no_power");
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
        return WATTS / 20.0;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return null;
    }

    /** Pipes only take the copies. */
    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && MatterFabricatorBlock.PATTERN.isWall(this.worldPosition, facing(), hatch) ? this.outlet : null;
    }

    private final IItemHandler outlet = new IItemHandler() {
        @Override
        public int getSlots() {
            return MatterFabricatorBlockEntity.this.copies.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return MatterFabricatorBlockEntity.this.copies.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return MatterFabricatorBlockEntity.this.copies.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return MatterFabricatorBlockEntity.this.copies.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    };

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        tag.putDouble("done", this.done);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("items")) {
            this.items.deserializeNBT(registries, tag.getCompound("items"));
            this.changed = true;
        } else { // what is sent to a client
            this.items.setStackInSlot(SAMPLE, ItemStack.parseOptional(registries, tag.getCompound("sample")));
            this.rate = tag.getDouble("rate");
            this.heard = this.level == null ? 0 : this.level.getGameTime();
        }
        this.done = tag.getDouble("done");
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
