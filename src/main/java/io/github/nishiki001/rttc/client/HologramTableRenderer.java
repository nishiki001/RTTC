package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.hologram.HologramTableBlock;
import io.github.nishiki001.rttc.content.hologram.HologramTableBlockEntity;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** The land as this player's game knows it, with the colours of maps. It is looked at again every two seconds, and only while somebody sees it. */
final class HologramTableRenderer implements BlockEntityRenderer<HologramTableBlockEntity> {
    private static final int CELLS = HologramTableBlock.CELLS, REFRESH = 40, DISTANCE = 32;
    /** In blocks: the model's width, where it begins, and how high a mountain may be. */
    private static final float WIDTH = 3, BOTTOM = 1.3F, HIGHEST = 1.8F, CELL = WIDTH / CELLS;
    /** A ravine or a cliff doesn't lift everything else: so many cells below the land at the table is the bottom. */
    private static final int DEEPEST = 10;
    private static final float LENS = 0.3F, LENS_HEIGHT = 0.82F, DOT = CELL * 0.9F;
    /** The light: its colour, and how much of it is in everything. */
    private static final int LIGHT = 0xFF66E0FF, ALPHA = 200;
    private static final float TINT = 0.4F;
    private static final int PLAYER = 0xFFFFFFFF, VEHICLE = 0xFFFFD030;

    /** Four corners for each face, and a colour for each face. */
    private record Model(long time, int scale, int lowest, float[] corners, int[] colours) {}

    private final Map<HologramTableBlockEntity, Model> models = new WeakHashMap<>();

    @Override
    public void render(HologramTableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = table.getBlockState();
        if (!state.getValue(HologramTableBlock.LIT)) {
            return;
        }
        Level level = table.getLevel();
        BlockPos middle = table.getBlockPos();
        int scale = HologramTableBlock.scale(state);
        Model model = this.models.get(table);
        if (model == null || model.scale != scale || level.getGameTime() - model.time >= REFRESH || level.getGameTime() < model.time) {
            model = model(level, middle, scale);
            this.models.put(table, model);
        }
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        Matrix4f at = pose.last().pose();
        VertexConsumer buffer = buffers.getBuffer(RenderType.debugQuads());
        for (int i = 0; i < model.corners.length; i += 3) {
            buffer.addVertex(at, model.corners[i], model.corners[i + 1], model.corners[i + 2]).setColor(model.colours[i / 12]);
        }
        dots(level, middle, model, partialTick, buffer, at);
        VertexConsumer beam = buffers.getBuffer(RenderType.lightning());
        float half = WIDTH / 2;
        for (int side = 0; side < 4; side++) {
            float x = side < 2 ? 1 : -1, z = side == 0 || side == 3 ? 1 : -1, nextX = side == 0 || side == 3 ? 1 : -1, nextZ = side < 2 ? -1 : 1;
            for (int face = 0; face < 2; face++) {
                float ax = face == 0 ? x : nextX, az = face == 0 ? z : nextZ, bx = face == 0 ? nextX : x, bz = face == 0 ? nextZ : z;
                beam.addVertex(at, ax * LENS, LENS_HEIGHT, az * LENS).setColor(FastColor.ARGB32.color(140, LIGHT));
                beam.addVertex(at, bx * LENS, LENS_HEIGHT, bz * LENS).setColor(FastColor.ARGB32.color(140, LIGHT));
                beam.addVertex(at, bx * half, BOTTOM, bz * half).setColor(FastColor.ARGB32.color(50, LIGHT));
                beam.addVertex(at, ax * half, BOTTOM, az * half).setColor(FastColor.ARGB32.color(50, LIGHT));
            }
        }
        pose.popPose();
    }

    /** Players, and everything one can ride in. */
    private static void dots(Level level, BlockPos middle, Model model, float partialTick, VertexConsumer buffer, Matrix4f at) {
        double reach = CELLS / 2.0 * model.scale;
        AABB land = new AABB(middle.getX() - reach, level.getMinBuildHeight(), middle.getZ() - reach, middle.getX() + reach, level.getMaxBuildHeight(), middle.getZ() + reach);
        for (Entity entity : level.getEntities((Entity) null, land, e -> e instanceof VehicleEntity || e instanceof Player player && !player.isSpectator() && !player.isInvisible())) {
            Vec3 place = entity.getPosition(partialTick);
            if (place.x < land.minX || place.x >= land.maxX || place.z < land.minZ || place.z >= land.maxZ) {
                continue;
            }
            float x = (float) (place.x - middle.getX()) / model.scale * CELL, z = (float) (place.z - middle.getZ()) / model.scale * CELL;
            float y = BOTTOM + Mth.clamp((float) (place.y - model.lowest) / model.scale * CELL, 0, HIGHEST);
            cube(buffer, at, x, y, z, entity instanceof Player ? PLAYER : VEHICLE);
        }
    }

