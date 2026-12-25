package io.github.nishiki001.rttc.content.potion;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import javax.annotation.Nullable;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/** Brews a whole recipe by itself, a bucket at a time, by the rules of the brewing stand, and fills bottles and arrows. */
public class BrewingVatBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 1000;
    /** For each ingredient. */
    public static final int SECONDS = 5;
    /** Of water in and potion out, in mB, for one of each ingredient. */
    static final int BATCH = FluidType.BUCKET_VOLUME;
    /** That many arrows for the potion of one bottle, as many as a lingering one does. */
    static final int ARROWS = 8;
    static final int STEPS = 4, OUTPUTS = 6;
    private static final int INTERVAL = 20, CAPACITY = 4 * FluidType.BUCKET_VOLUME;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    public final SavedTank water = new SavedTank(this, CAPACITY, f -> f.is(FluidTags.WATER));
    final SavedTank potion = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.POTION));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.water), outlet = TankAccess.drainOnly(this.potion);
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);
    /** Pictures of the ingredients, in the order in which they go in. */
    final ItemStackHandler wanted = new ItemStackHandler(STEPS) {
        @Override
        protected void onContentsChanged(int slot) {
            BrewingVatBlockEntity.this.recipeKnown = false;
            BrewingVatBlockEntity.this.done = 0;
            setChanged();
        }
    };
    final InputSlot[] ingredients = new InputSlot[STEPS];
    /** Glass bottles or arrows. */
    final InputSlot vessels = new InputSlot(this, stack -> stack.is(Items.GLASS_BOTTLE) || stack.is(Items.ARROW));
    final ItemStackHandler out = new ItemStackHandler(OUTPUTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** For pipes and hoppers. */
    public final IItemHandler items;
    /** What the pictures make, or null if they make nothing. */
    @Nullable
    private PotionContents recipe;
    private boolean recipeKnown;
    private int done;

    public BrewingVatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BREWING_VAT.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
        for (int i = 0; i < STEPS; i++) {
            int step = i;
            this.ingredients[i] = new InputSlot(this, stack -> !stack.isEmpty() && ItemStack.isSameItem(this.wanted.getStackInSlot(step), stack));
        }
        this.items = new CombinedInvWrapper(this.ingredients[0], this.ingredients[1], this.ingredients[2], this.ingredients[3], this.vessels, this.out);
    }

    /** The potion only comes out at the left and right, so that it never gets into the pipe that brings the water. */
    public IFluidHandler tank(@Nullable Direction side) {
        return side != null && side.getAxis() == getBlockState().getValue(FacingElectricBlock.FACING).getClockWise().getAxis() ? this.outlet : this.inlet;
    }

    private int steps() {
        int steps = 0;
        for (int i = 0; i < STEPS; i++) {
            steps += this.wanted.getStackInSlot(i).isEmpty() ? 0 : 1;
        }
        return steps;
    }

    @Nullable
    PotionContents recipe() {
        if (!this.recipeKnown) {
            this.recipe = brew(this.level.potionBrewing());
            this.recipeKnown = true;
        }
        return this.recipe;
    }

    /** As if a bottle of water stood in a brewing stand and got one after the other. Gunpowder and dragon's breath only change the bottle, so they don't count. */
    @Nullable
    private PotionContents brew(PotionBrewing brewing) {
        ItemStack bottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        for (int i = 0; i < STEPS; i++) {
            ItemStack ingredient = this.wanted.getStackInSlot(i);
            if (!ingredient.isEmpty()) {
                if (!brewing.hasMix(bottle, ingredient)) {
                    return null;
                }
                bottle = brewing.mix(ingredient, bottle);
                if (!bottle.is(Items.POTION)) {
                    return null;
                }
            }
        }
        return steps() == 0 ? null : bottle.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), INTERVAL) == 0) {
            second((ServerLevel) this.level);
        }
    }

    void second(ServerLevel level) {
        if (this.potion.getFluidAmount() >= PotionFluid.BOTTLE && !this.vessels.stack().isEmpty()) {
            fillVessels();
        }
        Direction right = getBlockState().getValue(FacingElectricBlock.FACING).getClockWise();
        this.potion.push(level, this.tanks, right);
        this.potion.push(level, this.tanks, right.getOpposite());
        String problem = problem();
        if (problem != null) {
            if (this.done > 0 && !problem.equals("no_power") && !problem.equals("stopped")) {
                this.done = 0;
                setChanged();
            }
            return;
        }
        this.energy.use(WATTS);
        this.done++;
        setChanged();
        if (this.done < SECONDS * steps()) {
            return;
        }
        this.done = 0;
        for (InputSlot ingredient : this.ingredients) {
            if (!ingredient.stack().isEmpty()) {
                ingredient.use(1);
            }
        }
        this.water.drain(BATCH, IFluidHandler.FluidAction.EXECUTE);
        this.potion.fill(PotionFluid.of(recipe(), BATCH), IFluidHandler.FluidAction.EXECUTE);
        level.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1, 1);
    }

    private void fillVessels() {
        boolean arrows = this.vessels.stack().is(Items.ARROW);
        int count = arrows ? Math.min(ARROWS, this.vessels.stack().getCount()) : 1;
        ItemStack filled = new ItemStack(arrows ? Items.TIPPED_ARROW : Items.POTION, count);
        filled.set(DataComponents.POTION_CONTENTS, PotionFluid.contents(this.potion.getFluid()));
        if (put(filled)) {
            this.vessels.use(count);
            this.potion.drain(PotionFluid.BOTTLE, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** All of it or nothing. */
    private boolean put(ItemStack stack) {
        for (int slot = 0; slot < OUTPUTS; slot++) {
            ItemStack there = this.out.getStackInSlot(slot);
            if (there.isEmpty()) {
                this.out.setStackInSlot(slot, stack);
                return true;
            }
            if (ItemStack.isSameItemSameComponents(there, stack) && there.getCount() + stack.getCount() <= there.getMaxStackSize()) {
                this.out.setStackInSlot(slot, there.copyWithCount(there.getCount() + stack.getCount()));
                return true;
            }
        }
        return false;
    }

    private boolean hasIngredients() {
        for (int i = 0; i < STEPS; i++) {
            if (!ItemStack.isSameItem(this.wanted.getStackInSlot(i), this.ingredients[i].stack())) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    private String problem() {
        if (this.level.hasNeighborSignal(this.worldPosition)) {
            return "stopped";
        }
        if (steps() == 0) {
            return "no_recipe";
        }
        PotionContents made = recipe();
        return made == null ? "wrong_recipe" : !hasIngredients() ? "no_ingredients" : this.water.getFluidAmount() < BATCH ? "no_water"
                : this.potion.getSpace() < BATCH || !this.potion.isEmpty() && !PotionFluid.contents(this.potion.getFluid()).equals(made) ? "full" : this.energy.energy() < WATTS ? "no_power" : null;
    }

    @Override
    public Component describe() {
        String problem = problem();
        PotionContents made = recipe();
        return Component.translatable("message.rttc.brewing_vat." + (problem != null ? problem : "brewing"), made == null ? "" : PotionFluid.name(made));
    }

    /** What is inside, when the block breaks. */
    void drop() {
        for (int slot = 0; slot < this.items.getSlots(); slot++) {
            Block.popResource(this.level, this.worldPosition, this.items.getStackInSlot(slot));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("wanted", this.wanted.serializeNBT(registries));
        for (int i = 0; i < STEPS; i++) {
            tag.put("ingredient" + i, this.ingredients[i].serializeNBT(registries));
        }
        tag.put("vessels", this.vessels.serializeNBT(registries));
        tag.put("out", this.out.serializeNBT(registries));
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("potion", this.potion.writeToNBT(registries, new CompoundTag()));
        tag.putInt("done", this.done);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.wanted.deserializeNBT(registries, tag.getCompound("wanted"));
        this.recipeKnown = false;
        for (int i = 0; i < STEPS; i++) {
            this.ingredients[i].deserializeNBT(registries, tag.getCompound("ingredient" + i));
        }
        this.vessels.deserializeNBT(registries, tag.getCompound("vessels"));
        this.out.deserializeNBT(registries, tag.getCompound("out"));
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.potion.readFromNBT(registries, tag.getCompound("potion"));
        this.done = tag.getInt("done");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.water).tank(this.potion);
        for (InputSlot ingredient : this.ingredients) {
            panel.in(ingredient, 0);
        }
        panel.in(this.vessels, 0).progress(() -> this.done / (double) (SECONDS * Math.max(1, steps())));
        for (int slot = 0; slot < OUTPUTS; slot++) {
            panel.out(this.out, slot);
        }
        panel.pictures(this.wanted, Component.translatable("gui.rttc.brewing_vat.wanted"));
    }
}
