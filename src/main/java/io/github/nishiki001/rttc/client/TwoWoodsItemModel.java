package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.wood.TwoWoodsBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Shows what is made of two woods in the hand as the block that it becomes. The item's own model only says how to hold a block. */
final class TwoWoodsItemModel extends BakedModelWrapper<BakedModel> {
    private final ItemOverrides overrides;

    private TwoWoodsItemModel(BakedModel holding, TwoWoodsBlock block) {
        super(holding);
        Map<BlockState, BakedModel> known = new HashMap<>();
        this.overrides = new ItemOverrides() {
            @Override
            public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
                return known.computeIfAbsent(block.stateOf(stack), state -> new Placed(holding, state));
            }
        };
    }

    static void wrapModels(ModelEvent.ModifyBakingResult event) {
        ModBlocks.WOODWORK.forEach(block ->
                event.getModels().computeIfPresent(ModelResourceLocation.inventory(block.getId()), (id, model) -> new TwoWoodsItemModel(model, block.get())));
    }

    @Override
    public ItemOverrides getOverrides() {
        return this.overrides;
    }

    private static final class Placed extends BakedModelWrapper<BakedModel> {
        private final BlockState state;
        private final BakedModel block;

        Placed(BakedModel holding, BlockState state) {
            super(holding);
            this.state = state;
            this.block = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState none, @Nullable Direction side, RandomSource random) {
            return this.block.getQuads(this.state, side, random, ModelData.EMPTY, null);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState none, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType type) {
            return this.block.getQuads(this.state, side, random, ModelData.EMPTY, null);
        }

        // the wrapper would hand items the plain model in these two
        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
            super.applyTransform(context, pose, leftHand);
            return this;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            return List.of(this);
        }
    }
}
