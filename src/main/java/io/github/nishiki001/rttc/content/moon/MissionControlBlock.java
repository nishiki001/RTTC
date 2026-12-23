package io.github.nishiki001.rttc.content.moon;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The front of the launch pad. The rocket itself isn't made of blocks: it is put together here from what somebody brings. */
public class MissionControlBlock extends FacingElectricBlock implements MultiblockController {
    public static final int HEIGHT = Rocket.SMALL.padHeight;
    /** Small (5x5) and large (7x7) pads, in the order of {@link Rocket}. */
    public static final List<MultiblockPattern> SIZES = List.of(padPattern(5, 4, "AAHAA", "AFFFA", "AFRFA", "AACAA"),
            padPattern(7, 7, "AAHAHAA", "AFFFFFA", "AFFRFFA", "AAACAAA"));
    public static final MultiblockPattern PATTERN = SIZES.getFirst();

    private static MultiblockPattern padPattern(int width, int tower, String back, String inner, String middle, String front) {
        MultiblockPattern.Builder builder = MultiblockPattern.builder();
        String[] base = new String[width];
        base[0] = back;
        base[width - 1] = front;
        for (int row = 1; row < width - 1; row++) {
            base[row] = row == width / 2 ? middle : inner;
        }
        builder.layer(base);
        String clear = " " + ".".repeat(width - 2) + " ", empty = " ".repeat(width);
        String posts = "M" + " ".repeat(width - 2) + "M", tips = "B" + " ".repeat(width - 2) + "B";
        for (int y = 0; y <= tower; y++) {
            String[] layer = new String[width];
            layer[0] = y < tower ? posts : tips;
            layer[width - 1] = empty;
            for (int row = 1; row < width - 1; row++) {
                layer[row] = clear;
            }
            builder.layer(layer);
        }
        return builder.controller('C').block('A', ModBlocks.ASPHALT).block('F', ModBlocks.FIRE_BRICKS).block('R', ModBlocks.REACTOR_CASING)
                .block('H', ModBlocks.FLUID_HATCH).block('M', ModBlocks.MACHINE_CASING).block('B', () -> Blocks.IRON_BARS).clear('.').build();
    }

    public MissionControlBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(MissionControlBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return SIZES;
    }

    /** The block the rocket stands on. */
    public static BlockPos pad(BlockPos pos, Direction facing, Rocket rocket) {
        return pos.relative(facing.getOpposite(), rocket.padBack);
    }

    static boolean isHatch(BlockPos pos, Direction facing, Rocket rocket, BlockPos hatch) {
        BlockPos back = pos.relative(facing.getOpposite(), 2 * rocket.padBack);
        Direction side = facing.getClockWise();
        for (int offset : rocket.hatches) {
            if (hatch.equals(back.relative(side, offset))) {
                return true;
            }
        }
        return false;
    }

    static boolean isAnyHatch(BlockPos pos, Direction facing, BlockPos hatch) {
        for (Rocket rocket : Rocket.values()) {
            if (isHatch(pos, facing, rocket, hatch)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MissionControlBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof MissionControlBlockEntity control)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            control.look();
        }
        return MachineFilling.use(stack, level, player, hand, control.inlet(), control.items);
    }

    /** With an empty hand: what came back, a seat in the rocket, or how it is doing. Sneaking: the button. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof MissionControlBlockEntity control) {
            control.onOpen(player);
        }
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MissionControlBlockEntity control) {
            control.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
