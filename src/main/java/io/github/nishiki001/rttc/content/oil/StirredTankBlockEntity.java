package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A tank with a stirrer that makes a liquid out of water and items, as much as there was water. It is 3 by 3 blocks and 4 high, and hatches may be anywhere in
 * the bottom and top layer except the middle of the bottom. Its messages are named after its block.
 */
public abstract class StirredTankBlockEntity extends RefiningBlockEntity {
    private final int watts, amount;
    private final String messages;
    private final Supplier<? extends Fluid> makes;
    public final FluidTank water = new SavedTank(this, CAPACITY, f -> f.is(Fluids.WATER));
    public final FluidTank product;
    public final InputSlot input = new InputSlot(this, stack -> worth(stack) > 0);
    /** On the client. */
    public final Spin spin = new Spin(12);
    private final IFluidHandler tanks = new Tanks();
    private final List<BlockPos> hatches = new ArrayList<>();
    /** What is left of the last items, in mB. */
    private int left;

    /** amount is in mB a second: of water, and of what it makes. */
    protected StirredTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Supplier<? extends Fluid> product, int watts, int amount) {
        super(type, pos, state, watts);
        this.watts = watts;
        this.amount = amount;
        this.product = new SavedTank(this, CAPACITY, f -> f.is(product.get()));
        this.makes = product;
        this.messages = "message.rttc." + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath() + ".";
    }

    /** How many mB one item is enough for, or 0 if it takes no such item. */
    protected abstract int worth(ItemStack stack);

    /** After every second of work. */
    protected void made(int amount) {}

    /** What pipes can do through an item hatch. */
    protected IItemHandler items() {
        return this.input;
    }

    /** When the block is broken. */
    protected void dropItems(Level level) {
        Block.popResource(level, this.worldPosition, this.input.takeAll());
    }

    @Nullable
    @Override
    public Component problem() {
        String problem = this.water.getFluidAmount() < this.amount ? "no_water"
                : this.left + this.input.stack().getCount() * worth(this.input.stack()) < this.amount ? "no_input"
                : this.product.getSpace() < this.amount ? "full"
                : this.energy.energy() < this.watts ? "no_power" : null;
        return problem == null ? null : Component.translatable(this.messages + problem);
    }

    @Override
    protected boolean isWhole(ServerLevel level) {
        Direction facing = getBlockState().getValue(StirredTankBlock.FACING);
        MultiblockPattern pattern = ((StirredTankBlock) getBlockState().getBlock()).multiblock();
        if (pattern.status(level, this.worldPosition, facing) != MultiblockPattern.Status.FORMED) {
            return false;
        }
        findEnergyHatches(pattern, facing);
        this.hatches.clear();
        pattern.forEach(this.worldPosition, facing, (pos, part) -> {
            if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
                if (hatch instanceof FluidHatchBlockEntity) {
                    this.hatches.add(pos);
                }
            }
        });
        return true;
    }

    @Override
    protected int watts() {
        return this.watts;
    }

    /** Too little for a second of work goes in at once, or it would keep something else out of the only slot for ever. */
    @Override
    protected void prepare() {
        ItemStack stack = this.input.stack();
        if (!stack.isEmpty() && this.left < this.amount && this.left + stack.getCount() * worth(stack) < this.amount) {
            this.left += stack.getCount() * worth(stack);
            this.input.takeAll();
        }
    }

    @Override
    protected void work() {
        while (this.left < this.amount && !this.input.stack().isEmpty()) {
            this.left += worth(this.input.stack());
            this.input.use(1);
        }
        this.left -= this.amount;
        this.water.drain(this.amount, IFluidHandler.FluidAction.EXECUTE);
        this.product.fill(new FluidStack(this.makes.get(), this.amount), IFluidHandler.FluidAction.EXECUTE);
        made(this.amount);
    }

    @Override
    protected boolean hasProducts() {
        return !this.product.isEmpty();
    }

    @Override
    protected boolean push(ServerLevel level) {
        boolean taken = false;
        for (BlockPos hatch : this.hatches) {
            taken |= push(level, hatch, this.product);
        }
        return taken;
    }

    @Override
    protected int look() {
        return step(this.water) * (STEPS + 1) + step(this.product);
    }

    @Override
    public Component describe() {
        Component problem = problem();
        return problem != null ? problem : Component.translatable(this.messages + "running");
    }

    /** Any place in the bottom or top layer except the controller and the middle of the bottom. */
    private boolean isHatchSpot(BlockPos pos) {
        Direction facing = getBlockState().getValue(StirredTankBlock.FACING);
        BlockPos middle = this.worldPosition.relative(facing.getOpposite());
        int dy = pos.getY() - this.worldPosition.getY();
        if (dy != 0 && dy != 3 || Math.abs(pos.getX() - middle.getX()) > 1 || Math.abs(pos.getZ() - middle.getZ()) > 1) {
            return false;
        }
        return dy == 3 || !pos.equals(this.worldPosition) && !pos.equals(middle);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return isHatchSpot(hatch) ? this.tanks : null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return isHatchSpot(hatch) ? items() : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("input", this.input.serializeNBT(registries));
        tag.putInt("left", this.left);
    }

    @Override
    protected void saveLook(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("product", this.product.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.product.readFromNBT(registries, tag.getCompound("product"));
        if (tag.contains("input")) {
            this.input.deserializeNBT(registries, tag.getCompound("input"));
        }
        if (tag.contains("left")) {
            this.left = Math.max(0, tag.getInt("left"));
        }
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.water).tank(this.product).in(this.input, 0);
    }

    /** Water goes in, the product comes out, through every fluid hatch. */
    private final class Tanks implements IFluidHandler {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? StirredTankBlockEntity.this.water.getFluid() : StirredTankBlockEntity.this.product.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && StirredTankBlockEntity.this.water.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return StirredTankBlockEntity.this.water.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return StirredTankBlockEntity.this.product.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return StirredTankBlockEntity.this.product.drain(maxDrain, action);
        }
    }
}
