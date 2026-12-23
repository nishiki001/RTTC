package io.github.nishiki001.rttc.content.experience;

import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.minecraft.core.component.DataComponentMap;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Holds liquid experience. Pipes and actuators may fill and empty it. */
public class ExperienceDrainBlockEntity extends BlockEntity implements Panelled, Described {
    /** Enough for level 40. */
    static final int CAPACITY = 64 * FluidType.BUCKET_VOLUME;
    /** In points. A bottle gives 3 to 11, so 7 on average. */
    static final int BOTTLE = 8;

    public final SavedTank tank = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.EXPERIENCE.source));

    public ExperienceDrainBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXPERIENCE_DRAIN.get(), pos, state);
    }

    private int points() {
        return this.tank.getFluidAmount() / Experience.POINT;
    }

    private void add(int points) {
        this.tank.fill(new FluidStack(ModFluids.EXPERIENCE.source, points * Experience.POINT), IFluidHandler.FluidAction.EXECUTE);
    }

    private void remove(int points) {
        this.tank.drain(points * Experience.POINT, IFluidHandler.FluidAction.EXECUTE);
    }

    /** One level, or as much as there is room for. */
    boolean take(Player player) {
        int points = Math.min(Experience.toLevelBelow(player), this.tank.getSpace() / Experience.POINT);
        int taken = points <= 0 ? 0 : -Experience.change(player, -points);
        if (taken > 0) {
            add(taken);
        }
        return taken > 0;
    }

    /** Up to the next level, or as much as there is. */
    boolean give(Player player) {
        int points = Math.min(Experience.toLevelAbove(player), points());
        int given = points <= 0 ? 0 : Experience.change(player, points);
        if (given > 0) {
            remove(given);
        }
        return given > 0;
    }

    /** All of it or nothing. Orbs that vanilla has put together count as many. */
    boolean take(ExperienceOrb orb) {
        CompoundTag tag = new CompoundTag();
        orb.addAdditionalSaveData(tag);
        long points = (long) orb.getValue() * Math.max(1, tag.getInt("Count"));
        if (points <= 0 || points > this.tank.getSpace() / Experience.POINT) {
            return false;
        }
        add((int) points);
        orb.discard();
        return true;
    }

    boolean fillBottle() {
        if (points() < BOTTLE) {
            return false;
        }
        remove(BOTTLE);
        return true;
    }

    @Override
    public Component describe() {
        return describe(points());
    }

    static Component describe(int points) {
        return Component.translatable("message.rttc.experience_drain", points, CAPACITY / Experience.POINT);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.tank.isEmpty()) { // or an emptied one wouldn't stack with a new one
            components.set(ModDataComponents.FLUID.get(), SimpleFluidContent.copyOf(this.tank.getFluid()));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        this.tank.setFluid(components.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).copy());
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("Fluid");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.tank.writeToNBT(registries, tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag);
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank).button("gui.rttc.panel.store_level", this::take).button("gui.rttc.panel.take_level", this::give);
    }
}
