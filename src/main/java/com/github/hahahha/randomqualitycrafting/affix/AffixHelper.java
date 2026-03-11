package com.github.hahahha.randomqualitycrafting.affix;

import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import moddedmite.rustedironcore.random.RandomUtil;
import net.minecraft.EnumQuality;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class AffixHelper {
    private static final String AFFIX_TAG = "affixes";

    public static List<AffixInstance> getAffixes(ItemStack stack) {
        List<AffixInstance> result = new ArrayList<>();
        if (stack == null || stack.stackTagCompound == null) return result;
        NBTTagList list = stack.stackTagCompound.getTagList(AFFIX_TAG);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = (NBTTagCompound) list.tagAt(i);
            String id = tag.getString("id");
            int level = tag.getInteger("level");
            result.add(new AffixInstance(id, level));
        }
        return result;
    }

    public static void setAffixes(ItemStack stack, List<AffixInstance> affixes) {
        if (stack == null) return;
        if (stack.stackTagCompound == null) {
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagList list = new NBTTagList();
        for (AffixInstance inst : affixes) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("id", inst.getAffixId());
            tag.setInteger("level", inst.getLevel());
            list.appendTag(tag);
        }
        stack.stackTagCompound.setTag(AFFIX_TAG, list);
    }

    public static List<Affix> getApplicableAffixes(ItemStack stack) {
        List<Affix> applicable = new ArrayList<>();
        net.minecraft.Item item = stack.getItem();
        for (Affix affix : AffixConfig.getInstance().getAllAffixes()) {
            if (isApplicable(affix, item)) {
                applicable.add(affix);
            }
        }
        return applicable;
    }

    private static boolean isApplicable(Affix affix, net.minecraft.Item item) {
        String type = affix.getType();
        if ("universal".equals(type)) return true;
        boolean isWeapon = item instanceof net.minecraft.ItemSword ||
                item instanceof net.minecraft.ItemDagger ||
                item instanceof net.minecraft.ItemWarHammer ||
                item instanceof net.minecraft.ItemBattleAxe;
        boolean isTool = item instanceof net.minecraft.ItemPickaxe ||
                item instanceof net.minecraft.ItemShovel ||
                item instanceof net.minecraft.ItemAxe ||
                item instanceof net.minecraft.ItemHatchet ||
                item instanceof net.minecraft.ItemMattock;
        boolean isArmor = item instanceof net.minecraft.ItemArmor;
        if ("weapon".equals(type) && isWeapon) return true;
        if ("tool".equals(type) && isTool) return true;
        if ("armor".equals(type) && isArmor) return true;
        return false;
    }

    public static List<AffixInstance> generateRandomAffixes(ItemStack stack, Random random) {
        if (!QualityCombinedConfig.isEnableAffixes()) return Collections.emptyList();

        EnumQuality quality = stack.getQuality();
        if (quality == null) quality = EnumQuality.average;
        int totalLevel = QualityCombinedConfig.getTotalAffixLevel(quality);

        List<Affix> applicable = getApplicableAffixes(stack);
        if (applicable.isEmpty() || totalLevel <= 0) return Collections.emptyList();

        List<Affix> remaining = new ArrayList<>(applicable);
        List<AffixInstance> instances = new ArrayList<>();
        int remainingLevels = totalLevel;

        while (remainingLevels > 0 && !remaining.isEmpty()) {
            Affix selected = RandomUtil.getRandomEntry(remaining, random);
            if (selected == null) break;

            int maxAssign = Math.min(remainingLevels, selected.getMaxLevel());
            if (maxAssign < 1) {
                remaining.remove(selected);
                continue;
            }
            int level = random.nextInt(maxAssign) + 1;

            instances.add(new AffixInstance(selected.getId(), level));
            remainingLevels -= level;

            remaining.remove(selected);
        }

        return instances;
    }

    public static float applyEffectMultiplier(ItemStack stack, String effect, float baseValue) {
        List<AffixInstance> affixes = getAffixes(stack);
        float multiplier = 1.0f;
        for (AffixInstance inst : affixes) {
            Affix affix = inst.getAffix();
            if (affix != null && affix.getEffect().equals(effect)) {
                multiplier += affix.getBase() * inst.getLevel();
            }
        }
        return baseValue * multiplier;
    }
}