package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityXPOrb;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Random;

@Mixin(EntityXPOrb.class)
public class MixinEntityXPOrb_EnlightenmentAffix {

    @Redirect(
            method = "onCollideWithPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityPlayer;addExperience(IZ)V")
    )
    private void applyEnlightenmentBonus(EntityPlayer player, int amount, boolean suppressHealing) {
        int finalAmount = amount;
        if (amount > 0 && QualityCombinedConfig.isEnableAffixes()) {
            float bonus = AffixEffects.getArmorEffectBonus(player, 0, EffectTypes.XP_ORB_GAIN);
            if (bonus > 0.0f) {
                finalAmount = scaleXpAmount(amount, bonus, player.getRNG());
            }
        }
        player.addExperience(finalAmount, suppressHealing);
    }

    @Unique
    private int scaleXpAmount(int amount, float bonus, Random random) {
        if (amount <= 0 || bonus <= 0.0f) {
            return amount;
        }

        double extraRaw = amount * (double) bonus;
        int extra = (int) Math.floor(extraRaw);
        double fraction = extraRaw - extra;
        if (fraction > 0.0d && random != null && random.nextDouble() < fraction) {
            extra++;
        }

        long total = (long) amount + Math.max(0, extra);
        if (total > Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return (int) total;
    }
}
