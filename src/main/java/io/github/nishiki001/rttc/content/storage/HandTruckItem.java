package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModTags;
import io.github.nishiki001.rttc.kinetic.Digging;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/** Carries one block with everything in it, as long as it is in {@link ModTags#HAND_TRUCK}. Who has a loaded one with them is slow. */
public class HandTruckItem extends Item {
    /** In bytes, saved: more than a full chest needs, but it has to go to the player in one packet. */
    private static final int MOST = 262_144;
    private static final int SLOW_INTERVAL = 10, SLOW_TICKS = 30, SLOWNESS = 2;

    public HandTruckItem(Properties properties) {
        super(properties);
    }

    public static boolean isLoaded(ItemStack truck) {
        return truck.has(ModDataComponents.CARRIED_BLOCK);
    }

    /** Before the block gets the click, or the chest would open. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack truck, UseOnContext context) {
        Level level = context.getLevel();
        if (!isLoaded(truck) && !level.getBlockState(context.getClickedPos()).is(ModTags.HAND_TRUCK) || context.getPlayer() == null) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && context.getPlayer() instanceof ServerPlayer player) {
            String problem = !player.mayBuild() ? "not_allowed" : isLoaded(truck) ? setDown(server, player, truck, new BlockPlaceContext(context)) : pickUp(server, player, truck, context.getClickedPos());
            if (problem != null) {
                player.displayClientMessage(Component.translatable("message.rttc.hand_truck." + problem), true);
                return InteractionResult.FAIL;
            }
            level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8F, 0.7F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Returns what is wrong, or null. */
    @Nullable
    private static String pickUp(ServerLevel level, ServerPlayer player, ItemStack truck, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (holdsLoadedOne(level, pos)) {
            return "nested";
        }
        BlockEntity block = level.getBlockEntity(pos);
        CompoundTag contents = block == null ? null : block.saveWithId(level.registryAccess());
        if (contents != null && contents.sizeInBytes() > MOST) {
            return "too_heavy";
        }
        if (!Digging.isAllowed(level, pos, state, player)) {
            return "not_allowed";
        }
        level.removeBlockEntity(pos); // first, or it would drop what is in it
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        truck.set(ModDataComponents.CARRIED_BLOCK, alone(state).rotate(turn(player.getDirection(), Direction.NORTH)));
        if (contents != null) {
            truck.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(contents));
        }
        return null;
    }

    private static boolean holdsLoadedOne(ServerLevel level, BlockPos pos) {
        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        for (int i = 0; items != null && i < items.getSlots(); i++) {
            if (isLoaded(items.getStackInSlot(i))) {
                return true;
            }
        }
        return false;
    }

    /** Returns what is wrong, or null. */
    @Nullable
    private static String setDown(ServerLevel level, ServerPlayer player, ItemStack truck, BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState state = truck.get(ModDataComponents.CARRIED_BLOCK).rotate(turn(Direction.NORTH, player.getDirection()));
        if (!context.canPlace() || !state.canSurvive(level, pos) || !level.isUnobstructed(state, pos, CollisionContext.of(player))) {
            return "no_room";
        }
        if (!Digging.place(level, pos, state, player)) {
            return "not_allowed";
        }
        CustomData contents = truck.get(DataComponents.BLOCK_ENTITY_DATA);
        if (contents != null && level.getBlockEntity(pos) instanceof BlockEntity block) {
            block.loadWithComponents(contents.copyTag(), level.registryAccess());
            block.setChanged();
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
        truck.remove(ModDataComponents.CARRIED_BLOCK);
        truck.remove(DataComponents.BLOCK_ENTITY_DATA);
        return null;
    }

    /** Without what ties it to its old place. */
    private static BlockState alone(BlockState state) {
        return state.trySetValue(BlockStateProperties.CHEST_TYPE, ChestType.SINGLE).trySetValue(BlockStateProperties.WATERLOGGED, false).trySetValue(BlockStateProperties.OPEN, false);
    }

    private static Rotation turn(Direction from, Direction to) {
        return Rotation.values()[Math.floorMod(to.get2DDataValue() - from.get2DDataValue(), 4)];
    }

    @Override
    public void inventoryTick(ItemStack truck, Level level, Entity holder, int slot, boolean selected) {
        if (!level.isClientSide && level.getGameTime() % SLOW_INTERVAL == 0 && isLoaded(truck) && holder instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, SLOWNESS, false, false, true));
        }
    }

    @Override
    public Component getName(ItemStack truck) {
        return isLoaded(truck) ? Component.translatable("item.rttc.hand_truck.with", truck.get(ModDataComponents.CARRIED_BLOCK).getBlock().getName()) : super.getName(truck);
    }

    /** Not into a bundle or a shulker box, which would then hold many chests. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }
}
