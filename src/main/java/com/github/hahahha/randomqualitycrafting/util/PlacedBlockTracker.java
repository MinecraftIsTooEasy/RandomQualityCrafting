package com.github.hahahha.randomqualitycrafting.util;

import net.minecraft.World;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class PlacedBlockTracker {

    private static final Map<World, Set<Long>> PLAYER_PLACED_BY_WORLD =
            Collections.synchronizedMap(new WeakHashMap<World, Set<Long>>());

    private PlacedBlockTracker() {
    }

    public static void markPlaced(World world, int x, int y, int z) {
        if (world == null || world.isRemote) {
            return;
        }
        getSet(world).add(packPos(x, y, z));
    }

    public static void unmarkPlaced(World world, int x, int y, int z) {
        if (world == null || world.isRemote) {
            return;
        }
        getSet(world).remove(packPos(x, y, z));
    }

    public static boolean isPlayerPlaced(World world, int x, int y, int z) {
        if (world == null || world.isRemote) {
            return false;
        }
        return getSet(world).contains(packPos(x, y, z));
    }

    private static Set<Long> getSet(World world) {
        synchronized (PLAYER_PLACED_BY_WORLD) {
            Set<Long> set = PLAYER_PLACED_BY_WORLD.get(world);
            if (set == null) {
                set = Collections.newSetFromMap(new ConcurrentHashMap<Long, Boolean>());
                PLAYER_PLACED_BY_WORLD.put(world, set);
            }
            return set;
        }
    }

    private static long packPos(int x, int y, int z) {
        long lx = (long) x & 67108863L;
        long ly = (long) y & 4095L;
        long lz = (long) z & 67108863L;
        return lx << 38 | lz << 12 | ly;
    }
}
