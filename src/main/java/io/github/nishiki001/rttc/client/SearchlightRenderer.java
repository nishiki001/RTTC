package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.defence.SearchlightBlockEntity;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** The lamp on its foot, which looks north in the model, and its beam. It follows its target smoothly, or sweeps to and fro. */
final class SearchlightRenderer extends MovingPartRenderer<SearchlightBlockEntity> {
    static final ModelResourceLocation LAMP = ModelResourceLocation.standalone(RTTC.id("block/searchlight_lamp")), LIT = ModelResourceLocation.standalone(RTTC.id("block/searchlight_lamp_lit"));
    /** Of the sweep: radians a tick, how far to each side, and how far down, in degrees. */
    private static final double SWEEP = 0.012;
    private static final float ASIDE = 170, DOWN = -8;
    /** Which part of the way to where it should point is left after a tick. */
    private static final double LEFT = 0.8;
    private static final float START = 0.3F, WIDER = 0.05F, ALPHA = 0.28F, END_ALPHA = 0.04F;
    private static final int DISTANCE = 128;

    /** Where each points, in degrees as in vanilla but upwards, and when that was. */
    private static final class Aim {
        private float yaw, pitch = DOWN;
        private double time;
    }

    private final Map<SearchlightBlockEntity, Aim> aims = new WeakHashMap<>();

    SearchlightRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SearchlightBlockEntity lamp, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        double now = lamp.getLevel().getGameTime() + partialTick;
        Aim aim = this.aims.computeIfAbsent(lamp, l -> new Aim());
        float length = SearchlightBlockEntity.RANGE;
        boolean lit = lamp.isLit();
        if (lit) {
            Entity target = lamp.target();
            float yaw = (float) (ASIDE * Math.sin(now * SWEEP + (lamp.getBlockPos().hashCode() & 15))), pitch = DOWN;
            if (target != null) {
                Vec3 way = target.getPosition(partialTick).add(0, target.getBbHeight() / 2, 0).subtract(Vec3.atBottomCenterOf(lamp.getBlockPos()).add(0, SearchlightBlockEntity.HEIGHT, 0));
                yaw = (float) Math.toDegrees(Mth.atan2(-way.x, way.z));
                pitch = (float) Math.toDegrees(Mth.atan2(way.y, way.horizontalDistance()));
                length = (float) way.length() + 1;
            }
            float part = (float) (1 - Math.pow(LEFT, Mth.clamp(now - aim.time, 0, 20)));
            aim.yaw = Mth.rotLerp(part, aim.yaw, yaw);
            aim.pitch = Mth.lerp(part, aim.pitch, pitch);
        }
        aim.time = now;
        pose.pushPose();
        pose.translate(0.5, SearchlightBlockEntity.HEIGHT, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(180 - aim.yaw));
        pose.mulPose(Axis.XP.rotationDegrees(aim.pitch));
        draw(lit ? LIT : LAMP, pose, buffers, light, overlay);
        if (lit) {
            Glow.cone(buffers.getBuffer(RenderType.lightning()), pose.last().pose(), new Vector3f(0, 0, -1), length, START, START + length * WIDER, 1, 0.96F, 0.8F, ALPHA, END_ALPHA);
        }
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(SearchlightBlockEntity lamp) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(SearchlightBlockEntity lamp) {
        return lamp.isLit() ? new AABB(lamp.getBlockPos()).inflate(SearchlightBlockEntity.RANGE) : new AABB(lamp.getBlockPos());
    }
}
