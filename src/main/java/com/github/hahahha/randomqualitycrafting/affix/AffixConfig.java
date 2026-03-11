package com.github.hahahha.randomqualitycrafting.affix;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.*;

public class AffixConfig {
    private static AffixConfig instance;
    private Map<String, Affix> affixMap = new HashMap<>();

    private AffixConfig() {}

    public static AffixConfig getInstance() {
        if (instance == null) {
            instance = new AffixConfig();
        }
        return instance;
    }

    public static void preload() {
        getInstance();
    }

    public static void loadFromJson(JsonObject root) {
        Gson gson = new Gson();
        Type listType = new TypeToken<List<Affix>>() {}.getType();
        List<Affix> affixes = gson.fromJson(root.get("affixes"), listType);
        getInstance().affixMap.clear();
        if (affixes != null) {
            for (Affix affix : affixes) {
                getInstance().affixMap.put(affix.getId(), affix);
            }
        } else {
            loadDefault();
        }
    }

    public static void loadDefault() {
        getInstance().affixMap.clear();
        for (Affix affix : getDefaultAffixes()) {
            getInstance().affixMap.put(affix.getId(), affix);
        }
    }

    public static List<Affix> getDefaultAffixes() {
        return Arrays.asList(
                new Affix("sharpness", "affix.sharpness.name", "weapon", "damage", 0.1f, 5, "§a", 10),
                new Affix("efficiency", "affix.efficiency.name", "tool", "mining_speed", 0.1f, 5, "§a", 10),
                new Affix("protection", "affix.protection.name", "armor", "armor", 0.1f, 5, "§a", 10),
                new Affix("unbreaking", "affix.unbreaking.name", "universal", "durability", 0.1f, 5, "§a", 10),
                new Affix("swiftness", "affix.swiftness.name", "universal", "movement_speed", 0.02f, 3, "§b", 8)
        );
    }

    public Affix getAffix(String id) {
        return affixMap.get(id);
    }

    public Collection<Affix> getAllAffixes() {
        return affixMap.values();
    }
}