package com.github.hahahha.randomqualitycrafting.listener;

import com.github.hahahha.randomqualitycrafting.affix.AffixHelper;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import moddedmite.rustedironcore.api.event.listener.ICombatListener;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;

public class CombatListener implements ICombatListener {

    @Override
    public float onArmorProtectionModify(ItemStack itemStack, EntityLivingBase owner, float original) {
        if (itemStack == null) return original;
        float bonus = AffixHelper.applyEffectMultiplier(itemStack, EffectTypes.ARMOR, 0f);
        return original + bonus;
    }

    @Override
    public float onPlayerStrVsBlockModify(EntityPlayer player, float original) {
        ItemStack held = player.getHeldItemStack();
        if (held != null) {
            float multiplier = AffixHelper.applyEffectMultiplier(held, EffectTypes.MINING_SPEED, 1.0f);
            return original * multiplier;
        }
        return original;
    }
}