package io.github.nishiki001.rttc.content.crystal;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** One crystal grows on a seed, out of Moon Rock dissolved in brine. The seed stays for the next one. */
public class CrystalVatBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 50_000;
    /** Until it is whole. Each takes one Moon Rock and a {@link #DOSE} of brine. */
    public static final int STEPS = 32;
    /** In mB. */
    public static final int CAPACITY = 8 * FluidType.BUCKET_VOLUME, DOSE = 125;
    static final int SEED = 0, ROCK = 1, OUT = 2, SLOTS = 5;
    /** In how many steps clients see the brine. */
    private static final int LEVELS = 16;
    private static final int BUBBLING = 60;

    public final SavedTank brine = new SavedTank(this, CAPACITY, fluid -> fluid.is(ModFluids.BRINE.source)) {
        @Override
        protected void onContentsChanged() {
            super.onContentsChanged();
            contentsChanged();
        }
    };
    private final IFluidHandler inlet = TankAccess.fillOnly(this.brine);
    /** What grows there now. */
    private ItemStack kind = ItemStack.EMPTY;
    private int steps;
    /** Of the step that it is at, in J. */
    private int joules = 1;
    /** What clients last heard of the brine. */
    private int shown;
    /** On the client. */
    private int color;
    private float level;
    private boolean stands;

    public CrystalVatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRYSTAL_VAT.get(), pos, state, CrystalVatBlock.PATTERN, WATTS, OUT, SLOTS - OUT);
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) {
        return slot == ROCK ? stack.is(ModItems.MOON_ROCK) : CrystalGrowth.of(stack) != null;
    }

    /** What the crystal is worth now. */
    ItemStack harvest() {
        CrystalGrowth growth = CrystalGrowth.of(this.kind);
        return growth == null ? ItemStack.EMPTY : this.kind.copyWithCount(growth.pieces(this.steps));
    }

    /** Returns whether there was room for all of it. */
    boolean cut(ServerLevel level) {
        ItemStack made = harvest();
        if (!ItemHandlerHelper.insertItemStacked(this.outputs, made.copy(), true).isEmpty()) {
            return false;
        }
        if (!made.isEmpty()) {
            ItemHandlerHelper.insertItemStacked(this.outputs, made, false);
            level.playSound(null, middle(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 2, 0.7F);
        }
        this.steps = 0;
        this.done = 0;
        contentsChanged();
        setChanged();
        show();
        return true;
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        ItemStack seed = this.items.getStackInSlot(SEED);
        if (seed.isEmpty() ? !this.kind.isEmpty() : !seed.is(this.kind.getItem())) { // somebody took it or put in another
            if (!cut(level)) {
                return false;
            }
            this.kind = seed.copyWithCount(1);
        }
        CrystalGrowth growth = CrystalGrowth.of(this.kind);
        if (growth == null || this.steps >= STEPS && !cut(level)) {
            return false;
        }
        this.joules = growth.joules();
        return hasRock() && hasBrine();
    }

    private boolean hasRock() {
        return !this.items.getStackInSlot(ROCK).isEmpty();
    }

    private boolean hasBrine() {
        return this.brine.getFluidAmount() >= DOSE;
    }

    @Override
    protected double round() {
        return this.joules;
    }

    @Override
    protected void finish(ServerLevel level) {
        this.steps++;
        this.items.extractItem(ROCK, 1, false);
        this.brine.drain(DOSE, IFluidHandler.FluidAction.EXECUTE);
        contentsChanged();
        level.playSound(null, middle(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, 0.6F + 0.6F * this.steps / STEPS);
    }

    private BlockPos middle() {
        return this.worldPosition.relative(facing().getOpposite(), CrystalVatBlock.TO_MIDDLE).above(2);
    }

    @Override
    protected void always(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            int look = isWhole() ? Mth.ceil((float) LEVELS * this.brine.getFluidAmount() / CAPACITY) + 1 : 0;
            if (look != this.shown) {
                this.shown = look;
                show();
            }
        }
    }

    @Override
    protected void startedOrStopped(ServerLevel level, boolean works) {
        show();
    }

    @Override
    protected void whileWorking(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            show();
        }
        if (time % BUBBLING == 0) {
            level.playSound(null, middle(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.5F, 0.8F);
        }
    }

    /** On the client: how large the crystal is, from 0 to 1, or -1 without one. */
    public float grown(float partialTick) {
        return this.stands && this.color != 0 ? (this.steps + progress(partialTick)) / STEPS : -1;
    }

    /** On the client. */
    public int color() {
        return this.color;
    }

    /** On the client: how high the brine stands, from 0 to 1. */
    public float level() {
        return this.stands ? this.level : 0;
    }

    @Override
    public Component describe() {
        String key = "message.rttc.crystal_vat";
        if (this.kind.isEmpty()) {
            return Component.translatable(key + ".empty");
        }
        if (this.steps < STEPS && !(hasRock() && hasBrine())) {
            return Component.translatable(key + (hasRock() ? ".no_brine" : ".no_rock"));
        }
        return describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.brine).in(this.items, SEED).in(this.items, ROCK);
        for (int slot = OUT; slot < SLOTS; slot++) {
            panel.out(this.items, slot);
        }
        panel.progress(() -> (this.steps + this.done / this.joules) / STEPS)
                .button(() -> Component.translatable("message.rttc.crystal_vat.cut", harvest().getCount()), player -> {
                    if (!harvest().isEmpty()) {
                        cut(player.serverLevel());
                    }
                });
    }

    void dropCrystal() {
        Block.popResource(this.getLevel(), this.worldPosition, harvest());
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && isWall(hatch) ? this.inlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("brine", this.brine.writeToNBT(registries, new CompoundTag()));
        tag.put("kind", this.kind.saveOptional(registries));
        tag.putInt("steps", this.steps);
        tag.putInt("joules", this.joules);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.steps = Mth.clamp(tag.getInt("steps"), 0, STEPS);
        this.joules = Math.max(1, tag.getInt("joules"));
        if (tag.contains("brine")) {
            this.brine.readFromNBT(registries, tag.getCompound("brine"));
            this.kind = ItemStack.parseOptional(registries, tag.getCompound("kind"));
        } else { // sent to a client
            this.color = tag.getInt("color");
            this.level = tag.getFloat("level");
            this.stands = tag.getBoolean("stands");
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        CrystalGrowth growth = CrystalGrowth.of(this.kind);
        tag.putInt("steps", this.steps);
        tag.putInt("joules", this.joules);
        tag.putInt("color", growth == null ? 0 : growth.color());
        tag.putFloat("level", (float) this.brine.getFluidAmount() / CAPACITY);
        tag.putBoolean("stands", isWhole());
        return tag;
    }
}
