package com.github.hahahha.randomqualitycrafting;

import com.github.hahahha.randomqualitycrafting.affix.Affix;
import com.github.hahahha.randomqualitycrafting.affix.AffixConfig;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.listener.CombatListener;
import com.github.hahahha.randomqualitycrafting.listener.LoginMessageListener;
import com.github.hahahha.randomqualitycrafting.network.S2COpenRecastTable;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.util.FabricUtil;
import moddedmite.rustedironcore.network.PacketReader;
import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

public class RandomQualityCrafting implements ModInitializer {
    public static final String MOD_ID = "randomqualitycrafting";
    public static final String MOD_VERSION = "0.0.2";
    private static final String CONFIG_FILE = "config/randomqualitycrafting.json";

    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain(MOD_ID);
        loadConfig();

        // 注册 FML 事件监听器（物品、配方）
        MITEEvents.MITE_EVENT_BUS.register(new EventListen());

        // 注册 RIC 事件监听器
        Handlers.PlayerEvent.register(new LoginMessageListener());
        Handlers.Combat.register(new CombatListener());

        // 客户端网络包注册
        if (!FabricUtil.isServer()) {
            PacketReader.registerClientPacketReader(S2COpenRecastTable.CHANNEL, S2COpenRecastTable::new);
        }
    }

    private void loadConfig() {
        File configFile = new File(CONFIG_FILE);
        if (!configFile.exists()) {
            createDefaultConfig(configFile);
        }

        try {
            byte[] fileBytes = Files.readAllBytes(configFile.toPath());

            // 去除 UTF-8 BOM
            if (fileBytes.length >= 3 && fileBytes[0] == (byte)0xEF && fileBytes[1] == (byte)0xBB && fileBytes[2] == (byte)0xBF) {
                byte[] newBytes = new byte[fileBytes.length - 3];
                System.arraycopy(fileBytes, 3, newBytes, 0, newBytes.length);
                fileBytes = newBytes;
            }

            String content = new String(fileBytes, StandardCharsets.UTF_8);

            JsonObject root = null;
            try {
                JsonParser parser = new JsonParser();
                JsonElement element = parser.parse(content);
                if (element != null && element.isJsonObject()) {
                    root = element.getAsJsonObject();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            QualityCombinedConfig.loadFromJson(root);
            AffixConfig.loadFromJson(root);
        } catch (IOException e) {
            e.printStackTrace();
            QualityCombinedConfig.loadDefault();
            AffixConfig.loadDefault();
        }
    }

    private void createDefaultConfig(File configFile) {
        configFile.getParentFile().mkdirs();

        Map<String, Double> defaultProb = QualityCombinedConfig.getDefaultProbabilities();
        Map<String, QualityCombinedConfig.QualityAttribute> defaultAttr = QualityCombinedConfig.getDefaultAttributes();
        List<Affix> defaultAffixes = AffixConfig.getDefaultAffixes();

        JsonObject root = new JsonObject();
        Gson gson = new Gson();
        root.add("probabilities", gson.toJsonTree(defaultProb));
        root.add("attributes", gson.toJsonTree(defaultAttr));
        root.addProperty("enableRecast", true);
        root.addProperty("enableITECompatibility", true);
        root.addProperty("enableAffixes", true);
        root.addProperty("affixCountMin", 1);
        root.addProperty("affixCountMax", 3);
        root.addProperty("affixWeightedRandom", false);
        root.add("affixes", gson.toJsonTree(defaultAffixes));

        try (Writer writer = new FileWriter(configFile)) {
            Gson prettyGson = new GsonBuilder().setPrettyPrinting().create();
            prettyGson.toJson(root, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}