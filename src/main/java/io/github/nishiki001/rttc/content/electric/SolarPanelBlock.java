package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.moon.DustStorm;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModAttachments;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A little electricity for nothing, as long as the sun shines on it. Part of a {@link SolarField}, which an inverter connects to the cables. */
public class SolarPanelBlock extends Block implements Described.ByPlace {
    public static final int HEIGHT = 6;
    /** At noon, and under a full moon; without clouds. */
    public static final int WATTS = 100, MOON_WATTS = 200;
    private static final double RAIN = 0.3, NEW_MOON = 0.4;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, HEIGHT, 16);

    /** Whether it runs on moonlight. */
    public final boolean moon;

    public SolarPanelBlock(boolean moon, Properties properties) {
        super(properties);
        this.moon = moon;
    }

    /** What it makes now. */
    public double watts(Level level, BlockPos pos) {
        return this.moon ? moonlight(level, pos) * MOON_WATTS : light(level, pos) * WATTS;
    }

    /** From 0 at night to 1 at noon. It must see the sky. */
    public static double light(Level level, BlockPos pos) {
        return light(level, pos, Planet.of(level));
    }

    static double light(Level level, BlockPos pos, @Nullable Planet planet) {
        double height = sky(level, pos, 1);
        return planet != null ? height * planet.sun * DustStorm.sun(DustStorm.now(level)) : height * clouds(level);
    }

    /** From 0 by day to 1 at midnight under a full moon; less with each night until the new moon. Other planets have no such moon. */
    public static double moonlight(Level level, BlockPos pos) {
        return Planet.of(level) != null ? 0 : sky(level, pos, -1) * clouds(level) * Mth.lerp(level.getMoonBrightness(), NEW_MOON, 1);
    }

    private static double clouds(Level level) {
        return Mth.lerp(level.getRainLevel(1), 1, RAIN);
    }

    /** up: 1 for the sun, -1 for the moon, which is on the other side. */
    private static double sky(Level level, BlockPos pos, int up) {
        if (!level.dimensionType().hasSkyLight() || level.getBrightness(LightLayer.SKY, pos) < level.getMaxLightLevel()) {
            return 0;
        }
        return Mth.clamp(2 * up * Mth.cos(level.getSunAngle(1)), 0, 1); // full power for most of the time
    }

    /** For the player. */
    @Override
    public Component describe(ServerLevel level, BlockPos pos) {
        long watts = Math.round(watts(level, pos));
        SolarField field = SolarFields.at(level, pos);
        String key = field == null || !field.hasInverter() ? "no_inverter" : watts > 0 ? "running" : "dark";
        return Component.translatable("message.rttc.solar_panel." + key, watts);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel server) {
            server.getData(ModAttachments.SOLAR_FIELDS).changed(pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (level instanceof ServerLevel server) {
            server.getData(ModAttachments.SOLAR_FIELDS).changed(pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            player.displayClientMessage(describe(server, pos), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
