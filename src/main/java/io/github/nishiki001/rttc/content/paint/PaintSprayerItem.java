package io.github.nishiki001.rttc.content.paint;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

/** Gives another colour to blocks that come in all of them. The dye in the other hand goes in first. */
public class PaintSprayerItem extends Item {
    /** Blocks for one dye, and at once while sneaking. */
    public static final int BLOCKS = 32, MOST = 64;
    private static final int BAR = 13;

    public PaintSprayerItem(Properties properties) {
        super(properties);
    }

    @Nullable
    private static Paint paint(ItemStack sprayer) {
        return sprayer.get(ModDataComponents.PAINT.get());
    }

    /** What the next block would be painted with: the dye in the other hand comes before what is left of another colour. */
    @Nullable
    private static DyeColor color(Player player, ItemStack sprayer) {
        DyeColor dye = DyeColor.getColor(player.getOffhandItem());
        Paint paint = paint(sprayer);
        return dye != null ? dye : paint == null ? null : paint.color();
    }

    /** Uses up the paint for one block, and a dye if there is no such paint. Returns whether there was any. */
    private static boolean use(Player player, ItemStack sprayer, DyeColor color) {
        if (player.hasInfiniteMaterials()) {
            return true;
        }
        Paint paint = paint(sprayer);
        int left = paint != null && paint.color() == color ? paint.left() : 0;
        if (left == 0) {
            if (DyeColor.getColor(player.getOffhandItem()) != color) {
                return false;
            }
            player.getOffhandItem().shrink(1);
            left = BLOCKS;
        }
        if (left > 1) {
            sprayer.set(ModDataComponents.PAINT.get(), new Paint(color, left - 1));
        } else {
            sprayer.remove(ModDataComponents.PAINT.get());
        }
        return true;
    }

    /** Comes before the block's own use, which a sneaking player wouldn't reach anyway. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player == null || context.getHand() != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        Block block = level.getBlockState(pos).getBlock();
        if (ColouredBlocks.in(block, DyeColor.WHITE) == null && ColouredBlocks.in(block, DyeColor.BLACK) == null) { // a chest should open, paint or not
            return InteractionResult.PASS;
        }
        DyeColor color = color(player, stack);
        if (color == null) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.rttc.paint_sprayer.empty"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (ColouredBlocks.in(block, color) == null) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            int painted = paint(server, player, stack, pos, context.getClickedFace(), color, player.isSecondaryUseActive() ? MOST : 1);
            if (painted > 0) {
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.PLAYERS, 0.8F, 1.3F);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** This block, and those of the same kind that touch it, until there are so many. */
    static int paint(ServerLevel level, Player player, ItemStack sprayer, BlockPos start, Direction face, DyeColor color, int most) {
        Block from = level.getBlockState(start).getBlock(), to = ColouredBlocks.in(from, color);
        if (to == null) {
            return 0;
        }
        LongSet seen = new LongOpenHashSet();
        Deque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start.asLong());
        queue.add(start);
        int painted = 0;
        while (!queue.isEmpty() && painted < most) {
            BlockPos pos = queue.remove();
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            if (chunk == null || !chunk.getBlockState(pos).is(from) || !isAllowed(level, player, sprayer, pos, face)) {
                continue;
            }
            if (!place(level, player, sprayer, pos, face, to.withPropertiesOf(chunk.getBlockState(pos)), color)) {
                break;
            }
            painted++;
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (seen.add(next.asLong())) {
                    queue.add(next);
                }
            }
        }
        return painted;
    }

    private static boolean isAllowed(ServerLevel level, Player player, ItemStack sprayer, BlockPos pos, Direction face) {
        return level.mayInteract(player, pos) && player.mayUseItemAt(pos, face, sprayer);
    }

    /** Returns false if the paint has run out, or somebody doesn't want it. */
    private static boolean place(ServerLevel level, Player player, ItemStack sprayer, BlockPos pos, Direction face, BlockState state, DyeColor color) {
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, pos);
        level.setBlock(pos, Block.updateFromNeighbourShapes(state, level, pos), Block.UPDATE_ALL); // cables have other neighbours now
        if (EventHooks.onBlockPlace(player, before, face) || !use(player, sprayer, color)) {
            before.restore(Block.UPDATE_ALL);
            return false;
        }
        Vec3 middle = Vec3.atCenterOf(pos);
        level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(color.getTextureDiffuseColor()).toVector3f(), 1), middle.x, middle.y, middle.z, 6, 0.4, 0.4, 0.4, 0);
        return true;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        DyeColor color = hand == InteractionHand.MAIN_HAND ? color(player, player.getMainHandItem()) : null;
        if (color == null || !(target instanceof Sheep sheep) || !sheep.isAlive() || sheep.isSheared() || sheep.getColor() == color) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide && use(player, player.getMainHandItem(), color)) { // stack is a copy in creative
            sheep.setColor(color);
            sheep.level().playSound(null, sheep, SoundEvents.DYE_USE, SoundSource.PLAYERS, 0.8F, 1.3F);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return paint(stack) != null;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        Paint paint = paint(stack);
        return paint == null ? 0 : Math.clamp(Math.ceilDiv(BAR * paint.left(), BLOCKS), 1, BAR);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return tint(stack);
    }

    /** Of the paint in its glass. */
    public static int tint(ItemStack stack) {
        Paint paint = paint(stack);
        return paint == null ? 0xFFB8C4C8 : paint.color().getTextureDiffuseColor();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Paint paint = paint(stack);
        lines.add((paint == null ? Component.translatable("message.rttc.paint_sprayer.empty")
                : Component.translatable("message.rttc.paint_sprayer.left", Component.translatable("color.minecraft." + paint.color().getName()), paint.left())).withStyle(ChatFormatting.GRAY));
    }
}
