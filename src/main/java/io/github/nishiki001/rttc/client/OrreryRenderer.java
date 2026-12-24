package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.telescope.OrreryBlock;
import io.github.nishiki001.rttc.content.telescope.OrreryBlockEntity;
import java.util.List;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** Everything stands where the day says: the moon behind the earth when it is full, as vanilla has it every 8 days. The years are made up. */
final class OrreryRenderer extends MovingPartRenderer<OrreryBlockEntity> {
    private static final ModelResourceLocation SUN = model("sun"), EARTH_ARM = model("earth_arm"), EARTH = model("earth"), MOON = model("moon"), MARS_ARM = model("mars_arm"), MARS = model("mars"),
            BELT = model("belt");
    static final List<ModelResourceLocation> PARTS = List.of(SUN, EARTH_ARM, EARTH, MOON, MARS_ARM, MARS, BELT);
    /** In days. */
    private static final double MONTH = 8, EARTH_YEAR = 24, MARS_YEAR = 45, BELT_YEAR = 80;
    /** Days a tick with a signal. */
    private static final double FAST = 0.05;
    /** In pixels, from the middle of the block. */
    private static final float HEIGHT = 6, EARTH_AWAY = 12, MARS_AWAY = 18;

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(RTTC.id("block/orrery_" + name));
    }

    @Override
    public void render(OrreryBlockEntity orrery, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Level level = orrery.getLevel();
        double day = (double) level.getDayTime() / Level.TICKS_PER_DAY;
        if (orrery.getBlockState().getValue(OrreryBlock.POWERED)) {
            day += (level.getGameTime() + (double) partialTick) * FAST;
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.pushPose();
        pose.translate(0, HEIGHT / 16, 0);
        pose.mulPose(Axis.YP.rotationDegrees(turn(day, 2)));
        draw(SUN, pose, buffers, LightTexture.FULL_BRIGHT, overlay);
        pose.popPose();

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(turn(day, EARTH_YEAR)));
        draw(EARTH_ARM, pose, buffers, light, overlay);
        pose.translate(EARTH_AWAY / 16, HEIGHT / 16, 0);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(turn(day, MONTH)));
        draw(MOON, pose, buffers, light, overlay);
        pose.popPose();
        pose.mulPose(Axis.YP.rotationDegrees(turn(day, 1)));
        draw(EARTH, pose, buffers, light, overlay);
        pose.popPose();

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(turn(day, MARS_YEAR)));
        draw(MARS_ARM, pose, buffers, light, overlay);
        pose.translate(MARS_AWAY / 16, HEIGHT / 16, 0);
        pose.mulPose(Axis.YP.rotationDegrees(turn(day, 1)));
        draw(MARS, pose, buffers, light, overlay);
        pose.popPose();

        for (int spoke = 0; spoke < 3; spoke++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(turn(day, BELT_YEAR) + 60 * spoke));
            draw(BELT, pose, buffers, light, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    /** In degrees, after so many days of something that takes a period for one turn. */
    private static float turn(double day, double period) {
        double turns = day / period;
        return (float) (360 * (turns - Math.floor(turns)));
    }

    @Override
    public AABB getRenderBoundingBox(OrreryBlockEntity orrery) {
        return new AABB(orrery.getBlockPos()).inflate(1.2, 0, 1.2);
    }
}
