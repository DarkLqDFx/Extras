package work.lqdfxnet.extras.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.extras.dust.DustAnvil;
import work.lqdfxnet.extras.tweaks.anvil.AnvilPlayerHead;
import work.lqdfxnet.extras.tweaks.anvil.AnvilReduceCost;

/** Stands in for NeoForge's AnvilUpdateEvent: runs after vanilla worked out the result. */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {

    @Shadow @Final private DataSlot cost;
    @Shadow private int repairItemCountCost;
    @Shadow private @Nullable String itemName;

    private AnvilMenuMixin(@Nullable MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition itemInputSlots) {
        super(menuType, containerId, inventory, access, itemInputSlots);
    }

    // The second check is the "Too Expensive!" one (cost >= 40 && !hasInfiniteMaterials), which would remove the result
    @ModifyExpressionValue(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasInfiniteMaterials()Z", ordinal = 1))
    private boolean lqdfxsextras$keepExpensiveResult(boolean noLimit) {
        return noLimit || AnvilReduceCost.keepExpensiveResult(this.inputSlots.getItem(0));
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void lqdfxsextras$adjustResult(CallbackInfo ci) {
        ItemStack left = this.inputSlots.getItem(0);
        if (left.isEmpty()) return;

        this.cost.set(AnvilReduceCost.reduce(this.cost.get()));

        ItemStack head = AnvilPlayerHead.rename(left, this.inputSlots.getItem(1), this.itemName);
        if (head != null) {
            this.resultSlots.setItem(0, head);
            this.cost.set(1);
            this.repairItemCountCost = 0;
        }

        DustAnvil.Result dust = DustAnvil.apply(left, this.inputSlots.getItem(1), this.itemName, this.player.registryAccess());
        if (dust != null) {
            this.resultSlots.setItem(0, dust.output());
            this.cost.set(dust.xpLevels());
            this.repairItemCountCost = dust.dustUsed();
        }
        this.broadcastChanges();
    }
}
