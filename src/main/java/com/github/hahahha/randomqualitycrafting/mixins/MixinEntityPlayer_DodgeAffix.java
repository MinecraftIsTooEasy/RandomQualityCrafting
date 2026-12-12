package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import net.minecraft.Damage;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityLivingBase.class, priority = 800)
public class MixinEntityPlayer_DodgeAffix {

    @Inject(method = "attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;", at = @At("HEAD"))
    private void applyDodgeAffix(Damage damage, CallbackInfoReturnable<EntityDamageResult> cir) {
        EntityLivingBase living = (EntityLivingBase) (Object) this;
        if (!(living instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) living;
        if (player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        if (damage == null) {
            return;
        }
        if (damage.isNil() || damage.getAmount() <= 0.0f) {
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
            damage.setNil();
        }
    }
}
