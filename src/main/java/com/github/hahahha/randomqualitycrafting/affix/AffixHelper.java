package com.github.hahahha.randomqualitycrafting.affix;

import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.api.AffixPoolApi;
import moddedmite.rustedironcore.random.IntegerWeightedEntry;
import moddedmite.rustedironcore.random.RandomUtil;
import net.minecraft.EnumQuality;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;

import java.util.*;

public class AffixHelper {
    private static final String AFFIX_TAG = "affixes";
    private static final String FATE_HELM_AFFIX_ID = "fate_helm";
    private static final String ENVIRONMENT_IMMUNITY_AFFIX_ID = "environment_immunity";
    private static final String SHARPNESS_AFFIX_ID = "sharpness";
    private static final String CROWSTRIKE_AFFIX_ID = "crowstrike";

    public static List<AffixInstance> getAffixes(ItemStack stack) {
        List<AffixInstance> result = new ArrayList<>();
        if (stack == null || stack.stackTagCompound == null) return result;
        NBTTagList list = stack.stackTagCompound.getTagList(AFFIX_TAG);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = (NBTTagCompound) list.tagAt(i);
            String id = tag.getString("id");
            int level = tag.getInteger("level");
            result.add(new AffixInstance(id, normalizeAffixLevel(id, level)));
        }
        return result;
    }

    public static void setAffixes(ItemStack stack, List<AffixInstance> affixes) {
        if (stack == null) return;

        if (affixes == null || affixes.isEmpty()) {
            if (stack.stackTagCompound != null) {
                stack.stackTagCompound.removeTag(AFFIX_TAG);
                if (stack.stackTagCompound.hasNoTags()) {
                    stack.setTagCompound(null);
                }
            }
            return;
        }

        if (stack.stackTagCompound == null) {
            stack.setTagCompound(new NBTTagCompound());
        }

        NBTTagList list = new NBTTagList();
        for (AffixInstance inst : affixes) {
            NBTTagCompound tag = new NBTTagCompound();
            String id = inst.getAffixId();
            tag.setString("id", id);
            tag.setInteger("level", normalizeAffixLevel(id, inst.getLevel()));
            list.appendTag(tag);
        }
        stack.stackTagCompound.setTag(AFFIX_TAG, list);
    }

    public static List<Affix> getApplicableAffixes(ItemStack stack) {
        List<Affix> applicable = new ArrayList<>();
        if (stack == null) {
            return applicable;
        }
        net.minecraft.Item item = stack.getItem();
        for (Affix affix : AffixConfig.getInstance().getAllAffixes()) {
            if (isApplicable(affix, item)
                    || AffixPoolApi.hasAffixForItem(item, affix.getId())) {
                applicable.add(affix);
            }
        }
        return applicable;
    }

    private static boolean isApplicable(Affix affix, net.minecraft.Item item) {
        boolean isArmor = item instanceof net.minecraft.ItemArmor
                || AffixPoolApi.isInPool(item, AffixPoolApi.ARMOR)
                || AffixPoolApi.isInPool(item, AffixPoolApi.HELMET)
                || AffixPoolApi.isInPool(item, AffixPoolApi.CHEST)
                || AffixPoolApi.isInPool(item, AffixPoolApi.LEGGINGS)
                || AffixPoolApi.isInPool(item, AffixPoolApi.BOOTS);
        boolean isPickaxe = item instanceof net.minecraft.ItemPickaxe
                || AffixPoolApi.isInPool(item, AffixPoolApi.PICKAXE);
        boolean isAxe = item instanceof net.minecraft.ItemAxe;
        boolean isShovel = item instanceof net.minecraft.ItemShovel;
        boolean isHelmet = (item instanceof net.minecraft.ItemArmor
                && ((net.minecraft.ItemArmor) item).armorType == 0)
                || AffixPoolApi.isInPool(item, AffixPoolApi.HELMET);
        boolean isBoots = (item instanceof net.minecraft.ItemArmor
                && ((net.minecraft.ItemArmor) item).armorType == 3)
                || AffixPoolApi.isInPool(item, AffixPoolApi.BOOTS);
        boolean isLeggings = (item instanceof net.minecraft.ItemArmor
                && ((net.minecraft.ItemArmor) item).armorType == 2)
                || AffixPoolApi.isInPool(item, AffixPoolApi.LEGGINGS);
        boolean isChest = (item instanceof net.minecraft.ItemArmor
                && ((net.minecraft.ItemArmor) item).armorType == 1)
                || AffixPoolApi.isInPool(item, AffixPoolApi.CHEST);
        boolean isTool = AffixPoolApi.isInPool(item, AffixPoolApi.TOOL)
                || AffixPoolApi.isInPool(item, AffixPoolApi.PICKAXE)
                || item instanceof net.minecraft.ItemPickaxe
                || item instanceof net.minecraft.ItemShovel
                || item instanceof net.minecraft.ItemAxe
                || item instanceof net.minecraft.ItemHatchet
                || item instanceof net.minecraft.ItemMattock;
        if ("swiftness".equals(affix.getId())) {
            return isBoots;
        }
        if ("dodge".equals(affix.getId())) {
            return isLeggings;
        }
        if ("enlightenment".equals(affix.getId())) {
            return isHelmet;
        }
        if (FATE_HELM_AFFIX_ID.equals(affix.getId())) {
            return isHelmet;
        }
        if ("prosperity".equals(affix.getId())) {
            return isPickaxe || isAxe || isShovel
                    || AffixPoolApi.isInPool(item, AffixPoolApi.TOOL);
        }
        if ("midas_touch".equals(affix.getId()) || "area_mining".equals(affix.getId())) {
            return isPickaxe;
        }
        if ("strong".equals(affix.getId()) || "vitality".equals(affix.getId()) || "berserk".equals(affix.getId())) {
            return isChest;
        }

        String type = affix.getType();
        if ("universal".equals(type)) return true;
        boolean isWeapon = AffixPoolApi.isInPool(item, AffixPoolApi.WEAPON) ||
                item instanceof net.minecraft.ItemSword ||
                item instanceof net.minecraft.ItemDagger ||
                item instanceof net.minecraft.ItemWarHammer ||
                item instanceof net.minecraft.ItemBattleAxe;
        if ("weapon".equals(type) && isWeapon) return true;
        if ("tool".equals(type) && isTool) return true;
        if ("pickaxe".equals(type) && isPickaxe) return true;
        if ("armor".equals(type) && (isArmor || AffixPoolApi.isInPool(item, AffixPoolApi.ARMOR))) return true;
        if ("helmet".equals(type) && isHelmet) return true;
        if ("boots".equals(type) && isBoots) return true;
        if ("leggings".equals(type) && isLeggings) return true;
        if ("chest".equals(type) && isChest) return true;
        return false;
    }

    public static List<AffixInstance> generateRandomAffixes(ItemStack stack, Random random) {
        if (!QualityCombinedConfig.isEnableAffixes()) return Collections.emptyList();

        if (stack == null) return Collections.emptyList();
        EnumQuality quality = stack.getQuality();
        if (quality == null) quality = EnumQuality.average;
        int totalLevel = QualityCombinedConfig.getTotalAffixLevel(quality);
        return generateRandomAffixesWithTotalLevel(stack, random, totalLevel);
    }

    public static List<AffixInstance> generateRandomAffixesWithTotalLevel(ItemStack stack, Random random, int totalLevel) {
        if (!QualityCombinedConfig.isEnableAffixes()) return Collections.emptyList();
        if (stack == null || totalLevel <= 0) return Collections.emptyList();
        if (random == null) random = new Random();

        List<Affix> applicable = getApplicableAffixes(stack);
        if (applicable.isEmpty()) return Collections.emptyList();

        int minCount = Math.max(0, QualityCombinedConfig.getAffixCountMin());
        int maxCount = Math.max(minCount, QualityCombinedConfig.getAffixCountMax());
        int maxSelectableBySize = Math.min(applicable.size(), totalLevel);
        int maxPossibleCount = 0;
        for (int count = 1; count <= maxSelectableBySize; count++) {
            if (getLowestRequiredLevelSum(applicable, count) <= totalLevel) {
                maxPossibleCount = count;
            }
        }
        if (maxPossibleCount <= 0) return Collections.emptyList();

        minCount = Math.min(minCount, maxPossibleCount);
        maxCount = Math.min(maxCount, maxPossibleCount);
        if (maxCount <= 0) return Collections.emptyList();

        int targetCount = minCount;
        if (maxCount > minCount) {
            targetCount += random.nextInt(maxCount - minCount + 1);
        }

        // Ensure selected count can carry requested total level when possible.
        while (targetCount < maxCount && getTopCapacity(applicable, targetCount) < totalLevel) {
            targetCount++;
        }
        while (targetCount > minCount && getLowestRequiredLevelSum(applicable, targetCount) > totalLevel) {
            targetCount--;
        }
        if (targetCount <= 0) return Collections.emptyList();

        boolean weighted = QualityCombinedConfig.isAffixWeightedRandom();
        List<Affix> remaining = new ArrayList<>(applicable);
        List<Affix> selectedAffixes = new ArrayList<>();
        for (int i = 0; i < targetCount && !remaining.isEmpty(); i++) {
            int slotsAfterPick = targetCount - (selectedAffixes.size() + 1);
            List<Affix> candidates = new ArrayList<>();
            for (Affix candidate : remaining) {
                if (conflictsWithSelected(selectedAffixes, candidate)) {
                    continue;
                }
                int capacity = getCapacityOfSelectedWithCandidate(selectedAffixes, candidate);
                int required = getRequiredLevelSumWithCandidate(selectedAffixes, candidate);
                List<Affix> nextRemaining = new ArrayList<>(remaining);
                nextRemaining.remove(candidate);
                List<Affix> selectedWithCandidate = new ArrayList<>(selectedAffixes);
                selectedWithCandidate.add(candidate);
                List<Affix> compatibleRemaining = getCompatibleAffixes(nextRemaining, selectedWithCandidate);
                capacity += getTopCapacity(compatibleRemaining, slotsAfterPick);
                required += getLowestRequiredLevelSum(compatibleRemaining, slotsAfterPick);
                if (capacity >= totalLevel && required <= totalLevel) {
                    candidates.add(candidate);
                }
            }

            Affix selected = pickRandomAffix(candidates, random, weighted);
            if (selected == null) break;
            selectedAffixes.add(selected);
            remaining.remove(selected);
        }
        if (selectedAffixes.isEmpty()) return Collections.emptyList();

        while (getTotalCapacity(selectedAffixes) < totalLevel && selectedAffixes.size() < maxCount && !remaining.isEmpty()) {
            List<Affix> candidates = new ArrayList<>();
            for (Affix candidate : remaining) {
                if (conflictsWithSelected(selectedAffixes, candidate)) {
                    continue;
                }
                if (getRequiredLevelSumWithCandidate(selectedAffixes, candidate) <= totalLevel) {
                    candidates.add(candidate);
                }
            }
            Affix selected = pickRandomAffix(candidates, random, weighted);
            if (selected == null) {
                break;
            }
            selectedAffixes.add(selected);
            remaining.remove(selected);
        }

        Map<Affix, Integer> levelMap = new LinkedHashMap<>();
        int remainingLevels = totalLevel;
        for (Affix affix : selectedAffixes) {
            int initialLevel = getInitialLevelForAffix(affix);
            levelMap.put(affix, initialLevel);
            remainingLevels -= initialLevel;
        }
        if (remainingLevels < 0) {
            return Collections.emptyList();
        }

        while (remainingLevels > 0) {
            List<Affix> upgradable = new ArrayList<>();
            for (Affix affix : selectedAffixes) {
                int currentLevel = levelMap.get(affix);
                if (currentLevel < affix.getMaxLevel()) {
                    upgradable.add(affix);
                }
            }
            if (upgradable.isEmpty()) break;

            Affix target = pickRandomAffix(upgradable, random, weighted);
            if (target == null) break;

            levelMap.put(target, levelMap.get(target) + 1);
            remainingLevels--;
        }

        List<AffixInstance> instances = new ArrayList<>(levelMap.size());
        for (Map.Entry<Affix, Integer> entry : levelMap.entrySet()) {
            String id = entry.getKey().getId();
            instances.add(new AffixInstance(id, normalizeAffixLevel(id, entry.getValue())));
        }

        return instances;
    }

    private static int getCapacityOfSelectedWithCandidate(List<Affix> selected, Affix candidate) {
        int total = 0;
        for (Affix affix : selected) {
            total += getEffectiveMaxLevel(affix);
        }
        if (candidate != null) {
            total += getEffectiveMaxLevel(candidate);
        }
        return total;
    }

    private static int getTotalCapacity(List<Affix> affixes) {
        int total = 0;
        for (Affix affix : affixes) {
            total += getEffectiveMaxLevel(affix);
        }
        return total;
    }

    private static int getTopCapacity(List<Affix> affixes, int count) {
        if (affixes == null || affixes.isEmpty() || count <= 0) {
            return 0;
        }

        List<Affix> copy = new ArrayList<>(affixes);
        copy.sort(new Comparator<Affix>() {
            @Override
            public int compare(Affix a, Affix b) {
                return Integer.compare(getEffectiveMaxLevel(b), getEffectiveMaxLevel(a));
            }
        });

        int n = Math.min(count, copy.size());
        int total = 0;
        for (int i = 0; i < n; i++) {
            total += getEffectiveMaxLevel(copy.get(i));
        }
        return total;
    }

    private static int getRequiredLevelSumWithCandidate(List<Affix> selected, Affix candidate) {
        int total = 0;
        for (Affix affix : selected) {
            total += getInitialLevelForAffix(affix);
        }
        if (candidate != null) {
            total += getInitialLevelForAffix(candidate);
        }
        return total;
    }

    private static int getLowestRequiredLevelSum(List<Affix> affixes, int count) {
        if (affixes == null || affixes.isEmpty() || count <= 0) {
            return 0;
        }

        List<Affix> copy = new ArrayList<>(affixes);
        copy.sort(new Comparator<Affix>() {
            @Override
            public int compare(Affix a, Affix b) {
                return Integer.compare(getInitialLevelForAffix(a), getInitialLevelForAffix(b));
            }
        });

        int n = Math.min(count, copy.size());
        int total = 0;
        for (int i = 0; i < n; i++) {
            total += getInitialLevelForAffix(copy.get(i));
        }
        return total;
    }

    private static int getInitialLevelForAffix(Affix affix) {
        if (affix == null) {
            return 1;
        }
        if (isThreeLevelAffixId(affix.getId())) {
            return 3;
        }
        return 1;
    }

    private static int getEffectiveMaxLevel(Affix affix) {
        if (affix == null) {
            return 1;
        }
        if (isThreeLevelAffixId(affix.getId())) {
            return 3;
        }
        return Math.max(1, affix.getMaxLevel());
    }

    private static int normalizeAffixLevel(String affixId, int level) {
        int normalized = Math.max(0, level);
        if (isThreeLevelAffixId(affixId)) {
            return 1;
        }
        return normalized;
    }

    public static int getTotalAffixLevel(ItemStack stack) {
        int total = 0;
        for (AffixInstance inst : getAffixes(stack)) {
            if (inst != null) {
                if (isThreeLevelAffixId(inst.getAffixId())) {
                    total += 3;
                } else {
                    total += Math.max(0, inst.getLevel());
                }
            }
        }
        return total;
    }

    private static boolean isThreeLevelAffixId(String affixId) {
        return FATE_HELM_AFFIX_ID.equals(affixId) || ENVIRONMENT_IMMUNITY_AFFIX_ID.equals(affixId);
    }

    private static boolean conflictsWithSelected(List<Affix> selected, Affix candidate) {
        if (candidate == null || selected == null || selected.isEmpty()) {
            return false;
        }
        for (Affix affix : selected) {
            if (isConflictPair(affix, candidate)) {
                return true;
            }
        }
        return false;
    }

    private static List<Affix> getCompatibleAffixes(List<Affix> source, List<Affix> selected) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        if (selected == null || selected.isEmpty()) {
            return source;
        }

        List<Affix> compatible = new ArrayList<>(source.size());
        for (Affix affix : source) {
            if (!conflictsWithSelected(selected, affix)) {
                compatible.add(affix);
            }
        }
        return compatible;
    }

    private static boolean isConflictPair(Affix a, Affix b) {
        if (a == null || b == null) {
            return false;
        }
        return isConflictPair(a.getId(), b.getId());
    }

    private static boolean isConflictPair(String firstId, String secondId) {
        if (firstId == null || secondId == null) {
            return false;
        }
        boolean sharpnessVsCrowstrike = (SHARPNESS_AFFIX_ID.equals(firstId) && CROWSTRIKE_AFFIX_ID.equals(secondId))
                || (CROWSTRIKE_AFFIX_ID.equals(firstId) && SHARPNESS_AFFIX_ID.equals(secondId));
        return sharpnessVsCrowstrike;
    }

    private static Affix pickRandomAffix(List<Affix> affixes, Random random, boolean weighted) {
        if (affixes == null || affixes.isEmpty()) return null;
        if (!weighted) {
            return affixes.get(random.nextInt(affixes.size()));
        }

        List<WeightedAffixEntry> entries = new ArrayList<>(affixes.size());
        int totalWeight = 0;
        for (Affix affix : affixes) {
            int weight = Math.max(affix.getWeight(), 0);
            totalWeight += weight;
            entries.add(new WeightedAffixEntry(affix, weight));
        }
        if (totalWeight <= 0) {
            return affixes.get(random.nextInt(affixes.size()));
        }

        WeightedAffixEntry selected = RandomUtil.getRandomEntry(entries, random);
        if (selected != null) {
            return selected.affix;
        }
        return affixes.get(random.nextInt(affixes.size()));
    }

    private static final class WeightedAffixEntry implements IntegerWeightedEntry {
        private final Affix affix;
        private final int weight;

        private WeightedAffixEntry(Affix affix, int weight) {
            this.affix = affix;
            this.weight = weight;
        }

        @Override
        public int getWeight() {
            return this.weight;
        }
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
