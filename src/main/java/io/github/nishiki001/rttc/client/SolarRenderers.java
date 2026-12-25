package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.solar.HeliostatBlockEntity;
import io.github.nishiki001.rttc.content.solar.SolarTowerBlock;
import io.github.nishiki001.rttc.content.solar.SolarTowerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The mirrors of a solar power station, their light and the glowing top of the tower. */
final class SolarRenderers {
    private static final int DISTANCE = 128;
    private static final int LIGHT = 0xFFF0C0;

    private SolarRenderers() {}

    static final class Heliostat extends MovingPartRenderer<HeliostatBlockEntity> {
        static final ModelResourceLocation MIRROR = ModelResourceLocation.standalone(RTTC.id("block/heliostat_mirror"));
        private static final double HEIGHT = 0.9, BEAM = 0.3;
        private static final int BEAM_ALPHA = 0x0D;

        Heliostat(BlockEntityRendererProvider.Context context) {}

        @Override
        public void render(HeliostatBlockEntity mirror, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Level level = mirror.getLevel();
            BlockPos target = mirror.target();
            pose.pushPose();
            pose.translate(0.5, HEIGHT, 0.5);
            if (target != null) {
                Vec3 way = SolarTowerBlockEntity.spot(mirror.getBlockPos(), target).subtract(Vec3.atBottomCenterOf(mirror.getBlockPos()).add(0, HEIGHT, 0));
                double angle = level.getSunAngle(partialTick), up = Math.cos(angle);
                Vec3 half = new Vec3(-Math.sin(angle), Math.max(0, up), 0).normalize().add(way.normalize()).normalize(); // so it shines there
                double shine = Mth.clamp(2 * up, 0, 1) * (1 - level.getRainLevel(partialTick));
                if (shine > 0) {
                    Glow.line(Vec3.ZERO, way, BEAM, (int) (BEAM_ALPHA * shine) << 24 | LIGHT, pose, buffers.getBuffer(RenderType.lightning()));
                }
                pose.mulPose(Axis.YP.rotation((float) Mth.atan2(half.x, half.z)));
                pose.mulPose(Axis.XP.rotation((float) Math.acos(half.y)));
            }
            draw(MIRROR, pose, buffers, light, overlay);
            pose.popPose();
        }

        @Override
        public int getViewDistance() {
            return DISTANCE;
        }

        @Override
        public AABB getRenderBoundingBox(HeliostatBlockEntity mirror) {
            AABB box = new AABB(mirror.getBlockPos()).inflate(0.5);
            return mirror.target() == null ? box : box.minmax(new AABB(mirror.target()));
        }
    }

    static final class Tower extends MovingPartRenderer<SolarTowerBlockEntity> {
        /** Of the receiver, seen from its middle; around it the glow gets wider and paler. */
        private static final float HALF = 1.5F, WIDTH = 1.51F, WIDER = 0.35F;
        private static final int HALOS = 4;

        Tower(BlockEntityRendererProvider.Context context) {}

        @Override
        public void render(SolarTowerBlockEntity tower, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            double glow = tower.mirrors() == 0 ? 0 : Math.sqrt(tower.glow()); // a few mirrors should show, too
            if (glow <= 0) {
                return;
            }
            pose.pushPose();
            toFront(facing(tower.getBlockState()), pose);
            pose.translate(0, SolarTowerBlock.RECEIVER_HEIGHT, SolarTowerBlock.TO_MIDDLE);
            VertexConsumer buffer = buffers.getBuffer(RenderType.lightning());
            Glow.column(-HALF, HALF, WIDTH, (int) (0xF0 * glow) << 24 | LIGHT, pose, buffer);
            for (int i = 1; i <= HALOS; i++) {
                Glow.column(-HALF - i * WIDER / 2, HALF + i * WIDER / 2, WIDTH + i * WIDER, (int) (0x38 * glow / i) << 24 | LIGHT, pose, buffer);
            }
            pose.popPose();
        }

        @Override
        public boolean shouldRenderOffScreen(SolarTowerBlockEntity tower) {
            return true;
        }

        @Override
        public int getViewDistance() {
            return 2 * DISTANCE;
        }

        @Override
        public AABB getRenderBoundingBox(SolarTowerBlockEntity tower) {
            return new AABB(tower.getBlockPos()).inflate(5, 0, 5).expandTowards(0, SolarTowerBlock.RECEIVER_HEIGHT + 4, 0);
        }
    }
}
