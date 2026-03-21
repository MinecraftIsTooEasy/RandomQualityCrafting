package com.github.hahahha.randomqualitycrafting.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.EnumQuality;

import java.util.LinkedHashMap;
import java.util.Map;

public class QualityCombinedConfig {
    private static QualityConfigData data = null;

    private static class QualityConfigData {
        LinkedHashMap<String, Double> probabilities = new LinkedHashMap<>();
        LinkedHashMap<String, QualityAttribute> attributes = new LinkedHashMap<>();
        boolean enableRecast = true;
        boolean enableITECompatibility = true;
        boolean enableAffixes = true;
        int affixCountMin = 1;
        int affixCountMax = 3;
        boolean affixWeightedRandom = false;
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

        if (root.has("probabilities") && root.get("probabilities").isJsonObject()) {
            JsonObject probObj = root.getAsJsonObject("probabilities");
            LinkedHashMap<String, Double> probMap = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> entry : probObj.entrySet()) {
                try {
                    probMap.put(entry.getKey(), entry.getValue().getAsDouble());
                } catch (Exception ignored) {}
            }
            newData.probabilities = probMap.isEmpty() ? getDefaultProbabilities() : probMap;
        } else {
            newData.probabilities = getDefaultProbabilities();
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
        if (root.has("enableITECompatibility")) newData.enableITECompatibility = root.get("enableITECompatibility").getAsBoolean();
        if (root.has("enableAffixes")) newData.enableAffixes = root.get("enableAffixes").getAsBoolean();
        if (root.has("affixCountMin")) newData.affixCountMin = root.get("affixCountMin").getAsInt();
        if (root.has("affixCountMax")) newData.affixCountMax = root.get("affixCountMax").getAsInt();
        if (root.has("affixWeightedRandom")) newData.affixWeightedRandom = root.get("affixWeightedRandom").getAsBoolean();

        if (newData.affixCountMin < 0) newData.affixCountMin = 0;
        if (newData.affixCountMax < 0) newData.affixCountMax = 0;
        if (newData.affixCountMax < newData.affixCountMin) {
            newData.affixCountMax = newData.affixCountMin;
        }

        data = newData;
    }

    public static void loadDefault() {
        data = getDefaultData();
    }

    public static LinkedHashMap<String, Double> getDefaultProbabilities() {
        LinkedHashMap<String, Double> map = new LinkedHashMap<>();
        map.put("wretched", 0.03);
        map.put("poor",    0.12);
        map.put("average", 0.65);
        map.put("fine",    0.09);
        map.put("excellent", 0.06);
        map.put("superb",   0.03);
        map.put("masterwork", 0.015);
        map.put("legendary", 0.005);
        return map;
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
        defaultData.probabilities = getDefaultProbabilities();
        defaultData.attributes = getDefaultAttributes();
        defaultData.enableRecast = true;
        defaultData.enableITECompatibility = true;
        defaultData.enableAffixes = true;
        defaultData.affixCountMin = 1;
        defaultData.affixCountMax = 3;
        defaultData.affixWeightedRandom = false;
        return defaultData;
    }

    public static boolean isRecastEnabled() {
        if (data == null) loadDefault();
        return data.enableRecast;
    }

    public static boolean isITECompatibilityEnabled() {
        if (data == null) loadDefault();
        return data.enableITECompatibility;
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

    public static double[] getProbabilities() {
        if (data == null) loadDefault();
        EnumQuality[] qualities = EnumQuality.values();
        double[] array = new double[qualities.length];
        for (int i = 0; i < qualities.length; i++) {
            String key = qualities[i].name().toLowerCase();
            array[i] = data.probabilities.getOrDefault(key, 0.0);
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
}
