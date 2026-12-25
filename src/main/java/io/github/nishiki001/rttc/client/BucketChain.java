package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import javax.annotation.Nullable;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;

/** An endless chain of buckets between two rollers of the same size, the lower one straight below. Seen from the front it goes up on the right, with the openings down, and comes down on the left. */
final class BucketChain {
    static final ModelResourceLocation LINK = part("link"), BUCKET = part("bucket");

    private final float radius, pitch, straight, half;
    private final int buckets;

    /** radius of the rollers in blocks; around is how many buckets a whole roller would have, about one for each 2 blocks; down is how many hang on each side. */
    BucketChain(float radius, int around, int down) {
        this.radius = radius;
        this.pitch = 2 * Mth.PI * radius / around;
        this.straight = down * this.pitch;
        this.half = Mth.PI * radius;
        this.buckets = around + 2 * down;
    }

    static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(RTTC.id("block/bucket_chain_" + name));
    }

    /** With the upper roller's axle at 0, turned by so many degrees. The load, or null, is what lies in the buckets on the left. */
    void draw(float angle, @Nullable ModelResourceLocation load, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float moved = Mth.positiveModulo(angle * Mth.DEG_TO_RAD * this.radius, this.pitch);
        for (int i = 0; i < this.buckets; i++) {
            hang(i * this.pitch + moved, i % 2 == 0 ? 1 : 0.997F, load, pose, buffers, light, overlay);
        }
    }

    /** At this place along the chain, from the bottom of the right side. */
    private void hang(float at, float wide, @Nullable ModelResourceLocation load, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        float turn;
        if (at < this.straight) {
            pose.translate(0, at - this.straight, 0);
            turn = 0;
        } else if (at < this.straight + this.half) {
            turn = (at - this.straight) / this.radius;
        } else if (at < 2 * this.straight + this.half) {
            pose.translate(0, this.straight + this.half - at, 0);
            turn = Mth.PI;
        } else {
            pose.translate(0, -this.straight, 0);
            turn = Mth.PI + (at - 2 * this.straight - this.half) / this.radius;
        }
        pose.mulPose(Axis.ZP.rotation(turn));
        pose.translate(this.radius, 0, 0);
        pose.scale(1, 1, wide);
        MovingPartRenderer.draw(LINK, pose, buffers, light, overlay);
        MovingPartRenderer.draw(BUCKET, pose, buffers, light, overlay);
        if (load != null && at > this.straight + this.half * 0.75F && at < 2 * this.straight + this.half * 1.15F) {
            MovingPartRenderer.draw(load, pose, buffers, light, overlay);
        }
        pose.popPose();
    }
}
