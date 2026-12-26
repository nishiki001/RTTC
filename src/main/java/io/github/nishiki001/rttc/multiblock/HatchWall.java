package io.github.nishiki001.rttc.multiblock;

import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * What the wall around a hatch is made of: a hatch looks like most of the blocks that touch it, so it fits into every multiblock. It follows its neighbours like a fence does, and no controller has to
 * tell it.
 */
public enum HatchWall implements StringRepresentable {
    BRONZE_CASING(ModBlocks.BRONZE_CASING),
    MACHINE_CASING(ModBlocks.MACHINE_CASING),
    STEEL_CASING(ModBlocks.STEEL_CASING),
    ENCASED_ADOBE_BRICKS(ModBlocks.ENCASED_ADOBE_BRICKS),
    ENCASED_FIRE_BRICKS(ModBlocks.ENCASED_FIRE_BRICKS),
    ADOBE_BRICKS(ModBlocks.ADOBE_BRICKS),
    WAXED_ADOBE_BRICKS(ModBlocks.WAXED_ADOBE_BRICKS),
    KILN_BRICKS(ModBlocks.KILN_BRICKS),
    FIRE_BRICKS(ModBlocks.FIRE_BRICKS),
    TREATED_PLANKS(ModBlocks.TREATED_PLANKS),
    REACTOR_CASING(ModBlocks.REACTOR_CASING),
    TITANIUM_SHELL(ModBlocks.TITANIUM_SHELL),
    LIGHT_GRAY_CONCRETE(() -> Blocks.LIGHT_GRAY_CONCRETE),
    WHITE_CONCRETE(() -> Blocks.WHITE_CONCRETE);

    public static final EnumProperty<HatchWall> WALL = EnumProperty.create("wall", HatchWall.class);
    private static final HatchWall[] VALUES = values();

    private final Supplier<? extends Block> block;

    HatchWall(Supplier<? extends Block> block) {
        this.block = block;
    }

    public Block block() {
        return this.block.get();
    }

    /** The state of a hatch in this place. Loads no chunk. */
    public static BlockState fit(BlockState hatch, LevelReader level, BlockPos pos) {
        return fit(hatch, side -> level.hasChunkAt(pos.relative(side)) ? level.getBlockState(pos.relative(side)) : null);
    }

    /** The state of a hatch with these neighbours, which may be null. Without any wall it looks as it did. */
    public static BlockState fit(BlockState hatch, Function<Direction, BlockState> neighbours) {
        int[] touching = new int[VALUES.length];
        for (Direction side : Direction.values()) {
            BlockState there = neighbours.apply(side);
            for (HatchWall wall : VALUES) {
                if (there != null && there.is(wall.block())) {
                    touching[wall.ordinal()]++;
                    break;
                }
            }
        }
        HatchWall most = hatch.getValue(WALL);
        for (HatchWall wall : VALUES) {
            most = touching[wall.ordinal()] > touching[most.ordinal()] ? wall : most;
        }
        return hatch.setValue(WALL, most);
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
