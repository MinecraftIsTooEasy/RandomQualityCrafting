package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.util.CraftedQualityRollContext;
import com.github.hahahha.randomqualitycrafting.util.QualityHelper;
import net.minecraft.EntityPlayer;
import net.minecraft.InventoryPlayer;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryPlayer.class)
public class MixinInventoryPlayer_CraftedQuality {
    @Shadow(remap = false)
    public EntityPlayer player;

    @Inject(
            method = "addItemStackToInventoryOrDropIt(Lnet/minecraft/ItemStack;)V",
            at = @At("HEAD")
    )
    private void randomizeCraftedInventoryCopy(ItemStack stack, CallbackInfo ci) {
        if (stack == null || this.player == null || this.player.worldObj.isRemote) {
            return;
        }
        if (CraftedQualityRollContext.consume(this.player, stack)) {
            QualityHelper.applyRandomQuality(stack);
        }
    }
}
