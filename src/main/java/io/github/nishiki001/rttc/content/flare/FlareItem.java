package io.github.nishiki001.rttc.content.flare;

import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** Goes where one looks. A dispenser shoots it, too. */
public class FlareItem extends Item {
    static final int RED = 0xFFFF3A28;
    private static final int WAIT = 20;

    public FlareItem(Properties properties) {
        super(properties);
    }

    public static int colour(ItemStack stack) {
        return DyedItemColor.getOrDefault(stack, RED);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            Flare.shoot(server, player.getEyePosition().add(player.getLookAngle().scale(0.6)), player.getLookAngle(), colour(stack), SoundSource.PLAYERS);
            player.getCooldowns().addCooldown(this, WAIT);
            player.awardStat(Stats.ITEM_USED.get(this));
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> DispenserBlock.registerBehavior(ModItems.FLARE, new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                Position mouth = DispenserBlock.getDispensePosition(source);
                Flare.shoot(source.level(), new Vec3(mouth.x(), mouth.y(), mouth.z()), new Vec3(source.state().getValue(DispenserBlock.FACING).step()), colour(stack), SoundSource.BLOCKS);
                stack.shrink(1);
                return stack;
            }

            @Override
            protected void playSound(BlockSource source) {}
        }));
    }
}
