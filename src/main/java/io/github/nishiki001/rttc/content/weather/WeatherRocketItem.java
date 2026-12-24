package io.github.nishiki001.rttc.content.weather;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Set up on the ground or in a dispenser, it always flies straight up and changes the weather there. */
public class WeatherRocketItem extends Item implements ProjectileItem {
    private static final int COOLDOWN = 200;
    /** Whether it brings a thunderstorm or ends the rain. */
    private final boolean storm;

    public WeatherRocketItem(Properties properties, boolean storm) {
        super(properties.stacksTo(16));
        this.storm = storm;
    }

    boolean bringsStorm() {
        return this.storm;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return SkyRocket.launch(context, COOLDOWN, WeatherRocket::new);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new WeatherRocket(level, new Vec3(pos.x(), pos.y(), pos.z()), stack);
    }
}
