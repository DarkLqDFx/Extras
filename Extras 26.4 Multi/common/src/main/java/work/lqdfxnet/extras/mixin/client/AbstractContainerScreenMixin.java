package work.lqdfxnet.extras.mixin.client;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import work.lqdfxnet.extras.client.BackpackKey;

/** The backpack key while an inventory screen is open. Typing in a search or name box comes first. */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {

    private AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Shadow
    protected abstract @Nullable SlotWidget getHoveredSlot();

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void lqdfxsextras$openBackpack(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (this.minecraft.player == null || this.isInputCaptured()) return;
        SlotWidget hovered = this.getHoveredSlot();
        if (BackpackKey.pressedInScreen((AbstractContainerScreen<?>) (Object) this, hovered == null ? null : hovered.slot(),
                this.minecraft.player.getInventory(), event)) cir.setReturnValue(true);
    }
}
