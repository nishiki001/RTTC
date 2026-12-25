package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.PowerPoleBlockEntity;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeEnd;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** Copper or aluminium. The longest spans are seen from further away, or one would vanish for whoever stands at its other end. */
final class PowerLineRenderer extends RopeRenderer<PowerPoleBlockEntity> {
    static final ModelResourceLocation ALUMINIUM = ModelResourceLocation.standalone(RTTC.id("block/aluminium_wire"));
    private static final int DISTANCE = 224;

    PowerLineRenderer() {
        super(WIRE);
    }

    @Override
    protected ModelResourceLocation model(RopeEnd.Rope rope) {
        return rope.item().is(ModItems.ALUMINIUM_LINE) ? ALUMINIUM : super.model(rope);
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }
}
