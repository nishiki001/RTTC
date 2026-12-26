package io.github.nishiki001.rttc.content.cover;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** A thin plate that looks like a block, for one side of a pipe or cable. It closes that side, so that two pipes can lie next to each other. */
public class CoverItem extends Item {
    /** Of a block with a plate. */
    public static final int FROM_ONE = 8;
    /** How far from the middle an arm begins. */
    private static final double ARM = 4 / 16.0 + 1E-3;

    public CoverItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(Block block) {
        ItemStack stack = new ItemStack(ModItems.COVER.get());
        stack.set(ModDataComponents.COVER, block);
        return stack;
    }

    /** What it looks like. */
    public static Block block(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.COVER, Blocks.STONE);
    }

    /** Some to look at. All others are made the same way. */
    public static List<ItemStack> examples() {
        return Stream.of(Blocks.STONE, Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.OAK_PLANKS, Blocks.BRICKS, Blocks.GLASS).map(CoverItem::of).toList();
    }

    /** Only whole blocks, without anything in them. */
    public static boolean canLookLike(Block block) {
        BlockState state = block.defaultBlockState();
        return !state.hasBlockEntity() && state.getRenderShape() == RenderShape.MODEL && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)
                && (state.canOcclude() || state.is(Tags.Blocks.GLASS_BLOCKS));
    }

    /** Before the pipe opens its screen. On the side that was clicked, or when sneaking at the end of the arm that was clicked. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null || !PipeCovers.fitOn(level.getBlockState(pos)) || !player.mayUseItemAt(pos, context.getClickedFace(), stack)) {
            return InteractionResult.PASS;
        }
        Direction side = player.isSecondaryUseActive() ? arm(context) : context.getClickedFace();
        if (PipeCovers.isClosed(level, pos, side)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            PipeCovers.set(level, pos, side, block(stack));
            sound(level, pos, block(stack), true);
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static Direction arm(UseOnContext context) {
        Vec3 from = context.getClickLocation().subtract(Vec3.atCenterOf(context.getClickedPos()));
        Direction side = Direction.getNearest(from);
        return from.dot(Vec3.atLowerCornerOf(side.getNormal())) > ARM ? side : context.getClickedFace();
    }

    /** With a wrench. Whether there was one where the player has clicked. */
    public static boolean takeOff(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Map<Direction, Block> covers = PipeCovers.at(level, pos);
        Direction side = covers.isEmpty() ? null : clicked(context, covers);
        if (side == null) {
            return false;
        }
        if (!level.isClientSide) {
            PipeCovers.set(level, pos, side, null);
            sound(level, pos, covers.get(side), false);
            if (!context.getPlayer().hasInfiniteMaterials()) {
                Block.popResourceFromFace(level, pos, context.getClickedFace(), of(covers.get(side)));
            }
        }
        return true;
    }

    /** Its face, or an edge. */
    @Nullable
    private static Direction clicked(UseOnContext context, Map<Direction, Block> covers) {
        if (covers.containsKey(context.getClickedFace())) {
            return context.getClickedFace();
        }
        Vec3 from = context.getClickLocation().subtract(Vec3.atCenterOf(context.getClickedPos()));
        return covers.keySet().stream().filter(side -> from.dot(Vec3.atLowerCornerOf(side.getNormal())) >= 0.5 - PipeCovers.THICKNESS / 16.0).findFirst().orElse(null);
    }

    private static void sound(Level level, BlockPos pos, Block cover, boolean on) {
        SoundType sound = cover.defaultBlockState().getSoundType(level, pos, null);
        level.playSound(null, pos, on ? sound.getPlaceSound() : sound.getBreakSound(), SoundSource.BLOCKS, (sound.getVolume() + 1) / 2, sound.getPitch() * 1.2F);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.rttc.cover.of", block(stack).getName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.cover").withStyle(ChatFormatting.GRAY));
    }
}
