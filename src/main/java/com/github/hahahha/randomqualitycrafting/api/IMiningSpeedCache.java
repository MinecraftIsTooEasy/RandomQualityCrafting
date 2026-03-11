package com.github.hahahha.randomqualitycrafting.api;

public interface IMiningSpeedCache {
    void markMiningSpeedDirty();
    float getCachedMiningSpeed();
}