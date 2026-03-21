package com.github.hahahha.randomqualitycrafting.util;

import com.github.hahahha.randomqualitycrafting.affix.Affix;
import com.github.hahahha.randomqualitycrafting.affix.AffixConfig;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;

import java.util.Collections;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

public final class FateHelmUtil {
    public static final int MODE_NONE = 0;
    public static final int MODE_ATTACK = 1;
    public static final int MODE_PROTECTION = 2;
    public static final int MODE_SWIFTNESS = 3;

    private static final double ATTACK_BONUS = 3.0d;
    private static final float DEFAULT_PROTECTION_BASE = 0.1f;
    private static final float DEFAULT_SWIFTNESS_BASE = 0.04f;
    private static final String TAG_MODE = "rqc_fate_helm_mode";

    private static final Map<EntityPlayer, Integer> ACTIVE_MODES =
            Collections.synchronizedMap(new WeakHashMap<EntityPlayer, Integer>());

    private FateHelmUtil() {}

    public static int getActiveMode(EntityPlayer player) {
        if (player == null) {
            return MODE_NONE;
        }
        Integer mode = ACTIVE_MODES.get(player);
        return mode == null ? MODE_NONE : mode;
    }

    public static int getActiveMode(ItemStack helmet) {
        if (helmet == null || helmet.stackTagCompound == null) {
            return MODE_NONE;
        }
        return normalizeMode(helmet.stackTagCompound.getInteger(TAG_MODE));
    }

    public static int getActiveMode(EntityPlayer player, ItemStack helmet) {
        int fromHelmet = getActiveMode(helmet);
        if (fromHelmet != MODE_NONE) {
            return fromHelmet;
        }
        return getActiveMode(player);
    }

    public static void setActiveMode(EntityPlayer player, int mode) {
        mode = normalizeMode(mode);
        if (player == null) {
            return;
        }
        if (mode == MODE_NONE) {
            ACTIVE_MODES.remove(player);
            return;
        }
        ACTIVE_MODES.put(player, mode);
    }

    public static void setActiveMode(EntityPlayer player, ItemStack helmet, int mode) {
        mode = normalizeMode(mode);
        setActiveMode(player, mode);
        setHelmetMode(helmet, mode);
    }

    public static void clearActiveMode(EntityPlayer player) {
        if (player == null) {
            return;
        }
        ACTIVE_MODES.remove(player);
    }

    public static void clearActiveMode(EntityPlayer player, ItemStack helmet) {
        clearActiveMode(player);
        setHelmetMode(helmet, MODE_NONE);
    }

    public static int rollNextMode(Random random, int currentMode) {
        if (random == null) {
            random = new Random();
        }

        int mode = MODE_ATTACK + random.nextInt(3);
        if (currentMode >= MODE_ATTACK && currentMode <= MODE_SWIFTNESS && mode == currentMode) {
            mode = MODE_ATTACK + (mode % 3);
        }
        return mode;
    }

    public static double getAttackBonus() {
        return ATTACK_BONUS;
    }

    public static float getProtectionEquivalentBonus() {
        return getLevelThreeAffixBonus("protection", DEFAULT_PROTECTION_BASE);
    }

    public static double getSwiftnessEquivalentBonus() {
        return (double) getLevelThreeAffixBonus("swiftness", DEFAULT_SWIFTNESS_BASE);
    }

    private static int normalizeMode(int mode) {
        if (mode < MODE_ATTACK || mode > MODE_SWIFTNESS) {
            return MODE_NONE;
        }
        return mode;
    }

    private static void setHelmetMode(ItemStack helmet, int mode) {
        if (helmet == null) {
            return;
        }
        if (mode == MODE_NONE) {
            if (helmet.stackTagCompound != null) {
                helmet.stackTagCompound.removeTag(TAG_MODE);
                if (helmet.stackTagCompound.hasNoTags()) {
                    helmet.setTagCompound(null);
                }
            }
            return;
        }
        if (helmet.stackTagCompound == null) {
            helmet.setTagCompound(new NBTTagCompound());
        }
        helmet.stackTagCompound.setInteger(TAG_MODE, mode);
    }

    private static float getLevelThreeAffixBonus(String affixId, float fallbackBase) {
        Affix affix = AffixConfig.getInstance().getAffix(affixId);
        float base = affix != null ? affix.getBase() : fallbackBase;
        return base * 3.0f;
    }
}
