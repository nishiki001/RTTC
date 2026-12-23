package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.multiblock.StructureView;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.stream.IntStream;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.widgets.IButtonWidget;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** How to build each multiblock: the structure in 3D and the blocks it takes. One page for every {@link MultiblockController}. */
final class MultiblockCategory extends AbstractRecipeCategory<MultiblockCategory.Page> {
    static final RecipeType<Page> TYPE = RecipeType.create(RTTC.MODID, "multiblock", Page.class);
    private static final int WIDTH = 164, HEIGHT = 124;
    private static final int VIEW_SIZE = 116;
    private static final int SLOTS_X = 126, SLOTS_Y = 5, SLOTS_PER_COLUMN = 5; // two columns, see MAX_MATERIALS
    private static final int BUTTON_X = 120, BUTTON_Y = 106, BUTTON_W = 42, BUTTON_H = 16;

    /** One for every size. */
    record Page(Block controller, MultiblockPattern pattern, int size) {}

    MultiblockCategory(IGuiHelper gui) {
        super(TYPE, Component.translatable("jei.rttc.multiblock"), gui.createDrawableItemLike(ModBlocks.ADOBE_BRICKS.get()), WIDTH, HEIGHT);
    }

    static List<Page> pages() {
        return BuiltInRegistries.BLOCK.stream()
                .filter(MultiblockController.class::isInstance)
                .flatMap(block -> {
                    List<MultiblockPattern> sizes = ((MultiblockController) block).sizes();
                    return IntStream.range(0, sizes.size()).mapToObj(i -> new Page(block, sizes.get(i), i));
                })
                .toList();
    }

    @Override
    public ResourceLocation getRegistryName(Page page) {
        return BuiltInRegistries.BLOCK.getKey(page.controller).withPrefix("multiblock/").withSuffix(page.size == 0 ? "" : "_" + page.size);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Page page, IFocusGroup focuses) {
        addBlock(builder, 0, new ItemStack(page.controller));
        int[] index = {1};
        page.pattern.materials().forEach((block, count) -> addBlock(builder, index[0]++, new ItemStack(block, count)));
        page.pattern.alternatives().forEach(block -> addBlock(builder, index[0]++, new ItemStack(block))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable(block == ModBlocks.AIR_HATCH.get() ? "jei.rttc.multiblock.instead" : "jei.rttc.multiblock.as_good"))));
        page.pattern.options().forEach(block -> addBlock(builder, index[0]++, new ItemStack(block))
                .addRichTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable("jei.rttc.multiblock.optional"))));
    }

    private static IRecipeSlotBuilder addBlock(IRecipeLayoutBuilder builder, int index, ItemStack stack) {
        return builder.addInputSlot(SLOTS_X + index / SLOTS_PER_COLUMN * 18, SLOTS_Y + index % SLOTS_PER_COLUMN * 20)
                .setStandardSlotBackground().addItemStack(stack);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Page page, IFocusGroup focuses) {
        StructureView view = new StructureView(page.controller, page.pattern);
        ViewWidget widget = new ViewWidget(view);
        builder.addWidget(widget);
        builder.addGuiEventListener(widget);
        new LayerButton(builder, view);
    }

    /** Steps through: everything, then only the bottom layer, two layers, and so on. */
    private static final class LayerButton {
        private final StructureView view;
        private final IButtonWidget<?> button;
        private int shown;

        LayerButton(IRecipeExtrasBuilder builder, StructureView view) {
            this.view = view;
            this.shown = view.layers();
            this.button = builder.addButton(BUTTON_W, BUTTON_H, this::next);
            this.button.setPosition(BUTTON_X, BUTTON_Y);
            this.button.setTooltip(Component.translatable("jei.rttc.multiblock.layers"));
            update();
        }

        private void next() {
            this.shown = this.shown % this.view.layers() + 1;
            update();
        }

        private void update() {
            this.view.showLayers(this.shown);
            this.button.setMessage(Component.literal(this.shown + " / " + this.view.layers()));
        }
    }

    private record ViewWidget(StructureView view) implements IRecipeWidget, IJeiGuiEventListener {
        private static final ScreenRectangle AREA = new ScreenRectangle(0, (HEIGHT - VIEW_SIZE) / 2, VIEW_SIZE, VIEW_SIZE);

        @Override
        public ScreenPosition getPosition() {
            return AREA.position();
        }

        @Override
        public ScreenRectangle getArea() {
            return AREA;
        }

        @Override
        public void drawWidget(GuiGraphics g, double mouseX, double mouseY) {
            this.view.render(g, 0, 0, VIEW_SIZE, VIEW_SIZE);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return button == 0; // so that JEI sends the drag here
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
            this.view.drag(dragX, dragY);
            return true;
        }
    }
}
