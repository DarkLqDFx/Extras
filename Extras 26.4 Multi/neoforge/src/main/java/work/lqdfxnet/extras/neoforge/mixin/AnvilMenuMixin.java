package work.lqdfxnet.extras.neoforge.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import work.lqdfxnet.extras.tweaks.anvil.AnvilReduceCost;

/** AnvilUpdateEvent (see AnvilEvents) comes after vanilla already removed an expensive result, so keep it here. */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {

    private AnvilMenuMixin(@Nullable MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition itemInputSlots) {
        super(menuType, containerId, inventory, access, itemInputSlots);
    }

    // The second check is the "Too Expensive!" one (cost >= 40 && !hasInfiniteMaterials), which would remove the result
    @ModifyExpressionValue(method = "createResultInternal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;hasInfiniteMaterials()Z", ordinal = 1))
    private boolean lqdfxsextras$keepExpensiveResult(boolean noLimit) {
        return noLimit || AnvilReduceCost.keepExpensiveResult(this.inputSlots.getItem(0));
    }
}
