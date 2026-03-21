package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import net.minecraft.Damage;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer_DodgeAffix {

    @Inject(method = "attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;", at = @At("HEAD"), cancellable = true)
    private void applyDodgeAffix(Damage damage, CallbackInfoReturnable<EntityDamageResult> cir) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        if (!QualityCombinedConfig.isEnableAffixes()) {
            return;
        }

        float dodgeChance = AffixEffects.getArmorEffectBonus(player, 2, EffectTypes.DODGE_CHANCE);
        if (dodgeChance <= 0.0f) {
            return;
        }

        dodgeChance = Math.max(0.0f, Math.min(1.0f, dodgeChance));
        if (player.getRNG().nextFloat() < dodgeChance) {
            cir.setReturnValue(null);
        }
    }
}
