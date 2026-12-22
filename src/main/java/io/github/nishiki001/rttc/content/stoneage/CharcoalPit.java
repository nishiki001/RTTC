package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * leave one face open as the vent, and light the log behind it with a fire starter, flint and steel or a fire charge.
 * All connected logs then smoulder into charcoal piles. Lighting a log that is not part of a covered pile behaves
 * like vanilla; only a pile that is already at least 75% covered gets an explanation of the gap instead of fire.
 */
public final class CharcoalPit {
    public static final int MAX_LOGS = 64;

    private CharcoalPit() {}

    /** Share of outer faces that must already be covered before we treat a pile as a pit attempt. */
    public static final double INTENT_COVERED = 0.75;

    /**
     * Result of checking a pile. {@code gap} is the first uncovered outside position, if any; {@code covered} is the
     * share of outer faces (vent excluded) that are covered.
     */
    public record Check(Set<BlockPos> logs, BlockPos gap, boolean tooBig, double covered) {
        public boolean ok() {
            return !tooBig && gap == null && !logs.isEmpty();
        }

        /** Clearly meant as a pit (mostly covered) but not quite finished: explain the gap instead of setting fire. */
        public boolean looksLikePit() {
            return !tooBig && covered >= INTENT_COVERED;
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
                if (!logs.contains(n) && level.isLoaded(n) && level.getBlockState(n).is(BlockTags.LOGS_THAT_BURN)) {
                    if (logs.size() >= MAX_LOGS) {
                        return new Check(logs, null, true, 0);
                    }
                    logs.add(n);
                    queue.add(n);
                }
            }
        }
        BlockPos gap = null;
        int faces = 0, covered = 0;
        for (BlockPos p : logs) {
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (logs.contains(n) || (p.equals(start) && d == vent)) {
                    continue;
                }
                faces++;
                if (level.isLoaded(n) && level.getBlockState(n).is(ModTags.CHARCOAL_PIT_COVER)) {
                    covered++;
                } else if (gap == null) {
                    gap = n;
                }
            }
        }
        return new Check(logs, gap, false, faces == 0 ? 1 : covered / (double) faces);
    }

    /** Turns every log of a checked pile into a smouldering pile. */
    public static void ignite(Level level, Set<BlockPos> logs) {
        var smouldering = ModBlocks.SMOULDERING_LOG_PILE.get().defaultBlockState();
        for (BlockPos p : logs) {
            level.setBlock(p, smouldering, Block.UPDATE_ALL);
        }
    }

    /** Game-bus listener: a fire starter, flint and steel or a fire charge used on a burnable log. */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        boolean lighter = FireStarterItem.isLighter(stack);
        if (!lighter && !stack.is(Items.FIRE_CHARGE)) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Direction face = event.getFace();
        if (face == null || !level.getBlockState(pos).is(BlockTags.LOGS_THAT_BURN)) {
            return;
        }
        Player player = event.getEntity();
        // the vent must be open, and the player must be allowed to use items here (spawn protection, adventure mode)
        if (!level.getBlockState(pos.relative(face)).canBeReplaced() || !player.mayUseItemAt(pos.relative(face), face, stack)) {
            return;
        }
        Check check = check(level, pos, face);
        if (!check.ok()) {
            if (check.looksLikePit()) { // mostly covered: explain the gap instead of setting fire
                if (!level.isClientSide) {
                    player.displayClientMessage(Component.translatable("message.rttc.charcoal_pit.gap",
                            check.gap().getX(), check.gap().getY(), check.gap().getZ()), true);
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            }
            return; // a tree, a cabin, a lone log or a huge pile: vanilla behaviour (fire)
        }
        if (level instanceof ServerLevel server) {
            boolean lights = true;
            if (lighter) {
                lights = FireStarterItem.strike(server, pos.relative(face).getCenter(), stack, player,
                        item -> player.onEquippedItemBroken(item, LivingEntity.getSlotForHand(event.getHand())));
            } else {
                level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
                stack.consume(1, player);
            }
            if (lights) {
                ignite(level, check.logs());
                player.displayClientMessage(Component.translatable("message.rttc.charcoal_pit.lit", check.logs().size()), true);
            }
        }
        // cancelled even if the fire starter failed, or it would try again as a normal item and set the pit on fire
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }
}
