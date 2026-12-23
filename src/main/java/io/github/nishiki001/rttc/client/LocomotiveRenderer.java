package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.rail.Locomotive;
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
class LocomotiveRenderer<T extends Locomotive> extends EntityRenderer<T> {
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

    static final Parts STEAM = Parts.of("locomotive"), DIESEL = Parts.of("diesel_locomotive"), BORE = Parts.of("tunnel_bore");
    /** From the middle to where it touches the rails, like vanilla's. */
    private static final double AXLE = 0.3;

    private final Parts parts;

    LocomotiveRenderer(EntityRendererProvider.Context context, Parts parts) {
        super(context);
        this.parts = parts;
        this.shadowRadius = 0.7F;
    }

    @Override
    public final void render(T locomotive, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(locomotive, yaw, partialTick, pose, buffers, light);
        Vec3 at = locomotive.getPosition(partialTick), front = locomotive.heading();
        pose.pushPose();
        Vec3 middle = locomotive.getPos(at.x, at.y, at.z);
        if (middle != null) {
            Vec3 one = locomotive.getPosOffs(at.x, at.y, at.z, AXLE), other = locomotive.getPosOffs(at.x, at.y, at.z, -AXLE);
            one = one == null ? middle : one;
            other = other == null ? middle : other;
            pose.translate(middle.x - at.x, (one.y + other.y) / 2 - at.y, middle.z - at.z);
            Vec3 rails = one.subtract(other);
            if (rails.lengthSqr() > 0) {
                front = rails.dot(front) < 0 ? rails.scale(-1) : rails;
            }
        }
        pose.mulPose(Axis.YP.rotation((float) Mth.atan2(-front.x, -front.z))); // the model's front is north
        pose.mulPose(Axis.XP.rotation((float) Mth.atan2(front.y, front.horizontalDistance())));
        float hurt = locomotive.getHurtTime() - partialTick;
        if (hurt > 0) {
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(hurt) * hurt * Math.max(0, locomotive.getDamage() - partialTick) / 10 * locomotive.getHurtDir()));
        }
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(this.parts.frame, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        int color = locomotive.color();
        MovingPartRenderer.draw(color == 0 ? this.parts.body : this.parts.painted, color == 0 ? 0xFFFFFF : DyeColor.byId(color - 1).getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        renderMore(locomotive, partialTick, pose, buffers, light);
        pose.popPose();
    }

    /** Its front is north and 0 is half a block above the rails. */
    protected void renderMore(T locomotive, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {}

    @Override
    public ResourceLocation getTextureLocation(T locomotive) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
