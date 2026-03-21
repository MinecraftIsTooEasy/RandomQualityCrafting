package com.github.hahahha.randomqualitycrafting.util;

import net.minecraft.ServerPlayer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class WindowIdAllocator {
    private static Method incrementWindowIdMethod;
    private static Field currentWindowIdField;
    private static boolean initialized = false;

    private WindowIdAllocator() {}

    public static int allocate(ServerPlayer player) {
        if (player == null) {
            return -1;
        }
        if (!ensureInitialized()) {
            return -1;
        }

        try {
            incrementWindowIdMethod.invoke(player);
            return currentWindowIdField.getInt(player);
        } catch (Exception ignored) {
            return -1;
        }
    }

    private static boolean ensureInitialized() {
        if (initialized) {
            return incrementWindowIdMethod != null && currentWindowIdField != null;
        }

        initialized = true;
        try {
            incrementWindowIdMethod = ServerPlayer.class.getDeclaredMethod("incrementWindowID");
            incrementWindowIdMethod.setAccessible(true);
            currentWindowIdField = ServerPlayer.class.getDeclaredField("currentWindowId");
            currentWindowIdField.setAccessible(true);
            return true;
        } catch (Exception ignored) {
            incrementWindowIdMethod = null;
            currentWindowIdField = null;
            return false;
        }
    }
}
