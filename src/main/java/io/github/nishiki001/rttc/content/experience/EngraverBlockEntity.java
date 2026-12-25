package io.github.nishiki001.rttc.content.experience;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/** Enchants with liquid experience, lifts enchantments off an item, one onto each book, puts those of a book onto an item, or mends what is worn. */
public class EngraverBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 2000;
    /** For one round. */
    public static final int SECONDS = 5;
    /** As the best offer of an enchanting table: level 30 for three lapis. Its price in points is what the levels 28 to 30 cost. */
    static final int LEVEL = 30, LAPIS = 3, ENGRAVE = 306;
    /** For each enchantment that is lifted off, in points. */
    static final int LIFT = 100;
    /** For each level that a book adds, in points, and at most: what the tank holds. */
    static final int BIND = 50, BIND_MOST = 800;
    static final int OUTPUTS = 6;
    /** At most in one round, in points, and what a point mends: as much as with the Mending enchantment. */
    static final int MEND = 100, WEAR = 2;

    /** With the message for when there is nothing to do, and for what it lacks beside the item. */
    enum Job {
        ENGRAVE("engraving", "nothing_to_engrave", "no_lapis"), LIFT("lifting", "nothing_to_lift", "no_books"), BIND("binding", "nothing_to_bind", "no_enchanted_book"),
        MEND("mending", "nothing_to_mend", "");

        final String running, idle, lacking;

        Job(String running, String idle, String lacking) {
            this.running = running;
            this.idle = idle;
            this.lacking = lacking;
        }

        Job next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    private static final int INTERVAL = 20, CAPACITY = 16 * FluidType.BUCKET_VOLUME;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    public final SavedTank tank = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.EXPERIENCE.source));
    public final InputSlot item = new InputSlot(this, this::fits);
    /** Lapis, or books for what comes off. */
    public final InputSlot supply = new InputSlot(this, stack -> supplies() > 0 && stack.is(supply()));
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
    public final IItemHandler items = new CombinedInvWrapper(this.item, this.supply, this.out);
    private Job job = Job.ENGRAVE;
    private int done;

    public EngraverBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENGRAVER.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    private Item supply() {
        return this.job == Job.LIFT ? Items.BOOK : this.job == Job.BIND ? Items.ENCHANTED_BOOK : Items.LAPIS_LAZULI;
    }

    /** How many of them one round takes. */
    private int supplies() {
        return switch (this.job) {
            case ENGRAVE -> LAPIS;
            case LIFT, BIND -> 1;
            case MEND -> 0;
        };
    }

    private boolean fits(ItemStack stack) {
        return switch (this.job) {
            case ENGRAVE -> stack.copyWithCount(1).isEnchantable();
            case LIFT -> next(stack) != null;
            case BIND -> stack.is(Items.ENCHANTED_BOOK) || stack.isEnchanted() || !stack.is(Items.BOOK) && stack.isEnchantable();
            case MEND -> stack.isDamaged();
        };
    }

    /** What comes off next, or null. Curses stay, and a book with a single enchantment is what one wants. */
    @Nullable
    private static Holder<Enchantment> next(ItemStack stack) {
        List<Holder<Enchantment>> all = EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet().stream().filter(enchantment -> !enchantment.is(EnchantmentTags.CURSE)).toList();
        return all.isEmpty() || stack.is(Items.ENCHANTED_BOOK) && all.size() == 1 ? null : all.getFirst();
    }

    /**
     * What the item has with those of the book, by the rules of an anvil: only what suits it and goes together, and two of the same level make the next one. Curses
     * stay in the book, and are gone with it.
     */
    private ItemEnchantments bound() {
        ItemStack stack = this.item.stack();
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(stack));
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : EnchantmentHelper.getEnchantmentsForCrafting(this.supply.stack()).entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            boolean suits = stack.is(Items.ENCHANTED_BOOK) || stack.supportsEnchantment(enchantment);
            if (suits && !enchantment.is(EnchantmentTags.CURSE) && all.keySet().stream().allMatch(other -> other.equals(enchantment) || Enchantment.areCompatible(enchantment, other))) {
                int has = all.getLevel(enchantment), adds = entry.getIntValue();
                all.upgrade(enchantment, has == adds ? Math.max(has, Math.min(has + 1, enchantment.value().getMaxLevel())) : adds);
            }
        }
        return all.toImmutable();
    }

    private static int levels(ItemEnchantments all) {
        return all.entrySet().stream().mapToInt(Object2IntMap.Entry::getIntValue).sum();
    }

    /** How many levels the book would add. */
    private int gain() {
        return levels(bound()) - levels(EnchantmentHelper.getEnchantmentsForCrafting(this.item.stack()));
    }

    /** The button. */
    void change() {
        this.job = this.job.next();
        this.done = 0;
        setChanged();
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), INTERVAL) == 0) {
            second((ServerLevel) this.level);
        }
    }

    void second(ServerLevel level) {
        String problem = problem();
        if (problem != null) {
            if (this.done > 0 && !problem.equals("no_power")) {
                this.done = 0;
                setChanged();
            }
            return;
        }
        this.energy.use(WATTS);
        this.done++;
        setChanged();
        if (this.done < SECONDS) {
            return;
        }
        this.done = 0;
        this.tank.drain(price() * Experience.POINT, IFluidHandler.FluidAction.EXECUTE);
        switch (this.job) {
            case ENGRAVE -> engrave(level);
            case LIFT -> lift();
            case BIND -> bind();
            case MEND -> mend();
        }
        level.playSound(null, this.worldPosition, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1, 0.9F + level.random.nextFloat() * 0.1F);
        level.sendParticles(ParticleTypes.ENCHANT, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 1.5, this.worldPosition.getZ() + 0.5, 30, 0.4, 0.3, 0.4, 0.3);
    }

    /** The same choice as an enchanting table makes. */
    private void engrave(ServerLevel level) {
        ItemStack one = this.item.stack().copyWithCount(1);
        List<EnchantmentInstance> chosen = new ArrayList<>(level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getTag(EnchantmentTags.IN_ENCHANTING_TABLE)
                .map(all -> EnchantmentHelper.selectEnchantment(level.random, one, LEVEL, all.stream())).orElse(List.of()));
        if (one.is(Items.BOOK) && chosen.size() > 1) {
            chosen.remove(level.random.nextInt(chosen.size()));
        }
        this.item.use(1);
        this.supply.use(LAPIS);
        put(chosen.isEmpty() ? one : one.getItem().applyEnchantments(one, chosen));
    }

    private void lift() {
        ItemStack stack = this.item.stack().copy();
        Holder<Enchantment> enchantment = next(stack);
        int strength = EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(enchantment);
        EnchantmentHelper.updateEnchantments(stack, all -> all.set(enchantment, 0));
        this.supply.use(1);
        put(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, strength)));
        if (next(stack) == null) {
            put(stack);
            stack = ItemStack.EMPTY;
        }
        this.item.setStackInSlot(0, stack);
    }

    private void bind() {
        ItemStack stack = this.item.stack().copyWithCount(1);
        EnchantmentHelper.setEnchantments(stack, bound());
        this.item.use(1);
        this.supply.use(1);
        put(stack);
    }

    private void mend() {
        ItemStack stack = this.item.stack().copy();
        stack.setDamageValue(stack.getDamageValue() - price() * WEAR);
        if (!stack.isDamaged()) {
            put(stack);
            stack = ItemStack.EMPTY;
        }
        this.item.setStackInSlot(0, stack);
    }

    private void put(ItemStack stack) {
        for (int slot = 0; slot < OUTPUTS; slot++) {
            if (this.out.getStackInSlot(slot).isEmpty()) {
                this.out.setStackInSlot(slot, stack);
                return;
            }
        }
        throw new IllegalStateException("no room"); // problem() has looked
    }

    private int price() {
        return switch (this.job) {
            case ENGRAVE -> ENGRAVE;
            case LIFT -> LIFT;
            case BIND -> Math.min(BIND_MOST, gain() * BIND);
            case MEND -> Math.min(MEND, Mth.positiveCeilDiv(this.item.stack().getDamageValue(), WEAR));
        };
    }

    @Nullable
    private String problem() {
        int free = 0;
        for (int slot = 0; slot < OUTPUTS; slot++) {
            free += this.out.getStackInSlot(slot).isEmpty() ? 1 : 0;
        }
        return this.level.hasNeighborSignal(this.worldPosition) ? "stopped" : this.item.stack().isEmpty() || !fits(this.item.stack()) ? this.job.idle
                : supplies() > 0 && (!this.supply.stack().is(supply()) || this.supply.stack().getCount() < supplies()) ? this.job.lacking
                : this.job == Job.BIND && gain() == 0 ? "does_not_go_on"
                : this.tank.getFluidAmount() < price() * Experience.POINT ? "no_experience" : free < 2 ? "full" : this.energy.energy() < WATTS ? "no_power" : null;
    }

    @Override
    public Component describe() {
        String problem = problem();
        return Component.translatable("message.rttc.engraver." + (problem != null ? problem : this.job.running), this.tank.getFluidAmount() / Experience.POINT, price());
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
        tag.put("item", this.item.serializeNBT(registries));
        tag.put("supply", this.supply.serializeNBT(registries));
        tag.put("out", this.out.serializeNBT(registries));
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("job", this.job.ordinal());
        tag.putInt("done", this.done);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.item.deserializeNBT(registries, tag.getCompound("item"));
        this.supply.deserializeNBT(registries, tag.getCompound("supply"));
        this.out.deserializeNBT(registries, tag.getCompound("out"));
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
        this.job = Job.values()[Mth.clamp(tag.getInt("job"), 0, Job.values().length - 1)];
        this.done = tag.getInt("done");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.tank).in(this.item, 0).in(this.supply, 0).progress(() -> (double) this.done / SECONDS);
        for (int slot = 0; slot < OUTPUTS; slot++) {
            panel.out(this.out, slot);
        }
        panel.button(() -> Component.translatable("gui.rttc.engraver." + this.job.next().running), player -> change());
    }
}
