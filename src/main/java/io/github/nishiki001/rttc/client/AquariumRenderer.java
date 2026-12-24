package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.comfort.AquariumBlockEntity;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Every fish swims along an ellipse, as long as the tanks are in a row. */
final class AquariumRenderer implements BlockEntityRenderer<AquariumBlockEntity> {
    /** Blocks to each side. */
    private static final int FAR = 3;
    /** Blocks a tick, and how close they come to the glass. */
    private static final float SPEED = 0.02F, TURN = 0.2F;
    private static final float LARGEST = 0.35F, LOWEST = 0.25F, APART = 0.22F;
    private final EntityRenderDispatcher entities;

    AquariumRenderer(BlockEntityRendererProvider.Context context) {
        this.entities = context.getEntityRenderer();
    }

    @Override
    public void render(AquariumBlockEntity tank, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        List<Entity> shoal = tank.shoal();
        if (shoal.isEmpty()) {
            return;
        }
        int west = row(tank, Direction.WEST), east = row(tank, Direction.EAST), north = row(tank, Direction.NORTH), south = row(tank, Direction.SOUTH);
        boolean alongX = west + east >= north + south;
        int back = alongX ? west : north, ahead = alongX ? east : south;
        float middle = (ahead - back) / 2F, length = (ahead + back) / 2F + TURN;
        long time = tank.getLevel().getGameTime(), seed = Mth.getSeed(tank.getBlockPos());
        for (int i = 0; i < shoal.size(); i++) {
            Entity fish = shoal.get(i);
            float width = TURN * (1 - i * 0.2F), start = ((seed >> 8 * i) & 255) / 255F * Mth.TWO_PI;
            int way = i % 2 == 0 ? 1 : -1;
            float round = Mth.TWO_PI * length / SPEED * 0.7F; // ticks
            float angle = start + way * (time % (long) round + partialTick) / (long) round * Mth.TWO_PI;
            float along = middle + length * Mth.cos(angle), aside = width * Mth.sin(angle);
            float alongSpeed = -way * length * Mth.sin(angle), asideSpeed = way * width * Mth.cos(angle);
            float yaw = (float) (alongX ? Mth.atan2(asideSpeed, alongSpeed) : Mth.atan2(alongSpeed, asideSpeed)) * Mth.RAD_TO_DEG - 90;
            fish.tickCount = (int) (time % 24000);
            fish.setYRot(yaw);
            fish.yRotO = yaw;
            if (fish instanceof LivingEntity living) {
                living.yBodyRot = living.yBodyRotO = living.yHeadRot = living.yHeadRotO = yaw;
            }
            float scale = Math.min(0.7F, LARGEST / Math.max(fish.getBbWidth(), fish.getBbHeight()));
            pose.pushPose();
            pose.translate(0.5F + (alongX ? along : aside), LOWEST + APART * i + 0.03F * Mth.sin(start + (time % 24000 + partialTick) * 0.05F), 0.5F + (alongX ? aside : along));
            pose.scale(scale, scale, scale);
            this.entities.render(fish, 0, 0, 0, yaw, partialTick, pose, buffers, light);
            pose.popPose();
        }
    }

    private static int row(AquariumBlockEntity tank, Direction side) {
        BlockPos.MutableBlockPos pos = tank.getBlockPos().mutable();
        BlockState state = tank.getBlockState();
        int tanks = 0;
        while (tanks < FAR && state.hasProperty(PipeBlock.PROPERTY_BY_DIRECTION.get(side)) && state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side))) {
            state = tank.getLevel().getBlockState(pos.move(side));
            tanks++;
        }
        return tanks;
    }

    @Override
    public AABB getRenderBoundingBox(AquariumBlockEntity tank) {
        return new AABB(tank.getBlockPos()).inflate(FAR, 0, FAR);
    }
}
