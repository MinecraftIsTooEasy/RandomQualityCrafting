package com.github.hahahha.randomqualitycrafting.util;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;

public final class EnvironmentImmunityUtil {
    private EnvironmentImmunityUtil() {}

    public static boolean hasEnvironmentImmunity(Entity entity) {
        if (!(entity instanceof EntityPlayer)) {
            return false;
        }
        return hasEnvironmentImmunity((EntityPlayer) entity);
    }

    public static boolean hasEnvironmentImmunity(EntityLivingBase living) {
        if (!(living instanceof EntityPlayer)) {
            return false;
        }
        return hasEnvironmentImmunity((EntityPlayer) living);
    }

    public static boolean hasEnvironmentImmunity(EntityPlayer player) {
        if (player == null || !QualityCombinedConfig.isEnableAffixes()) {
            return false;
        }
        ItemStack leggings = AffixEffects.findArmorByType(player, 2);
        return AffixEffects.getEffectLevel(leggings, EffectTypes.ENVIRONMENT_IMMUNITY) > 0;
    }
}
