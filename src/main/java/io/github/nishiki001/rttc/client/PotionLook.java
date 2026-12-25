package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.potion.PotionFluid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** Water in the colour of the potion that it is. */
final class PotionLook implements IClientFluidTypeExtensions {
    @Override
    public ResourceLocation getStillTexture() {
        return ResourceLocation.withDefaultNamespace("block/water_still");
    }

    @Override
    public ResourceLocation getFlowingTexture() {
        return ResourceLocation.withDefaultNamespace("block/water_flow");
    }

    @Override
    public int getTintColor(FluidStack fluid) {
        return FastColor.ARGB32.opaque(PotionFluid.contents(fluid).getColor());
    }
}
