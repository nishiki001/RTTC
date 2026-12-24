package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.rail.Couplings;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** The chains between coupled carts. They hang on carts of any kind, so no entity renderer could draw them. */
final class CouplingRenderer {
    private static final double HEIGHT = 0.35, CART = 0.6;
    /** All that the client knows. */
    private static final Map<UUID, AbstractMinecart> CARTS = new HashMap<>();

    private CouplingRenderer() {}

    static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide && event.getEntity() instanceof AbstractMinecart cart) {
            CARTS.put(cart.getUUID(), cart);
        }
    }

    static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide && event.getEntity() instanceof AbstractMinecart cart) {
            CARTS.remove(cart.getUUID(), cart);
        }
    }

    /** Changing the dimension takes the carts away without a word. */
    static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            CARTS.clear();
        }
    }

    static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || CARTS.isEmpty()) {
            return;
        }
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        Vec3 camera = event.getCamera().getPosition();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        for (AbstractMinecart cart : CARTS.values()) {
            Couplings couplings = Couplings.of(cart);
            if (couplings.isEmpty()) {
                continue;
            }
            Stream.concat(couplings.first().stream(), couplings.second().stream()).map(CARTS::get)
                    .filter(other -> other != null && cart.getId() < other.getId() && event.getFrustum().isVisible(cart.getBoundingBox().minmax(other.getBoundingBox())))
                    .forEach(other -> draw(event.getPoseStack(), buffers, camera, cart.getPosition(partialTick), other.getPosition(partialTick), cart));
        }
        buffers.endBatch(ItemBlockRenderTypes.getRenderType(Blocks.CHAIN.defaultBlockState(), false));
    }

    private static void draw(PoseStack pose, MultiBufferSource buffers, Vec3 camera, Vec3 from, Vec3 to, AbstractMinecart cart) {
        Vec3 way = to.subtract(from);
        double length = way.length() - 2 * CART;
        if (length <= 0) {
            return;
        }
        Vec3 middle = from.add(to).scale(0.5).add(0, HEIGHT, 0).subtract(camera);
        pose.pushPose();
        pose.translate(middle.x, middle.y, middle.z);
        pose.mulPose(Axis.YP.rotation((float) Mth.atan2(way.x, way.z)));
        pose.mulPose(Axis.XP.rotation((float) (Math.PI / 2 - Mth.atan2(way.y, way.horizontalDistance()))));
        pose.scale(1, (float) length, 1); // the chain of the model stands upright and is a block long
        pose.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Blocks.CHAIN.defaultBlockState(), pose, buffers,
                LevelRenderer.getLightColor(cart.level(), BlockPos.containing(from.add(0, HEIGHT, 0))), OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
    }
}
