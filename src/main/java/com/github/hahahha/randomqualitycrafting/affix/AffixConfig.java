package com.github.hahahha.randomqualitycrafting.affix;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class AffixConfig {
    private static AffixConfig instance;
    private final Map<String, Affix> affixMap = new HashMap<>();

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
        if (root == null || !root.has("affixes") || !root.get("affixes").isJsonArray()) {
            loadDefault();
            return;
        }

        Gson gson = new Gson();
        Type listType = new TypeToken<List<Affix>>() {}.getType();

        List<Affix> affixes;
        try {
            affixes = gson.fromJson(root.get("affixes"), listType);
        } catch (Exception e) {
            loadDefault();
            return;
        }

        AffixConfig config = getInstance();
        config.affixMap.clear();
        if (affixes != null) {
            for (Affix affix : affixes) {
                if (affix == null || affix.getId() == null || affix.getId().isEmpty()) {
                    continue;
                }
                Affix normalized = normalizeAffix(affix);
                config.affixMap.put(normalized.getId(), normalized);
            }
        }

        // Keep compatibility: inject newly added default affixes if config is older.
        Set<String> present = new HashSet<>(config.affixMap.keySet());
        for (Affix defaultAffix : getDefaultAffixes()) {
            if (defaultAffix == null || defaultAffix.getId() == null) {
                continue;
            }
            if (!present.contains(defaultAffix.getId())) {
                Affix normalized = normalizeAffix(defaultAffix);
                config.affixMap.put(normalized.getId(), normalized);
            }
        }

        if (config.affixMap.isEmpty()) {
            loadDefault();
        }
    }

    public static void loadDefault() {
        AffixConfig config = getInstance();
        config.affixMap.clear();
        for (Affix affix : getDefaultAffixes()) {
            Affix normalized = normalizeAffix(affix);
            config.affixMap.put(normalized.getId(), normalized);
        }
    }

    public static List<Affix> getDefaultAffixes() {
        return Arrays.asList(
                new Affix("sharpness", "affix.sharpness.name", "weapon", "damage", 0.1f, 5, "\u00A7f", 10),
                new Affix("sweeping", "affix.sweeping.name", "weapon", "sweep_damage", 1.0f, 5, "\u00A7e", 8),
                new Affix("crowstrike", "affix.crowstrike.name", "weapon", EffectTypes.CROWSTRIKE_DAMAGE, 1.0f, 5, "\u00A7d", 7),
                new Affix("satiety_blade", "affix.satiety_blade.name", "weapon", EffectTypes.SATIETY_BLADE_CHANCE, 0.05f, 1, "\u00A7a", 6),
                new Affix("plunder", "affix.plunder.name", "weapon", "plunder_chance", 0.1f, 5, "\u00A76", 8),
                new Affix("prosperity", "affix.prosperity.name", "tool", "prosperity_drop_chance", 0.1f, 3, "\u00A7a", 8),
                new Affix("midas_touch", "affix.midas_touch.name", "pickaxe", "stone_to_gold_chance", 0.01f, 1, "\u00A76", 7),
                new Affix("area_mining", "affix.area_mining.name", "pickaxe", "area_mining_level", 1.0f, 4, "\u00A73", 7),
                new Affix("efficiency", "affix.efficiency.name", "tool", "mining_speed", 0.1f, 5, "\u00A74", 10),
                new Affix("protection", "affix.protection.name", "armor", "armor", 0.1f, 5, "\u00A7f", 10),
                new Affix("unbreaking", "affix.unbreaking.name", "universal", "durability", 0.1f, 5, "\u00A75", 10),
                new Affix("swiftness", "affix.swiftness.name", "boots", "movement_speed", 0.04f, 3, "\u00A77", 8),
                new Affix("high_jump", "affix.high_jump.name", "boots", EffectTypes.HIGH_JUMP, 1.0f, 1, "\u00A7b", 7),
                new Affix("environment_immunity", "affix.environment_immunity.name", "leggings", EffectTypes.ENVIRONMENT_IMMUNITY, 1.0f, 1, "\u00A7a", 7),
                new Affix("dodge", "affix.dodge.name", "leggings", "dodge_chance", 0.05f, 5, "\u00A7b", 7),
                new Affix("enlightenment", "affix.enlightenment.name", "helmet", "xp_orb_gain", 0.05f, 5, "\u00A7e", 7),
                new Affix("fate_helm", "affix.fate_helm.name", "helmet", EffectTypes.FATE_HELM, 1.0f, 1, "\u00A7d", 7),
                new Affix("strong", "affix.strong.name", "chest", "max_health", 0.1f, 5, "\u00A7c", 7),
                new Affix("vitality", "affix.vitality.name", "chest", "vitality", 25.0f, 5, "\u00A7a", 7),
                new Affix("berserk", "affix.berserk.name", "chest", "berserk_damage", 1.0f, 5, "\u00A74", 7)
        );
    }

    public Affix getAffix(String id) {
        return affixMap.get(id);
    }

    public Collection<Affix> getAllAffixes() {
        return affixMap.values();
    }

    private static Affix normalizeAffix(Affix affix) {
        String type = normalizeAffixType(affix);
        float base = normalizeAffixBase(affix);
        int maxLevel = normalizeAffixMaxLevel(affix);
        String color = normalizeColorCode(affix.getColor());
        if (isLegacyDefaultColor(affix.getId(), color)) {
            color = getDefaultColorForId(affix.getId());
        }
        return new Affix(
                affix.getId(),
                affix.getNameKey(),
                type,
                affix.getEffect(),
                base,
                maxLevel,
                color,
                affix.getWeight()
        );
    }

    private static String normalizeAffixType(Affix affix) {
        String type = affix.getType();
        if (type == null) {
            type = "";
        }

        String id = affix.getId();
        if (id != null && "swiftness".equalsIgnoreCase(id)) {
            if (type.isEmpty() || "universal".equalsIgnoreCase(type)) {
                return "boots";
            }
        }
        return type;
    }

    private static float normalizeAffixBase(Affix affix) {
        String id = affix.getId();
        float base = affix.getBase();
        if (id != null && "swiftness".equalsIgnoreCase(id)) {
            // migrate historical default 2% to new default 4%
            if (Math.abs(base - 0.02f) < 0.0001f) {
                return 0.04f;
            }
        }
        return base;
    }

    private static int normalizeAffixMaxLevel(Affix affix) {
        if (affix == null) {
            return 1;
        }
        String id = affix.getId();
        int maxLevel = Math.max(1, affix.getMaxLevel());
        if (id != null && "area_mining".equalsIgnoreCase(id)) {
            // Migrate previous default 5 -> new default 4, while allowing config up to 8.
            if (maxLevel == 5) {
                return 4;
            }
            return Math.min(maxLevel, 8);
        }
        if (id != null && "fate_helm".equalsIgnoreCase(id)) {
            return 1;
        }
        if (id != null && "environment_immunity".equalsIgnoreCase(id)) {
            return 1;
        }
        return maxLevel;
    }

    private static String normalizeColorCode(String input) {
        if (input == null) {
            return "\u00A7f";
        }

        String color = input.trim();
        if (color.isEmpty()) {
            return "\u00A7f";
        }

        color = color
                .replace("\\u00A7", "\u00A7")
                .replace("\u00C2\u00A7", "\u00A7")
                .replace("\u6402", "\u00A7");

        if (color.startsWith("EnumChatFormatting.")) {
            color = color.substring("EnumChatFormatting.".length());
        }

        if (color.startsWith("&") && color.length() >= 2) {
            color = "\u00A7" + Character.toLowerCase(color.charAt(1));
            return color;
        }

        if (color.startsWith("\u00A7") && color.length() >= 2) {
            return "\u00A7" + Character.toLowerCase(color.charAt(1));
        }

        if (color.length() == 1) {
            return "\u00A7" + Character.toLowerCase(color.charAt(0));
        }

        Character namedCode = namedColorToCode(color);
        if (namedCode != null) {
            return "\u00A7" + namedCode;
        }

        return "\u00A7f";
    }

    private static Character namedColorToCode(String name) {
        String key = name.toUpperCase(Locale.ROOT);
        switch (key) {
            case "BLACK": return '0';
            case "DARK_BLUE": return '1';
            case "DARK_GREEN": return '2';
            case "DARK_AQUA": return '3';
            case "DARK_RED": return '4';
            case "DARK_PURPLE": return '5';
            case "GOLD": return '6';
            case "GRAY":
            case "GREY":
            case "DARK_GRAY":
            case "DARK_GREY": return '8';
            case "BLUE": return '9';
            case "GREEN": return 'a';
            case "AQUA": return 'b';
            case "RED": return 'c';
            case "LIGHT_PURPLE": return 'd';
            case "YELLOW": return 'e';
            case "WHITE": return 'f';
            case "OBFUSCATED":
            case "MAGIC": return 'k';
            case "BOLD": return 'l';
            case "STRIKETHROUGH": return 'm';
            case "UNDERLINE": return 'n';
            case "ITALIC": return 'o';
            case "RESET": return 'r';
            default: return null;
        }
    }

    private static boolean isLegacyDefaultColor(String affixId, String color) {
        if (affixId == null || color == null) {
            return false;
        }
        String id = affixId.toLowerCase(Locale.ROOT);
        String c = color.toLowerCase(Locale.ROOT);
        if ("swiftness".equals(id)) {
            return "\u00A7b".equals(c);
        }
        return ("sharpness".equals(id) || "efficiency".equals(id) || "protection".equals(id) || "unbreaking".equals(id))
                && "\u00A7a".equals(c);
    }

    private static String getDefaultColorForId(String affixId) {
        if (affixId == null) {
            return "\u00A7f";
        }
        switch (affixId.toLowerCase(Locale.ROOT)) {
            case "efficiency": return "\u00A74";
            case "unbreaking": return "\u00A75";
            case "swiftness": return "\u00A77";
            case "sharpness":
            case "protection":
            default: return "\u00A7f";
        }
    }
}
