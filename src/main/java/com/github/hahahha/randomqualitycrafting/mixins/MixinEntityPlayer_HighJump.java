package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import net.minecraft.Damage;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityPlayer.class, priority = 800)
public class MixinEntityPlayer_HighJump {

    @Unique
    private static final float MOTION_Y_PER_BLOCK = 0.16f;
    @Unique
    private static final float JUMP_FALL_GRACE_BLOCKS = 0.0f;
    @Unique
    private static final float FALL_REDUCTION_OFFSET_BLOCKS = 1.0f;
    @Unique
    private static final int JUMP_ARM_ZERO_FALL_TICKS = 2;

    @Unique
    private boolean highJumpArmed = false;
    @Unique
    private int airborneZeroFallTicks = 0;

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void syncHighJumpArmState(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (!QualityCombinedConfig.isEnableAffixes()) {
            resetHighJumpArmState();
            return;
        }

        float extraBlocks = AffixEffects.getArmorEffectBonus(player, 3, EffectTypes.HIGH_JUMP);
        if (extraBlocks <= 0.0f) {
            resetHighJumpArmState();
            return;
        }

        if (player.onGround) {
            this.airborneZeroFallTicks = 0;
            if (player.fallDistance <= 0.0f) {
                this.highJumpArmed = false;
            }
            return;
        }

        // Jump arcs usually stay at fallDistance==0 for multiple airborne ticks.
        // Walking off edges tends to enter fallDistance>0 quickly.
        if (player.fallDistance <= 0.0f && !this.highJumpArmed) {
            this.airborneZeroFallTicks++;
            if (this.airborneZeroFallTicks >= JUMP_ARM_ZERO_FALL_TICKS) {
                this.highJumpArmed = true;
            }
            return;
        }

        if (player.fallDistance > 0.0f) {
            this.airborneZeroFallTicks = 0;
        }
    }

    @Inject(method = "jump", at = @At("TAIL"))
    private void applyHighJumpAffix(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (!QualityCombinedConfig.isEnableAffixes()) {
            resetHighJumpArmState();
            return;
        }

        float extraBlocks = AffixEffects.getArmorEffectBonus(player, 3, EffectTypes.HIGH_JUMP);
        if (extraBlocks <= 0.0f) {
            resetHighJumpArmState();
            return;
        }

        player.motionY += extraBlocks * MOTION_Y_PER_BLOCK;
        this.highJumpArmed = true;
        this.airborneZeroFallTicks = 0;
    }

    @Inject(method = "attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;", at = @At("HEAD"))
    private void absorbHighJumpFallDamage(Damage damage, CallbackInfoReturnable<EntityDamageResult> cir) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        if (!QualityCombinedConfig.isEnableAffixes()) {
            return;
        }
        if (damage == null || damage.isNil() || damage.getAmount() <= 0.0f || !damage.isFallDamage()) {
            return;
        }
        if (!this.highJumpArmed) {
            return;
        }

        float reduction = computeFallDamageReduction(player);
        if (reduction <= 0.0f) {
            resetHighJumpArmState();
            return;
        }

        float reducedAmount = damage.getAmount() - reduction;
        if (reducedAmount <= 0.0f) {
            damage.setNil();
            resetHighJumpArmState();
            return;
        }
        damage.setAmount(reducedAmount);
        resetHighJumpArmState();
    }

    @Unique
    private float computeFallDamageReduction(EntityPlayer player) {
        float extraBlocks = AffixEffects.getArmorEffectBonus(player, 3, EffectTypes.HIGH_JUMP);
        if (extraBlocks <= 0.0f) {
            return 0.0f;
        }

        float bufferedBlocks = extraBlocks + JUMP_FALL_GRACE_BLOCKS/2 - FALL_REDUCTION_OFFSET_BLOCKS + 1.5f;
        if (bufferedBlocks <= 0.0f) {
            return 0.0f;
        }
        // EntityLivingBase fall damage uses: damage = (fallDistance - 2.5) * 2.
        return bufferedBlocks * 2.0f;
    }

    @Unique
    private void resetHighJumpArmState() {
        this.highJumpArmed = false;
        this.airborneZeroFallTicks = 0;
    }
}
