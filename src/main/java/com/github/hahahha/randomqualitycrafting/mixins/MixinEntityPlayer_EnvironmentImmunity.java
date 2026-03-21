package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.util.EnvironmentImmunityUtil;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.EntityDamageResult;
import net.minecraft.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer_EnvironmentImmunity {

    @Inject(method = "attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;", at = @At("HEAD"), cancellable = true)
    private void applyEnvironmentImmunity(Damage damage, CallbackInfoReturnable<EntityDamageResult> cir) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        if (damage == null) {
            return;
        }
        DamageSource source = damage.getSource();
        if (source == null || !source.isCactus()) {
            return;
        }
        if (!EnvironmentImmunityUtil.hasEnvironmentImmunity(player)) {
            return;
        }
        cir.setReturnValue(null);
    }
}
