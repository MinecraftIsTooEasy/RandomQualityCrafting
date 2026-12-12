package com.github.hahahha.randomqualitycrafting;

import com.github.hahahha.randomqualitycrafting.config.RQCConfigIO;
import com.github.hahahha.randomqualitycrafting.config.RQCManyLibConfig;
import com.github.hahahha.randomqualitycrafting.listener.LoginMessageListener;
import moddedmite.rustedironcore.api.event.Handlers;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public class RandomQualityCrafting implements ModInitializer {
    public static final String MOD_ID = "randomqualitycrafting";
    /** Fallback used only when metadata cannot be read in an unusual loader environment. */
    private static final String FALLBACK_MOD_VERSION = "dev";

    public static String getModVersion() {
        try {
            return FabricLoader.getInstance().getModContainer(MOD_ID)
                    .map(container -> container.getMetadata().getVersion().getFriendlyString())
                    .filter(version -> version != null
                            && !version.isEmpty()
                            && !version.contains("${"))
                    .orElse(FALLBACK_MOD_VERSION);
        } catch (Throwable ignored) {
            return FALLBACK_MOD_VERSION;
        }
    }

    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain(MOD_ID);
        RQCConfigIO.loadRuntimeConfig();
        RQCManyLibConfig.init();
        MITEEvents.MITE_EVENT_BUS.register(new EventListen());
        Handlers.PlayerEvent.register(new LoginMessageListener());
    }
}
