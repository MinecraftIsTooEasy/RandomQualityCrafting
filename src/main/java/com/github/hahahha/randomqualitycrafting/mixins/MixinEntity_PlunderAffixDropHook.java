package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.PlunderDropRuntimeContext;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(value = Entity.class, priority = 900)
public class MixinEntity_PlunderAffixDropHook {

    @Inject(
            method = "dropItemStack(Lnet/minecraft/ItemStack;F)Lnet/minecraft/EntityItem;",
            at = @At("HEAD"),
            require = 0
    )
    private void captureDropper(ItemStack itemStack, float yOffset, CallbackInfoReturnable<EntityItem> cir) {
        PlunderDropRuntimeContext.setCurrentDropper((Entity) (Object) this);
    }

    @Inject(
            method = "dropItemStack(Lnet/minecraft/ItemStack;F)Lnet/minecraft/EntityItem;",
            at = @At("RETURN"),
            require = 0
    )
    private void applyPlunderExtraDrop(ItemStack itemStack, float yOffset, CallbackInfoReturnable<EntityItem> cir) {
        try {
            PlunderDropRuntimeContext.PlunderContext context = PlunderDropRuntimeContext.get();
            if (context == null || PlunderDropRuntimeContext.isDuplicating()) {
                return;
            }

            Entity self = (Entity) (Object) this;
            if (self != context.victim || self.worldObj == null || self.worldObj.isRemote) {
                return;
            }

            EntityItem droppedEntity = cir.getReturnValue();
            if (droppedEntity == null || itemStack == null) {
                return;
            }

            Random rng = context.random == null ? self.worldObj.rand : context.random;
            if (rng.nextFloat() >= context.chance) {
                return;
            }

            ItemStack extraDrop = droppedEntity.getEntityItem();
            if (extraDrop == null || extraDrop.stackSize <= 0) {
                return;
            }
            if (PlunderDropRuntimeContext.isPlayerDropped(extraDrop)) {
                return;
            }
            if (QualityCombinedConfig.isPlunderDropBlacklisted(extraDrop)) {
                return;
            }

            PlunderDropRuntimeContext.beginDuplicating();
            self.dropItemStack(extraDrop.copy(), yOffset);
        } finally {
            PlunderDropRuntimeContext.endDuplicating();
            PlunderDropRuntimeContext.clearCurrentDropper();
        }
    }
}
