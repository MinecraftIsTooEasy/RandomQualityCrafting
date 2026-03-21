package com.github.hahahha.randomqualitycrafting;

import com.github.hahahha.randomqualitycrafting.config.RQCConfigIO;
import com.github.hahahha.randomqualitycrafting.config.RQCManyLibConfig;
import com.github.hahahha.randomqualitycrafting.listener.LoginMessageListener;
import moddedmite.rustedironcore.api.event.Handlers;
import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public class RandomQualityCrafting implements ModInitializer {
    public static final String MOD_ID = "randomqualitycrafting";
    public static final String MOD_VERSION = "0.0.3";

    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain(MOD_ID);
        RQCConfigIO.loadRuntimeConfig();
        RQCManyLibConfig.init();
        MITEEvents.MITE_EVENT_BUS.register(new EventListen());
        Handlers.PlayerEvent.register(new LoginMessageListener());
    }
}
