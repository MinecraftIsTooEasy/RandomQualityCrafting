package com.github.hahahha.randomqualitycrafting.listener;

import com.github.hahahha.randomqualitycrafting.Compatibility;
import com.github.hahahha.randomqualitycrafting.FeatureGate;
import com.github.hahahha.randomqualitycrafting.RandomQualityCrafting;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import moddedmite.rustedironcore.api.event.events.PlayerLoggedInEvent;
import moddedmite.rustedironcore.api.event.listener.IPlayerEventListener;
import net.minecraft.ChatMessageComponent;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EnumQuality;
import net.minecraft.ServerPlayer;

import java.util.Map;
import java.util.Locale;

public class LoginMessageListener implements IPlayerEventListener {

    @Override
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        ServerPlayer player = event.player();
        double expectedMultiplier = calculateExpectedDurabilityMultiplier();

        ChatMessageComponent iteStatus;
        if (Compatibility.HAS_ITE) {
            iteStatus = QualityCombinedConfig.isITECompatibilityEnabled()
                    ? coloredState("randomqualitycrafting.state.enabled", EnumChatFormatting.DARK_GREEN)
                    : coloredState("randomqualitycrafting.state.disabled", EnumChatFormatting.DARK_RED);
        } else {
            iteStatus = coloredState("randomqualitycrafting.state.not_installed", EnumChatFormatting.GRAY);
        }

        ChatMessageComponent affixStatus = QualityCombinedConfig.isEnableAffixes()
                ? coloredState("randomqualitycrafting.state.enabled", EnumChatFormatting.DARK_GREEN)
                : coloredState("randomqualitycrafting.state.disabled", EnumChatFormatting.DARK_RED);
        ChatMessageComponent recastStatus = FeatureGate.isRecastEnabled()
                ? coloredState("randomqualitycrafting.state.enabled", EnumChatFormatting.DARK_GREEN)
                : coloredState("randomqualitycrafting.state.disabled", EnumChatFormatting.DARK_RED);

        ChatMessageComponent loginMsg = ChatMessageComponent.createFromTranslationWithSubstitutions(
                "randomqualitycrafting.loginMessage",
                RandomQualityCrafting.getModVersion(),
                String.format(Locale.ROOT, "%.2f", expectedMultiplier),
                iteStatus,
                affixStatus,
                recastStatus
        );
        player.sendChatToPlayer(loginMsg);
    }

    private double calculateExpectedDurabilityMultiplier() {
        double[] probs = QualityCombinedConfig.getProbabilities();
        double totalProb = 0.0;
        for (double p : probs) totalProb += p;
        if (totalProb <= 0.0) return calculateDefaultExpectedDurabilityMultiplier();

        EnumQuality[] qualities = EnumQuality.values();
        double sum = 0.0;
        int len = Math.min(probs.length, qualities.length);
        for (int i = 0; i < len; i++) {
            float multiplier = QualityCombinedConfig.getDurabilityModifier(qualities[i]);
            sum += probs[i] * multiplier;
        }
        return sum / totalProb;
    }

    private double calculateDefaultExpectedDurabilityMultiplier() {
        Map<String, Double> defaultProbabilities = QualityCombinedConfig.getDefaultProbabilities();
        Map<String, QualityCombinedConfig.QualityAttribute> defaultAttributes = QualityCombinedConfig.getDefaultAttributes();

        double totalProb = 0.0;
        double sum = 0.0;
        for (EnumQuality quality : EnumQuality.values()) {
            String key = quality.name().toLowerCase();
            double probability = defaultProbabilities.getOrDefault(key, 0.0);
            float durability = 1.0f;
            QualityCombinedConfig.QualityAttribute attr = defaultAttributes.get(key);
            if (attr != null) {
                durability = attr.durability;
            }
            sum += probability * durability;
            totalProb += probability;
        }

        if (totalProb <= 0.0) {
            return 1.15;
        }
        return sum / totalProb;
    }

    private ChatMessageComponent coloredState(String key, EnumChatFormatting color) {
        ChatMessageComponent component = ChatMessageComponent.createFromTranslationKey(key).setColor(color);
        component.appendComponent(ChatMessageComponent.createFromText(EnumChatFormatting.RESET.toString()));
        return component;
    }
}
