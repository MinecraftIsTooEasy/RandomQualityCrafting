package com.github.hahahha.randomqualitycrafting.api;

import net.minecraft.Item;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Integration API for assigning external items to RandomQualityCrafting's
 * existing affix pools.
 *
 * <p>Call {@link #registerItemClass(Class, String...)} from the other mod's
 * initialization code. A registered class also applies to all of its
 * subclasses. The pool names are the same values used by the built-in affix
 * configuration, such as {@link #TOOL} and {@link #PICKAXE}.</p>
 */
public final class AffixPoolApi {
    public static final String WEAPON = "weapon";
    public static final String TOOL = "tool";
    public static final String PICKAXE = "pickaxe";
    public static final String ARMOR = "armor";
    public static final String HELMET = "helmet";
    public static final String CHEST = "chest";
    public static final String LEGGINGS = "leggings";
    public static final String BOOTS = "boots";

    private static final Map<Class<?>, Set<String>> ITEM_CLASS_POOLS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Set<String>> ITEM_CLASS_AFFIXES = new ConcurrentHashMap<>();
    private static final Map<Item, Set<String>> ITEM_AFFIX_OVERRIDES = new IdentityHashMap<>();

    private AffixPoolApi() {
    }

    /**
     * Assigns one or more affix pools to an item class.
     *
     * @param itemClass the external item class, including subclasses
     * @param pools     pool names such as {@link #TOOL}, {@link #PICKAXE}, or
     *                  {@link #WEAPON}
     */
    public static void registerItemClass(Class<? extends Item> itemClass, String... pools) {
        if (itemClass == null || pools == null) {
            return;
        }

        Set<String> registeredPools = ITEM_CLASS_POOLS.computeIfAbsent(
                itemClass,
                ignored -> ConcurrentHashMap.newKeySet()
        );
        for (String pool : pools) {
            String normalized = normalizePool(pool);
            if (!normalized.isEmpty()) {
                registeredPools.add(normalized);
            }
        }
        if (registeredPools.isEmpty()) {
            ITEM_CLASS_POOLS.remove(itemClass, registeredPools);
        }
    }

    /** Removes all pool assignments for an item class. */
    public static void unregisterItemClass(Class<? extends Item> itemClass) {
        if (itemClass != null) {
            ITEM_CLASS_POOLS.remove(itemClass);
        }
    }

    /**
     * Adds existing RandomQualityCrafting affixes to every instance of an item
     * class and its subclasses.
     *
     * @param itemClass the external item class, including subclasses
     * @param affixIds  affix IDs from RandomQualityCrafting's affix config
     */
    public static void addAffixesToItemClass(Class<? extends Item> itemClass, String... affixIds) {
        if (itemClass == null || affixIds == null) {
            return;
        }

        Set<String> registeredAffixes = ITEM_CLASS_AFFIXES.computeIfAbsent(
                itemClass,
                ignored -> ConcurrentHashMap.newKeySet()
        );
        for (String affixId : affixIds) {
            String normalized = normalizePool(affixId);
            if (!normalized.isEmpty()) {
                registeredAffixes.add(normalized);
            }
        }
        if (registeredAffixes.isEmpty()) {
            ITEM_CLASS_AFFIXES.remove(itemClass, registeredAffixes);
        }
    }

    /** Removes the explicitly added affixes for an item class. */
    public static void clearItemClassAffixes(Class<? extends Item> itemClass) {
        if (itemClass != null) {
            ITEM_CLASS_AFFIXES.remove(itemClass);
        }
    }

    /**
     * Adds existing RandomQualityCrafting affixes to one item's random pool,
     * independently of its registered class pools.
     *
     * @param item      the exact item instance to extend
     * @param affixIds  affix IDs from RandomQualityCrafting's affix config,
     *                  such as "area_mining" or "swiftness"
     */
    public static void addAffixesToItem(Item item, String... affixIds) {
        if (item == null || affixIds == null) {
            return;
        }

        synchronized (ITEM_AFFIX_OVERRIDES) {
            Set<String> registeredAffixes = ITEM_AFFIX_OVERRIDES.computeIfAbsent(
                    item,
                    ignored -> ConcurrentHashMap.newKeySet()
            );
            for (String affixId : affixIds) {
                String normalized = normalizePool(affixId);
                if (!normalized.isEmpty()) {
                    registeredAffixes.add(normalized);
                }
            }
            if (registeredAffixes.isEmpty()) {
                ITEM_AFFIX_OVERRIDES.remove(item);
            }
        }
    }

    /** Removes the explicitly added affixes for one item. */
    public static void clearItemAffixes(Item item) {
        if (item == null) {
            return;
        }
        synchronized (ITEM_AFFIX_OVERRIDES) {
            ITEM_AFFIX_OVERRIDES.remove(item);
        }
    }

    /** Returns whether an affix was explicitly added to this item instance. */
    public static boolean hasAffixForItem(Item item, String affixId) {
        if (item == null) {
            return false;
        }
        String normalized = normalizePool(affixId);
        if (normalized.isEmpty()) {
            return false;
        }
        for (Map.Entry<Class<?>, Set<String>> entry : ITEM_CLASS_AFFIXES.entrySet()) {
            if (entry.getKey().isInstance(item) && entry.getValue().contains(normalized)) {
                return true;
            }
        }
        synchronized (ITEM_AFFIX_OVERRIDES) {
            Set<String> registeredAffixes = ITEM_AFFIX_OVERRIDES.get(item);
            return registeredAffixes != null && registeredAffixes.contains(normalized);
        }
    }

    /** Returns whether an item belongs to the requested affix pool. */
    public static boolean isInPool(Item item, String pool) {
        if (item == null) {
            return false;
        }
        String normalized = normalizePool(pool);
        if (normalized.isEmpty()) {
            return false;
        }
        for (Map.Entry<Class<?>, Set<String>> entry : ITEM_CLASS_POOLS.entrySet()) {
            if (entry.getKey().isInstance(item) && entry.getValue().contains(normalized)) {
                return true;
            }
        }
        return false;
    }

    /** Returns the pools explicitly assigned to an item's matching classes. */
    public static Set<String> getRegisteredPools(Item item) {
        if (item == null) {
            return Collections.emptySet();
        }
        Set<String> result = ConcurrentHashMap.newKeySet();
        for (Map.Entry<Class<?>, Set<String>> entry : ITEM_CLASS_POOLS.entrySet()) {
            if (entry.getKey().isInstance(item)) {
                result.addAll(entry.getValue());
            }
        }
        return Collections.unmodifiableSet(result);
    }

    private static String normalizePool(String pool) {
        return pool == null ? "" : pool.trim().toLowerCase(Locale.ROOT);
    }
}
