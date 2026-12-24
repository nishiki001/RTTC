package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.carousel.CarouselBlockEntity;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A striped roof, a floor of planks, and vanilla's horses on poles. */
final class CarouselRenderer implements BlockEntityRenderer<CarouselBlockEntity> {
    private static final int PARTS = 24;
    /** In blocks: of the floor and of the roof, from the outside to the middle in pieces no longer than a texture. */
    private static final double[] FLOOR = {3.1, 2.1, 1.1, 0}, ROOF = {3.3, 2.5, 1.7, 0.85, 0};
    private static final double FLOOR_TOP = 0.1, EAVES = 3.2, TOP = 4.6, BORDER = 0.35, POST = 0.2, POLE = 0.04, LAMP = 0.1;
    /** Of the poles, just under the roof. */
    private static final double POLE_TOP = Mth.lerp(CarouselBlockEntity.RING / ROOF[0], TOP, EAVES) - 0.05;
    private static final float HORSE = 0.62F;
    /** Of the middle of a horse above the floor. */
    private static final double HOOVES = 0.2;
    private static final Variant[] COLOURS = {Variant.WHITE, Variant.CHESTNUT, Variant.BLACK, Variant.CREAMY, Variant.BROWN, Variant.GRAY};

    private final EntityRenderDispatcher entities;
    private final Horse[] horses = new Horse[CarouselBlockEntity.HORSES];

    CarouselRenderer(BlockEntityRendererProvider.Context context) {
        this.entities = context.getEntityRenderer();
    }

