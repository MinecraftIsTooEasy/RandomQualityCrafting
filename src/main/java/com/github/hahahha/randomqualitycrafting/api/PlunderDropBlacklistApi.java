package com.github.hahahha.randomqualitycrafting.api;

import net.minecraft.Item;
import net.minecraft.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Public API for third-party mods to block specific drops from plunder duplication.
 */
public final class PlunderDropBlacklistApi {

    private PlunderDropBlacklistApi() {}

    private static final Set<Integer> ITEM_ID_BLACKLIST =
            Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());
    private static final Set<String> UNLOCALIZED_NAME_BLACKLIST =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final List<PlunderDropMatcher> CUSTOM_MATCHERS = new CopyOnWriteArrayList<PlunderDropMatcher>();

    public static void registerItemId(int itemId) {
        if (itemId > 0) {
            ITEM_ID_BLACKLIST.add(itemId);
        }
    }

    public static void registerItem(Item item) {
        if (item == null) {
            return;
        }
        registerItemId(item.itemID);
        registerUnlocalizedName(item.getUnlocalizedName());
    }

    public static void registerUnlocalizedName(String unlocalizedName) {
        String normalized = normalizeName(unlocalizedName);
        if (!normalized.isEmpty()) {
            UNLOCALIZED_NAME_BLACKLIST.add(normalized);
        }
    }

    public static void registerMatcher(PlunderDropMatcher matcher) {
        if (matcher != null) {
            CUSTOM_MATCHERS.add(matcher);
        }
    }

    public static boolean isBlacklisted(ItemStack stack) {
        if (stack == null) {
            return false;
        }

        if (ITEM_ID_BLACKLIST.contains(stack.itemID)) {
            return true;
        }

        Item item = stack.getItem();
        if (item != null) {
            String normalizedName = normalizeName(item.getUnlocalizedName());
            if (matchesName(normalizedName, UNLOCALIZED_NAME_BLACKLIST)) {
                return true;
            }
        }

        for (PlunderDropMatcher matcher : CUSTOM_MATCHERS) {
            try {
                if (matcher.shouldBlock(stack)) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Ignore third-party matcher failures to keep core logic stable.
            }
        }

        return false;
    }

    private static String normalizeName(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static boolean matchesName(String normalizedName, Set<String> blacklist) {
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

    @FunctionalInterface
    public interface PlunderDropMatcher {
        boolean shouldBlock(ItemStack stack);
    }
}
