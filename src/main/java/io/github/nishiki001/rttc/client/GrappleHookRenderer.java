package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.grapple.GrappleHook;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;

/** A tight rope from the hook to the hand. */
final class GrappleHookRenderer extends EntityRenderer<GrappleHook> {
    /** From the feet up, and to the side, in blocks. */
    private static final double HAND = 0.75, SIDE = 0.35;

    GrappleHookRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(GrappleHook hook, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        Player owner = hook.owner();
        if (owner == null || !hook.isTight()) {
            return;
        }
        Vec3 right = Vec3.directionFromRotation(0, Mth.lerp(partialTick, owner.yRotO, owner.getYRot()) + 90).scale(SIDE);
        Vec3 from = hook.getPosition(partialTick), way = owner.getPosition(partialTick).add(right).add(0, HAND, 0).subtract(from);
        int pieces = Math.max(1, Mth.ceil(way.length() / RopeRenderer.PIECE));
        for (int i = 0; i < pieces; i++) {
            RopeRenderer.piece(LiftCageRenderer.ROPE, hook.level(), from, way.scale((double) i / pieces), way.scale(1.0 / pieces), pose, buffers);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(GrappleHook hook) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
