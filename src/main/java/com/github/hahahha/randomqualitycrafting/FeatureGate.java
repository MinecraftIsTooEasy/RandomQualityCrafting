package com.github.hahahha.randomqualitycrafting;

import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;

public final class FeatureGate {
    private FeatureGate() {}

    public static boolean isITECompatibilityActive() {
        return QualityCombinedConfig.isITECompatibilityEnabled() && Compatibility.HAS_ITE;
    }

    public static boolean isRandomQualityEnabled() {
        return !isITECompatibilityActive();
    }

    public static boolean isRecastEnabled() {
        return QualityCombinedConfig.isRecastEnabled();
    }
}
