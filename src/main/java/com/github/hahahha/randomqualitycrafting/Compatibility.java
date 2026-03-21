package com.github.hahahha.randomqualitycrafting;

import net.fabricmc.loader.api.FabricLoader;

public class Compatibility {
    private static final String ITE_MOD_ID = "mite_ite";
    public static final boolean HAS_ITE;

    static {
        boolean detected;
        try {
            detected = FabricLoader.getInstance().isModLoaded(ITE_MOD_ID);
        } catch (Throwable ignored) {
            // Fallback for unusual loader environments.
            try {
                Class.forName("net.xiaoyu233.mitemod.miteite.MITEITEMod");
                detected = true;
            } catch (ClassNotFoundException e) {
                detected = false;
            }
        }
        HAS_ITE = detected;
    }
}
