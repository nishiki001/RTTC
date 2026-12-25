package io.github.nishiki001.rttc.content.trade;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/** Buys what the pictures show from the villagers around it, with what lies in it. By their rules: they run out, they sleep, and what is asked for often gets dearer. */
public class TradingPostBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 200;
    /** In blocks. */
    static final int REACH = 8;
    static final int GOODS = 4, PAYMENTS = 6, OUTPUTS = 9;
    private static final int INTERVAL = 20;
    /** Slots for the same thing, so that wheat leaves room for emeralds. */
    private static final int SAME = 2;
    private static final byte HAPPY = 14; // the entity event for green sparks

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    final ItemStackHandler wanted = new ItemStackHandler(GOODS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    final InputSlot[] payments = new InputSlot[PAYMENTS];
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
    /** What the villagers around ask for the goods. Kept while they are away. */
    private final List<ItemCost> prices = new ArrayList<>();
    private Component state = Component.empty();

    public TradingPostBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRADING_POST.get(), pos, state, new EnergyStore(WATTS * 10, WATTS / 10.0));
        for (int i = 0; i < PAYMENTS; i++) {
            InputSlot[] slot = new InputSlot[1];
            slot[0] = new InputSlot(this, stack -> isPayment(stack) && (ItemStack.isSameItem(slot[0].stack(), stack) || same(stack) < SAME));
            this.payments[i] = slot[0];
        }
        this.items = new CombinedInvWrapper(Stream.concat(Stream.of(this.payments), Stream.of(this.out)).toArray(IItemHandlerModifiable[]::new));
    }

    private boolean isPayment(ItemStack stack) {
        return this.prices.stream().anyMatch(price -> price.test(stack));
    }

    private long same(ItemStack stack) {
        return Stream.of(this.payments).filter(slot -> ItemStack.isSameItem(slot.stack(), stack)).count();
    }

    /** A picture of a plain item stands for all of its kind, one of an enchanted book only for the same book. */
    private static boolean isMeant(ItemStack picture, ItemStack goods) {
        return !picture.isEmpty() && (picture.isComponentsPatchEmpty() ? ItemStack.isSameItem(picture, goods) : ItemStack.isSameItemSameComponents(picture, goods));
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), INTERVAL) == 0) {
            second((ServerLevel) this.level);
        }
    }

    void second(ServerLevel level) {
        this.state = trade(level);
    }

    private static Component message(String key, Object... args) {
        return Component.translatable("message.rttc.trading_post." + key, args);
    }

    /** One trade, if there is one. Returns how it went. */
    private Component trade(ServerLevel level) {
        if (level.hasNeighborSignal(this.worldPosition)) {
            return message("stopped");
        }
        if (IntStream.range(0, GOODS).allMatch(slot -> this.wanted.getStackInSlot(slot).isEmpty())) {
            this.prices.clear();
            return message("no_goods");
        }
        List<AbstractVillager> villagers = level.getEntitiesOfClass(AbstractVillager.class, new AABB(this.worldPosition).inflate(REACH), v -> v.isAlive() && !v.isBaby() && !v.isSleeping());
        List<ItemCost> asked = new ArrayList<>();
        MerchantOffer missing = null, chosen = null;
        AbstractVillager seller = null;
        boolean soldOut = false, full = false;
        for (int slot = 0; slot < GOODS; slot++) {
            ItemStack picture = this.wanted.getStackInSlot(slot);
            for (AbstractVillager villager : villagers) {
                for (MerchantOffer offer : villager.getOffers()) {
                    if (!isMeant(picture, offer.getResult())) {
                        continue;
                    }
                    asked.add(offer.getItemCostA());
                    offer.getItemCostB().ifPresent(asked::add);
                    if (chosen != null) {
                        continue;
                    }
                    if (offer.isOutOfStock() || villager.isTrading()) {
                        soldOut = true;
                    } else if (!pay(offer, true)) {
                        missing = missing == null ? offer : missing;
                    } else if (!put(offer.getResult(), true)) {
                        full = true;
                    } else {
                        chosen = offer;
                        seller = villager;
                    }
                }
            }
        }
        if (!asked.isEmpty()) {
            this.prices.clear();
            this.prices.addAll(asked);
        }
        if (chosen == null) {
            return full ? message("full") : missing != null ? message("no_payment", price(missing), missing.getResult().getHoverName()) : soldOut ? message("sold_out") : message("nobody", REACH);
        }
        if (this.energy.energy() < WATTS) {
            return message("no_power");
        }
        this.energy.use(WATTS);
        ItemStack goods = chosen.assemble();
        pay(chosen, false);
        put(goods, false);
        seller.setTradingPlayer(FakePlayerFactory.getMinecraft(level)); // whoever listens to trades expects somebody
        seller.notifyTrade(chosen);
        seller.setTradingPlayer(null);
        level.broadcastEntityEvent(seller, HAPPY);
        level.playSound(null, this.worldPosition, SoundEvents.VILLAGER_TRADE, SoundSource.BLOCKS, 0.5F, 1);
        setChanged();
        return message("trading", goods.getHoverName());
    }

    private static Component price(MerchantOffer offer) {
        MutableComponent price = Component.empty().append(offer.getCostA().getCount() + " ").append(offer.getCostA().getHoverName());
        return offer.getCostB().isEmpty() ? price : price.append(" + " + offer.getCostB().getCount() + " ").append(offer.getCostB().getHoverName());
    }

    /** Takes what this costs out of the slots, or only looks whether it is there. */
    private boolean pay(MerchantOffer offer, boolean simulate) {
        int[] left = Stream.of(this.payments).mapToInt(slot -> slot.stack().getCount()).toArray();
        if (!take(left, offer.getItemCostA(), offer.getCostA().getCount()) || offer.getItemCostB().isPresent() && !take(left, offer.getItemCostB().get(), offer.getCostB().getCount())) {
            return false;
        }
        for (int i = 0; i < PAYMENTS && !simulate; i++) {
            if (left[i] < this.payments[i].stack().getCount()) {
                this.payments[i].use(this.payments[i].stack().getCount() - left[i]);
            }
        }
        return true;
    }

    private boolean take(int[] left, ItemCost cost, int count) {
        for (int i = 0; i < PAYMENTS && count > 0; i++) {
            if (left[i] > 0 && cost.test(this.payments[i].stack())) {
                int taken = Math.min(count, left[i]);
                left[i] -= taken;
                count -= taken;
            }
        }
        return count <= 0;
    }

    /** All of it or nothing. */
    private boolean put(ItemStack stack, boolean simulate) {
        for (int slot = 0; slot < OUTPUTS; slot++) {
            ItemStack there = this.out.getStackInSlot(slot);
            if (there.isEmpty() || ItemStack.isSameItemSameComponents(there, stack) && there.getCount() + stack.getCount() <= there.getMaxStackSize()) {
                if (!simulate) {
                    this.out.setStackInSlot(slot, stack.copyWithCount(there.getCount() + stack.getCount()));
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public Component describe() {
        return this.state;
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
        for (int i = 0; i < PAYMENTS; i++) {
            tag.put("payment" + i, this.payments[i].serializeNBT(registries));
        }
        tag.put("out", this.out.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.wanted.deserializeNBT(registries, tag.getCompound("wanted"));
        for (int i = 0; i < PAYMENTS; i++) {
            this.payments[i].deserializeNBT(registries, tag.getCompound("payment" + i));
        }
        this.out.deserializeNBT(registries, tag.getCompound("out"));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        for (InputSlot payment : this.payments) {
            panel.in(payment, 0);
        }
        for (int slot = 0; slot < OUTPUTS; slot++) {
            panel.out(this.out, slot);
        }
        panel.pictures(this.wanted, Component.translatable("gui.rttc.trading_post.wanted"));
    }
}
