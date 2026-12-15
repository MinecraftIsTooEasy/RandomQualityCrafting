package com.github.hahahha.randomqualitycrafting;

import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;

public final class FeatureGate {
    private FeatureGate() {}

    public static boolean isRandomQualityEnabled() {
        return QualityCombinedConfig.isWorkbenchRandomQualityEnabled();
    }

    public static boolean isRecastEnabled() {
        return QualityCombinedConfig.isRecastEnabled();
    }
}
