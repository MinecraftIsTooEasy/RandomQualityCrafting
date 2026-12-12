package com.github.hahahha.randomqualitycrafting.util;

import net.minecraft.World;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.Collections;

public final class PlacedBlockTracker {
    private static final String DATA_NAME = "randomqualitycrafting_placed_blocks";

    private static final Map<World, PlacedBlockSavedData> DATA_BY_WORLD =
            Collections.synchronizedMap(new WeakHashMap<World, PlacedBlockSavedData>());

    private PlacedBlockTracker() {
    }

    public static void markPlaced(World world, int x, int y, int z) {
        if (world == null || world.isRemote) {
            return;
        }
        getData(world).add(packPos(x, y, z));
    }

    public static void unmarkPlaced(World world, int x, int y, int z) {
        if (world == null || world.isRemote) {
            return;
        }
        getData(world).remove(packPos(x, y, z));
    }

    public static boolean isPlayerPlaced(World world, int x, int y, int z) {
        if (world == null || world.isRemote) {
            return false;
        }
        return getData(world).contains(packPos(x, y, z));
    }

    private static PlacedBlockSavedData getData(World world) {
        synchronized (DATA_BY_WORLD) {
            PlacedBlockSavedData data = DATA_BY_WORLD.get(world);
            if (data == null) {
                data = (PlacedBlockSavedData) world.loadItemData(
                        PlacedBlockSavedData.class,
                        DATA_NAME
                );
                if (data == null) {
                    data = new PlacedBlockSavedData(DATA_NAME);
                    world.setItemData(DATA_NAME, data);
                }
                DATA_BY_WORLD.put(world, data);
            }
            return data;
        }
    }

    private static long packPos(int x, int y, int z) {
        long lx = (long) x & 67108863L;
        long ly = (long) y & 4095L;
        long lz = (long) z & 67108863L;
        return lx << 38 | lz << 12 | ly;
    }
}
