package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** Boils oil with steam. Each level catches one product more and takes more power, but never less of the others. What isn't caught is lost. */
public class DistillationTowerBlockEntity extends RefiningBlockEntity {
    /** In mB a second. */
    public static final int OIL = 100;
    /** For each level: a small boiler is enough for the tallest tower. */
    public static final int STEAM = 50;

    /** From the lowest level up. */
    public enum Product {
        TAR(() -> ModFluids.TAR.source.get(), 20, 2000), DIESEL(() -> ModFluids.DIESEL.source.get(), 60, 4000), GAS(ModFluids.PETROLEUM_GAS::get, 60, 8000),
        KEROSENE(() -> ModFluids.KEROSENE.source.get(), 20, 12000);

        private final Supplier<Fluid> fluid;
        /** In mB a second. */
        public final int amount;
        /** What the tower takes with this as its highest level. */
        public final int watts;

        Product(Supplier<Fluid> fluid, int amount, int watts) {
            this.fluid = fluid;
            this.amount = amount;
            this.watts = watts;
        }

        public FluidStack stack() {
            return new FluidStack(this.fluid.get(), this.amount);
        }
    }

    private static final Product[] PRODUCTS = Product.values();

    public final FluidTank oil = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.OIL.source));
    public final FluidTank steam = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.STEAM));
    /** By {@link Product}, also of levels that aren't there. */
    public final List<FluidTank> tanks = Stream.of(PRODUCTS).<FluidTank>map(p -> new SavedTank(this, CAPACITY, f -> f.is(p.fluid.get()))).toList();
    private final IFluidHandler inlet = TankAccess.fillOnly(this.oil), steamInlet = TankAccess.fillOnly(this.steam);
    private final List<IFluidHandler> outlets = this.tanks.stream().<IFluidHandler>map(TankAccess::drainOnly).toList();
    private final MultiblockSizes sizes = new MultiblockSizes(DistillationTowerBlock.SIZES);
    /** The hatches of each level, from the last look. */
    private final List<List<BlockPos>> hatches = Stream.of(PRODUCTS).<List<BlockPos>>map(p -> new ArrayList<>()).toList();
    /** Whether it goes on when something has no room. Tar is always burnt off then, because hardly anybody needs that much. */
    private boolean burnsOff;
    private boolean burning;

    public DistillationTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISTILLATION_TOWER.get(), pos, state, Product.KEROSENE.watts);
    }

    public int levels() {
        return this.sizes.current() + 1;
    }

    /** Whether there is a flame on top. */
    public boolean isBurning() {
        return this.burning;
    }

    private boolean isFull(int product) {
        return this.tanks.get(product).getSpace() < PRODUCTS[product].amount;
    }

    /** The product that stops it, or -1. */
    private int stopper() {
        int levels = levels(), full = 0, last = -1;
        for (int i = 0; i < levels; i++) {
            if (isFull(i)) {
                full++;
                last = i;
            }
        }
        boolean onlyTar = last == Product.TAR.ordinal() && levels > 1;
        return full == levels || !this.burnsOff && !onlyTar ? last : -1;
    }

    @Nullable
    @Override
    protected Component problem() {
        int stopper = stopper();
        return this.oil.getFluidAmount() < OIL ? Component.translatable("message.rttc.distillation_tower.no_oil")
                : this.steam.getFluidAmount() < STEAM * levels() ? Component.translatable("message.rttc.distillation_tower.no_steam")
                : stopper >= 0 ? Component.translatable("message.rttc.distillation_tower.full", PRODUCTS[stopper].stack().getHoverName())
                : this.energy.energy() < watts() ? Component.translatable("message.rttc.distillation_tower.no_power", watts() / 1000) : null;
    }

    @Override
    protected boolean isWhole(ServerLevel level) {
        if (this.sizes.look(level, this.worldPosition, getBlockState().getValue(DistillationTowerBlock.FACING)) != MultiblockPattern.Status.FORMED) {
            return false;
        }
        for (int i = 0; i < PRODUCTS.length; i++) {
            this.hatches.get(i).clear();
        }
        findEnergyHatches(this.sizes.pattern(), getBlockState().getValue(DistillationTowerBlock.FACING));
        this.sizes.pattern().forEach(this.worldPosition, getBlockState().getValue(DistillationTowerBlock.FACING), (pos, part) -> {
            int product = product(pos);
            if (product >= 0 && level.getBlockEntity(pos) instanceof FluidHatchBlockEntity hatch) {
                hatch.claim(level, this.worldPosition); // from up there it wouldn't find it
                this.hatches.get(product).add(pos);
            }
        });
        return true;
    }

    /** What comes out of a hatch at that height, or -1. */
    private int product(BlockPos hatch) {
        int height = hatch.getY() - this.worldPosition.getY();
        return height > 0 && height % 2 == 0 && height / 2 <= levels() ? height / 2 - 1 : -1;
    }

    @Override
    protected int watts() {
        return PRODUCTS[this.sizes.current()].watts;
    }

    @Override
    protected void work() {
        this.oil.drain(OIL, IFluidHandler.FluidAction.EXECUTE);
        this.steam.drain(STEAM * levels(), IFluidHandler.FluidAction.EXECUTE);
        this.burning = false;
        for (int i = 0; i < levels(); i++) {
            this.burning |= this.tanks.get(i).fill(PRODUCTS[i].stack(), IFluidHandler.FluidAction.EXECUTE) < PRODUCTS[i].amount;
        }
    }

    @Override
    protected boolean hasProducts() {
        return this.tanks.stream().anyMatch(t -> !t.isEmpty());
    }

    @Override
    protected boolean push(ServerLevel level) {
        boolean taken = false;
        for (int i = 0; i < levels(); i++) {
            for (BlockPos hatch : this.hatches.get(i)) {
                taken |= push(level, hatch, this.tanks.get(i));
            }
        }
        return taken;
    }

    @Override
    protected int look() {
        int look = this.sizes.current() * 2 + (this.burning ? 1 : 0);
        for (FluidTank tank : this.tanks) {
            look = look * (STEPS + 1) + step(tank);
        }
        return look;
    }

    @Override
    public Component describe() {
        Component problem = problem();
        return problem != null ? problem : Component.translatable("message.rttc.distillation_tower." + (this.burning ? "burning" : "running"), levels(), watts() / 1000);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        Direction facing = getBlockState().getValue(DistillationTowerBlock.FACING);
        BlockPos middle = this.worldPosition.relative(facing.getOpposite());
        if (Math.abs(hatch.getX() - middle.getX()) > 1 || Math.abs(hatch.getZ() - middle.getZ()) > 1) {
            return null;
        }
        if (hatch.getY() == middle.getY()) {
            boolean back = (hatch.getX() - middle.getX()) * facing.getStepX() + (hatch.getZ() - middle.getZ()) * facing.getStepZ() < 0;
            return back ? this.inlet : this.steamInlet;
        }
        int product = product(hatch);
        return product < 0 ? null : this.outlets.get(product);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("oil", this.oil.writeToNBT(registries, new CompoundTag()));
        tag.put("steam", this.steam.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("burns_off", this.burnsOff);
    }

    @Override
    protected void saveLook(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < PRODUCTS.length; i++) {
            tag.put("product" + i, this.tanks.get(i).writeToNBT(registries, new CompoundTag()));
        }
        tag.putInt("size", this.sizes.current());
        tag.putBoolean("burning", this.burning);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.oil.readFromNBT(registries, tag.getCompound("oil"));
        this.steam.readFromNBT(registries, tag.getCompound("steam"));
        for (int i = 0; i < PRODUCTS.length; i++) {
            this.tanks.get(i).readFromNBT(registries, tag.getCompound("product" + i));
        }
        this.sizes.setCurrent(tag.getInt("size"));
        this.burning = tag.getBoolean("burning");
        this.burnsOff = tag.getBoolean("burns_off");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.steam).tank(this.oil);
        this.tanks.forEach(panel::tank);
        panel.button(() -> Component.translatable("gui.rttc.panel.burn_off." + (this.burnsOff ? "on" : "off")), player -> {
            this.burnsOff = !this.burnsOff;
            setChanged();
        });
    }
}
