package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.rail.PaintedCart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ModelEvent;

/** Stands on the rails like vanilla's carts, but knows its front from its back. */
class PaintedCartRenderer<T extends PaintedCart> extends EntityRenderer<T> {
    /** The body has the colour somebody painted it in, or is as it was built. */
    record Parts(ModelResourceLocation frame, ModelResourceLocation body, ModelResourceLocation painted) {
        private static Parts of(String name) {
            return new Parts(ModelResourceLocation.standalone(RTTC.id("block/" + name)), ModelResourceLocation.standalone(RTTC.id("block/" + name + "_body")),
                    ModelResourceLocation.standalone(RTTC.id("block/" + name + "_painted")));
        }

        void register(ModelEvent.RegisterAdditional event) {
            event.register(this.frame);
            event.register(this.body);
            event.register(this.painted);
        }
    }

    static final Parts STEAM = Parts.of("locomotive"), DIESEL = Parts.of("diesel_locomotive"), SUPERCONDUCTING = Parts.of("superconducting_locomotive"), BORE = Parts.of("tunnel_bore"), CARRIAGE = Parts.of("passenger_carriage"), HANDCAR = Parts.of("handcar"), SNOW_PLOUGH = Parts.of("snow_plough");
    private final Parts parts;

    PaintedCartRenderer(EntityRendererProvider.Context context, Parts parts) {
        super(context);
        this.parts = parts;
        this.shadowRadius = 0.7F;
    }

    @Override
    public final void render(T cart, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(cart, yaw, partialTick, pose, buffers, light);
        Vec3 at = cart.getPosition(partialTick);
        PaintedCart.Stand stand = cart.stand(at);
        Vec3 front = stand.front();
        pose.pushPose();
        pose.translate(stand.middle().x - at.x, stand.middle().y - at.y, stand.middle().z - at.z);
        pose.mulPose(Axis.YP.rotation((float) Mth.atan2(-front.x, -front.z))); // the model's front is north
        pose.mulPose(Axis.XP.rotation((float) Mth.atan2(front.y, front.horizontalDistance())));
        float hurt = cart.getHurtTime() - partialTick;
        if (hurt > 0) {
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(hurt) * hurt * Math.max(0, cart.getDamage() - partialTick) / 10 * cart.getHurtDir()));
        }
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(this.parts.frame, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        int color = cart.color();
        MovingPartRenderer.draw(color == 0 ? this.parts.body : this.parts.painted, color == 0 ? 0xFFFFFF : DyeColor.byId(color - 1).getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        renderMore(cart, partialTick, pose, buffers, light);
        pose.popPose();
    }

    /** Its front is north and 0 is half a block above the rails. */
    protected void renderMore(T cart, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {}

    @Override
    public ResourceLocation getTextureLocation(T cart) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
