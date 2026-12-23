package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A crate with what was in it. It fits into chests, but not into other crates or shulker boxes. */
public class CrateItem extends BlockItem {
    private final CrateMaterial material;

    public CrateItem(CrateBlock block, Properties properties) {
        super(block, properties);
        this.material = block.material;
    }

    static Component describe(CrateContent content, CrateMaterial material) {
        return content.isEmpty() ? Component.translatable("message.rttc.crate.empty", material.stacks)
                : Component.translatable("message.rttc.crate." + (content.locked() ? "locked" : "content"), content.count(), material.stacks * content.kind().getMaxStackSize(), content.kind().getHoverName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(describe(stack.getOrDefault(ModDataComponents.CRATE.get(), CrateContent.EMPTY), this.material).copy().withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }
}
