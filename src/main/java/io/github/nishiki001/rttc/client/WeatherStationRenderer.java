package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.weather.WeatherStationBlock;
import io.github.nishiki001.rttc.content.weather.WeatherStationBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** The cups turn in the wind, faster in bad weather. */
final class WeatherStationRenderer extends MovingPartRenderer<WeatherStationBlockEntity> {
    static final ModelResourceLocation CUPS = ModelResourceLocation.standalone(RTTC.id("block/weather_station_cups"));

    WeatherStationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WeatherStationBlockEntity station, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int degrees = 4 + station.getBlockState().getValue(WeatherStationBlock.POWER); // a tick; a whole number, so that it doesn't jump after 360
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees((station.getLevel().getGameTime() % 360 + partialTick) * degrees));
        draw(CUPS, pose, buffers, light, overlay);
        pose.popPose();
    }
}
