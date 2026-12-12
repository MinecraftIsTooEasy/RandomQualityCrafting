package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.FeatureGate;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import net.minecraft.SlotCrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SlotCrafting.class)
public class MixinSlotCrafting_DisableFeatures {

    private boolean shouldDisableRightClickForCurrentResult() {
        if (!FeatureGate.isRandomQualityEnabled()) {
            return false;
        }
        ItemStack stack = ((Slot) (Object) this).getStack();
        if (stack == null) {
            return false;
        }
        Item item = stack.getItem();
        return item != null && item.hasQuality();
    }

    @Inject(method = "onSlotClicked", at = @At("HEAD"), cancellable = true)
    private void onSlotClicked(EntityPlayer player, int button, Container container, CallbackInfo ci) {
        if (button == 1 && shouldDisableRightClickForCurrentResult()) {
            ci.cancel();
        }
    }

    @Inject(method = "getNumCraftingResults", at = @At("HEAD"), cancellable = true)
    private void getNumCraftingResults(EntityPlayer player, CallbackInfoReturnable<Integer> cir) {
        if (shouldDisableRightClickForCurrentResult()) {
            cir.setReturnValue(1);
        }
    }
}
