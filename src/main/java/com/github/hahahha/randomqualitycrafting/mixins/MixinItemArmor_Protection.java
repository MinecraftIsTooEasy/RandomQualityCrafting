package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.FateHelmUtil;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemArmor;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemArmor.class)
public class MixinItemArmor_Protection {

    @Inject(method = "getProtectionAfterDamageFactor", at = @At("RETURN"), cancellable = true)
    private void applyArmorAffix(ItemStack itemStack, EntityLivingBase owner, CallbackInfoReturnable<Float> cir) {
        float original = cir.getReturnValue();
        if (itemStack == null) {
            return;
        }
        if (!QualityCombinedConfig.isEnableAffixes()) {
            return;
        }
        float bonus = AffixEffects.getEffectBonus(itemStack, EffectTypes.ARMOR);
        float result = original + bonus;

        if (owner instanceof EntityPlayer
                && itemStack.getItem() instanceof ItemArmor
                && ((ItemArmor) itemStack.getItem()).armorType == 0
                && AffixEffects.getEffectLevel(itemStack, EffectTypes.FATE_HELM) > 0
                && FateHelmUtil.getActiveMode((EntityPlayer) owner, itemStack) == FateHelmUtil.MODE_PROTECTION) {
            result += FateHelmUtil.getProtectionEquivalentBonus();
        }

        if (Math.abs(result - original) < 0.0001f) {
            return;
        }
        cir.setReturnValue(result);
    }
}
