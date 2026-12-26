package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.kinetic.Output;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.steam.WhistleBlockEntity;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/** Fills the cup or bag that somebody brings at once, and those in its slot one a second, out at the front. It works with steam, and does nothing without cups. */
public abstract class ServingMachineBlockEntity extends BlockEntity implements Panelled, Described {
    /** In mB, for a cup: as much as a blow of the whistle. */
    public static final int STEAM = WhistleBlockEntity.BLOW;
    private static final int CUPS = 4, BREWS = 20;

    private final SavedTank tank = new SavedTank(this, CUPS * STEAM, f -> f.is(ModFluids.STEAM)) {
        @Override
        protected void onContentsChanged() {
            super.onContentsChanged();
            wake();
        }
    };
    /** For boilers and pipes. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    /** What it serves is made of these; they only go in. */
    public final InputSlot beans;
    /** What it serves it in. */
    public final InputSlot cups;
    /** For hoppers and pipes. */
    public final IItemHandler items;
    private final Output drinks = new Output(this);

    private final String name;

    /** name is where its messages are. */
    protected ServingMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, String name, Predicate<ItemStack> beans, Predicate<ItemStack> cups) {
        super(type, pos, state);
        this.name = name;
        this.beans = new InputSlot(this, beans);
        this.cups = new InputSlot(this, cups);
        this.items = new CombinedInvWrapper(this.beans, this.cups);
    }

    /** A cup full, made of one of these. */
    protected abstract ItemStack serving(ItemStack bean);

    protected abstract SoundEvent sound();

    /** Whether it could fill a cup now. */
    protected final boolean isReady() {
        return !this.beans.stack().isEmpty() && this.tank.getFluidAmount() >= STEAM;
    }

    /** Whether {@link #look} has something to do. */
    protected boolean looksWrong() {
        return false;
    }

    /** Shows how it is doing. */
    protected void look(ServerLevel level) {}

    /** One cup of whatever is in it, if there is enough of both; or else nothing. */
    ItemStack brew() {
        if (!isReady()) {
            return ItemStack.EMPTY;
        }
        ItemStack drink = serving(this.beans.stack());
        this.tank.drain(STEAM, IFluidHandler.FluidAction.EXECUTE);
        this.beans.use(1);
        return drink;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        wake();
    }

    /** Something came in or went out: is there anything to do? */
    private void wake() {
        if (this.level instanceof ServerLevel level && (!this.drinks.isEmpty() || !this.cups.stack().isEmpty() && isReady() || looksWrong())) {
            level.scheduleTick(this.worldPosition, getBlockState().getBlock(), BREWS); // only one at a time
        }
    }

    /** The next cup, if the last one has found a place. */
    void work(ServerLevel level) {
        ItemStack drink = this.drinks.isEmpty() && !this.cups.stack().isEmpty() ? brew() : ItemStack.EMPTY;
        if (!drink.isEmpty()) {
            this.cups.use(1);
            level.playSound(null, this.worldPosition, sound(), SoundSource.BLOCKS, 0.5F, 1.2F);
        }
        this.drinks.put(level, getBlockState().getValue(ServingMachineBlock.FACING), List.of(drink));
        look(level);
        wake();
    }

    void drop() {
        Block.popResource(this.level, this.worldPosition, this.beans.takeAll());
        Block.popResource(this.level, this.worldPosition, this.cups.takeAll());
        this.drinks.drop();
    }

    @Override
    public Component describe() {
        int beans = this.beans.stack().getCount();
        return Component.translatable("message.rttc." + this.name + (beans == 0 ? ".no_beans" : isReady() ? ".ready" : ".no_steam"), beans);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.tank.writeToNBT(registries, tag);
        tag.put("beans", this.beans.serializeNBT(registries));
        tag.put("cups", this.cups.serializeNBT(registries));
        this.drinks.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag);
        this.beans.deserializeNBT(registries, tag.getCompound("beans"));
        this.cups.deserializeNBT(registries, tag.getCompound("cups"));
        this.drinks.load(tag, registries);
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank).in(this.beans, 0).in(this.cups, 0);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.BRONZE;
    }
}
