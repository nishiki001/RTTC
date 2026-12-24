package io.github.nishiki001.rttc.content.coffee;

import io.github.nishiki001.rttc.kinetic.Output;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.steam.WhistleBlockEntity;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/** Fills the cup that somebody brings at once, and those in its slot one a second, out at the front. Does nothing without cups. */
public class CoffeeMachineBlockEntity extends BlockEntity implements Panelled, Described {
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
    /** Roasted ones, or dried tea; they only go in. */
    public final InputSlot beans = new InputSlot(this, stack -> stack.is(ModItems.ROASTED_COFFEE_BEANS) || stack.is(ModItems.DRIED_TEA));

    public final InputSlot cups = new InputSlot(this, stack -> stack.is(ModItems.CUP));
    /** For hoppers and pipes. */
    public final IItemHandler items = new CombinedInvWrapper(this.beans, this.cups);
    private final Output drinks = new Output(this);

    public CoffeeMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COFFEE_MACHINE.get(), pos, state);
    }

    /** One cup of whatever is in it, if there is enough of both; or else nothing. */
    ItemStack brew() {
        if (this.beans.stack().isEmpty() || this.tank.getFluidAmount() < STEAM) {
            return ItemStack.EMPTY;
        }
        ItemStack drink = this.beans.stack().is(ModItems.DRIED_TEA) ? ModItems.TEA.toStack() : ModItems.COFFEE.toStack();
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
        if (this.level instanceof ServerLevel level && (!this.drinks.isEmpty() || !this.cups.stack().isEmpty() && !this.beans.stack().isEmpty() && this.tank.getFluidAmount() >= STEAM)) {
            level.scheduleTick(this.worldPosition, getBlockState().getBlock(), BREWS); // only one at a time
        }
    }

    /** The next cup, if the last one has found a place. */
    void work(ServerLevel level) {
        ItemStack drink = this.drinks.isEmpty() && !this.cups.stack().isEmpty() ? brew() : ItemStack.EMPTY;
        if (!drink.isEmpty()) {
            this.cups.use(1);
            level.playSound(null, this.worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.5F, 1.2F);
        }
        this.drinks.put(level, getBlockState().getValue(CoffeeMachineBlock.FACING), List.of(drink));
        setChanged();
    }

    void drop() {
        Block.popResource(this.level, this.worldPosition, this.beans.takeAll());
        Block.popResource(this.level, this.worldPosition, this.cups.takeAll());
        this.drinks.drop();
    }

    @Override
    public Component describe() {
        int beans = this.beans.stack().getCount();
        return Component.translatable(beans == 0 ? "message.rttc.coffee_machine.no_beans" : this.tank.getFluidAmount() < STEAM ? "message.rttc.coffee_machine.no_steam" : "message.rttc.coffee_machine.ready", beans);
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
}
