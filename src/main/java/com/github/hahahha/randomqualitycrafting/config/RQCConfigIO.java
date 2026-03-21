package com.github.hahahha.randomqualitycrafting.config;

import com.github.hahahha.randomqualitycrafting.affix.Affix;
import com.github.hahahha.randomqualitycrafting.affix.AffixConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class RQCConfigIO {
    public static final String CONFIG_FILE = "config/randomqualitycrafting.json";

    private RQCConfigIO() {}

    public static synchronized void loadRuntimeConfig() {
        JsonObject root = readRootOrCreate();
        QualityCombinedConfig.loadFromJson(root);
        AffixConfig.loadFromJson(root);
    }

    public static synchronized JsonObject readRootOrCreate() {
        File configFile = new File(CONFIG_FILE);
        if (!configFile.exists()) {
            JsonObject defaultRoot = createDefaultRoot();
            writeRoot(defaultRoot);
            return defaultRoot;
        }

        try {
            byte[] bytes = Files.readAllBytes(configFile.toPath());
            if (bytes.length >= 3
                    && bytes[0] == (byte) 0xEF
                    && bytes[1] == (byte) 0xBB
                    && bytes[2] == (byte) 0xBF) {
                byte[] newBytes = new byte[bytes.length - 3];
                System.arraycopy(bytes, 3, newBytes, 0, newBytes.length);
                bytes = newBytes;
            }

            String content = new String(bytes, StandardCharsets.UTF_8);
            JsonElement element = new com.google.gson.JsonParser().parse(content);
            if (element != null && element.isJsonObject()) {
                return element.getAsJsonObject();
            }
        } catch (Exception ignored) {
        }

        JsonObject defaultRoot = createDefaultRoot();
        writeRoot(defaultRoot);
        return defaultRoot;
    }

    public static synchronized void saveRootAndApply(JsonObject root) {
        if (root == null) {
            root = createDefaultRoot();
        }
        writeRoot(root);
        QualityCombinedConfig.loadFromJson(root);
        AffixConfig.loadFromJson(root);
    }

    private static void writeRoot(JsonObject root) {
        File configFile = new File(CONFIG_FILE);
        File parent = configFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(configFile), StandardCharsets.UTF_8)) {
            gson.toJson(root, writer);
        } catch (IOException ignored) {
        }
    }

    private static JsonObject createDefaultRoot() {
        JsonObject root = new JsonObject();
        Gson gson = new Gson();

        root.add("probabilities", gson.toJsonTree(QualityCombinedConfig.getDefaultProbabilities()));
        root.add("attributes", gson.toJsonTree(QualityCombinedConfig.getDefaultAttributes()));
        root.addProperty("enableRecast", true);
        root.addProperty("enableITECompatibility", true);
        root.addProperty("enableAffixes", true);
        root.addProperty("affixCountMin", 1);
        root.addProperty("affixCountMax", 3);
        root.addProperty("affixWeightedRandom", false);
        root.add("plunderDropItemIdBlacklist", gson.toJsonTree(new ArrayList<Integer>()));
        root.add("plunderDropUnlocalizedNameBlacklist", gson.toJsonTree(new ArrayList<String>()));

        List<Affix> defaultAffixes = new ArrayList<>(AffixConfig.getDefaultAffixes());
        root.add("affixes", gson.toJsonTree(defaultAffixes));
        return root;
    }

    public static void writeQualitySection(
            JsonObject root,
            Map<String, Double> probabilities,
            Map<String, QualityCombinedConfig.QualityAttribute> attributes,
            boolean enableRecast,
            boolean enableITECompatibility,
            boolean enableAffixes,
            int affixCountMin,
            int affixCountMax,
            boolean affixWeightedRandom
    ) {
        Gson gson = new Gson();
        root.add("probabilities", gson.toJsonTree(probabilities));
        root.add("attributes", gson.toJsonTree(attributes));
        root.addProperty("enableRecast", enableRecast);
        root.addProperty("enableITECompatibility", enableITECompatibility);
        root.addProperty("enableAffixes", enableAffixes);
        root.addProperty("affixCountMin", affixCountMin);
        root.addProperty("affixCountMax", affixCountMax);
        root.addProperty("affixWeightedRandom", affixWeightedRandom);
    }
}
