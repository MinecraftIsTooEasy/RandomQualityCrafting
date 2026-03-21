package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixHelper;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class MixinItem_Affixes {

    @Inject(method = "getMaxDamage(Lnet/minecraft/ItemStack;)I", at = @At("RETURN"), cancellable = true)
    private void applyDurabilityAffix(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack == null) return;
        if (!QualityCombinedConfig.isEnableAffixes()) return;
        int original = cir.getReturnValue();
        float multiplier = AffixHelper.applyEffectMultiplier(stack, EffectTypes.DURABILITY, 1.0f);
        cir.setReturnValue(Math.round(original * multiplier));
    }
}
