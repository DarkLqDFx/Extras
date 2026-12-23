package work.lqdfxnet.lqdfxsextras.menu.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

/**
 * Duct screen. Same size and label layout as the vanilla hopper screen,
 * drawn from textures/gui/duct/duct_1_slot.png.
 */
public class DuctScreen extends AbstractContainerScreen<DuctMenu> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, "textures/gui/duct/duct_1_slot.png");

    public DuctScreen(DuctMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 133);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }
}