    @Override
    public void render(CarouselBlockEntity carousel, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        double angle = carousel.shownAngle(partialTick);
        int inside = LevelRenderer.getLightColor(carousel.getLevel(), carousel.getBlockPos().above());
        int outside = LevelRenderer.getLightColor(carousel.getLevel(), carousel.getBlockPos().above(CarouselBlockEntity.HEIGHT));
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotation((float) -angle));
        for (int i = 0; i < CarouselBlockEntity.HORSES; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-360F * i / CarouselBlockEntity.HORSES));
            pose.translate(CarouselBlockEntity.RING, HOOVES + CarouselBlockEntity.bob(angle, i), 0);
            pose.scale(HORSE, HORSE, HORSE);
            Horse horse = horse(carousel.getLevel(), i);
            this.entities.setRenderShadow(false);
            this.entities.render(horse, 0, 0, 0, 0, 0, pose, buffers, inside);
            this.entities.setRenderShadow(true);
            pose.popPose();
        }
        // after the horses, which begin buffers of their own
        Function<ResourceLocation, TextureAtlasSprite> sprites = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        TextureAtlasSprite red = sprites.apply(block("red_wool")), white = sprites.apply(block("white_wool")), planks = sprites.apply(block("oak_planks")), gold = sprites.apply(block("gold_block")),
                iron = sprites.apply(block("iron_block")), lamp = sprites.apply(block("glowstone"));
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        PoseStack.Pose at = pose.last();
        for (int i = 0; i < PARTS; i++) {
            double from = i * Mth.TWO_PI / PARTS, to = (i + 1) * Mth.TWO_PI / PARTS;
            TextureAtlasSprite stripe = i % 2 == 0 ? red : white, other = i % 2 == 0 ? white : red;
            for (int ring = 0; ring < FLOOR.length - 1; ring++) {
                quad(buffer, at, on(from, FLOOR[ring], FLOOR_TOP), on(to, FLOOR[ring], FLOOR_TOP), on(to, FLOOR[ring + 1], FLOOR_TOP), on(from, FLOOR[ring + 1], FLOOR_TOP), planks, inside);
            }
            quad(buffer, at, on(from, FLOOR[0], 0), on(to, FLOOR[0], 0), on(to, FLOOR[0], FLOOR_TOP), on(from, FLOOR[0], FLOOR_TOP), gold, inside);
            for (int ring = 0; ring < ROOF.length - 1; ring++) {
                quad(buffer, at, on(from, ROOF[ring], roof(ring)), on(to, ROOF[ring], roof(ring)), on(to, ROOF[ring + 1], roof(ring + 1)), on(from, ROOF[ring + 1], roof(ring + 1)), stripe, outside);
            }
            quad(buffer, at, on(from, ROOF[0], EAVES - BORDER), on(to, ROOF[0], EAVES - BORDER), on(to, ROOF[0], EAVES), on(from, ROOF[0], EAVES), other, outside);
            double middle = (from + to) / 2, wide = LAMP / ROOF[0], out = ROOF[0] + 0.02, height = EAVES - BORDER / 2;
            quad(buffer, at, on(middle - wide, out, height - LAMP), on(middle + wide, out, height - LAMP), on(middle + wide, out, height + LAMP), on(middle - wide, out, height + LAMP), lamp, LightTexture.FULL_BRIGHT);
        }
        for (double y = 1; y < TOP - 0.3; y++) {
            column(buffer, at, Vec3.ZERO, POST, y, Math.min(y + 1, TOP - 0.2), y % 2 == 0 ? gold : white, inside);
        }
        for (int i = 0; i < CarouselBlockEntity.HORSES; i++) {
            Vec3 foot = on(i * Mth.TWO_PI / CarouselBlockEntity.HORSES, CarouselBlockEntity.RING, 0);
            for (double y = FLOOR_TOP; y < POLE_TOP; y++) {
                column(buffer, at, foot, POLE, y, Math.min(y + 1, POLE_TOP), iron, inside);
            }
        }
        pose.popPose();
    }

    private static ResourceLocation block(String name) {
        return ResourceLocation.withDefaultNamespace("block/" + name);
    }

    private static double roof(int ring) {
        return Mth.lerp(ROOF[ring] / ROOF[0], TOP, EAVES) - 0.05;
    }

    private static Vec3 on(double angle, double radius, double y) {
        return new Vec3(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
    }

    private static void column(VertexConsumer buffer, PoseStack.Pose at, Vec3 foot, double half, double from, double to, TextureAtlasSprite sprite, int light) {
        for (int side = 0; side < 4; side++) {
            Vec3 a = on((side - 0.5) * Mth.HALF_PI, half * Mth.SQRT_OF_TWO, 0).add(foot), b = on((side + 0.5) * Mth.HALF_PI, half * Mth.SQRT_OF_TWO, 0).add(foot);
            quad(buffer, at, a.add(0, from, 0), b.add(0, from, 0), b.add(0, to, 0), a.add(0, to, 0), sprite, light);
        }
    }

    /** The first two corners are the lower ones, or the outer ones. It is lit as something that looks up and out. */
    private static void quad(VertexConsumer buffer, PoseStack.Pose at, Vec3 a, Vec3 b, Vec3 c, Vec3 d, TextureAtlasSprite sprite, int light) {
        Vec3 normal = light == LightTexture.FULL_BRIGHT ? new Vec3(0, 1, 0) : d.subtract(a).cross(b.subtract(a)).normalize(); // a lamp has no dark side
        float wide = (float) Math.min(1, a.distanceTo(b)), top = (float) Math.min(1, c.distanceTo(d)), high = (float) Math.min(1, a.distanceTo(d));
        vertex(buffer, at, a, 0.5F - wide / 2, 1, normal, sprite, light);
        vertex(buffer, at, b, 0.5F + wide / 2, 1, normal, sprite, light);
        vertex(buffer, at, c, 0.5F + top / 2, 1 - high, normal, sprite, light);
        vertex(buffer, at, d, 0.5F - top / 2, 1 - high, normal, sprite, light);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose at, Vec3 place, float u, float v, Vec3 normal, TextureAtlasSprite sprite, int light) {
        buffer.addVertex(at, (float) place.x, (float) place.y, (float) place.z).setColor(-1).setUv(sprite.getU(u), sprite.getV(v)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(at, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    /** Never in the world, only looked at. In the middle of a leap. */
    private Horse horse(Level level, int i) {
        if (this.horses[i] == null || this.horses[i].level() != level) {
            Horse horse = new Horse(EntityType.HORSE, level);
            horse.setVariant(COLOURS[i % COLOURS.length]);
            horse.walkAnimation.setSpeed(1);
            horse.walkAnimation.update(1, 1);
            this.horses[i] = horse;
        }
        return this.horses[i];
    }

    @Override
    public AABB getRenderBoundingBox(CarouselBlockEntity carousel) {
        return new AABB(carousel.getBlockPos()).inflate(CarouselBlockEntity.RADIUS, 0, CarouselBlockEntity.RADIUS).expandTowards(0, CarouselBlockEntity.HEIGHT, 0);
    }
}
