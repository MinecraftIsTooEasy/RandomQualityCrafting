package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.util.EnvironmentImmunityUtil;
import net.minecraft.BlockSoulSand;
import net.minecraft.Entity;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(BlockSoulSand.class)
public class MixinBlockSoulSand_EnvironmentImmunity {

    @ModifyConstant(method = "onEntityCollidedWithBlock", constant = @Constant(doubleValue = 0.4d))
    private double neutralizeSoulSandSlowdown(
            double original,
            World world,
            int x,
            int y,
            int z,
            Entity entity
    ) {
        if (EnvironmentImmunityUtil.hasEnvironmentImmunity(entity)) {
            return 1.0d;
        }
        return original;
    }
}
