package io.github.nishiki001.rttc.content.telescope;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** On a clear night it shows another world, and finds a ruin there for a compass. Clients open its picture themselves. */
public class TelescopeBlock extends TurnableBlock {
    public static final EnumProperty<Planet> TARGET = EnumProperty.create("target", Planet.class);
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 16, 14);
    /** In the squares of the grid that vanilla spreads ruins over; and ticks until a player can look for another. */
    private static final int FAR = 8, PAUSE = 100;

    public TelescopeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(TARGET, Planet.MOON));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(TelescopeBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TARGET);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Why nothing can be seen, or null. Also on the client. */
    @Nullable
    public static Component problem(Level level, BlockPos pos) {
        float time = level.getTimeOfDay(1);
        String problem = !level.dimensionType().natural() ? "not_here" : !level.canSeeSky(pos.above()) ? "roof" : time < 0.26F || time > 0.74F ? "day" : level.isRaining() ? "clouds" : null;
        return problem == null ? null : Component.translatable("message.rttc.telescope." + problem);
    }

    /** With an empty hand: to look, or, sneaking, to turn it to the next world. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            if (player.isSecondaryUseActive()) {
                BlockState turned = state.cycle(TARGET);
                level.setBlockAndUpdate(pos, turned);
                level.playSound(null, pos, SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 1, 0.8F);
                player.displayClientMessage(Component.translatable("message.rttc.telescope.target", turned.getValue(TARGET).title()), true);
            } else if (problem(level, pos) instanceof Component problem) {
                player.displayClientMessage(problem, true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.COMPASS) || stack.has(DataComponents.LODESTONE_TRACKER) || player.getCooldowns().isOnCooldown(Items.COMPASS)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server) {
            Component problem = problem(level, pos);
            Planet planet = state.getValue(TARGET);
            BlockPos ruin = problem == null ? find(server.getServer().getLevel(planet.level), planet, pos) : null;
            if (problem == null) {
                player.getCooldowns().addCooldown(Items.COMPASS, PAUSE); // the search takes longest when it finds nothing
            }
            if (ruin == null) {
                player.displayClientMessage(problem != null ? problem : Component.translatable("message.rttc.telescope.nothing"), true);
                return ItemInteractionResult.CONSUME;
            }
            stack.consume(1, player);
            player.getInventory().placeItemBackInInventory(compass(planet, ruin));
            level.playSound(null, pos, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1, 1);
            player.displayClientMessage(Component.translatable("message.rttc.telescope.found", planet.title()), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The closest one that no other compass points to, as vanilla does it for treasure maps. Rockets land at the coordinates they start from. */
    @Nullable
    static BlockPos find(@Nullable ServerLevel there, Planet planet, BlockPos around) {
        Optional<Holder.Reference<Structure>> ruin = there == null ? Optional.empty() : there.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(planet.ruin());
        Pair<BlockPos, Holder<Structure>> found = ruin.map(r -> there.getChunkSource().getGenerator().findNearestMapStructure(there, HolderSet.direct(r), around, FAR, true)).orElse(null);
        return found == null ? null : found.getFirst();
    }

    static ItemStack compass(Planet planet, BlockPos ruin) {
        ItemStack compass = new ItemStack(Items.COMPASS);
        compass.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(planet.level, ruin)), false));
        compass.set(DataComponents.ITEM_NAME, Component.translatable("item.rttc.star_compass", planet.title()));
        compass.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(ruin.getX() + ", " + ruin.getZ()))));
        return compass;
    }
}
