package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.FireEngine;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/** The body on six wheels, the cannon on its turntable, the lights, and the water. */
final class FireEngineRenderer extends EntityRenderer<FireEngine> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/fire_engine_body")), CANNON = ModelResourceLocation.standalone(RTTC.id("block/fire_engine_cannon")),
            LAMP = ModelResourceLocation.standalone(RTTC.id("block/fire_engine_lamp"));
    private static final RenderType WATER = RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS);
    private static final float SCALE = 1.3F;
    /** Before scaling: of the axles, and to the side; the lights above the windscreen; and the cannon. */
    private static final double HEIGHT = 0.3, SIDE = 0.62, LAMP_SIDE = 0.5, LAMP_HEIGHT = 1.44, LAMP_FRONT = 0.65, CANNON_HEIGHT = 1.8, CANNON_BACK = 0.346;
    private static final double[] AXLES = {-1, 0.75, 1.35};
    /** Ticks from one light to the other; and how wide the water is at the nozzle and at its end, and how much of it one sees. */
    private static final int BLINK = 5, DENSE = 0xD8, DROPS = 0x50;
    private static final float THIN = 0.06F, THICK = 0.4F, WHITE = 0.45F;

    FireEngineRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.2F;
    }

    @Override
    public void render(FireEngine engine, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        LivingEntity driver = engine.getControllingPassenger();
        float look = driver == null ? yaw : driver.getViewYRot(partialTick), tilt = driver == null ? 0 : driver.getViewXRot(partialTick);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(engine, partialTick, 10, pose);
        pose.scale(SCALE, SCALE, SCALE);
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BODY, engine.colour().getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        for (int side = -1; side <= 1; side += 2) {
            for (double at : AXLES) {
                pose.pushPose();
                pose.translate(side * SIDE, HEIGHT, at);
                if (at < 0) {
                    pose.mulPose(Axis.YP.rotationDegrees(engine.steer(partialTick)));
                }
                pose.mulPose(Axis.XP.rotation(-engine.wheels(partialTick)));
                MovingPartRenderer.draw(RoadCarRenderer.WHEEL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
            boolean on = engine.hasSiren() && engine.tickCount / BLINK % 2 == (side < 0 ? 0 : 1);
            pose.pushPose();
            pose.translate(side * LAMP_SIDE, LAMP_HEIGHT, -LAMP_FRONT);
            MovingPartRenderer.draw(LAMP, on ? 0x4080FF : 0x182C70, pose, buffers, on ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.translate(0, CANNON_HEIGHT, CANNON_BACK);
        pose.mulPose(Axis.YP.rotationDegrees(yaw - look));
        pose.mulPose(Axis.XP.rotationDegrees(-tilt));
        MovingPartRenderer.draw(CANNON, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        if (driver != null && engine.hasJet()) {
            water(engine, yaw, Vec3.directionFromRotation(tilt, look), partialTick, pose, buffers.getBuffer(WATER), light);
        }
        super.render(engine, yaw, partialTick, pose, buffers, light);
    }

    /** Along its way, as two bands that cross each other. */
    private static void water(FireEngine engine, float yaw, Vec3 way, float partialTick, PoseStack pose, VertexConsumer buffer, int light) {
        Vec3 at = engine.getPosition(partialTick), nozzle = engine.nozzle(at, yaw, way);
        List<Vec3> path = FireEngine.path(engine.level(), engine, nozzle, way, new BlockHitResult[1]);
        int shine = FastColor.ARGB32.lerp(WHITE, 0xFF000000 | BiomeColors.getAverageWaterColor(engine.level(), engine.blockPosition()), 0xFFFFFFFF);
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(IClientFluidTypeExtensions.of(Fluids.WATER).getFlowingTexture());
        Vec3 right = way.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : right.normalize();
        int most = Math.max(10, path.size());
        for (int i = 1; i < path.size(); i++) {
            Vec3 from = path.get(i - 1).subtract(at), to = path.get(i).subtract(at), up = right.cross(to.subtract(from)).normalize();
            float wide = Mth.lerp((i - 1F) / most, THIN, THICK), wider = Mth.lerp((float) i / most, THIN, THICK);
            int thick = FastColor.ARGB32.color((int) Mth.lerp((i - 1F) / most, DENSE, DROPS), shine), thin = FastColor.ARGB32.color((int) Mth.lerp((float) i / most, DENSE, DROPS), shine);
            for (Vec3 side : new Vec3[] {right, up}) {
                for (int face = -1; face <= 1; face += 2) {
                    corner(buffer, pose, from.subtract(side.scale(face * wide)), sprite.getU(0), sprite.getV(1), thick, light);
                    corner(buffer, pose, from.add(side.scale(face * wide)), sprite.getU(0.4F), sprite.getV(1), thick, light);
                    corner(buffer, pose, to.add(side.scale(face * wider)), sprite.getU(0.4F), sprite.getV(0), thin, light);
                    corner(buffer, pose, to.subtract(side.scale(face * wider)), sprite.getU(0), sprite.getV(0), thin, light);
                }
            }
        }
    }

    private static void corner(VertexConsumer buffer, PoseStack pose, Vec3 at, float u, float v, int colour, int light) {
        buffer.addVertex(pose.last(), (float) at.x, (float) at.y, (float) at.z).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(), 0, 1, 0);
    }

    @Override
    public ResourceLocation getTextureLocation(FireEngine engine) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
