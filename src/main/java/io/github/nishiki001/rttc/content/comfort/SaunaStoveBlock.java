package io.github.nishiki001.rttc.content.comfort;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.moon.AirRoom;
import io.github.nishiki001.rttc.registry.ModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Hot stones over a fire, warmed as a {@link HotTubBlock} is. Water on them fills a closed room with steam for a while, and only then it does anything.
 * How long somebody has sweated is how long their Sauna Heat lasts, so nothing has to be counted.
 */
public class SaunaStoveBlock extends Block {
    /** How many more puffs of steam there will be. */
    public static final IntegerProperty STEAM = IntegerProperty.create("steam", 0, 15);
    /** Ticks from one puff to the next, and how much each one adds to the heat. */
    static final int PUFF = 40;
    private static final int WARMER = 100, HOTTEST = 1200;
    /** Whoever is so hot, 20 seconds of steam, gets something out of cold water. */
    static final int ENOUGH = 600;
    /** In blocks of air. */
    private static final int LARGEST_ROOM = 150;
    private static final int LOOKS = 10, FRESH = 6000;

    public SaunaStoveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(STEAM, 0));
    }

    @Override
    protected MapCodec<SaunaStoveBlock> codec() {
        return simpleCodec(SaunaStoveBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STEAM);
    }

    private static boolean isHot(Level level, BlockPos pos) {
        return HotTubBlock.warms(level.getBlockState(pos.below()));
    }

    /** A ladle is enough, so the bucket stays full. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.WATER_BUCKET)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level instanceof ServerLevel server) {
            if (!isHot(level, pos)) {
                player.displayClientMessage(Component.translatable("message.rttc.sauna_stove.cold"), true);
            } else if (!AirRoom.find(server, pos.above(), LARGEST_ROOM).closed()) {
                player.displayClientMessage(Component.translatable("message.rttc.sauna_stove.open", LARGEST_ROOM), true);
            } else {
                level.setBlock(pos, state.setValue(STEAM, 15), UPDATE_CLIENTS);
                level.scheduleTick(pos, this, PUFF);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 0.8F);
                server.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 30, 0.3, 0.2, 0.3, 0.05);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.rttc.sauna_stove." + (isHot(level, pos) ? "hot" : "cold")), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** One puff. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STEAM) == 0) {
            return;
        }
        AirRoom.Result room = isHot(level, pos) ? AirRoom.find(level, pos.above(), LARGEST_ROOM) : null;
        if (room == null || !room.closed()) { // a door is open to nowhere, or the fire is out
            level.setBlock(pos, state.setValue(STEAM, 0), UPDATE_CLIENTS);
            return;
        }
        for (Player player : level.players()) {
            if (!player.isSpectator() && room.blocks().contains(BlockPos.containing(player.getEyePosition()).asLong())) {
                MobEffectInstance heat = player.getEffect(ModMobEffects.SAUNA_HEAT);
                player.addEffect(new MobEffectInstance(ModMobEffects.SAUNA_HEAT, Math.min(HOTTEST, (heat == null ? 0 : heat.getDuration()) + WARMER), 0, true, false, true));
            }
        }
        level.setBlock(pos, state.setValue(STEAM, state.getValue(STEAM) - 1), UPDATE_CLIENTS);
        level.scheduleTick(pos, this, PUFF);
    }

    /** From the heat into cold water or snow. */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % LOOKS != 0) {
            return;
        }
        MobEffectInstance heat = player.getEffect(ModMobEffects.SAUNA_HEAT);
        if (heat == null || heat.getDuration() < ENOUGH) {
            return;
        }
        BlockState at = player.level().getBlockState(player.blockPosition());
        if (at.getFluidState().is(FluidTags.WATER) || at.is(Blocks.POWDER_SNOW)) {
            player.removeEffect(ModMobEffects.SAUNA_HEAT);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, FRESH));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, FRESH));
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, FRESH, 1));
            player.displayClientMessage(Component.translatable("message.rttc.sauna_stove.fresh"), true);
            player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 0.6F, 1);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(STEAM) > 0) {
            for (int i = 0; i < 14; i++) {
                level.addParticle(ParticleTypes.CLOUD, pos.getX() + random.nextDouble(), pos.getY() + 1.1, pos.getZ() + random.nextDouble(),
                        (random.nextDouble() - 0.5) * 0.25, 0.08 + random.nextDouble() * 0.08, (random.nextDouble() - 0.5) * 0.25);
                BlockPos haze = pos.offset(random.nextInt(7) - 3, random.nextInt(3), random.nextInt(7) - 3);
                if (level.getBlockState(haze).isAir() && !level.canSeeSky(haze)) {
                    level.addParticle(ParticleTypes.CLOUD, haze.getX() + random.nextDouble(), haze.getY() + random.nextDouble(), haze.getZ() + random.nextDouble(), 0, 0.01, 0);
                }
            }
        } else if (random.nextInt(8) == 0 && isHot(level, pos)) {
            level.playLocalSound(pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.5F, 1, false);
        }
    }
}
