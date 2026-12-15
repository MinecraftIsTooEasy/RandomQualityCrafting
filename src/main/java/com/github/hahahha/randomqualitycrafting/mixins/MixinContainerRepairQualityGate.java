package com.github.hahahha.randomqualitycrafting.mixins;

import net.minecraft.Container;
import net.minecraft.ContainerRepair;
import net.minecraft.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ContainerRepair.class)
public abstract class MixinContainerRepairQualityGate extends Container {
    protected MixinContainerRepairQualityGate(EntityPlayer player) {
        super(player);
    }

    @Inject(
            method = "isRepairing(Z)Z",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/ContainerRepair;repair_fail_condition:I",
                    shift = At.Shift.AFTER,
                    opcode = 181
            ),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/Item;hasQuality()Z"
                    )
            ),
            require = 0
    )
    private void clearQualityRepairRequirement(boolean byConsumable, CallbackInfoReturnable<Boolean> cir) {
        this.repair_fail_condition = 0;
    }
}
