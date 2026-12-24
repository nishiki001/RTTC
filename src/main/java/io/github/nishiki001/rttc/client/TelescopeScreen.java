package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.telescope.TelescopeBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** What somebody sees through a {@link TelescopeBlock}: the world it points to, and what is known about it. */
final class TelescopeScreen extends Screen {
    private static final ResourceLocation SCOPE = RTTC.id("textures/environment/telescope.png");
    private static final int SPACE = 0xFF05060C, BLACK = 0xFF000000, STARS = 70, SIZE = 32, WIDE = 150;
    private final Planet planet;
    private float shown;

    private TelescopeScreen(Planet planet) {
        super(Component.translatable("gui.rttc.telescope." + planet.getSerializedName()));
        this.planet = planet;
    }

    static void onUse(PlayerInteractEvent.RightClickBlock event) {
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (event.getLevel().isClientSide && state.getBlock() instanceof TelescopeBlock && event.getEntity().getMainHandItem().isEmpty() && !event.getEntity().isSecondaryUseActive()
                && Minecraft.getInstance().screen == null && TelescopeBlock.problem(event.getLevel(), event.getPos()) == null) {
            event.getEntity().playSound(SoundEvents.SPYGLASS_USE, 1, 1);
            Minecraft.getInstance().setScreen(new TelescopeScreen(state.getValue(TelescopeBlock.TARGET)));
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.shown += partialTick;
        graphics.fill(0, 0, this.width, this.height, SPACE);
        int round = Math.min(this.width, this.height), left = (this.width - round) / 2, top = (this.height - round) / 2;
        RandomSource random = RandomSource.create(this.planet.ordinal());
        for (int i = 0; i < STARS; i++) {
            int x = left + random.nextInt(round), y = top + random.nextInt(round), grey = 90 + random.nextInt(150);
            graphics.fill(x, y, x + 1, y + 1, 0xFF000000 | grey << 16 | grey << 8 | grey);
        }
        int size = Math.max(1, round / 2 / SIZE) * SIZE; // whole pixels
        int x = this.width / 2 - size / 2 + Math.round(3 * Mth.sin(this.shown / 90)), y = top + round / 3 - size / 2 + Math.round(2 * Mth.cos(this.shown / 70));
        graphics.blit(RTTC.id("textures/environment/telescope_" + this.planet.getSerializedName() + ".png"), x, y, size, size, 0, 0, SIZE, SIZE, SIZE, SIZE);
        graphics.blit(SCOPE, left, top, 0, 0, round, round, round, round);
        graphics.fill(0, 0, left, this.height, BLACK);
        graphics.fill(left + round, 0, this.width, this.height, BLACK);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int y = this.height / 2 + Math.min(this.width, this.height) / 9;
        graphics.drawCenteredString(this.font, this.title, this.width / 2, y, 0xFFE080);
        y += 14;
        for (FormattedCharSequence line : this.font.split(Component.translatable("gui.rttc.telescope." + this.planet.getSerializedName() + ".text"), WIDE)) {
            graphics.drawCenteredString(this.font, line, this.width / 2, y, 0xD8D8D8);
            y += 10;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
