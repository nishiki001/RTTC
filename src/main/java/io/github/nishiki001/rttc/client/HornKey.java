package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.nishiki001.rttc.content.rail.Horn;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Sounds the horn of the train or car. */
final class HornKey {
    static final KeyMapping KEY = new KeyMapping("key.rttc.horn", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.rttc");

    private HornKey() {}

    static void onTick(ClientTickEvent.Post event) {
        while (KEY.consumeClick()) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isPassenger()) {
                PacketDistributor.sendToServer(new Horn());
            }
        }
    }
}
