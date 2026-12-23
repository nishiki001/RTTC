package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** While it is switched on, items and experience nearby fly to whoever carries it. */
public class MagnetItem extends ChargedItem {
    public static final int CAPACITY = 100_000;
    /** In blocks. */
    static final double REACH = 7;
    /** For every thing it pulls, each time. */
    private static final int JOULES = 20, INTERVAL = 4, MOST = 64;
    private static final double SPEED = 0.45;
    /** Other mods put this on items that shouldn't be moved, such as those on their conveyor belts. */
    private static final String LEAVE_ALONE = "PreventRemoteMovement";

    public MagnetItem(Properties properties) {
        super(CAPACITY, properties);
    }

    private static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.MODE, 0) > 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean on = !isOn(stack);
            if (on) {
                stack.set(ModDataComponents.MODE, 1);
            } else {
                stack.remove(ModDataComponents.MODE);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.4F, on ? 1.2F : 0.8F);
            player.displayClientMessage(Component.translatable(on ? "item.rttc.magnet.on" : "item.rttc.magnet.off"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (!level.isClientSide && (level.getGameTime() + holder.getId()) % INTERVAL == 0 && isOn(stack) && holder instanceof Player player && player.isAlive() && !player.isSpectator()
                && !player.isShiftKeyDown()) {
            pull(stack, level, player);
        }
    }

    static void pull(ItemStack magnet, Level level, Player player) {
        AABB around = player.getBoundingBox().inflate(REACH);
        Vec3 target = player.position().add(0, player.getBbHeight() / 2, 0);
        List<Entity> things = level.getEntities(player, around, thing -> thing instanceof ExperienceOrb || thing instanceof ItemEntity item && wants(player, item));
        for (Entity thing : things.subList(0, Math.min(MOST, things.size()))) {
            if (!player.hasInfiniteMaterials() && EnergyItem.drain(magnet, JOULES) < JOULES) {
                return;
            }
            Vec3 way = target.subtract(thing.position());
            thing.setDeltaMovement(way.normalize().scale(Math.min(SPEED, way.length())).add(0, 0.06, 0)); // a little up, over edges
            thing.hasImpulse = true;
        }
    }

    /** Other mods mark what must stay on their belts. */
    public static boolean mayMove(ItemEntity item) {
        return !item.getPersistentData().getBoolean(LEAVE_ALONE);
    }

    /** Only what can be picked up and fits. */
    private static boolean wants(Player player, ItemEntity item) {
        Inventory inventory = player.getInventory();
        return !item.hasPickUpDelay() && mayMove(item) && (item.getTarget() == null || item.getTarget().equals(player.getUUID()))
                && (inventory.getFreeSlot() >= 0 || inventory.getSlotWithRemainingSpace(item.getItem()) >= 0);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isOn(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable(isOn(stack) ? "item.rttc.magnet.on" : "item.rttc.magnet.off").withStyle(ChatFormatting.GRAY));
    }
}
