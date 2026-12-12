package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer_WeaponAffixes {

    @WrapOperation(
            method = "attackTargetEntityWithCurrentItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/Entity;attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;")
    )
    private EntityDamageResult applyWeaponAffixes(Entity target, Damage damage, Operation<EntityDamageResult> original) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (!canApplyWeaponAffixes(player)) {
            return original.call(target, damage);
        }

        applyCrowstrikeBeforeHit(player, target, damage);
        EntityDamageResult result = original.call(target, damage);
        applySatietyBladeAfterHit(player, result);
        applySweepingAfterHit(player, target, result);
        return result;
    }

    private boolean canApplyWeaponAffixes(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return false;
        }
        return QualityCombinedConfig.isEnableAffixes();
    }

    private void applyCrowstrikeBeforeHit(EntityPlayer player, Entity target, Damage damage) {
        float bonus = getCrowstrikeBonusDamage(player, target);
        if (bonus <= 0.0f) {
            return;
        }
        damage.addAmount(bonus);
    }

    private float getCrowstrikeBonusDamage(EntityPlayer player, Entity target) {
        if (!(target instanceof EntityLivingBase)) {
            return 0.0f;
        }

        EntityLivingBase living = (EntityLivingBase) target;
        if (!living.isEntityAlive()) {
            return 0.0f;
        }

        float maxHealth = living.getMaxHealth();
        if (maxHealth <= 0.0f) {
            return 0.0f;
        }

        float currentHealth = living.getHealth();
        if (currentHealth <= maxHealth * 0.9f) {
            return 0.0f;
        }

        float bonus = AffixEffects.getHeldEffectBonus(player, EffectTypes.CROWSTRIKE_DAMAGE);
        if (bonus <= 0.0f) {
            return 0.0f;
        }
        return bonus;
    }

    private void applySatietyBladeAfterHit(EntityPlayer player, EntityDamageResult result) {
        if (result == null || !result.entityWasNegativelyAffected()) {
            return;
        }

        float chance = getSatietyBladeChance(player);
        if (chance <= 0.0f) {
            return;
        }

        if (player.getRNG().nextFloat() >= chance) {
            return;
        }

        grantSatietyBladeFood(player);
    }

    private float getSatietyBladeChance(EntityPlayer player) {
        float chance = AffixEffects.getHeldEffectBonus(player, EffectTypes.SATIETY_BLADE_CHANCE);
        if (chance <= 0.0f) {
            return 0.0f;
        }
        return Math.min(chance, 1.0f);
    }

    private void grantSatietyBladeFood(EntityPlayer player) {
        if (player == null || player.getFoodStats() == null) {
            return;
        }
        player.getFoodStats().addSatiation(1);
        player.getFoodStats().addNutrition(1);
    }

    private void applySweepingAfterHit(EntityPlayer player, Entity target, EntityDamageResult result) {
        if (result == null || !result.entityWasNegativelyAffected()) {
            return;
        }
        if (!(target instanceof EntityLivingBase) || target.boundingBox == null) {
            return;
        }

        float sweepDamage = AffixEffects.getHeldEffectBonus(player, EffectTypes.SWEEP_DAMAGE);
        if (sweepDamage <= 0.0f) {
            return;
        }

        List<Entity> nearby = player.worldObj.getEntitiesWithinAABBExcludingEntity(
                target,
                target.boundingBox.expand(1.0d, 1.0d, 1.0d)
        );
        if (nearby == null || nearby.isEmpty()) {
            return;
        }

        for (Entity nearbyEntity : nearby) {
            if (!(nearbyEntity instanceof EntityLivingBase)) {
                continue;
            }
            if (nearbyEntity == target || nearbyEntity == player) {
                continue;
            }

            EntityLivingBase living = (EntityLivingBase) nearbyEntity;
            if (!living.isEntityAlive()) {
                continue;
            }
            living.attackEntityFrom(new Damage(DamageSource.causePlayerDamage(player), sweepDamage));
        }
    }
}
