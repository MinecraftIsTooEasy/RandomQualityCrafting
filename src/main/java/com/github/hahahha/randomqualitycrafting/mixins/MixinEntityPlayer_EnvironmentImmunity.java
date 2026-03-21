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

@Mixin(value = EntityPlayer.class, priority = 800)
public class MixinEntityPlayer_EnvironmentImmunity {

    @Inject(method = "attackEntityFrom(Lnet/minecraft/Damage;)Lnet/minecraft/EntityDamageResult;", at = @At("HEAD"))
    private void applyEnvironmentImmunity(Damage damage, CallbackInfoReturnable<EntityDamageResult> cir) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        if (damage == null) {
            return;
        }
        if (damage.isNil() || damage.getAmount() <= 0.0f) {
            return;
        }
        DamageSource source = damage.getSource();
        if (source == null || !source.isCactus()) {
            return;
        }
        if (!EnvironmentImmunityUtil.hasEnvironmentImmunity(player)) {
            return;
        }
        // Prefer mutating the incoming Damage over cancelling the whole call so
        // other mods' attackEntityFrom HEAD injectors can still run.
        damage.setNil();
    }
}
