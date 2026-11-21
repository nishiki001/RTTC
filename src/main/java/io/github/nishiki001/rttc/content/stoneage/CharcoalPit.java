package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * The classic charcoal pit: stack logs, cover every outside face with dirt-like blocks (or sand, gravel, clay, stone),
 * leave one face open as the vent, and light the log behind it with flint and steel (or a fire charge).
 * All connected logs then smoulder into charcoal piles. Lighting a log that is not part of a covered pile behaves
 * like vanilla, except when the pile is clearly meant as a pit (some cover), where it explains the gap instead.
 */
public final class CharcoalPit {
    public static final int MAX_LOGS = 64;

    private CharcoalPit() {}

    /** Result of checking a pile; {@code gap} is the first uncovered outside position, if any. */
    public record Check(Set<BlockPos> logs, BlockPos gap, boolean tooBig, boolean anyCover) {
        public boolean ok() {
            return !tooBig && gap == null && !logs.isEmpty();
        }
    }

    public static Check check(Level level, BlockPos start, Direction vent) {
        Set<BlockPos> logs = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        logs.add(start);
        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (!logs.contains(n) && level.getBlockState(n).is(BlockTags.LOGS_THAT_BURN)) {
                    if (logs.size() >= MAX_LOGS) {
                        return new Check(logs, null, true, false);
                    }
                    logs.add(n);
                    queue.add(n);
                }
            }
        }
        BlockPos gap = null;
        boolean anyCover = false;
        for (BlockPos p : logs) {
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (logs.contains(n) || (p.equals(start) && d == vent)) {
                    continue;
                }
                if (level.getBlockState(n).is(ModTags.CHARCOAL_PIT_COVER)) {
                    anyCover = true;
                } else if (gap == null) {
                    gap = n;
                }
            }
        }
        return new Check(logs, gap, false, anyCover);
    }

    /** Turns every log of a checked pile into a smouldering pile. */
    public static void ignite(Level level, Set<BlockPos> logs) {
        var smouldering = ModBlocks.SMOULDERING_LOG_PILE.get().defaultBlockState();
        for (BlockPos p : logs) {
            level.setBlock(p, smouldering, Block.UPDATE_ALL);
        }
    }

    /** Game-bus listener: flint and steel or a fire charge used on a burnable log. */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        boolean flint = stack.is(Items.FLINT_AND_STEEL);
        if (!flint && !stack.is(Items.FIRE_CHARGE)) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Direction face = event.getFace();
        if (face == null || !level.getBlockState(pos).is(BlockTags.LOGS_THAT_BURN)) {
            return;
        }
        Check check = check(level, pos, face);
        Player player = event.getEntity();
        if (!check.ok()) {
            if (check.anyCover() || check.tooBig()) { // clearly meant as a pit: explain instead of setting fire
                if (!level.isClientSide) {
                    player.displayClientMessage(check.tooBig()
                            ? Component.translatable("message.rttc.charcoal_pit.too_big", MAX_LOGS)
                            : Component.translatable("message.rttc.charcoal_pit.gap",
                                    check.gap().getX(), check.gap().getY(), check.gap().getZ()), true);
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            }
            return;
        }
        if (!level.isClientSide) {
            ignite(level, check.logs());
            level.playSound(null, pos, flint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            if (flint) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
            } else if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            player.displayClientMessage(Component.translatable("message.rttc.charcoal_pit.lit", check.logs().size()), true);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
