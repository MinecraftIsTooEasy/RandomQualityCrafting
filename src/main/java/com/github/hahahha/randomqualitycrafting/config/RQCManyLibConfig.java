package com.github.hahahha.randomqualitycrafting.config;

import com.github.hahahha.randomqualitycrafting.RandomQualityCrafting;
import com.github.hahahha.randomqualitycrafting.affix.Affix;
import com.github.hahahha.randomqualitycrafting.affix.AffixConfig;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.EnumQuality;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RQCManyLibConfig {
    private static final String MOD_ID = RandomQualityCrafting.MOD_ID;
    private static final String MOD_DISPLAY_NAME = "RandomQualityCrafting";

    private static final String TAB_GENERAL = MOD_ID + ".general";
    private static final String TAB_PROB = MOD_ID + ".probabilities";
    private static final String TAB_ATTR = MOD_ID + ".attributes";
    private static final String TAB_AFFIX = MOD_ID + ".affixes";
    private static final String MENU_COMMENT_KEY = "config.menu.comment." + MOD_ID;
    private static final String MENU_COMMENT_FALLBACK = RQCConfigIO.CONFIG_FILE;

    private static final EnumQuality[] QUALITIES = EnumQuality.values();
    private static final Gson GSON = new Gson();

    private static boolean initialized = false;

    private static Method translateOrFallback;

    private static Method booleanGet;
    private static Method booleanSet;
    private static Method integerGet;
    private static Method integerSet;
    private static Method doubleGet;
    private static Method doubleSet;

    private static Object cfgEnableRecast;
    private static Object cfgEnableWorkbenchRandomQuality;
    private static Object cfgEnableAffixes;
    private static Object cfgAffixCountMin;
    private static Object cfgAffixCountMax;
    private static Object cfgAffixWeightedRandom;

    private static final LinkedHashMap<String, Object> probabilityConfigs = new LinkedHashMap<>();
    private static final LinkedHashMap<String, Object> durabilityConfigs = new LinkedHashMap<>();
    private static final LinkedHashMap<String, Object> totalAffixLevelConfigs = new LinkedHashMap<>();
    private static final LinkedHashMap<String, AffixEntryConfig> affixConfigsById = new LinkedHashMap<>();

    private static final List<Object> allConfigs = new ArrayList<>();
    private static final List<Object> generalConfigs = new ArrayList<>();
    private static final List<Object> attributeConfigs = new ArrayList<>();
    private static final List<Object> affixConfigs = new ArrayList<>();

    private static final class AffixEntryConfig {
        private final String id;
        private final Object base;
        private final Object maxLevel;
        private final Object weight;
        private final double baseMin;
        private final double baseMax;
        private final int maxLevelCap;

        private AffixEntryConfig(
                String id,
                Object base,
                Object maxLevel,
                Object weight,
                double baseMin,
                double baseMax,
                int maxLevelCap
        ) {
            this.id = id;
            this.base = base;
            this.maxLevel = maxLevel;
            this.weight = weight;
            this.baseMin = baseMin;
            this.baseMax = baseMax;
            this.maxLevelCap = maxLevelCap;
        }
    }

    private RQCManyLibConfig() {}

    public static synchronized void init() {
        if (initialized) {
            return;
        }

        tryRegisterManyLibConfig();
        initialized = true;
    }

    private static void tryRegisterManyLibConfig() {
        try {
            ClassLoader cl = RQCManyLibConfig.class.getClassLoader();

            Class<?> configFactoryClass = Class.forName("fi.dy.masa.malilib.config.ConfigFactory", false, cl);
            Class<?> configManagerClass = Class.forName("fi.dy.masa.malilib.config.ConfigManager", false, cl);
            Class<?> iConfigHandlerClass = Class.forName("fi.dy.masa.malilib.config.interfaces.IConfigHandler", false, cl);
            Class<?> configTabClass = Class.forName("fi.dy.masa.malilib.config.ConfigTab", false, cl);
            Class<?> defaultConfigScreenClass = Class.forName("fi.dy.masa.malilib.gui.screen.DefaultConfigScreen", false, cl);
            Class<?> configBooleanClass = Class.forName("fi.dy.masa.malilib.config.options.ConfigBoolean", false, cl);
            Class<?> configIntegerClass = Class.forName("fi.dy.masa.malilib.config.options.ConfigInteger", false, cl);
            Class<?> configDoubleClass = Class.forName("fi.dy.masa.malilib.config.options.ConfigDouble", false, cl);
            Class<?> stringUtilsClass = Class.forName("fi.dy.masa.malilib.util.StringUtils", false, cl);
            Class<?> guiScreenClass = Class.forName("net.minecraft.GuiScreen", false, cl);

            Method ofBoolean = configFactoryClass.getMethod("ofBoolean", String.class);
            Method ofInteger = configFactoryClass.getMethod("ofInteger", String.class, int.class, int.class, int.class);
            Method ofDouble = configFactoryClass.getMethod("ofDouble", String.class, double.class, double.class, double.class);
            Method ofDoubleWithSlider = configFactoryClass.getMethod(
                    "ofDouble",
                    String.class,
                    double.class,
                    double.class,
                    double.class,
                    boolean.class,
                    String.class
            );

            booleanGet = configBooleanClass.getMethod("getBooleanValue");
            booleanSet = configBooleanClass.getMethod("setBooleanValue", boolean.class);
            integerGet = configIntegerClass.getMethod("getIntegerValue");
            integerSet = configIntegerClass.getMethod("setIntegerValue", int.class);
            doubleGet = configDoubleClass.getMethod("getDoubleValue");
            doubleSet = configDoubleClass.getMethod("setDoubleValue", double.class);
            translateOrFallback = stringUtilsClass.getMethod("getTranslatedOrFallback", String.class, String.class);

            cfgEnableRecast = ofBoolean.invoke(null, "enableRecast");
            cfgEnableWorkbenchRandomQuality = ofBoolean.invoke(null, "enableWorkbenchRandomQuality");
            cfgEnableAffixes = ofBoolean.invoke(null, "enableAffixes");
            cfgAffixCountMin = ofInteger.invoke(null, "affixCountMin", 1, 0, 16);
            cfgAffixCountMax = ofInteger.invoke(null, "affixCountMax", 3, 0, 16);
            cfgAffixWeightedRandom = ofBoolean.invoke(null, "affixWeightedRandom");

            addGeneralConfig(cfgEnableRecast);
            addGeneralConfig(cfgEnableWorkbenchRandomQuality);
            addGeneralConfig(cfgEnableAffixes);
            addGeneralConfig(cfgAffixCountMin);
            addGeneralConfig(cfgAffixCountMax);
            addGeneralConfig(cfgAffixWeightedRandom);

            for (EnumQuality quality : QUALITIES) {
                String key = quality.name().toLowerCase();

                Object probability = ofInteger.invoke(
                        null,
                        "probabilities." + key,
                        0,
                        0,
                        100000
                );
                probabilityConfigs.put(key, probability);
                allConfigs.add(probability);

                Object durability = ofDoubleWithSlider.invoke(
                        null,
                        "attributes." + key + ".durability",
                        1.0d,
                        0.1d,
                        10.0d,
                        false,
                        null
                );
                durabilityConfigs.put(key, durability);
                attributeConfigs.add(durability);
                allConfigs.add(durability);

                Object totalAffixLevel = ofInteger.invoke(
                        null,
                        "attributes." + key + ".totalAffixLevel",
                        0,
                        0,
                        64
                );
                totalAffixLevelConfigs.put(key, totalAffixLevel);
                attributeConfigs.add(totalAffixLevel);
                allConfigs.add(totalAffixLevel);
            }

            buildAffixConfigs(ofInteger, ofDoubleWithSlider);

            syncManyLibValuesFromRuntime();

            Constructor<?> configTabCtor = configTabClass.getConstructor(String.class, List.class);
            Constructor<?> defaultConfigScreenCtor = defaultConfigScreenClass.getConstructor(guiScreenClass, iConfigHandlerClass);

            InvocationHandler handler = (proxy, method, args) -> handleManyLibInvocation(
                    proxy,
                    method,
                    args,
                    configTabCtor,
                    defaultConfigScreenCtor
            );

            Object configHandler = Proxy.newProxyInstance(
                    cl,
                    new Class<?>[]{iConfigHandlerClass},
                    handler
            );

            Object configManager = configManagerClass.getMethod("getInstance").invoke(null);
            Method registerConfig = configManagerClass.getMethod("registerConfig", String.class, iConfigHandlerClass);
            registerConfig.invoke(configManager, MOD_ID, configHandler);
        } catch (Throwable ignored) {
            // ManyLib is optional at runtime.
        }
    }

    private static void addGeneralConfig(Object config) {
        generalConfigs.add(config);
        allConfigs.add(config);
    }

    private static void addAffixConfig(Object config) {
        affixConfigs.add(config);
        allConfigs.add(config);
    }

    private static void buildAffixConfigs(
            Method ofInteger,
            Method ofDoubleWithSlider
    ) throws Exception {
        affixConfigs.clear();
        affixConfigsById.clear();

        List<Affix> runtimeAffixes = getSortedAffixes();
        if (runtimeAffixes.isEmpty()) {
            runtimeAffixes = new ArrayList<>(AffixConfig.getDefaultAffixes());
            runtimeAffixes.sort(Comparator.comparing(affix -> safeString(affix.getId())));
        }

        for (Affix affix : runtimeAffixes) {
            if (affix == null || isBlank(affix.getId())) {
                continue;
            }

            String id = affix.getId();
            String prefix = "affixes." + id;
            String effect = affix.getEffect();
            boolean percentBase = shouldUsePercentBase(effect);
            double baseMin = getBaseMin(effect, percentBase);
            double baseMax = getBaseMax(effect, percentBase);
            int maxLevelCap = getAffixMaxLevelCap(id);

            Object cfgBase = ofDoubleWithSlider.invoke(
                    null,
                    prefix + ".base",
                    clampDouble(affix.getBase(), baseMin, baseMax),
                    baseMin,
                    baseMax,
                    percentBase,
                    null
            );
            Object cfgMaxLevel = ofInteger.invoke(
                    null,
                    prefix + ".maxLevel",
                    clampInt(affix.getMaxLevel(), 1, maxLevelCap),
                    1,
                    maxLevelCap
            );
            Object cfgWeight = ofInteger.invoke(
                    null,
                    prefix + ".weight",
                    clampInt(affix.getWeight(), 0, 1000),
                    0,
                    1000
            );

            affixConfigsById.put(id, new AffixEntryConfig(
                    id,
                    cfgBase,
                    cfgMaxLevel,
                    cfgWeight,
                    baseMin,
                    baseMax,
                    maxLevelCap
            ));

            addAffixConfig(cfgBase);
            addAffixConfig(cfgMaxLevel);
            addAffixConfig(cfgWeight);
        }
    }

    private static List<Affix> getSortedAffixes() {
        List<Affix> list = new ArrayList<>(AffixConfig.getInstance().getAllAffixes());
        list.sort(Comparator.comparing(affix -> safeString(affix.getId())));
        return list;
    }

    private static void syncAffixValuesFromRuntime() throws Exception {
        if (affixConfigsById.isEmpty()) {
            return;
        }

        Map<String, Affix> runtimeById = new HashMap<>();
        for (Affix affix : AffixConfig.getInstance().getAllAffixes()) {
            if (affix != null && !isBlank(affix.getId())) {
                runtimeById.put(affix.getId(), affix);
            }
        }

        for (AffixEntryConfig entry : affixConfigsById.values()) {
            Affix affix = runtimeById.get(entry.id);
            if (affix == null) {
                continue;
            }
            doubleSet.invoke(entry.base, clampDouble(affix.getBase(), entry.baseMin, entry.baseMax));
            integerSet.invoke(entry.maxLevel, clampInt(affix.getMaxLevel(), 1, entry.maxLevelCap));
            integerSet.invoke(entry.weight, clampInt(affix.getWeight(), 0, 1000));
        }
    }

    private static void syncManyLibValuesFromRuntime() throws Exception {
        booleanSet.invoke(cfgEnableRecast, QualityCombinedConfig.isRecastEnabled());
        booleanSet.invoke(cfgEnableWorkbenchRandomQuality, QualityCombinedConfig.isWorkbenchRandomQualityEnabled());
        booleanSet.invoke(cfgEnableAffixes, QualityCombinedConfig.isEnableAffixes());
        integerSet.invoke(cfgAffixCountMin, QualityCombinedConfig.getAffixCountMin());
        integerSet.invoke(cfgAffixCountMax, QualityCombinedConfig.getAffixCountMax());
        booleanSet.invoke(cfgAffixWeightedRandom, QualityCombinedConfig.isAffixWeightedRandom());

        int[] qualityWeights = QualityCombinedConfig.getQualityWeights();
        for (int i = 0; i < QUALITIES.length; i++) {
            String key = QUALITIES[i].name().toLowerCase();
            Object probability = probabilityConfigs.get(key);
            Object durability = durabilityConfigs.get(key);
            Object totalAffixLevel = totalAffixLevelConfigs.get(key);

            if (probability != null) {
                integerSet.invoke(probability, clampInt(qualityWeights[i], 0, 100000));
            }
            if (durability != null) {
                doubleSet.invoke(
                        durability,
                        clampDouble(QualityCombinedConfig.getDurabilityModifier(QUALITIES[i]), 0.1d, 10.0d)
                );
            }
            if (totalAffixLevel != null) {
                integerSet.invoke(
                        totalAffixLevel,
                        clampInt(QualityCombinedConfig.getTotalAffixLevel(QUALITIES[i]), 0, 64)
                );
            }
        }

        syncAffixValuesFromRuntime();
    }

    private static Object handleManyLibInvocation(
            Object proxy,
            Method method,
            Object[] args,
            Constructor<?> configTabCtor,
            Constructor<?> defaultConfigScreenCtor
    ) throws Exception {
        String name = method.getName();
        switch (name) {
            case "load":
                RQCConfigIO.loadRuntimeConfig();
                syncManyLibValuesFromRuntime();
                return null;
            case "save":
                saveFromManyLib();
                return null;
            case "getConfigTabs":
                List<Object> tabs = new ArrayList<>();
                tabs.add(configTabCtor.newInstance(TAB_GENERAL, new ArrayList<>(generalConfigs)));
                tabs.add(configTabCtor.newInstance(TAB_PROB, new ArrayList<>(probabilityConfigs.values())));
                tabs.add(configTabCtor.newInstance(TAB_ATTR, new ArrayList<>(attributeConfigs)));
                tabs.add(configTabCtor.newInstance(TAB_AFFIX, new ArrayList<>(affixConfigs)));
                return tabs;
            case "getValues":
                return new ArrayList<>(allConfigs);
            case "getHotkeys":
                return Collections.emptyList();
            case "getName":
                return MOD_DISPLAY_NAME;
            case "getMenuComment":
                return tr(MENU_COMMENT_KEY, MENU_COMMENT_FALLBACK);
            case "getConfigScreen":
            case "getValueScreen":
                Object parent = (args != null && args.length > 0) ? args[0] : null;
                return defaultConfigScreenCtor.newInstance(parent, proxy);
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return args != null && args.length == 1 && proxy == args[0];
            case "toString":
                return MOD_ID + "-ManyLibConfigProxy";
            default:
                if ("boolean".equals(method.getReturnType().getName())) {
                    return false;
                }
                if ("int".equals(method.getReturnType().getName())) {
                    return 0;
                }
                return null;
        }
    }

    private static void saveFromManyLib() throws Exception {
        boolean enableRecast = asBoolean(booleanGet.invoke(cfgEnableRecast), QualityCombinedConfig.isRecastEnabled());
        boolean enableWorkbenchRandomQuality = asBoolean(
                booleanGet.invoke(cfgEnableWorkbenchRandomQuality),
                QualityCombinedConfig.isWorkbenchRandomQualityEnabled()
        );
        boolean enableAffixes = asBoolean(booleanGet.invoke(cfgEnableAffixes), QualityCombinedConfig.isEnableAffixes());
        int affixCountMin = clampInt(asInt(integerGet.invoke(cfgAffixCountMin), QualityCombinedConfig.getAffixCountMin()), 0, 64);
        int affixCountMax = clampInt(asInt(integerGet.invoke(cfgAffixCountMax), QualityCombinedConfig.getAffixCountMax()), 0, 64);
        if (affixCountMax < affixCountMin) {
            affixCountMax = affixCountMin;
        }
        boolean affixWeightedRandom = asBoolean(booleanGet.invoke(cfgAffixWeightedRandom), QualityCombinedConfig.isAffixWeightedRandom());

        LinkedHashMap<String, Integer> qualityWeights = new LinkedHashMap<>();
        LinkedHashMap<String, QualityCombinedConfig.QualityAttribute> attributes = new LinkedHashMap<>();

        for (EnumQuality quality : QUALITIES) {
            String key = quality.name().toLowerCase();

            Object probabilityConfig = probabilityConfigs.get(key);
            Object durabilityConfig = durabilityConfigs.get(key);
            Object totalAffixLevelConfig = totalAffixLevelConfigs.get(key);

            int qualityWeight = clampInt(asInt(integerGet.invoke(probabilityConfig), 0), 0, 100000);
            double durability = clampDouble(asDouble(doubleGet.invoke(durabilityConfig), 1.0d), 0.1d, 10.0d);
            int totalAffixLevel = clampInt(asInt(integerGet.invoke(totalAffixLevelConfig), 0), 0, 64);

            qualityWeights.put(key, qualityWeight);
            attributes.put(key, new QualityCombinedConfig.QualityAttribute((float) durability, totalAffixLevel));
        }

        List<Affix> affixes = new ArrayList<>();
        Map<String, Affix> sourceAffixById = new HashMap<>();
        for (Affix affix : AffixConfig.getInstance().getAllAffixes()) {
            if (affix != null && !isBlank(affix.getId())) {
                sourceAffixById.put(affix.getId(), affix);
            }
        }
        for (Affix affix : AffixConfig.getDefaultAffixes()) {
            if (affix != null && !isBlank(affix.getId()) && !sourceAffixById.containsKey(affix.getId())) {
                sourceAffixById.put(affix.getId(), affix);
            }
        }

        for (AffixEntryConfig entry : affixConfigsById.values()) {
            Affix source = sourceAffixById.get(entry.id);
            if (source == null) {
                continue;
            }

            double base = clampDouble(asDouble(doubleGet.invoke(entry.base), source.getBase()), entry.baseMin, entry.baseMax);
            int maxLevel = clampInt(asInt(integerGet.invoke(entry.maxLevel), source.getMaxLevel()), 1, entry.maxLevelCap);
            int weight = clampInt(asInt(integerGet.invoke(entry.weight), source.getWeight()), 0, 1000);

            affixes.add(new Affix(
                    entry.id,
                    source.getNameKey(),
                    source.getType(),
                    source.getEffect(),
                    (float) base,
                    maxLevel,
                    source.getColor(),
                    weight
            ));
        }

        JsonObject root = RQCConfigIO.readRootOrCreate();
        RQCConfigIO.writeQualitySection(
                root,
                qualityWeights,
                attributes,
                enableRecast,
                enableWorkbenchRandomQuality,
                enableAffixes,
                affixCountMin,
                affixCountMax,
                affixWeightedRandom
        );
        root.add("affixes", GSON.toJsonTree(affixes));
        RQCConfigIO.saveRootAndApply(root);
        syncManyLibValuesFromRuntime();
    }

    private static boolean asBoolean(Object value, boolean fallback) {
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    private static int asInt(Object value, int fallback) {
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }

    private static double asDouble(Object value, double fallback) {
        return value instanceof Number ? ((Number) value).doubleValue() : fallback;
    }

    private static boolean shouldUsePercentBase(String effect) {
        return EffectTypes.DAMAGE.equals(effect)
                || EffectTypes.MINING_SPEED.equals(effect)
                || EffectTypes.DURABILITY.equals(effect)
                || EffectTypes.MOVEMENT_SPEED.equals(effect)
                || EffectTypes.MAX_HEALTH.equals(effect)
                || EffectTypes.DODGE_CHANCE.equals(effect)
                || EffectTypes.XP_ORB_GAIN.equals(effect)
                || EffectTypes.PLUNDER_CHANCE.equals(effect)
                || EffectTypes.SATIETY_BLADE_CHANCE.equals(effect)
                || EffectTypes.PROSPERITY_DROP_CHANCE.equals(effect)
                || EffectTypes.STONE_TO_GOLD_CHANCE.equals(effect);
    }

    private static int getAffixMaxLevelCap(String affixId) {
        if ("area_mining".equals(affixId)) {
            return 8;
        }
        if ("fate_helm".equals(affixId)) {
            return 1;
        }
        if ("environment_immunity".equals(affixId)) {
            return 1;
        }
        return 64;
    }

    private static double getBaseMin(String effect, boolean percentBase) {
        if (percentBase) {
            return 0.0d;
        }
        if (EffectTypes.VITALITY.equals(effect)) {
            return 1.0d;
        }
        if (EffectTypes.BERSERK_DAMAGE.equals(effect)) {
            return 0.0d;
        }
        if (EffectTypes.SWEEP_DAMAGE.equals(effect)) {
            return 0.0d;
        }
        if (EffectTypes.CROWSTRIKE_DAMAGE.equals(effect)) {
            return 0.0d;
        }
        if (EffectTypes.HIGH_JUMP.equals(effect)) {
            return 0.0d;
        }
        if (EffectTypes.ENVIRONMENT_IMMUNITY.equals(effect)) {
            return 0.0d;
        }
        return -10.0d;
    }

    private static double getBaseMax(String effect, boolean percentBase) {
        if (percentBase) {
            return 1.0d;
        }
        if (EffectTypes.VITALITY.equals(effect)) {
            return 300.0d;
        }
        if (EffectTypes.BERSERK_DAMAGE.equals(effect)) {
            return 20.0d;
        }
        if (EffectTypes.SWEEP_DAMAGE.equals(effect)) {
            return 20.0d;
        }
        if (EffectTypes.CROWSTRIKE_DAMAGE.equals(effect)) {
            return 20.0d;
        }
        if (EffectTypes.HIGH_JUMP.equals(effect)) {
            return 5.0d;
        }
        if (EffectTypes.ENVIRONMENT_IMMUNITY.equals(effect)) {
            return 1.0d;
        }
        return 10.0d;
    }

    private static String safeString(String value) {
        return value != null ? value : "";
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clampDouble(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String tr(String key, String fallback) {
        if (translateOrFallback != null) {
            try {
                Object translated = translateOrFallback.invoke(null, key, fallback);
                if (translated instanceof String) {
                    return (String) translated;
                }
            } catch (Exception ignored) {
            }
        }
        return fallback;
    }
}
