package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.party.GarlandHookBlock;
import io.github.nishiki001.rttc.content.party.GarlandHookBlockEntity;
import io.github.nishiki001.rttc.content.party.GarlandItem;
import io.github.nishiki001.rttc.rope.RopeEnd;
import io.github.nishiki001.rttc.rope.RopeLine;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Lights or flags on the strings between hooks. */
final class GarlandRenderer extends RopeRenderer<GarlandHookBlockEntity> {
    static final ModelResourceLocation STRING = ModelResourceLocation.standalone(RTTC.id("block/garland_string")), BULB = ModelResourceLocation.standalone(RTTC.id("block/garland_bulb")),
            FLAG = ModelResourceLocation.standalone(RTTC.id("block/garland_flag"));
    /** Between two lights or flags, in blocks. */
    private static final double APART = 0.75;
    /** Every third light is on for so many ticks when they run. */
    private static final int STEP = 5, EVERY = 3;
    /** Of a light that is out. */
    private static final float DARK = 0.4F;
    /** How white a light is that is on. */
    private static final float GLOW = 0.4F;
    private static final int DISTANCE = 64;

    GarlandRenderer() {
        super(STRING, APART);
    }

    @Override
    protected void decorate(GarlandHookBlockEntity hook, RopeEnd.Rope rope, RopeLine line, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        Level level = hook.getLevel();
        BlockPos here = hook.getBlockPos();
        boolean shines = rope.item().getItem() instanceof GarlandItem garland && garland.shines(), runs = runs(hook.getBlockState()) || runs(level.getBlockState(here.offset(rope.way())));
        int count = Math.max(1, (int) Math.round(line.length() / APART));
        float turned = 90 - (float) Math.toDegrees(Mth.atan2(rope.way().getZ(), rope.way().getX())) + 90;
        double time = Math.floorMod(level.getGameTime(), 24000L) + partialTick;
        for (int i = 0; i < count; i++) {
            Vec3 at = line.at((i + 0.5) / count);
            int colour = GarlandItem.colour(rope.item(), i), light = LevelRenderer.getLightColor(level, BlockPos.containing(at));
            if (shines && runs && Math.floorMod((int) (time / STEP) - i, EVERY) != 0) {
                colour = darker(colour, DARK);
            } else if (shines) {
                light = LightTexture.FULL_BRIGHT;
                colour = FastColor.ARGB32.lerp(runs ? GLOW : GLOW * (0.6F + 0.4F * Mth.sin((float) (time * 0.05 + i * 2.4))), colour, 0xFFFFFFFF);
            }
            pose.pushPose();
            pose.translate(at.x - here.getX(), at.y - here.getY(), at.z - here.getZ());
            pose.mulPose(Axis.YP.rotationDegrees(turned));
            MovingPartRenderer.draw(shines ? BULB : FLAG, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    private static boolean runs(BlockState state) {
        return state.getBlock() instanceof GarlandHookBlock && state.getValue(GarlandHookBlock.POWERED);
    }

    private static int darker(int colour, float part) {
        return FastColor.ARGB32.color((int) (FastColor.ARGB32.red(colour) * part), (int) (FastColor.ARGB32.green(colour) * part), (int) (FastColor.ARGB32.blue(colour) * part));
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }
}
