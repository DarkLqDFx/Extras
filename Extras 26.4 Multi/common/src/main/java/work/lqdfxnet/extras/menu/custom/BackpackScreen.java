package work.lqdfxnet.extras.menu.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {

    // The vanilla chest screen: single and double chests use the same picture, cut to the number of rows
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    public BackpackScreen(BackpackMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 114 + menu.getRowCount() * 18);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int topHeight = this.menu.getRowCount() * 18 + 17;
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, topHeight, 256, 256);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos + topHeight, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
    }
}
