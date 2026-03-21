package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.DropCloneUtil;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase_PlunderAffix {

    @Unique
    private List<EntityItem> rqc$dropFewItemsSnapshot;

    @Unique
    private AxisAlignedBB rqc$dropFewItemsBox;

    @Inject(
            method = "onDeath",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/EntityLivingBase;dropFewItems(ZLnet/minecraft/DamageSource;)V"
            )
    )
    private void captureDropFewItemsSnapshot(DamageSource damageSource, CallbackInfo ci) {
        EntityLivingBase victim = (EntityLivingBase) (Object) this;
        if (victim == null || victim.worldObj == null || victim.worldObj.isRemote) {
            clearSnapshot();
            return;
        }

        AxisAlignedBB box = createDropScanBox(victim);
        this.rqc$dropFewItemsBox = box;
        this.rqc$dropFewItemsSnapshot = DropCloneUtil.snapshotDrops(victim.worldObj, box);
    }

    @Inject(
            method = "onDeath",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/EntityLivingBase;dropFewItems(ZLnet/minecraft/DamageSource;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void applyPlunderAfterDropFewItems(DamageSource damageSource, CallbackInfo ci) {
        EntityLivingBase victim = (EntityLivingBase) (Object) this;
        try {
            if (victim == null || victim.worldObj == null || victim.worldObj.isRemote) {
                return;
            }
            if (!QualityCombinedConfig.isEnableAffixes()) {
                return;
            }
            if (victim instanceof EntityPlayer) {
                return;
            }
            if (!victim.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
                return;
            }
            if (this.rqc$dropFewItemsBox == null || this.rqc$dropFewItemsSnapshot == null) {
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
            chance = Math.max(0.0f, Math.min(1.0f, chance));

            DropCloneUtil.duplicateNewDropsWithChance(
                    victim.worldObj,
                    this.rqc$dropFewItemsBox,
                    this.rqc$dropFewItemsSnapshot,
                    2,
                    chance,
                    player.getRNG()
            );
        } finally {
            clearSnapshot();
        }
    }

    @Unique
    private AxisAlignedBB createDropScanBox(EntityLivingBase victim) {
        if (victim.boundingBox != null) {
            return victim.boundingBox.expand(2.0d, 1.0d, 2.0d);
        }
        return AxisAlignedBB.getBoundingBox(
                victim.posX - 2.0d,
                victim.posY - 1.0d,
                victim.posZ - 2.0d,
                victim.posX + 2.0d,
                victim.posY + 2.0d,
                victim.posZ + 2.0d
        );
    }

    @Unique
    private void clearSnapshot() {
        this.rqc$dropFewItemsSnapshot = null;
        this.rqc$dropFewItemsBox = null;
    }
}
