package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.Constants;
import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.AffixHelper;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.api.IMiningSpeedCache;
import com.github.hahahha.randomqualitycrafting.api.ISwiftnessDirty;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EntityPlayer.class, priority = 800)
public abstract class MixinEntityPlayer_Swiftness implements ISwiftnessDirty, IMiningSpeedCache {

    @Unique
    private boolean swiftness_dirty = true;
    @Unique
    private float lastSwiftnessBonus = 0.0f;
    @Unique
    private int lastHeldItemHash = 0;

    @Override
    public void markSwiftnessDirty() {
        this.swiftness_dirty = true;
    }

    @Unique
    private float cachedMiningSpeed = 1.0f;
    @Unique
    private boolean miningSpeedDirty = true;

    @Override
    public void markMiningSpeedDirty() {
        this.miningSpeedDirty = true;
    }

    @Override
    public float getCachedMiningSpeed() {
        if (!QualityCombinedConfig.isEnableAffixes()) {
            this.cachedMiningSpeed = 1.0f;
            this.miningSpeedDirty = false;
            return this.cachedMiningSpeed;
        }

        if (this.miningSpeedDirty) {
            EntityPlayer player = (EntityPlayer) (Object) this;
            ItemStack heldStack = player.getHeldItemStack();
            if (heldStack != null) {
                this.cachedMiningSpeed = AffixHelper.applyEffectMultiplier(heldStack, EffectTypes.MINING_SPEED, 1.0f);
            } else {
                this.cachedMiningSpeed = 1.0f;
            }
            this.miningSpeedDirty = false;
        }
        return this.cachedMiningSpeed;
    }

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void onLivingUpdate(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player.worldObj.isRemote) return;

        if (!QualityCombinedConfig.isEnableAffixes()) {
            AttributeInstance movementSpeed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            if (movementSpeed != null) {
                AttributeModifier oldMod = movementSpeed.getModifier(Constants.SWIFTNESS_MODIFIER_UUID);
                if (oldMod != null) {
                    movementSpeed.removeModifier(oldMod);
                }
            }
            this.lastSwiftnessBonus = 0.0f;
            this.cachedMiningSpeed = 1.0f;
            this.miningSpeedDirty = false;
            this.swiftness_dirty = false;
            return;
        }

        ItemStack currentHeld = player.getHeldItemStack();
        int currentHash = (currentHeld == null) ? 0 : currentHeld.hashCode();
        if (currentHash != this.lastHeldItemHash) {
            this.markSwiftnessDirty();
            this.lastHeldItemHash = currentHash;
        }

        if (!swiftness_dirty) return;

        swiftness_dirty = false;
        float totalBonus = 0.0f;

        for (ItemStack stack : player.inventory.armorInventory) {
            if (stack != null && stack.getItem() instanceof ItemArmor) {
                totalBonus += AffixEffects.getEffectBonus(stack, EffectTypes.MOVEMENT_SPEED);
            }
        }

        ItemStack held = player.getHeldItemStack();
        if (held != null && !(held.getItem() instanceof ItemArmor)) {
            totalBonus += AffixEffects.getEffectBonus(held, EffectTypes.MOVEMENT_SPEED);
        }

        if (Math.abs(totalBonus - lastSwiftnessBonus) < 0.0001f) return;
        lastSwiftnessBonus = totalBonus;

        AttributeInstance movementSpeed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (movementSpeed == null) return;

        AttributeModifier oldMod = movementSpeed.getModifier(Constants.SWIFTNESS_MODIFIER_UUID);
        if (oldMod != null) {
            movementSpeed.removeModifier(oldMod);
        }

        if (totalBonus > 0.0f) {
            AttributeModifier newMod = new AttributeModifier(Constants.SWIFTNESS_MODIFIER_UUID, "Swiftness bonus", totalBonus, 0);
            movementSpeed.applyModifier(newMod);
        }
    }

    @Inject(method = "getCurrentPlayerStrVsBlock", at = @At("RETURN"), cancellable = true)
    private void applyMiningSpeedAffix(int x, int y, int z, boolean apply_held_item, CallbackInfoReturnable<Float> cir) {
        if (!QualityCombinedConfig.isEnableAffixes()) return;
        if (!apply_held_item) return;
        EntityPlayer player = (EntityPlayer) (Object) this;
        ItemStack heldStack = player.getHeldItemStack();
        if (heldStack == null) return;
        float original = cir.getReturnValue();
        if (original <= 0.0f) return;
        float multiplier = this.getCachedMiningSpeed();
        if (Math.abs(multiplier - 1.0f) < 0.0001f) return;
        cir.setReturnValue(original * multiplier);
    }
}
