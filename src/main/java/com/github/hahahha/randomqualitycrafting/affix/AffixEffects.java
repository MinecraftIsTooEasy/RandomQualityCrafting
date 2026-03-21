package com.github.hahahha.randomqualitycrafting.affix;

import net.minecraft.EntityPlayer;
import net.minecraft.ItemArmor;
import net.minecraft.ItemStack;

import java.util.List;

public final class AffixEffects {
    private AffixEffects() {}

    public static float getEffectBonus(ItemStack stack, String effectType) {
        if (stack == null || effectType == null) {
            return 0.0f;
        }

        List<AffixInstance> affixes = AffixHelper.getAffixes(stack);
        float bonus = 0.0f;
        for (AffixInstance inst : affixes) {
            Affix affix = inst.getAffix();
            if (affix != null && effectType.equals(affix.getEffect())) {
                bonus += affix.getBase() * inst.getLevel();
            }
        }
        return bonus;
    }

    public static float getHeldEffectBonus(EntityPlayer player, String effectType) {
        if (player == null) {
            return 0.0f;
        }
        return getEffectBonus(player.getHeldItemStack(), effectType);
    }

    public static int getEffectLevel(ItemStack stack, String effectType) {
        if (stack == null || effectType == null) {
            return 0;
        }

        List<AffixInstance> affixes = AffixHelper.getAffixes(stack);
        int level = 0;
        for (AffixInstance inst : affixes) {
            Affix affix = inst.getAffix();
            if (affix != null && effectType.equals(affix.getEffect())) {
                level += Math.max(0, inst.getLevel());
            }
        }
        return level;
    }

    public static float getArmorEffectBonus(EntityPlayer player, int armorType, String effectType) {
        ItemStack stack = findArmorByType(player, armorType);
        return getEffectBonus(stack, effectType);
    }

    public static ItemStack findArmorByType(EntityPlayer player, int armorType) {
        if (player == null || player.inventory == null || player.inventory.armorInventory == null) {
            return null;
        }

        for (ItemStack stack : player.inventory.armorInventory) {
            if (stack == null || !(stack.getItem() instanceof ItemArmor)) {
                continue;
            }
            ItemArmor armor = (ItemArmor) stack.getItem();
            if (armor.armorType == armorType) {
                return stack;
            }
        }
        return null;
    }
}
