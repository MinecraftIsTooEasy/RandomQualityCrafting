package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.Constants;
import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.FateHelmUtil;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer_ChestAffixes {

    @Unique
    private float lastObservedHealth = -1.0f;
    @Unique
    private int berserkExpireTick = 0;
    @Unique
    private double activeBerserkBonus = 0.0d;
    @Unique
    private float lastObservedHealthForFateHelm = -1.0f;

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void onLivingUpdateChestAffixes(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player.worldObj.isRemote) {
            return;
        }

        if (!QualityCombinedConfig.isEnableAffixes()) {
            clearPersistentEffects(player);
            return;
        }

        ItemStack chest = AffixEffects.findArmorByType(player, 1);
        ItemStack helmet = AffixEffects.findArmorByType(player, 0);
        float vitalityReduction = AffixEffects.getEffectBonus(chest, EffectTypes.VITALITY);
        float berserkBonusFromChest = AffixEffects.getEffectBonus(chest, EffectTypes.BERSERK_DAMAGE);
        int fateHelmLevel = AffixEffects.getEffectLevel(helmet, EffectTypes.FATE_HELM);

        clampHealthToCurrentLimit(player);
        applyVitality(player, vitalityReduction);
        updateBerserkState(player, berserkBonusFromChest);
        applyBerserkAttackModifier(player);
        updateFateHelmState(player, helmet, fateHelmLevel);
        applyFateHelmAttributeModifiers(player, helmet, fateHelmLevel);
    }

    @Inject(method = "getHealthLimit()F", at = @At("RETURN"), cancellable = true)
    private void injectStrongIntoHealthLimit(CallbackInfoReturnable<Float> cir) {
        if (!QualityCombinedConfig.isEnableAffixes()) {
            return;
        }

        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player == null || player.inventory == null || player.inventory.armorInventory == null) {
            return;
        }
        ItemStack chest = AffixEffects.findArmorByType(player, 1);
        float strongBonus = AffixEffects.getEffectBonus(chest, EffectTypes.MAX_HEALTH);
        if (strongBonus <= 0.0f) {
            return;
        }

        float baseLimit = cir.getReturnValue();
        if (baseLimit <= 0.0f) {
            return;
        }
        cir.setReturnValue(baseLimit * (1.0f + strongBonus));
    }

    @Unique
    private void clearPersistentEffects(EntityPlayer player) {
        removeModifier(player.getEntityAttribute(SharedMonsterAttributes.attackDamage), Constants.BERSERK_DAMAGE_MODIFIER_UUID);
        removeModifier(player.getEntityAttribute(SharedMonsterAttributes.attackDamage), Constants.FATE_HELM_DAMAGE_MODIFIER_UUID);
        removeModifier(player.getEntityAttribute(SharedMonsterAttributes.movementSpeed), Constants.FATE_HELM_SWIFTNESS_MODIFIER_UUID);
        ItemStack helmet = AffixEffects.findArmorByType(player, 0);
        FateHelmUtil.clearActiveMode(player, helmet);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
        this.lastObservedHealth = player.getHealth();
        this.lastObservedHealthForFateHelm = player.getHealth();
        this.berserkExpireTick = 0;
        this.activeBerserkBonus = 0.0d;
    }

    @Unique
    private void clampHealthToCurrentLimit(EntityPlayer player) {
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    @Unique
    private void applyVitality(EntityPlayer player, float vitalityReduction) {
        if (vitalityReduction <= 0.0f) {
            return;
        }
        float seconds = 150.0f - vitalityReduction;
        if (seconds < 1.0f) {
            seconds = 1.0f;
        }

        int intervalTicks = Math.max(20, Math.round(seconds * 20.0f));
        if (intervalTicks <= 0) {
            return;
        }
        if (player.ticksExisted % intervalTicks == 0 && player.getHealth() < player.getMaxHealth()) {
            player.heal(1.0f);
        }
    }

    @Unique
    private void updateBerserkState(EntityPlayer player, float berserkBonusFromChest) {
        float currentHealth = player.getHealth();
        if (this.lastObservedHealth < 0.0f) {
            this.lastObservedHealth = currentHealth;
        }

        boolean damagedThisTick = currentHealth + 0.001f < this.lastObservedHealth;
        this.lastObservedHealth = currentHealth;

        if (berserkBonusFromChest <= 0.0f) {
            this.berserkExpireTick = 0;
            this.activeBerserkBonus = 0.0d;
            return;
        }

        if (damagedThisTick) {
            this.berserkExpireTick = player.ticksExisted + Constants.BERSERK_DURATION_TICKS;
            this.activeBerserkBonus = berserkBonusFromChest;
        }
    }

    @Unique
    private void applyBerserkAttackModifier(EntityPlayer player) {
        AttributeInstance attackDamage = player.getEntityAttribute(SharedMonsterAttributes.attackDamage);
        if (attackDamage == null) {
            return;
        }

        boolean active = player.ticksExisted < this.berserkExpireTick && this.activeBerserkBonus > 0.0d;
        removeModifier(attackDamage, Constants.BERSERK_DAMAGE_MODIFIER_UUID);
        if (active) {
            attackDamage.applyModifier(new AttributeModifier(
                    Constants.BERSERK_DAMAGE_MODIFIER_UUID,
                    "RQC Berserk bonus",
                    this.activeBerserkBonus,
                    0
            ));
        } else {
            this.activeBerserkBonus = 0.0d;
        }
    }

    @Unique
    private void updateFateHelmState(EntityPlayer player, ItemStack helmet, int fateHelmLevel) {
        float currentHealth = player.getHealth();
        if (this.lastObservedHealthForFateHelm < 0.0f) {
            this.lastObservedHealthForFateHelm = currentHealth;
        }

        boolean damagedThisTick = currentHealth + 0.001f < this.lastObservedHealthForFateHelm;
        this.lastObservedHealthForFateHelm = currentHealth;

        if (fateHelmLevel <= 0) {
            FateHelmUtil.clearActiveMode(player, helmet);
            return;
        }

        int mode = FateHelmUtil.getActiveMode(player, helmet);
        if (mode == FateHelmUtil.MODE_NONE) {
            mode = FateHelmUtil.rollNextMode(player.getRNG(), FateHelmUtil.MODE_NONE);
            FateHelmUtil.setActiveMode(player, helmet, mode);
        }
        if (damagedThisTick) {
            mode = FateHelmUtil.rollNextMode(player.getRNG(), mode);
            FateHelmUtil.setActiveMode(player, helmet, mode);
        }
    }

    @Unique
    private void applyFateHelmAttributeModifiers(EntityPlayer player, ItemStack helmet, int fateHelmLevel) {
        AttributeInstance attackDamage = player.getEntityAttribute(SharedMonsterAttributes.attackDamage);
        AttributeInstance movementSpeed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);

        removeModifier(attackDamage, Constants.FATE_HELM_DAMAGE_MODIFIER_UUID);
        removeModifier(movementSpeed, Constants.FATE_HELM_SWIFTNESS_MODIFIER_UUID);

        if (fateHelmLevel <= 0) {
            return;
        }

        int mode = FateHelmUtil.getActiveMode(player, helmet);
        if (mode == FateHelmUtil.MODE_ATTACK && attackDamage != null) {
            attackDamage.applyModifier(new AttributeModifier(
                    Constants.FATE_HELM_DAMAGE_MODIFIER_UUID,
                    "RQC Fate Helm attack",
                    FateHelmUtil.getAttackBonus(),
                    0
            ));
        } else if (mode == FateHelmUtil.MODE_SWIFTNESS && movementSpeed != null) {
            movementSpeed.applyModifier(new AttributeModifier(
                    Constants.FATE_HELM_SWIFTNESS_MODIFIER_UUID,
                    "RQC Fate Helm swiftness",
                    FateHelmUtil.getSwiftnessEquivalentBonus(),
                    0
            ));
        }
    }

    @Unique
    private void removeModifier(AttributeInstance attr, UUID uuid) {
        if (attr == null || uuid == null) {
            return;
        }
        AttributeModifier modifier = attr.getModifier(uuid);
        if (modifier != null) {
            attr.removeModifier(modifier);
        }
    }
}
