package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.Rocket;
import io.github.nishiki001.rttc.content.moon.RocketSeat;
import io.github.nishiki001.rttc.content.moon.RocketSite;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** The rocket: as much of it as has been built, and as high as it has flown. */
final class MoonRocketRenderer<T extends BlockEntity & RocketSite> extends MovingPartRenderer<T> {
    /** From the bottom up, each a block high before scaling. */
    private static final Map<Rocket, List<ModelResourceLocation>> STAGES = Arrays.stream(Rocket.values())
            .collect(Collectors.toMap(rocket -> rocket, rocket -> Stream.of("engine", "lower", "window", "hull", "nose")
                    .map(name -> ModelResourceLocation.standalone(RTTC.id("block/" + rocket.modelPrefix + name))).toList()));
    private static final int VIEW = 256;

    MoonRocketRenderer(BlockEntityRendererProvider.Context context) {}

    static Stream<ModelResourceLocation> allStages() {
        return STAGES.values().stream().flatMap(List::stream).distinct();
    }

    @Override
    public void render(T site, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Rocket rocket = site.rocket();
        List<ModelResourceLocation> models = STAGES.get(rocket);
        double height = site.height(partialTick);
        int stages = (int) (site.built() * models.size());
        if (height < 0 || stages == 0) {
            return;
        }
        if (site.phase() == RocketSite.Phase.AWAY && !(Minecraft.getInstance().player.getVehicle() instanceof RocketSeat seat && seat.control().equals(site.getBlockPos()))) {
            return; // only who flies along still sees it
        }
        Direction facing = site.facing();
        BlockPos stand = site.pad().above();
        int outside = LevelRenderer.getLightColor(site.getLevel(), stand.above((int) Math.min(height, VIEW)));
        pose.pushPose();
        pose.translate(stand.getX() - site.getBlockPos().getX(), stand.getY() - site.getBlockPos().getY() + height, stand.getZ() - site.getBlockPos().getZ());
        toFront(facing, pose);
        pose.translate(0, -0.5, 0);
        pose.scale(rocket.scale, rocket.scale, rocket.scale);
        pose.translate(0, 0.5, 0);
        for (int i = 0; i < stages; i++) {
            draw(models.get(i), pose, buffers, outside, overlay);
            pose.translate(0, 1, 0);
        }
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return VIEW;
    }

    @Override
    public boolean shouldRenderOffScreen(T site) {
        return true; // high above its block
    }

    @Override
    public AABB getRenderBoundingBox(T site) {
        int reach = site.rocket().padBack + 3;
        return new AABB(site.getBlockPos()).inflate(reach, 0, reach).expandTowards(0, 2 * VIEW, 0);
    }
}
