package com.github.hahahha.randomqualitycrafting.util;

import com.github.hahahha.randomqualitycrafting.api.IMiningSpeedCache;
import com.github.hahahha.randomqualitycrafting.api.ISwiftnessDirty;
import net.minecraft.EntityPlayer;

public final class PlayerAffixCacheUtil {
    private PlayerAffixCacheUtil() {}

    public static void markMovementAndMiningDirty(EntityPlayer player) {
        if (player instanceof ISwiftnessDirty) {
            ((ISwiftnessDirty) player).markSwiftnessDirty();
        }
        if (player instanceof IMiningSpeedCache) {
            ((IMiningSpeedCache) player).markMiningSpeedDirty();
        }
    }
}
