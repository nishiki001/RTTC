package io.github.nishiki001.rttc.content.scrap;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** Right-click, and there is something in it. A dispenser opens it, too. */
public class ScrapBoxItem extends Item {
    public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("gameplay/scrap_box"));

    public ScrapBoxItem(Properties properties) {
        super(properties);
    }

    static List<ItemStack> open(ServerLevel level, Vec3 at) {
        return level.getServer().reloadableRegistries().getLootTable(LOOT)
                .getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, at).create(LootContextParamSets.CHEST));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack box = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            box.consume(1, player);
            open(server, player.position()).forEach(player.getInventory()::placeItemBackInInventory);
            player.awardStat(Stats.ITEM_USED.get(this));
            level.playSound(null, player.blockPosition(), SoundEvents.BARREL_OPEN, SoundSource.PLAYERS, 0.6F, 1.3F);
        }
        return InteractionResultHolder.sidedSuccess(box, level.isClientSide);
    }

    public static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> DispenserBlock.registerBehavior(ModItems.SCRAP_BOX, new DefaultDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                stack.shrink(1);
                open(source.level(), source.center()).forEach(item -> spawnItem(source.level(), item, 6, source.state().getValue(DispenserBlock.FACING), DispenserBlock.getDispensePosition(source)));
                return stack;
            }
        }));
    }
}
