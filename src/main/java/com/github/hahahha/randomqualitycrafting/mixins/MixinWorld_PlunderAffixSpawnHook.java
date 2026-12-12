package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.PlunderDropRuntimeContext;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.ItemStack;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(value = World.class, priority = 900)
public class MixinWorld_PlunderAffixSpawnHook {

    @Inject(method = "spawnEntityInWorld(Lnet/minecraft/Entity;)Z", at = @At("RETURN"), require = 0)
    private void applyPlunderToDirectWorldDrops(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) {
            return;
        }
        if (!(entity instanceof EntityItem)) {
            return;
        }

        World world = (World) (Object) this;
        if (world.isRemote) {
            return;
        }

        EntityItem dropped = (EntityItem) entity;
        if (dropped.dropped_by_player) {
            PlunderDropRuntimeContext.markPlayerDropped(dropped.getEntityItem());
            return;
        }

        PlunderDropRuntimeContext.PlunderContext context = PlunderDropRuntimeContext.get();
        if (context == null || context.victim == null || PlunderDropRuntimeContext.isDuplicating()) {
            return;
        }

        Entity currentDropper = PlunderDropRuntimeContext.getCurrentDropper();
        if (currentDropper == context.victim) {
            return;
        }

        ItemStack stack = dropped.getEntityItem();
        if (stack == null || stack.stackSize <= 0) {
            return;
        }
        if (PlunderDropRuntimeContext.isPlayerDropped(stack)) {
            return;
        }
        if (QualityCombinedConfig.isPlunderDropBlacklisted(stack)) {
            return;
        }

        double dx = dropped.posX - context.victim.posX;
        double dy = dropped.posY - context.victim.posY;
        double dz = dropped.posZ - context.victim.posZ;
        if (dx * dx + dy * dy + dz * dz > 16.0d) {
            return;
        }

        Random rng = context.random == null ? world.rand : context.random;
        if (rng.nextFloat() >= context.chance) {
            return;
        }

        try {
            PlunderDropRuntimeContext.beginDuplicating();
            EntityItem extra = new EntityItem(world, dropped.posX, dropped.posY, dropped.posZ, stack.copy());
            extra.delayBeforeCanPickup = dropped.delayBeforeCanPickup;
            extra.motionX = dropped.motionX;
            extra.motionY = dropped.motionY;
            extra.motionZ = dropped.motionZ;
            world.spawnEntityInWorld(extra);
        } finally {
            PlunderDropRuntimeContext.endDuplicating();
        }
    }
}
