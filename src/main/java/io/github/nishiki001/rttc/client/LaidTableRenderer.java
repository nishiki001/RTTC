package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.coffee.DrinkItem;
import io.github.nishiki001.rttc.content.drinks.LaidTableBlockEntity;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Cups stand, everything else lies flat. */
final class LaidTableRenderer extends MovingPartRenderer<LaidTableBlockEntity> {
    static final ModelResourceLocation CUP = ModelResourceLocation.standalone(RTTC.id("block/cup")), DRINK = ModelResourceLocation.standalone(RTTC.id("block/cup_drink"));
    /** So that it doesn't look like a chessboard. */
    private static final int[] TURNS = {25, -40, 100, 10};
    private static final float SIZE = 0.42F;
    private final ItemRenderer items;

    LaidTableRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(LaidTableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        for (int i = 0; i < LaidTableBlockEntity.PLACES; i++) {
            ItemStack stack = table.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            pose.pushPose();
            pose.translate(i % 2 == 0 ? 0.27 : 0.73, 0, i < 2 ? 0.27 : 0.73);
            pose.mulPose(Axis.YP.rotationDegrees(TURNS[i]));
            if (stack.is(ModItems.CUP) || stack.getItem() instanceof DrinkItem) {
                pose.translate(0, 0.5, 0);
                draw(CUP, pose, buffers, light, overlay);
                if (stack.getItem() instanceof DrinkItem drink) {
                    draw(DRINK, drink.colour, pose, buffers, light, overlay);
                }
            } else {
                pose.translate(0, 0.02, 0);
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.scale(SIZE, SIZE, SIZE);
                this.items.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, table.getLevel(), 0);
            }
            pose.popPose();
        }
    }
}
