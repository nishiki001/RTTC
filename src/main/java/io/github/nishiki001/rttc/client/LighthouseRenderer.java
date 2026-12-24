package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.nishiki001.rttc.content.lighthouse.LighthouseBlockEntity;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Two beams that turn and fade out, and a flash for whoever they point at, which can be seen from far away. */
final class LighthouseRenderer implements BlockEntityRenderer<LighthouseBlockEntity> {
    private static final int LENGTH = 48, DISTANCE = 256;
    /** Degrees a tick: once around in 9 seconds. */
    private static final float TURN = 2;
    private static final float START = 0.2F, END = 2.6F, ALPHA = 0.45F;
    /** The flash: how sharp, and its size in blocks for each block of distance. */
    private static final int SHARP = 60;
    private static final double NEAR = 6, GLARE = 0.02;
    /** Blocks from the lamp towards the eye, so that the tower doesn't cover it. */
    private static final double BEFORE = 3;

    @Override
    public void render(LighthouseBlockEntity lamp, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!lamp.isLit()) {
            return;
        }
        int colour = lamp.getBlockState().getValue(DyedBlock.COLOUR).getTextureDiffuseColor();
        float red = FastColor.ARGB32.red(colour) / 255F, green = FastColor.ARGB32.green(colour) / 255F, blue = FastColor.ARGB32.blue(colour) / 255F;
        float angle = ((lamp.getLevel().getGameTime() % 180) + partialTick) * TURN * Mth.DEG_TO_RAD;
        Vector3f way = new Vector3f(Mth.cos(angle), 0, Mth.sin(angle));
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(Vec3.atCenterOf(lamp.getBlockPos()));
        double far = eye.length(), aimed = Math.abs(eye.x * way.x + eye.z * way.z) / Math.max(far, 1);
        float glare = far < NEAR ? 0 : (float) Math.pow(aimed, SHARP);
        if (glare > 0.02F) {
            Vec3 before = eye.scale(BEFORE / far);
            pose.pushPose();
            pose.translate(before.x, before.y, before.z);
            pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            float size = (float) (1 + far * GLARE);
            VertexConsumer flash = buffers.getBuffer(Type.FLASH);
            for (int i = 1; i <= 3; i++) {
                square(flash, pose.last().pose(), size * i / 3, red, green, blue, glare * 0.4F);
            }
            pose.popPose();
        }
        VertexConsumer buffer = buffers.getBuffer(RenderType.lightning()); // after the flash, which they would hide
        for (int end = -1; end <= 1; end += 2) {
            cone(buffer, pose.last().pose(), new Vector3f(way).mul(end), red, green, blue);
        }
        pose.popPose();
    }

    /** Four sides that get wider and vanish. Each is seen from both sides. */
    private static void cone(VertexConsumer buffer, Matrix4f at, Vector3f way, float red, float green, float blue) {
        Vector3f side = new Vector3f(-way.z, 0, way.x), up = new Vector3f(0, 1, 0), far = new Vector3f(way).mul(LENGTH);
        Vector3f[] corners = {new Vector3f(side).add(up), new Vector3f(side).sub(up), new Vector3f(side).negate().sub(up), new Vector3f(side).negate().add(up)};
        for (int i = 0; i < 4; i++) {
            for (int face = 0; face < 2; face++) {
                Vector3f a = corners[(i + face) % 4], b = corners[(i + 1 - face) % 4];
                buffer.addVertex(at, a.x * START, a.y * START, a.z * START).setColor(red, green, blue, ALPHA);
                buffer.addVertex(at, b.x * START, b.y * START, b.z * START).setColor(red, green, blue, ALPHA);
                buffer.addVertex(at, far.x + b.x * END, b.y * END, far.z + b.z * END).setColor(red, green, blue, 0);
                buffer.addVertex(at, far.x + a.x * END, a.y * END, far.z + a.z * END).setColor(red, green, blue, 0);
            }
        }
    }

    private static void square(VertexConsumer buffer, Matrix4f at, float size, float red, float green, float blue, float alpha) {
        for (int face = -1; face <= 1; face += 2) {
            buffer.addVertex(at, -size * face, -size, 0).setColor(red, green, blue, alpha);
            buffer.addVertex(at, size * face, -size, 0).setColor(red, green, blue, alpha);
            buffer.addVertex(at, size * face, size, 0).setColor(red, green, blue, alpha);
            buffer.addVertex(at, -size * face, size, 0).setColor(red, green, blue, alpha);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(LighthouseBlockEntity lamp) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(LighthouseBlockEntity lamp) {
        return new AABB(lamp.getBlockPos()).inflate(LENGTH, END, LENGTH);
    }

    private abstract static class Type extends RenderStateShard {
        /** Like lightning, but the haze in the distance doesn't swallow it: that is where one needs it. */
        static final RenderType FLASH = RenderType.create("rttc_flash", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, RenderType.TRANSIENT_BUFFER_SIZE,
                RenderType.CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

        private Type() {
            super(null, null, null);
        }
    }
}
