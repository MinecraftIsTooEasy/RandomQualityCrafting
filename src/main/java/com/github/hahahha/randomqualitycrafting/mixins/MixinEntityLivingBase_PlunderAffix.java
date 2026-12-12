package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.PlunderDropRuntimeContext;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityLivingBase.class, priority = 900)
public class MixinEntityLivingBase_PlunderAffix {

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void preparePlunderContext(DamageSource damageSource, CallbackInfo ci) {
        PlunderDropRuntimeContext.clear();

        EntityLivingBase victim = (EntityLivingBase) (Object) this;
        if (victim == null || victim.worldObj == null || victim.worldObj.isRemote) {
            return;
        }
        if (victim instanceof EntityPlayer) {
            return;
        }
        if (!QualityCombinedConfig.isEnableAffixes()) {
            return;
        }
        if (!victim.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            return;
        }

        Entity killer = damageSource == null ? null : damageSource.getResponsibleEntity();
        if (!(killer instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) killer;
        float chance = AffixEffects.getHeldEffectBonus(player, EffectTypes.PLUNDER_CHANCE);
        if (chance <= 0.0f) {
            return;
        }

        PlunderDropRuntimeContext.set(victim, chance, player.getRNG());
    }

    @Inject(method = "onDeath", at = @At("RETURN"))
    private void clearPlunderContextAfterDropFlow(DamageSource damageSource, CallbackInfo ci) {
        PlunderDropRuntimeContext.PlunderContext context = PlunderDropRuntimeContext.get();
        if (context != null && context.victim == (EntityLivingBase) (Object) this) {
            PlunderDropRuntimeContext.clear();
        }
    }

    @Inject(method = "onDeathUpdate", at = @At("HEAD"))
    private void clearPlunderContextAfterDeath(CallbackInfo ci) {
        PlunderDropRuntimeContext.PlunderContext context = PlunderDropRuntimeContext.get();
        if (context == null) {
            return;
        }
        if (context.victim == (EntityLivingBase) (Object) this) {
            PlunderDropRuntimeContext.clear();
        }
    }
}
