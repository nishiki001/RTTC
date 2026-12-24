package io.github.nishiki001.rttc.content.satellite;

import io.github.nishiki001.rttc.content.weather.SkyRocket;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Set up on the ground, it flies up and from then on belongs to whoever launched it. */
public class SatelliteItem extends Item {
    private static final int COOLDOWN = 40;

    public SatelliteItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return context.getPlayer() == null ? InteractionResult.PASS : SkyRocket.launch(context, COOLDOWN, SatelliteRocket::new);
    }
}
