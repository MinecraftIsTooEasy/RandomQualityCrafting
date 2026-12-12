package com.github.hahahha.randomqualitycrafting.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.github.hahahha.randomqualitycrafting.util.EnvironmentImmunityUtil;
import net.minecraft.Block;
import net.minecraft.EntityLivingBase;
import net.minecraft.Material;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityLivingBase.class, priority = 800)
public abstract class MixinEntityLivingBase_EnvironmentImmunityMovement {

    @Shadow
    protected boolean isJumping;

    @Shadow
    protected int jumpTicks;

    @Shadow
    protected abstract void jump();

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void applyLiquidJumpForEnvironmentImmunity(CallbackInfo ci) {
        if (!hasEnvironmentImmunity() || !this.isJumping || this.jumpTicks > 0) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) (Object) this;
        if (!isInLiquid(living)) {
            return;
        }
        // Keep the input as a normal jump while in liquids instead of swim-up behavior.
        this.jump();
        this.jumpTicks = 10;
    }

    @ModifyExpressionValue(method = "moveEntityWithHeading", at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityLivingBase;isInWater()Z"))
    private boolean ignoreWaterSpeedPenalty(boolean original) {
        if (hasEnvironmentImmunity()) {
            return false;
        }
        return original;
    }

    @ModifyExpressionValue(method = "moveEntityWithHeading", at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityLivingBase;handleLavaMovement()Z"))
    private boolean ignoreLavaSpeedPenalty(boolean original) {
        if (hasEnvironmentImmunity()) {
            return false;
        }
        return original;
    }

    @ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityLivingBase;isInWater()Z", ordinal = 0))
    private boolean ignoreWaterSwimJump(boolean original) {
        if (hasEnvironmentImmunity()) {
            return false;
        }
        return original;
    }

    @ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityLivingBase;handleLavaMovement()Z", ordinal = 0))
    private boolean ignoreLavaSwimJump(boolean original) {
        if (hasEnvironmentImmunity()) {
            return false;
        }
        return original;
    }

    @WrapOperation(method = "moveEntityWithHeading", at = @At(value = "FIELD", target = "Lnet/minecraft/Block;slipperiness:F"))
    private float ignoreIceSlipperiness(Block block, Operation<Float> original) {
        if (block != null && block.blockMaterial == Material.ice && hasEnvironmentImmunity()) {
            return 0.6f;
        }
        return original.call(block);
    }

    @Unique
    private boolean hasEnvironmentImmunity() {
        EntityLivingBase living = (EntityLivingBase) (Object) this;
        return EnvironmentImmunityUtil.hasEnvironmentImmunity(living);
    }

    @Unique
    private boolean isInLiquid(EntityLivingBase living) {
        return living.isInWater() || living.handleLavaMovement();
    }
}
