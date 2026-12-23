package work.lqdfxnet.lqdfxsextras.menu.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

public class StoneCrusherScreen extends AbstractContainerScreen<StoneCrusherMenu> {
    public static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, "textures/gui/stonecrusher/stone_crusher_gui.png");
    public static final Identifier ARROW_TEXTURE =
            Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, "textures/gui/sprites/arrow_progress.png");
    public static final Identifier LIT_TEXTURE =
            Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, "textures/gui/sprites/lit_progress.png");

    public StoneCrusherScreen(StoneCrusherMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();

        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        renderFuelFlame(graphics, x, y);
        renderProgressArrow(graphics, x, y);
    }

    // Draws the lit flame over the unlit one, from the bottom up, like the furnace.
    private void renderFuelFlame(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isLit()) {
            int h = menu.getScaledFuelProgress();
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, LIT_TEXTURE,
                    x + 26, y + 37 + 14 - h,                      // screen position (moves down as it shrinks)
                    0, 14 - h,                                       // u, v inside lit_progress.png
                    14, h, 14, 14);           // draw size, texture size
        }
    }

    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if(menu.isCrushing()) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ARROW_TEXTURE, x + 49, y + 34, 0, 0, menu.getScaledArrowProgress(), 16, 24, 16);
        }
    }
}
