package com.github.hahahha.randomqualitycrafting.util;

import net.minecraft.NBTBase;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.NBTTagLong;
import net.minecraft.WorldSavedData;

import java.util.HashSet;
import java.util.Set;

/** Persistent world data for player-placed blocks without a placement bit. */
public final class PlacedBlockSavedData extends WorldSavedData {
    private static final String POSITIONS_TAG = "positions";

    private final Set<Long> positions = new HashSet<>();

    public PlacedBlockSavedData(String name) {
        super(name);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        positions.clear();
        NBTTagList list = compound.getTagList(POSITIONS_TAG);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTBase tag = list.tagAt(i);
            if (tag instanceof NBTTagLong) {
                positions.add(((NBTTagLong) tag).data);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound compound) {
        NBTTagList list = new NBTTagList(POSITIONS_TAG);
        for (Long position : positions) {
            list.appendTag(new NBTTagLong(null, position));
        }
        compound.setTag(POSITIONS_TAG, list);
    }

    public boolean add(long position) {
        if (!positions.add(position)) {
            return false;
        }
        markDirty();
        return true;
    }

    public boolean remove(long position) {
        if (!positions.remove(position)) {
            return false;
        }
        markDirty();
        return true;
    }

    public boolean contains(long position) {
        return positions.contains(position);
    }
}
