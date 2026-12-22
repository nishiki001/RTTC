package io.github.nishiki001.rttc.registry;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/** A fluid with all that belongs to it: a block and a bucket. How it looks is up to the client. */
public final class Liquid {
    public final DeferredHolder<FluidType, FluidType> type;
    public final DeferredHolder<Fluid, FlowingFluid> source, flowing;
    public final DeferredBlock<LiquidBlock> block;
    public final DeferredItem<BucketItem> bucket;

    /** ticks for one block of the way, and how much it thins out on it: from 1, like water, to 7. */
    Liquid(String name, int density, int viscosity, int ticks, int thinning, MapColor color) {
        this.type = ModRegistries.FLUID_TYPES.register(name, () -> new FluidType(FluidType.Properties.create().density(density).viscosity(viscosity).canExtinguish(false)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
        Supplier<BaseFlowingFluid.Properties> properties = () -> properties(ticks, thinning);
        this.source = ModRegistries.FLUIDS.register(name, () -> new BaseFlowingFluid.Source(properties.get()));
        this.flowing = ModRegistries.FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(properties.get()));
        this.block = ModRegistries.BLOCKS.register(name, () -> new LiquidBlock(this.source.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).mapColor(color)));
        this.bucket = ModRegistries.ITEMS.register(name + "_bucket", () -> new BucketItem(this.source.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    }

    private BaseFlowingFluid.Properties properties(int ticks, int thinning) {
        return new BaseFlowingFluid.Properties(this.type, this.source, this.flowing).block(this.block).bucket(this.bucket).tickRate(ticks).levelDecreasePerBlock(thinning);
    }
}
