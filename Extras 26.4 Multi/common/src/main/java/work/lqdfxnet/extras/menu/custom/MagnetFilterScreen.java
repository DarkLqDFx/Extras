package work.lqdfxnet.extras.menu.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.item.magnet.MagnetItem;

public class MagnetFilterScreen extends AbstractContainerScreen<MagnetFilterMenu> {

    // The vanilla dispenser screen already has the 3x3 grid this needs
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/dispenser.png");

    private Button modeButton;
    private boolean shownWhitelist;

    public MagnetFilterScreen(MagnetFilterMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        this.modeButton = this.addRenderableWidget(Button.builder(Component.empty(), button ->
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, MagnetFilterMenu.SWITCH_MODE_BUTTON))
                .bounds(this.leftPos + 120, this.topPos + 34, 50, 18)
                .build());
        this.updateModeButton();
    }

    // The mode comes from the server, so the button follows it
    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.shownWhitelist != this.menu.isWhitelist()) this.updateModeButton();
    }

    private void updateModeButton() {
        this.shownWhitelist = this.menu.isWhitelist();
        this.modeButton.setMessage(MagnetItem.modeName(this.shownWhitelist));
        this.modeButton.setTooltip(Tooltip.create(Component.translatable(this.shownWhitelist
                ? "tooltip.lqdfxsextras.magnet.whitelist.info"
                : "tooltip.lqdfxsextras.magnet.blacklist.info")));
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }
}
