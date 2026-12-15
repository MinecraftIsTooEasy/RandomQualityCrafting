package com.github.hahahha.randomqualitycrafting.config;

import com.github.hahahha.randomqualitycrafting.api.PlunderDropBlacklistApi;
import com.github.hahahha.randomqualitycrafting.Compatibility;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.EnumQuality;
import net.minecraft.Item;
import net.minecraft.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class QualityCombinedConfig {
    private static QualityConfigData data = null;

    private static class QualityConfigData {
        LinkedHashMap<String, Integer> weights = new LinkedHashMap<>();
        LinkedHashMap<String, QualityAttribute> attributes = new LinkedHashMap<>();
        boolean enableRecast = true;
        boolean enableWorkbenchRandomQuality = true;
        boolean enableAffixes = true;
        int affixCountMin = 1;
        int affixCountMax = 3;
        boolean affixWeightedRandom = false;
        List<Integer> plunderDropItemIdBlacklist = new ArrayList<>();
        List<String> plunderDropUnlocalizedNameBlacklist = new ArrayList<>();
        Set<Integer> plunderDropItemIdBlacklistSet = new HashSet<>();
        Set<String> plunderDropUnlocalizedNameBlacklistSet = new HashSet<>();
    }

    public static class QualityAttribute {
        public float durability;
        public int totalAffixLevel;

        public QualityAttribute() {
            this.durability = 1.0f;
            this.totalAffixLevel = 0;
        }

        public QualityAttribute(float durability, int totalAffixLevel) {
            this.durability = durability;
            this.totalAffixLevel = totalAffixLevel;
        }
    }

    public static void loadFromJson(JsonObject root) {
        if (root == null) {
            loadDefault();
            return;
        }

        Gson gson = new Gson();
        QualityConfigData newData = new QualityConfigData();

        if (root.has("weights") && root.get("weights").isJsonObject()) {
            LinkedHashMap<String, Integer> weightMap = parseWeightMap(root.getAsJsonObject("weights"));
            newData.weights = weightMap.isEmpty() ? getDefaultWeights() : weightMap;
        } else if (root.has("probabilities") && root.get("probabilities").isJsonObject()) {
            // Backward compatibility: convert old probability config to relative weights.
            LinkedHashMap<String, Integer> weightMap = convertLegacyProbabilitiesToWeights(root.getAsJsonObject("probabilities"));
            newData.weights = weightMap.isEmpty() ? getDefaultWeights() : weightMap;
        } else {
            newData.weights = getDefaultWeights();
        }

        if (root.has("attributes") && root.get("attributes").isJsonObject()) {
            JsonObject attrObj = root.getAsJsonObject("attributes");
            LinkedHashMap<String, QualityAttribute> attrMap = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> entry : attrObj.entrySet()) {
                try {
                    QualityAttribute attr = gson.fromJson(entry.getValue(), QualityAttribute.class);
                    if (attr != null) {
                        attrMap.put(entry.getKey(), attr);
                    }
                } catch (Exception ignored) {}
            }
            newData.attributes = attrMap.isEmpty() ? getDefaultAttributes() : attrMap;
        } else {
            newData.attributes = getDefaultAttributes();
        }

        if (root.has("enableRecast")) newData.enableRecast = root.get("enableRecast").getAsBoolean();
        if (root.has("enableWorkbenchRandomQuality")) {
            newData.enableWorkbenchRandomQuality = root.get("enableWorkbenchRandomQuality").getAsBoolean();
        } else if (root.has("enableITECompatibility")) {
            // Preserve the old runtime behavior when loading an unmigrated config.
            boolean legacyCompatibility = root.get("enableITECompatibility").getAsBoolean();
            newData.enableWorkbenchRandomQuality = !legacyCompatibility || !Compatibility.HAS_ITE;
        }
        if (root.has("enableAffixes")) newData.enableAffixes = root.get("enableAffixes").getAsBoolean();
        if (root.has("affixCountMin")) newData.affixCountMin = root.get("affixCountMin").getAsInt();
        if (root.has("affixCountMax")) newData.affixCountMax = root.get("affixCountMax").getAsInt();
        if (root.has("affixWeightedRandom")) newData.affixWeightedRandom = root.get("affixWeightedRandom").getAsBoolean();
        if (root.has("plunderDropItemIdBlacklist") && root.get("plunderDropItemIdBlacklist").isJsonArray()) {
            List<Integer> ids = new ArrayList<>();
            for (JsonElement elem : root.getAsJsonArray("plunderDropItemIdBlacklist")) {
                try {
                    ids.add(elem.getAsInt());
                } catch (Exception ignored) {}
            }
            newData.plunderDropItemIdBlacklist = ids;
        } else {
            newData.plunderDropItemIdBlacklist = new ArrayList<>();
        }
        if (root.has("plunderDropUnlocalizedNameBlacklist") && root.get("plunderDropUnlocalizedNameBlacklist").isJsonArray()) {
            List<String> names = new ArrayList<>();
            for (JsonElement elem : root.getAsJsonArray("plunderDropUnlocalizedNameBlacklist")) {
                try {
                    String value = elem.getAsString();
                    if (value != null) {
                        String normalized = normalizeName(value);
                        if (!normalized.isEmpty()) {
                            names.add(normalized);
                        }
                    }
                } catch (Exception ignored) {}
            }
            newData.plunderDropUnlocalizedNameBlacklist = names;
        } else {
            newData.plunderDropUnlocalizedNameBlacklist = new ArrayList<>();
        }

        if (newData.affixCountMin < 0) newData.affixCountMin = 0;
        if (newData.affixCountMax < 0) newData.affixCountMax = 0;
        if (newData.affixCountMax < newData.affixCountMin) {
            newData.affixCountMax = newData.affixCountMin;
        }

        newData.plunderDropItemIdBlacklistSet = new HashSet<>(newData.plunderDropItemIdBlacklist);
        newData.plunderDropUnlocalizedNameBlacklistSet = new HashSet<>(newData.plunderDropUnlocalizedNameBlacklist);

        data = newData;
    }

    public static void loadDefault() {
        data = getDefaultData();
    }

    public static LinkedHashMap<String, Integer> getDefaultWeights() {
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        map.put("wretched", 30);
        map.put("poor", 120);
        map.put("average", 650);
        map.put("fine", 90);
        map.put("excellent", 60);
        map.put("superb", 30);
        map.put("masterwork", 15);
        map.put("legendary", 5);
        return map;
    }

    public static LinkedHashMap<String, Double> getDefaultProbabilities() {
        return toProbabilityMap(getDefaultWeights());
    }

    public static LinkedHashMap<String, QualityAttribute> getDefaultAttributes() {
        LinkedHashMap<String, QualityAttribute> map = new LinkedHashMap<>();
        map.put("wretched", new QualityAttribute(0.6f, 1));
        map.put("poor",    new QualityAttribute(0.75f, 1));
        map.put("average", new QualityAttribute(1.0f, 2));
        map.put("fine",    new QualityAttribute(1.5f, 4));
        map.put("excellent", new QualityAttribute(2.0f, 6));
        map.put("superb",  new QualityAttribute(2.5f, 8));
        map.put("masterwork", new QualityAttribute(3.0f, 10));
        map.put("legendary", new QualityAttribute(3.5f, 12));
        return map;
    }

    private static QualityConfigData getDefaultData() {
        QualityConfigData defaultData = new QualityConfigData();
        defaultData.weights = getDefaultWeights();
        defaultData.attributes = getDefaultAttributes();
        defaultData.enableRecast = true;
        defaultData.enableWorkbenchRandomQuality = true;
        defaultData.enableAffixes = true;
        defaultData.affixCountMin = 1;
        defaultData.affixCountMax = 3;
        defaultData.affixWeightedRandom = false;
        defaultData.plunderDropItemIdBlacklist = new ArrayList<>();
        defaultData.plunderDropUnlocalizedNameBlacklist = new ArrayList<>();
        defaultData.plunderDropItemIdBlacklistSet = new HashSet<>();
        defaultData.plunderDropUnlocalizedNameBlacklistSet = new HashSet<>();
        return defaultData;
    }

    public static boolean isRecastEnabled() {
        if (data == null) loadDefault();
        return data.enableRecast;
    }

    public static boolean isWorkbenchRandomQualityEnabled() {
        if (data == null) loadDefault();
        return data.enableWorkbenchRandomQuality;
    }

    /** @deprecated Use {@link #isWorkbenchRandomQualityEnabled()}. */
    @Deprecated
    public static boolean isITECompatibilityEnabled() {
        return isWorkbenchRandomQualityEnabled();
    }

    public static boolean isEnableAffixes() {
        if (data == null) loadDefault();
        return data.enableAffixes;
    }

    public static int getAffixCountMin() {
        if (data == null) loadDefault();
        return data.affixCountMin;
    }

    public static int getAffixCountMax() {
        if (data == null) loadDefault();
        return data.affixCountMax;
    }

    public static boolean isAffixWeightedRandom() {
        if (data == null) loadDefault();
        return data.affixWeightedRandom;
    }

    public static List<Integer> getPlunderDropItemIdBlacklist() {
        if (data == null) loadDefault();
        return Collections.unmodifiableList(data.plunderDropItemIdBlacklist);
    }

    public static List<String> getPlunderDropUnlocalizedNameBlacklist() {
        if (data == null) loadDefault();
        return Collections.unmodifiableList(data.plunderDropUnlocalizedNameBlacklist);
    }

    public static boolean isPlunderDropBlacklisted(ItemStack stack) {
        if (data == null) loadDefault();
        if (stack == null) {
            return false;
        }
        if (PlunderDropBlacklistApi.isBlacklisted(stack)) {
            return true;
        }
        if (data.plunderDropItemIdBlacklistSet.contains(stack.itemID)) {
            return true;
        }
        Item item = stack.getItem();
        if (item == null) {
            return false;
        }
        String name = normalizeName(item.getUnlocalizedName());
        return matchesNameBlacklist(name, data.plunderDropUnlocalizedNameBlacklistSet);
    }

    public static double[] getProbabilities() {
        if (data == null) loadDefault();
        EnumQuality[] qualities = EnumQuality.values();
        double[] array = new double[qualities.length];
        long totalWeight = 0L;
        for (int i = 0; i < qualities.length; i++) {
            String key = qualities[i].name().toLowerCase();
            totalWeight += Math.max(0, data.weights.getOrDefault(key, 0));
        }
        if (totalWeight <= 0L) {
            return array;
        }
        for (int i = 0; i < qualities.length; i++) {
            String key = qualities[i].name().toLowerCase();
            int weight = Math.max(0, data.weights.getOrDefault(key, 0));
            array[i] = (double) weight / (double) totalWeight;
        }
        return array;
    }

    public static int[] getQualityWeights() {
        if (data == null) loadDefault();
        EnumQuality[] qualities = EnumQuality.values();
        int[] array = new int[qualities.length];
        for (int i = 0; i < qualities.length; i++) {
            String key = qualities[i].name().toLowerCase();
            array[i] = Math.max(0, data.weights.getOrDefault(key, 0));
        }
        return array;
    }

    public static float getDurabilityModifier(EnumQuality quality) {
        if (data == null) loadDefault();
        if (quality == null) quality = EnumQuality.average;
        String key = quality.name().toLowerCase();
        QualityAttribute attr = data.attributes.get(key);
        return attr != null ? attr.durability : getDefaultDurability(quality);
    }

    public static int getTotalAffixLevel(EnumQuality quality) {
        if (data == null) loadDefault();
        if (quality == null) quality = EnumQuality.average;
        String key = quality.name().toLowerCase();
        QualityAttribute attr = data.attributes.get(key);
        return attr != null ? attr.totalAffixLevel : getDefaultTotalAffixLevel(quality);
    }

    private static float getDefaultDurability(EnumQuality quality) {
        switch (quality) {
            case wretched: return 0.6f;
            case poor: return 0.75f;
            case average: return 1.0f;
            case fine: return 1.5f;
            case excellent: return 2.0f;
            case superb: return 2.5f;
            case masterwork: return 3.0f;
            case legendary: return 3.5f;
            default: return 1.0f;
        }
    }

    private static int getDefaultTotalAffixLevel(EnumQuality quality) {
        switch (quality) {
            case wretched:
            case poor:
                return 1;
            case average:
                return 2;
            case fine:
                return 4;
            case excellent:
                return 6;
            case superb:
                return 8;
            case masterwork:
                return 10;
            case legendary:
                return 12;
            default:
                return 0;
        }
    }

    private static LinkedHashMap<String, Integer> parseWeightMap(JsonObject weightObj) {
        LinkedHashMap<String, Integer> weightMap = new LinkedHashMap<>();
        if (weightObj == null) {
            return weightMap;
        }
        for (Map.Entry<String, JsonElement> entry : weightObj.entrySet()) {
            try {
                double raw = entry.getValue().getAsDouble();
                int weight;
                if (raw <= 0.0d) {
                    weight = 0;
                } else if (raw < 1.0d) {
                    // Gracefully accept decimal inputs (legacy percentage style).
                    weight = Math.max(1, (int) Math.round(raw * 10000.0d));
                } else {
                    weight = (int) Math.round(raw);
                }
                weight = Math.max(0, weight);
                weightMap.put(entry.getKey(), weight);
            } catch (Exception ignored) {}
        }
        return weightMap;
    }

    private static LinkedHashMap<String, Integer> convertLegacyProbabilitiesToWeights(JsonObject probObj) {
        LinkedHashMap<String, Integer> weightMap = new LinkedHashMap<>();
        if (probObj == null) {
            return weightMap;
        }
        for (Map.Entry<String, JsonElement> entry : probObj.entrySet()) {
            try {
                double probability = Math.max(0.0d, entry.getValue().getAsDouble());
                int weight = (int) Math.round(probability * 10000.0d);
                if (probability > 0.0d && weight <= 0) {
                    weight = 1;
                }
                weightMap.put(entry.getKey(), Math.max(0, weight));
            } catch (Exception ignored) {}
        }
        return weightMap;
    }

    private static LinkedHashMap<String, Double> toProbabilityMap(LinkedHashMap<String, Integer> weights) {
        LinkedHashMap<String, Double> map = new LinkedHashMap<>();
        long total = 0L;
        if (weights != null) {
            for (Integer value : weights.values()) {
                total += Math.max(0, value == null ? 0 : value);
            }
        }
        if (weights == null || weights.isEmpty() || total <= 0L) {
            return map;
        }
        for (Map.Entry<String, Integer> entry : weights.entrySet()) {
            int weight = Math.max(0, entry.getValue() == null ? 0 : entry.getValue());
            map.put(entry.getKey(), (double) weight / (double) total);
        }
        return map;
    }

    private static String normalizeName(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static boolean matchesNameBlacklist(String normalizedName, Set<String> blacklist) {
        if (normalizedName.isEmpty() || blacklist == null || blacklist.isEmpty()) {
            return false;
        }
        if (blacklist.contains(normalizedName)) {
            return true;
        }
        if (normalizedName.startsWith("item.")) {
            return blacklist.contains(normalizedName.substring(5));
        }
        return blacklist.contains("item." + normalizedName);
    }
}
