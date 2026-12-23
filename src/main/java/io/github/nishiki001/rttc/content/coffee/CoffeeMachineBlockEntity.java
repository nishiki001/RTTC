package io.github.nishiki001.rttc.content.coffee;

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
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Does nothing until somebody brings a cup. */
public class CoffeeMachineBlockEntity extends BlockEntity implements Panelled, Described {
    /** In mB, for a cup: as much as a blow of the whistle. */
    public static final int STEAM = WhistleBlockEntity.BLOW;
    private static final int CUPS = 4;

    private final SavedTank tank = new SavedTank(this, CUPS * STEAM, f -> f.is(ModFluids.STEAM));
    /** For boilers and pipes. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    /** Roasted ones, or dried tea; they only go in. */
    public final InputSlot beans = new InputSlot(this, stack -> stack.is(ModItems.ROASTED_COFFEE_BEANS) || stack.is(ModItems.DRIED_TEA));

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
    public Component describe() {
        int beans = this.beans.stack().getCount();
        return Component.translatable(beans == 0 ? "message.rttc.coffee_machine.no_beans" : this.tank.getFluidAmount() < STEAM ? "message.rttc.coffee_machine.no_steam" : "message.rttc.coffee_machine.ready", beans);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.tank.writeToNBT(registries, tag);
        tag.put("beans", this.beans.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag);
        this.beans.deserializeNBT(registries, tag.getCompound("beans"));
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank).in(this.beans, 0);
    }
}
