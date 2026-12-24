package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.fountain.FountainJetBlockEntity;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/** A column of water that falls back all around in arcs, lit from below. Drawn after the water of the pool, which would otherwise be missing behind it. */
final class FountainJetRenderer implements BlockEntityRenderer<FountainJetBlockEntity> {
    /** It doesn't cover what is behind it. */
    private static final RenderType LOOK = RenderType.entityTranslucentEmissive(InventoryMenu.BLOCK_ATLAS);
    private static final int ARCS = 14, STEPS = 7, DISTANCE = 128;
    /** Where the water leaves the nozzle, and where it comes down as drops. */
    private static final int DENSE = 0xE0, DROPS = 0x48;
    private static final float NOZZLE = 9 / 16F, SURFACE = 14 / 16F, THIN = 0.07F, THICK = 0.13F, STRAND = 0.03F;
    /** How much of the light is white. */
    private static final float WHITE = 0.45F;

    /** Those in sight in this frame. */
    private static final Set<FountainJetBlockEntity> SEEN = new HashSet<>();

    @Override
    public void render(FountainJetBlockEntity jet, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        SEEN.add(jet);
    }

    static void afterWater(RenderLevelStageEvent event) {
        if (SEEN.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        SEEN.stream().sorted(Comparator.comparingDouble(jet -> -jet.getBlockPos().distToCenterSqr(camera))).forEach(jet -> {
            pose.pushPose();
            pose.translate(jet.getBlockPos().getX() - camera.x, jet.getBlockPos().getY() - camera.y, jet.getBlockPos().getZ() - camera.z);
            draw(jet, event.getPartialTick().getGameTimeDeltaPartialTick(false), pose, buffers.getBuffer(LOOK));
            pose.popPose();
        });
        buffers.endBatch(LOOK);
        SEEN.clear();
    }

    private static void draw(FountainJetBlockEntity jet, float partialTick, PoseStack pose, VertexConsumer buffer) {
        float height = jet.height(partialTick);
        if (height < 0.05F) {
            return;
        }
        DyeColor dye = jet.getBlockState().getValue(DyedBlock.COLOUR);
        int plain = dye == DyeColor.WHITE ? 0xFF000000 | BiomeColors.getAverageWaterColor(jet.getLevel(), jet.getBlockPos()) : dye.getTextureDiffuseColor();
        int shine = FastColor.ARGB32.lerp(WHITE, plain, 0xFFFFFFFF), colour = FastColor.ARGB32.color(DENSE, shine);
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(IClientFluidTypeExtensions.of(Fluids.WATER).getFlowingTexture());
        float top = NOZZLE + height, away = FountainJetBlockEntity.width(height);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        for (float y = NOZZLE; y < top; y++) {
            float next = Math.min(top, y + 1), wide = Mth.lerp((y - NOZZLE) / height, THIN, THICK), wider = Mth.lerp((next - NOZZLE) / height, THIN, THICK);
            for (int side = 0; side < 2; side++) { // the texture runs down, so it stands on its head
                float x = side, z = 1 - side;
                corner(buffer, pose, -x * wide, y, -z * wide, sprite.getU(0), sprite.getV(0), colour);
                corner(buffer, pose, x * wide, y, z * wide, sprite.getU(0.3F), sprite.getV(0), colour);
                corner(buffer, pose, x * wider, next, z * wider, sprite.getU(0.3F), sprite.getV((next - y) / 2), colour);
                corner(buffer, pose, -x * wider, next, -z * wider, sprite.getU(0), sprite.getV((next - y) / 2), colour);
            }
        }
        for (int arc = 0; arc < ARCS; arc++) {
            float angle = Mth.TWO_PI * arc / ARCS, reach = arc % 2 == 0 ? away : away * 0.55F, x = Mth.cos(angle), z = Mth.sin(angle);
            for (int step = 0; step < STEPS; step++) {
                float from = (float) step / STEPS, to = (step + 1F) / STEPS;
                float y1 = Mth.lerp(from * from, top, SURFACE), y2 = Mth.lerp(to * to, top, SURFACE), wide = STRAND * (1 + 2 * from), wider = STRAND * (1 + 2 * to);
                int thick = FastColor.ARGB32.color((int) Mth.lerp(from, DENSE, DROPS), shine), thin = FastColor.ARGB32.color((int) Mth.lerp(to, DENSE, DROPS), shine);
                float v1 = step % 2 / 2F, v2 = v1 + 0.5F;
                corner(buffer, pose, x * reach * from - z * wide, y1, z * reach * from + x * wide, sprite.getU(0), sprite.getV(v1), thick);
                corner(buffer, pose, x * reach * from + z * wide, y1, z * reach * from - x * wide, sprite.getU(0.25F), sprite.getV(v1), thick);
                corner(buffer, pose, x * reach * to + z * wider, y2, z * reach * to - x * wider, sprite.getU(0.25F), sprite.getV(v2), thin);
                corner(buffer, pose, x * reach * to - z * wider, y2, z * reach * to + x * wider, sprite.getU(0), sprite.getV(v2), thin);
            }
        }
        pose.popPose();
    }

    private static void corner(VertexConsumer buffer, PoseStack pose, float x, float y, float z, float u, float v, int colour) {
        buffer.addVertex(pose.last(), x, y, z).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0, 1, 0);
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(FountainJetBlockEntity jet) {
        return new AABB(jet.getBlockPos()).inflate(1, 0, 1).expandTowards(0, 16, 0);
    }
}
