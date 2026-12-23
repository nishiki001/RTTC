package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.gear.DivingHelmetItem;
import io.github.nishiki001.rttc.content.gear.JetpackItem;
import io.github.nishiki001.rttc.content.gear.PoweredArmorItem;
import io.github.nishiki001.rttc.registry.ModAttachments;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Flies the jetpack, and shows beside the hotbar how much is left in what is worn. */
final class WornGear {
    private static final int FROM_CENTRE = 120, STEP = 18, BOTTOM = 19; // right of the hotbar and the attack indicator

    private WornGear() {}

    static void onInput(MovementInputUpdateEvent event) {
        var player = event.getEntity();
        var input = event.getInput();
        boolean on = JetpackItem.fly(player, input.jumping, input.leftImpulse, input.forwardImpulse);
        if (on != player.getData(ModAttachments.JETS_ON)) {
            player.setData(ModAttachments.JETS_ON, on);
            PacketDistributor.sendToServer(new JetpackItem.Jets(on));
        }
    }

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || minecraft.player.isSpectator()) {
            return;
        }
        int x = g.guiWidth() / 2 + FROM_CENTRE;
        for (ItemStack worn : minecraft.player.getInventory().armor) {
            Item item = worn.getItem();
            if ((item instanceof PoweredArmorItem || item instanceof DivingHelmetItem) && worn.isBarVisible()) {
                g.renderItem(worn, x, g.guiHeight() - BOTTOM);
                g.renderItemDecorations(minecraft.font, worn, x, g.guiHeight() - BOTTOM);
                x += STEP;
            }
        }
    }
}
