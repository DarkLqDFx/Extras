package work.lqdfxnet.extras.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Stops hoppers and pipes putting backpacks in shulker boxes. Vanilla only checks this for clicks, NeoForge checks both. */
@Mixin(ShulkerBoxBlockEntity.class)
public abstract class ShulkerBoxBlockEntityMixin {

    @ModifyReturnValue(method = "canPlaceItemThroughFace", at = @At("RETURN"))
    private boolean lqdfxsextras$applyNestingRule(boolean allowed, @Local(argsOnly = true) ItemStack stack) {
        return allowed && stack.getItem().canFitInsideContainerItems();
    }
}
