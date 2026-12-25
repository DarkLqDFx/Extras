package work.lqdfxnet.extras.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import work.lqdfxnet.extras.dust.ToolCoating;

/** Tool coatings work in the same places enchantments do. */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @ModifyReturnValue(method = "processDurabilityChange", at = @At("RETURN"))
    private static int lqdfxsextras$useCoating(int amount, ServerLevel level, ItemStack stack, int originalAmount) {
        return ToolCoating.onDurabilityLoss(stack, amount, level.getRandom());
    }

    @ModifyReturnValue(method = "processBlockExperience", at = @At("RETURN"))
    private static int lqdfxsextras$blockExperience(int amount, ServerLevel level, ItemStack stack, int originalAmount) {
        return ToolCoating.bonusExperience(stack, amount, level.getRandom());
    }

    @ModifyReturnValue(method = "processMobExperience", at = @At("RETURN"))
    private static int lqdfxsextras$mobExperience(int amount, ServerLevel level, Entity killer, Entity killed, int originalAmount) {
        return killer instanceof LivingEntity living ? ToolCoating.bonusExperience(living.getWeaponItem(), amount, level.getRandom()) : amount;
    }

    // Direct hits only: arrows multiply this by their speed, which would be far too much
    @ModifyReturnValue(method = "modifyDamage", at = @At("RETURN"))
    private static float lqdfxsextras$meleeDamage(float damage, ServerLevel level, ItemStack stack, Entity victim, DamageSource source, float originalDamage) {
        return source.isDirect() ? ToolCoating.bonusMeleeDamage(stack, damage) : damage;
    }
}
