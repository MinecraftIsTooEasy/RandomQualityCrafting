package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.FeatureGate;
import com.github.hahahha.randomqualitycrafting.util.CraftedQualityRollContext;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotCrafting.class)
public class MixinSlotCrafting_SimpleRandom {

    @Shadow(remap = false)
    private CraftingResult crafting_result;

    @Shadow(remap = false)
    private EntityPlayer thePlayer;

    @Inject(method = "onCrafting(Lnet/minecraft/ItemStack;)V", at = @At("RETURN"))
    private void prepareCraftedQualityRoll(ItemStack resultStack, CallbackInfo ci) {
        if (resultStack == null || this.thePlayer == null || this.thePlayer.worldObj.isRemote) {
            return;
        }
        if (crafting_result != null && crafting_result.quality_override != null) {
            return;
        }
        if (!FeatureGate.isRandomQualityEnabled()) {
            return;
        }
        CraftedQualityRollContext.arm(this.thePlayer, resultStack);
    }

}