    private static void cube(VertexConsumer buffer, Matrix4f at, float x, float y, float z, int colour) {
        FloatArrayList corners = new FloatArrayList(60);
        float a = x - DOT / 2, b = x + DOT / 2, c = z - DOT / 2, d = z + DOT / 2, top = y + DOT;
        face(corners, a, top, c, a, top, d, b, top, d, b, top, c);
        wall(corners, a, c, b, c, y, top);
        wall(corners, a, d, b, d, y, top);
        wall(corners, a, c, a, d, y, top);
        wall(corners, b, c, b, d, y, top);
        for (int i = 0; i < corners.size(); i += 3) {
            buffer.addVertex(at, corners.getFloat(i), corners.getFloat(i + 1), corners.getFloat(i + 2)).setColor(i < 12 ? colour : shade(colour, 0.8F));
        }
    }

    /** A square for the top of each cell, and a wall down to every neighbour that is lower. */
    private static Model model(Level level, BlockPos middle, int scale) {
        int[] heights = new int[CELLS * CELLS], colours = new int[CELLS * CELLS];
        Arrays.fill(heights, Integer.MIN_VALUE);
        int lowest = Integer.MAX_VALUE;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < heights.length; i++) {
            pos.set(middle.getX() + (i % CELLS - CELLS / 2) * scale, 0, middle.getZ() + (i / CELLS - CELLS / 2) * scale);
            LevelChunk chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
            if (chunk == null) {
                continue;
            }
            int height = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
            MapColor colour = MapColor.NONE;
            for (pos.setY(height); colour == MapColor.NONE && pos.getY() >= level.getMinBuildHeight(); pos.move(0, -1, 0)) {
                colour = chunk.getBlockState(pos).getMapColor(level, pos);
            }
            if (colour != MapColor.NONE) {
                heights[i] = height + 1;
                colours[i] = FastColor.ARGB32.color(ALPHA, FastColor.ARGB32.lerp(TINT, 0xFF000000 | colour.col, LIGHT));
                lowest = Math.min(lowest, height);
            }
        }
        int here = heights[(CELLS + 1) * CELLS / 2];
        lowest = here == Integer.MIN_VALUE ? lowest : Math.max(lowest, here - DEEPEST * scale);
        FloatArrayList corners = new FloatArrayList(heights.length * 24);
        IntArrayList faces = new IntArrayList(heights.length * 2);
        for (int i = 0; i < heights.length; i++) {
            if (heights[i] == Integer.MIN_VALUE) {
                continue;
            }
            int column = i % CELLS, row = i / CELLS;
            float x = (column - CELLS / 2) * CELL, z = (row - CELLS / 2) * CELL, y = height(heights[i], lowest, scale);
            face(corners, x, y, z, x, y, z + CELL, x + CELL, y, z + CELL, x + CELL, y, z);
            faces.add(colours[i]);
            float north = row == 0 ? BOTTOM : height(heights[i - CELLS], lowest, scale), south = row == CELLS - 1 ? BOTTOM : height(heights[i + CELLS], lowest, scale);
            float west = column == 0 ? BOTTOM : height(heights[i - 1], lowest, scale), east = column == CELLS - 1 ? BOTTOM : height(heights[i + 1], lowest, scale);
            if (north < y) {
                wall(corners, x, z, x + CELL, z, north, y);
                faces.add(shade(colours[i], 0.8F));
            }
            if (south < y) {
                wall(corners, x, z + CELL, x + CELL, z + CELL, south, y);
                faces.add(shade(colours[i], 0.8F));
            }
            if (west < y) {
                wall(corners, x, z, x, z + CELL, west, y);
                faces.add(shade(colours[i], 0.6F));
            }
            if (east < y) {
                wall(corners, x + CELL, z, x + CELL, z + CELL, east, y);
                faces.add(shade(colours[i], 0.6F));
            }
        }
        return new Model(level.getGameTime(), scale, lowest, corners.toFloatArray(), faces.toIntArray());
    }

    /** Where the top of a cell is; the bottom if nothing is known about it. */
    private static float height(int height, int lowest, int scale) {
        return height == Integer.MIN_VALUE ? BOTTOM : BOTTOM + Mth.clamp((float) (height - lowest) / scale * CELL, CELL / 2, HIGHEST);
    }

    private static void wall(FloatArrayList corners, float x1, float z1, float x2, float z2, float bottom, float top) {
        face(corners, x1, bottom, z1, x1, top, z1, x2, top, z2, x2, bottom, z2);
    }

    private static void face(FloatArrayList corners, float... twelve) {
        corners.addElements(corners.size(), twelve);
    }

    private static int shade(int colour, float light) {
        return FastColor.ARGB32.color(FastColor.ARGB32.alpha(colour), (int) (FastColor.ARGB32.red(colour) * light), (int) (FastColor.ARGB32.green(colour) * light), (int) (FastColor.ARGB32.blue(colour) * light));
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(HologramTableBlockEntity table) {
        return new AABB(table.getBlockPos()).inflate(1, 0, 1).expandTowards(0, BOTTOM + HIGHEST, 0);
    }
}
