package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.storage.ChestMetal;
import io.github.nishiki001.rttc.content.storage.MetalChestBlock;
import io.github.nishiki001.rttc.content.storage.MetalChestBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Vanilla's chest with our textures (scripts/art/chests.py), in the world and as an item. */
public class MetalChestRenderer extends ChestRenderer<MetalChestBlockEntity> {
    private static final Map<ChestMetal, Material> MATERIALS = Arrays.stream(ChestMetal.values()).collect(Collectors.toMap(Function.identity(),
            metal -> new Material(Sheets.CHEST_SHEET, RTTC.id("entity/chest/" + metal.prefix)), (a, b) -> a, () -> new EnumMap<>(ChestMetal.class)));

    public MetalChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Material getMaterial(MetalChestBlockEntity chest, ChestType type) {
        return MATERIALS.get(chest.metal());
    }

    /** Items are drawn like vanilla's chests: with a block entity that isn't in any world. */
    public static final IClientItemExtensions ITEM = new IClientItemExtensions() {
        private BlockEntityWithoutLevelRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
                this.renderer = new ItemRenderer();
            }
            return this.renderer;
        }
    };

    private static final class ItemRenderer extends BlockEntityWithoutLevelRenderer {
        private final Map<ChestMetal, MetalChestBlockEntity> chests = new EnumMap<>(ChestMetal.class);

        ItemRenderer() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
            ModBlocks.METAL_CHESTS.forEach((metal, block) -> this.chests.put(metal, new MetalChestBlockEntity(BlockPos.ZERO, block.get().defaultBlockState())));
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof MetalChestBlock block) {
                Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(this.chests.get(block.metal), pose, buffers, light, overlay);
            }
        }
    }
}
