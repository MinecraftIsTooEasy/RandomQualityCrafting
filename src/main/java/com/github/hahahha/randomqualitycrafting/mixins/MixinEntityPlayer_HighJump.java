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
    private static final float JUMP_FALL_GRACE_BLOCKS = 1.0f;
    @Unique
    private static final float FALL_REDUCTION_OFFSET_BLOCKS = 1.0f;
    @Unique
    private float highJumpFallBuffer = 0.0f;
    @Unique
    private float jumpFallGraceBuffer = 0.0f;
    @Unique
    private boolean highJumpLastOnGround = true;

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void syncHighJumpFallBuffer(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        boolean onGroundNow = player.onGround;
        boolean justLeftGround = this.highJumpLastOnGround && !onGroundNow;

        if (!QualityCombinedConfig.isEnableAffixes()) {
            clearAllFallBuffers();
            this.highJumpLastOnGround = onGroundNow;
            return;
        }

        float extraBlocks = AffixEffects.getArmorEffectBonus(player, 3, EffectTypes.HIGH_JUMP);
        if (extraBlocks <= 0.0f) {
            clearAllFallBuffers();
            this.highJumpLastOnGround = onGroundNow;
            return;
        }

        if (justLeftGround && player.motionY > 0.0d) {
            armHighJumpFallBuffer(extraBlocks);
            armJumpFallGraceBuffer();
        }

        if (onGroundNow && !justLeftGround && player.fallDistance <= 0.0f) {
            clearAllFallBuffers();
        }

        this.highJumpLastOnGround = onGroundNow;
    }

    @Inject(method = "jump", at = @At("TAIL"))
    private void applyHighJumpAffix(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (!QualityCombinedConfig.isEnableAffixes()) {
            clearAllFallBuffers();
            return;
        }

        float extraBlocks = AffixEffects.getArmorEffectBonus(player, 3, EffectTypes.HIGH_JUMP);
        if (extraBlocks <= 0.0f) {
            clearAllFallBuffers();
            return;
        }

        player.motionY += toMotionYBonus(extraBlocks);
        armHighJumpFallBuffer(extraBlocks);
        armJumpFallGraceBuffer();
    }

    @Inject(method = "attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;", at = @At("HEAD"))
    private void absorbHighJumpFallDamage(Damage damage, CallbackInfoReturnable<EntityDamageResult> cir) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        if (!QualityCombinedConfig.isEnableAffixes()) {
            clearAllFallBuffers();
            return;
        }
        if (damage == null || damage.isNil() || damage.getAmount() <= 0.0f || !damage.isFallDamage()) {
            return;
        }

        float reduction = consumeFallDamageReduction();
        if (reduction <= 0.0f) {
            reduction = computeFallbackFallReduction(player);
        }
        if (reduction <= 0.0f) {
            return;
        }

        float reducedAmount = damage.getAmount() - reduction;
        if (reducedAmount <= 0.0f) {
            damage.setNil();
            clearAllFallBuffers();
            return;
        }
        damage.setAmount(reducedAmount);
        clearAllFallBuffers();
    }

    @Unique
    private float toMotionYBonus(float extraBlocks) {
        return extraBlocks * MOTION_Y_PER_BLOCK;
    }

    @Unique
    private float consumeHighJumpFallBuffer() {
        float buffered = this.highJumpFallBuffer;
        this.highJumpFallBuffer = 0.0f;
        return buffered;
    }

    @Unique
    private void armHighJumpFallBuffer(float extraBlocks) {
        this.highJumpFallBuffer = Math.max(0.0f, extraBlocks);
    }

    @Unique
    private void clearHighJumpFallBuffer() {
        this.highJumpFallBuffer = 0.0f;
    }

    @Unique
    private float consumeJumpFallGraceBuffer() {
        float buffered = this.jumpFallGraceBuffer;
        this.jumpFallGraceBuffer = 0.0f;
        return buffered;
    }

    @Unique
    private void armJumpFallGraceBuffer() {
        this.jumpFallGraceBuffer = JUMP_FALL_GRACE_BLOCKS;
    }

    @Unique
    private void clearJumpFallGraceBuffer() {
        this.jumpFallGraceBuffer = 0.0f;
    }

    @Unique
    private void clearAllFallBuffers() {
        clearHighJumpFallBuffer();
        clearJumpFallGraceBuffer();
    }

    @Unique
    private float consumeFallDamageReduction() {
        float bufferedBlocks = consumeHighJumpFallBuffer() + consumeJumpFallGraceBuffer();
        bufferedBlocks -= FALL_REDUCTION_OFFSET_BLOCKS;
        if (bufferedBlocks <= 0.0f) {
            return 0.0f;
        }
        // EntityLivingBase fall damage uses: damage = (fallDistance - 2.5) * 2.
        return bufferedBlocks * 2.0f;
    }

    @Unique
    private float computeFallbackFallReduction(EntityPlayer player) {
        if (player == null) {
            return 0.0f;
        }
        float extraBlocks = AffixEffects.getArmorEffectBonus(player, 3, EffectTypes.HIGH_JUMP);
        float reductionBlocks = extraBlocks + JUMP_FALL_GRACE_BLOCKS - FALL_REDUCTION_OFFSET_BLOCKS;
        if (reductionBlocks <= 0.0f) {
            return 0.0f;
        }
        return reductionBlocks * 2.0f;
    }
}
