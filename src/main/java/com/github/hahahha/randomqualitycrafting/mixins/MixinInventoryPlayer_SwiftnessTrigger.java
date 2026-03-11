package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.api.IMiningSpeedCache;
import com.github.hahahha.randomqualitycrafting.api.ISwiftnessDirty;
import net.minecraft.EntityPlayer;
import net.minecraft.InventoryPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryPlayer.class)
public class MixinInventoryPlayer_SwiftnessTrigger {

    @Inject(method = "changeCurrentItem", at = @At("HEAD"))
    private void onChangeCurrentItem(int direction, CallbackInfo ci) {
        InventoryPlayer inv = (InventoryPlayer) (Object) this;
        EntityPlayer player = inv.player;
        if (player instanceof ISwiftnessDirty) {
            ((ISwiftnessDirty) player).markSwiftnessDirty();
        }
        if (player instanceof IMiningSpeedCache) {
            ((IMiningSpeedCache) player).markMiningSpeedDirty();
        }
    }
}