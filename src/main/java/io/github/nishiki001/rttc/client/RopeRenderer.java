package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.rope.RopeLine;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.rope.RopeEnd;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** The ropes of a post. Each is drawn by only one of its two posts. */
class RopeRenderer<T extends RopeEnd> implements BlockEntityRenderer<T> {
    /** Of a piece of rope, in blocks. */
    static final int PIECE = 2;
    /** In blocks. */
    private static final int DISTANCE = 128;
    static final ModelResourceLocation WIRE = ModelResourceLocation.standalone(RTTC.id("block/power_wire")), TELEGRAPH_WIRE = ModelResourceLocation.standalone(RTTC.id("block/telegraph_wire"));

    private final ModelResourceLocation model;
    private final double piece;

    RopeRenderer(ModelResourceLocation model) {
        this(model, PIECE);
    }

    /** model is a piece of rope, one block long and upright. piece is how long the straight pieces are, in blocks. */
    RopeRenderer(ModelResourceLocation model, double piece) {
        this.model = model;
        this.piece = piece;
    }

    @Override
    public void render(T post, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockPos here = post.getBlockPos();
        for (RopeEnd.Rope rope : post.ropes()) {
            BlockPos other = here.offset(rope.way());
            if (post.getLevel().isLoaded(other) && (!(post.getLevel().getBlockEntity(other) instanceof RopeEnd end) || !end.leadsTo(here) || here.compareTo(other) > 0)) {
                continue; // it has gone, or draws the rope itself
            }
            ModelResourceLocation model = model(rope);
            for (RopeLine line : post.lines(other)) {
                int pieces = Mth.ceil(line.length() / this.piece);
                for (int i = 0; i < pieces; i++) {
                    Vec3 from = line.at((double) i / pieces), start = Vec3.atLowerCornerOf(here);
                    piece(model, post.getLevel(), start, from.subtract(start), line.at((i + 1.0) / pieces).subtract(from), pose, buffers);
                }
            }
            decorate(post, rope, post.line(other), partialTick, pose, buffers);
        }
    }

    /** What it looks like. */
    protected ModelResourceLocation model(RopeEnd.Rope rope) {
        return this.model;
    }

    /** What hangs on it. The origin of the pose is the corner of the post's block. */
    protected void decorate(T post, RopeEnd.Rope rope, RopeLine line, float partialTick, PoseStack pose, MultiBufferSource buffers) {}

    /** A straight piece that begins at an offset from the origin, which is where the pose is. */
    static void piece(ModelResourceLocation model, Level level, Vec3 origin, Vec3 from, Vec3 way, PoseStack pose, MultiBufferSource buffers) {
        Vec3 middle = from.add(way.scale(0.5));
        pose.pushPose();
        pose.translate(middle.x, middle.y, middle.z);
        pose.mulPose(new Quaternionf().rotationTo(0, 1, 0, (float) way.x, (float) way.y, (float) way.z));
        pose.scale(1, (float) way.length(), 1);
        MovingPartRenderer.draw(model, pose, buffers, LevelRenderer.getLightColor(level, BlockPos.containing(origin.add(middle))), OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    /** The rope can be in view while the post isn't. */
    @Override
    public boolean shouldRenderOffScreen(T post) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(T post) {
        AABB box = new AABB(post.getBlockPos());
        for (BlockPos other : post.others()) {
            box = box.minmax(new AABB(other)).expandTowards(0, -2, 0);
        }
        return box;
    }
}
