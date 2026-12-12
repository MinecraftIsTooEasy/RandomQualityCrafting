package com.github.hahahha.randomqualitycrafting.mixins;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.github.hahahha.randomqualitycrafting.network.PacketHandler;

@Mixin(value = NetClientHandler.class, priority = 800)
public class MixinNetClientHandler {
    @Inject(method = "handleOpenWindow", at = @At("HEAD"), cancellable = true)
    public void onHandleOpenWindow(Packet100OpenWindow packet, CallbackInfo ci) {
        if (PacketHandler.handleOpenWorkbenchPacket(packet)) {
            ci.cancel();
        }
    }
}
