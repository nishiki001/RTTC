package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.GathererBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Does what a player does with a right-click, through NeoForge's fake player, so other mods and claims get the same events. It only uses its item: what a block or a
 * villager does for an empty hand (levers, beds, trading) would leave them waiting for a player who isn't there.
 */
public class MechanicalHandBlockEntity extends GathererBlockEntity implements Panelled {
    public static final int POWER = 200;
    /** In ticks at 1 rad/s, and after there was nothing to do. */
    private static final int WORK = 20, REST = 40, CHECK = 4;
    private static final int REACH = 2, MOST_ENTITIES = 8;
    /** One of our own: its pockets are emptied after each use, and those of the shared one may hold something of another mod. */
    private static final GameProfile PROFILE = new GameProfile(UUID.nameUUIDFromBytes("rttc:mechanical_hand".getBytes(StandardCharsets.UTF_8)), "[Mechanical Hand]");

    private int progress, rest;
    private boolean stopped;

    public final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !stack.is(Items.LEAD); // it would tie animals to nobody
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public MechanicalHandBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MECHANICAL_HAND.get(), pos, state, POWER);
    }

    private Direction facing() {
        return getBlockState().getValue(ArmBlock.FACING);
    }

    @Override
    public Direction outlet() {
        return facing().getOpposite();
    }

    @Override
    protected boolean isReady() {
        return !this.stopped && this.rest == 0 && !this.items.getStackInSlot(0).isEmpty();
    }

    @Nullable
    @Override
    public Component details() {
        ItemStack stack = this.items.getStackInSlot(0);
        return stack.isEmpty() ? null : Component.translatable("message.rttc.block_placer.holds", stack.getCount(), stack.getHoverName());
    }

    @Nullable
    @Override
    public Component problem() {
        return this.stopped ? Component.translatable("message.rttc.kinetic.signal")
                : this.items.getStackInSlot(0).isEmpty() ? Component.translatable("message.rttc.mechanical_hand.empty") : super.problem();
    }

    @Override
    protected void look(ServerLevel level) {
        this.rest = Math.max(0, this.rest - 1);
        if ((level.getGameTime() + this.worldPosition.asLong()) % CHECK == 0) {
            this.stopped = level.hasNeighborSignal(this.worldPosition);
        }
    }

    @Override
    protected void work(ServerLevel level) {
        KineticNetwork network = isReady() ? KineticNetworks.at(level, this.worldPosition) : null;
        if (network == null) {
            this.progress = 0;
            return;
        }
        this.progress += network.speed();
        if (this.progress >= WORK) {
            this.progress = 0;
            if (!use(level)) {
                this.rest = REST;
            }
        }
    }

    /** Lends its item to the player, and takes back what they have afterwards. Returns whether something was done. */
    private boolean use(ServerLevel level) {
        BlockPos front = this.worldPosition.relative(facing()), beyond = front.relative(facing());
        if (KineticNetworks.loadedChunk(level, front) == null || KineticNetworks.loadedChunk(level, beyond) == null) {
            return false;
        }
        BlockPos target = level.isEmptyBlock(front) ? beyond : front;
        FakePlayer player = player(level);
        ItemStack held = this.items.getStackInSlot(0).copy();
        this.items.setStackInSlot(0, ItemStack.EMPTY); // whatever happens to this block now, it can't be there twice
        player.setItemInHand(InteractionHand.MAIN_HAND, held.copy());
        boolean done = false;
        List<ItemStack> got = new ArrayList<>();
        try {
            done = useOnEntity(level, player, front, target) || useOnBlock(level, player, target);
        } finally {
            player.stopUsingItem();
            player.getCooldowns().removeCooldown(held.getItem()); // time stands still for this player
            Inventory pockets = player.getInventory();
            for (int slot = 0; slot < pockets.getContainerSize(); slot++) {
                ItemStack stack = pockets.removeItemNoUpdate(slot);
                if (slot == pockets.selected && ItemStack.isSameItem(stack, held) && !isRemoved()) {
                    stack = this.items.insertItem(0, stack, false);
                }
                if (!stack.isEmpty()) {
                    got.add(stack);
                }
            }
        }
        if (isRemoved()) {
            got.forEach(stack -> Block.popResource(level, this.worldPosition, stack));
        } else if (!got.isEmpty()) {
            put(level, got);
        }
        return done;
    }

    /** With its eyes where the hand is. */
    private FakePlayer player(ServerLevel level) {
        FakePlayer player = FakePlayerFactory.get(level, PROFILE);
        if (player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) {
            player.setGameMode(GameType.SURVIVAL); // it starts with that of the world, and in creative nothing is used up
        }
        player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).setBaseValue(REACH);
        Vec3 eyes = Vec3.atCenterOf(this.worldPosition).relative(facing(), 0.51);
        player.setPos(eyes.x, eyes.y - player.getEyeHeight(), eyes.z);
        player.setYRot(facing().toYRot());
        player.setXRot(facing() == Direction.DOWN ? 90 : facing() == Direction.UP ? -90 : 0);
        return player;
    }

    private static boolean useOnEntity(ServerLevel level, FakePlayer player, BlockPos front, BlockPos target) {
        List<Entity> found = level.getEntities(player, AABB.encapsulatingFullBlocks(front, target), entity -> entity.isAlive() && !(entity instanceof Player) && !(entity instanceof Merchant));
        for (Entity entity : found.subList(0, Math.min(found.size(), MOST_ENTITIES))) {
            if (player.interactOn(entity, InteractionHand.MAIN_HAND).consumesAction()) {
                return true;
            }
        }
        return false;
    }

    /** In the order of {@link ServerPlayerGameMode#useItemOn}, but without what the block does for an empty hand. If nothing happens, the item is used by itself. */
    private boolean useOnBlock(ServerLevel level, FakePlayer player, BlockPos target) {
        BlockState state = level.getBlockState(target);
        if (!level.mayInteract(player, target)) {
            return false;
        }
        if (!state.isAir()) {
            Direction side = facing().getOpposite();
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(target).relative(side, 0.5), side, target, false);
            PlayerInteractEvent.RightClickBlock event = CommonHooks.onRightClickBlock(player, InteractionHand.MAIN_HAND, target, hit);
            if (event.isCanceled()) {
                return event.getCancellationResult().consumesAction();
            }
            UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
            InteractionResult result = event.getUseItem().isFalse() ? InteractionResult.PASS : player.getMainHandItem().onItemUseFirst(context);
            if (result == InteractionResult.PASS && !event.getUseBlock().isFalse()) {
                result = state.useItemOn(player.getMainHandItem(), level, player, InteractionHand.MAIN_HAND, hit).result();
            }
            if (result == InteractionResult.PASS && !event.getUseItem().isFalse()) {
                result = player.getMainHandItem().useOn(context);
            }
            if (result != InteractionResult.PASS || event.getUseItem().isFalse()) {
                return result.consumesAction();
            }
        }
        return player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND).consumesAction() && !player.isUsingItem(); // food and bows take longer than a click
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this).in(this.items, 0);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.STONE;
    }
}
