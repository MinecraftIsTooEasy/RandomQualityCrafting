package com.github.hahahha.randomqualitycrafting.listener;

import com.github.hahahha.randomqualitycrafting.Compatibility;
import com.github.hahahha.randomqualitycrafting.RandomQualityCrafting;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import moddedmite.rustedironcore.api.event.events.PlayerLoggedInEvent;
import moddedmite.rustedironcore.api.event.listener.IPlayerEventListener;
import net.minecraft.EnumQuality;
import net.minecraft.ServerPlayer;
import net.minecraft.StatCollector;

public class LoginMessageListener implements IPlayerEventListener {

    @Override
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        ServerPlayer player = event.player();
        // 欢迎信息
        double expectedMultiplier = calculateExpectedDurabilityMultiplier();
        String loginMsg = StatCollector.translateToLocalFormatted("randomqualitycrafting.loginMessage",
                RandomQualityCrafting.MOD_VERSION, String.format("%.2f", expectedMultiplier));
        player.addChatMessage(loginMsg);

        // ITE 兼容模式信息
        if (QualityCombinedConfig.isITECompatibilityEnabled()) {
            if (Compatibility.HAS_ITE) {
                player.addChatMessage(StatCollector.translateToLocal("randomqualitycrafting.info.ite_compatibility_on"));
            }
        } else {
            if (Compatibility.HAS_ITE) {
                player.addChatMessage(StatCollector.translateToLocal("randomqualitycrafting.warn.ite_compatibility_off"));
            }
        }

        // 词条系统信息
        if (QualityCombinedConfig.isEnableAffixes()) {
            player.addChatMessage(StatCollector.translateToLocal("randomqualitycrafting.info.affixes_enabled"));
        }

        // 重铸功能信息
        if (QualityCombinedConfig.isRecastEnabled()) {
            player.addChatMessage(StatCollector.translateToLocal("randomqualitycrafting.info.recast_enabled"));
        }
    }

    private double calculateExpectedDurabilityMultiplier() {
        double[] probs = QualityCombinedConfig.getProbabilities();
        double totalProb = 0.0;
        for (double p : probs) totalProb += p;
        if (totalProb <= 0.0) return 1.0;

        EnumQuality[] qualities = EnumQuality.values();
        double sum = 0.0;
        for (int i = 0; i < probs.length; i++) {
            float multiplier = QualityCombinedConfig.getDurabilityModifier(qualities[i]);
            sum += probs[i] * multiplier;
        }
        return sum / totalProb;
    }
}