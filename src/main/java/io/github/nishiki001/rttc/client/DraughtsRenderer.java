package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.games.Draughts;
import io.github.nishiki001.rttc.content.games.DraughtsTableBlock;
import io.github.nishiki001.rttc.content.games.DraughtsTableBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** The pieces on the board, and where the one that is picked up may go. */
final class DraughtsRenderer extends MovingPartRenderer<DraughtsTableBlockEntity> {
    static final ModelResourceLocation MAN = ModelResourceLocation.standalone(RTTC.id("block/draughts_man")), KING = ModelResourceLocation.standalone(RTTC.id("block/draughts_king")),
            MARK = ModelResourceLocation.standalone(RTTC.id("block/draughts_mark"));
    private static final int RED = 0xB8281E, WHITE = 0xF2EAD6, GREEN = 0x58D058, NEAR = 24;
    private static final float MOVE_TICKS = 8, LIFTED = 0.09F;

    DraughtsRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public int getViewDistance() {
        return NEAR;
    }

    @Override
    public void render(DraughtsTableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction front = table.getBlockState().getValue(DraughtsTableBlock.FACING);
        float moved = Mth.clamp((table.getLevel().getGameTime() - table.movedAt() + partialTick) / MOVE_TICKS, 0, 1);
        for (int field = 0; field < Draughts.FIELDS; field++) {
            int piece = table.game().at(field);
            if (piece != 0) {
                Vec3 at = DraughtsTableBlock.place(front, field);
                if (moved < 1) {
                    at = DraughtsTableBlock.place(front, table.cameFrom(field)).lerp(at, moved);
                }
                double up = field == table.selected() ? LIFTED : table.cameFrom(field) != field ? LIFTED * Mth.sin(moved * Mth.PI) : 0;
                part(Math.abs(piece) == 1 ? MAN : KING, piece > 0 ? RED : WHITE, at, up, pose, buffers, light, overlay);
            }
        }
        if (table.selected() >= 0) {
            table.game().targets(table.selected()).forEach(to -> part(MARK, GREEN, DraughtsTableBlock.place(front, to), 0, pose, buffers, light, overlay));
        }
    }

    private static void part(ModelResourceLocation model, int colour, Vec3 at, double up, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(at.x, at.y + up + 0.5, at.z);
        draw(model, colour, pose, buffers, light, overlay);
        pose.popPose();
    }
}
