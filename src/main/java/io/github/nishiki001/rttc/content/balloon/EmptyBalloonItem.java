package io.github.nishiki001.rttc.content.balloon;

import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Right-click anything that holds a light gas to fill as many as there are in the hand. */
public class EmptyBalloonItem extends Item {
    /** In mB for each. */
    static final int GAS = 100;

    public EmptyBalloonItem(Properties properties) {
        super(properties);
    }

    /** Before a machine opens its screen. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        IFluidHandler tank = level.getCapability(Capabilities.FluidHandler.BLOCK, context.getClickedPos(), context.getClickedFace());
        if (tank == null || player == null || !level.mayInteract(player, context.getClickedPos())) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return hasGas(tank) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        int filled = fill(tank, stack.getCount());
        if (filled == 0) {
            return InteractionResult.PASS;
        }
        stack.consume(filled, player);
        level.playSound(null, context.getClickedPos(), SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.BLOCKS, 1, 1.4F);
        ItemHandlerHelper.giveItemToPlayer(player, ModItems.BALLOON.toStack(filled));
        return InteractionResult.CONSUME;
    }

    /** The client may not know what is in there; then the server decides alone. */
    private static boolean hasGas(IFluidHandler tank) {
        return !tank.drain(new FluidStack(ModFluids.HELIUM.get(), GAS), IFluidHandler.FluidAction.SIMULATE).isEmpty() || !tank.drain(new FluidStack(ModFluids.DEUTERIUM.get(), GAS), IFluidHandler.FluidAction.SIMULATE).isEmpty();
    }

    /** Returns how many it was enough for. */
    static int fill(IFluidHandler tank, int most) {
        for (Fluid gas : new Fluid[] {ModFluids.HELIUM.get(), ModFluids.DEUTERIUM.get()}) {
            int count = tank.drain(new FluidStack(gas, GAS * most), IFluidHandler.FluidAction.SIMULATE).getAmount() / GAS;
            if (count > 0) {
                tank.drain(new FluidStack(gas, GAS * count), IFluidHandler.FluidAction.EXECUTE);
                return count;
            }
        }
        return 0;
    }
}
