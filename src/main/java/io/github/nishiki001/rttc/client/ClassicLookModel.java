package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.util.TriState;

/** A vanilla model that shows brightened sprites while {@link ClassicLook} is active, and is untouched otherwise. */
final class ClassicLookModel extends BakedModelWrapper<BakedModel> {
    private static final int VERTEX_INTS = 8, U = 4, V = 5; // DefaultVertexFormat.BLOCK
    private final Map<ResourceLocation, TextureAtlasSprite> bright;
    private final boolean flatLit;
    private final Map<BakedQuad, BakedQuad> swapped = new ConcurrentHashMap<>(); // BakedQuad compares by identity

    /** @param flatLit no smooth lighting while active; it darkens foliage, and Alpha didn't have it */
    ClassicLookModel(BakedModel original, Map<ResourceLocation, TextureAtlasSprite> bright, boolean flatLit) {
        super(original);
        this.bright = bright;
        this.flatLit = flatLit;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return swap(super.getQuads(state, side, rand));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data,
                                    @Nullable RenderType renderType) {
        return swap(super.getQuads(state, side, rand, data, renderType));
    }

    private List<BakedQuad> swap(List<BakedQuad> quads) {
        return ClassicLook.active() && !quads.isEmpty()
                ? quads.stream().map(q -> this.swapped.computeIfAbsent(q, this::swap)).toList() : quads;
    }

    private BakedQuad swap(BakedQuad quad) {
        TextureAtlasSprite from = quad.getSprite();
        TextureAtlasSprite to = this.bright.get(from.contents().name());
        if (to == null) {
            return quad;
        }
        int[] vertices = quad.getVertices().clone();
        for (int i = 0; i < vertices.length; i += VERTEX_INTS) {
            vertices[i + U] = Float.floatToRawIntBits(to.getU(from.getUOffset(Float.intBitsToFloat(vertices[i + U]))));
            vertices[i + V] = Float.floatToRawIntBits(to.getV(from.getVOffset(Float.intBitsToFloat(vertices[i + V]))));
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), to, quad.isShade(), quad.hasAmbientOcclusion());
    }

    @Override
    public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
        return this.flatLit && ClassicLook.active() ? TriState.FALSE : super.useAmbientOcclusion(state, data, renderType);
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        TextureAtlasSprite icon = super.getParticleIcon(data);
        return ClassicLook.active() ? this.bright.getOrDefault(icon.contents().name(), icon) : icon;
    }

    // the wrapper would hand items the plain model here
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
