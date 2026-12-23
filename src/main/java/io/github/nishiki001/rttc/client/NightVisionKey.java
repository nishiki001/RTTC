package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.nishiki001.rttc.content.gear.NightVision;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Switches the goggles or the Nova Helmet off and on. */
final class NightVisionKey {
    static final KeyMapping KEY = new KeyMapping("key.rttc.night_vision", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories.rttc");

    private NightVisionKey() {}

    static void onTick(ClientTickEvent.Post event) {
        while (KEY.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                PacketDistributor.sendToServer(new NightVision());
            }
        }
    }
}
