package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.content.electric.FlashPayload;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** A handful to throw. A dispenser shoots it much further. */
public class ConfettiItem extends Item {
    /** Blocks a tick. */
    private static final double THROWN = 0.5, SHOT = 1.3;
    private static final int WAIT = 8;

    public ConfettiItem(Properties properties) {
        super(properties);
    }

    /** speed is in blocks a tick. */
    public static void burst(ServerLevel level, Vec3 from, Vec3 speed, SoundSource source) {
        FlashPayload.send(level, from, from.add(speed), FlashPayload.Look.CONFETTI);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.FIREWORK_ROCKET_BLAST, source, 0.8F, 1.5F + level.random.nextFloat() * 0.3F);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack confetti = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            Vec3 look = player.getLookAngle();
            burst(server, player.getEyePosition().add(look.scale(0.6)), look.scale(THROWN), SoundSource.PLAYERS);
            player.getCooldowns().addCooldown(this, WAIT);
            player.awardStat(Stats.ITEM_USED.get(this));
            confetti.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(confetti, level.isClientSide);
    }

    public static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> DispenserBlock.registerBehavior(ModItems.CONFETTI, new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                stack.shrink(1);
                Position mouth = DispenserBlock.getDispensePosition(source);
                burst(source.level(), new Vec3(mouth.x(), mouth.y(), mouth.z()), new Vec3(source.state().getValue(DispenserBlock.FACING).step()).scale(SHOT), SoundSource.BLOCKS);
                return stack;
            }

            @Override
            protected void playSound(BlockSource source) {}
        }));
    }
}
