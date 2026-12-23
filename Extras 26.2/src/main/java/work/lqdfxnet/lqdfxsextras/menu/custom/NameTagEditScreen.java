package work.lqdfxnet.lqdfxsextras.menu.custom;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.tweaks.nametags.NameTagRename;


public class NameTagEditScreen extends Screen {
    public static final Identifier GUI_TEXTURE = Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, "textures/gui/nametagedit/nametag_edit.png");

    private static final Identifier ANVIL_TEXT_FIELD = Identifier.withDefaultNamespace("container/anvil/text_field");
    private static final int LABEL_COLOR = 0xFF404040;   // same dark gray the anvil uses for its title
    private final int imageWidth = 176;
    private final int imageHeight = 48;
    private final ItemStack icon = new ItemStack(Items.NAME_TAG);
    private EditBox nameBox;

    private String currentText;

    /** @param initialName the name currently on the tag ("" if it has none) */
    public NameTagEditScreen(String initialName) {
        super(Component.translatable("screen.lqdfxsextras.nametag_edit"));
        this.currentText = initialName;
    }

    @Override
    protected void init() {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        // Sits inside the text field sprite (sprite is drawn at x + 54, y + 22)
        nameBox = new EditBox(this.font, x + 57, y + 26, 103, 12, this.title);
        nameBox.setCanLoseFocus(false);
        nameBox.setTextColor(-1);
        nameBox.setTextColorUneditable(-1);
        nameBox.setBordered(false);
        nameBox.setMaxLength(NameTagRename.MAX_NAME_LENGTH);
        nameBox.setValue(currentText);
        nameBox.setResponder(text -> currentText = text);

        addRenderableWidget(nameBox);
        setInitialFocus(nameBox);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ANVIL_TEXT_FIELD, x + 54, y + 22, 110, 16);

        // "Edit Name Tag" label above the text field
        graphics.text(this.font, this.title, x + 54, y + 10, LABEL_COLOR, false);

        // Name tag icon drawn at 2x
        graphics.pose().pushMatrix();
        graphics.pose().scale(2.0F, 2.0F);
        graphics.item(icon, (x + 12) / 2, (y + 8) / 2);
        graphics.pose().popMatrix();
    }

    /* -----------------------------------------------------------
     * Confirm with Enter (Esc closes without changing anything)
     * ----------------------------------------------------------- */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
            confirm();
            return true;
        }
        return super.keyPressed(event);
    }

    private void confirm() {
        ClientPacketDistributor.sendToServer(new NameTagRename.RenamePayload(currentText));
        onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }
}
