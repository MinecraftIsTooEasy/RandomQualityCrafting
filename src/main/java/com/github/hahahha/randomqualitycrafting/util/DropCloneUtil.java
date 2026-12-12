package com.github.hahahha.randomqualitycrafting.util;

import net.minecraft.AxisAlignedBB;
import net.minecraft.EntityItem;
import net.minecraft.ItemStack;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class DropCloneUtil {
    private DropCloneUtil() {}

    public static int duplicateRecentDrops(World world, AxisAlignedBB box, int maxAgeTicks) {
        return duplicateRecentDropsWithChance(world, box, maxAgeTicks, 1.0f, world == null ? null : world.rand);
    }

    public static List<EntityItem> snapshotDrops(World world, AxisAlignedBB box) {
        if (world == null || world.isRemote || box == null) {
            return new ArrayList<>();
        }
        return collectRecentDrops(world, box, -1, null);
    }

    public static int duplicateNewDropsWithChance(
            World world,
            AxisAlignedBB box,
            Collection<EntityItem> knownDrops,
            int maxAgeTicks,
            float chance,
            Random random
    ) {
        Set<EntityItem> excluded = null;
        if (knownDrops != null && !knownDrops.isEmpty()) {
            excluded = java.util.Collections.newSetFromMap(new IdentityHashMap<EntityItem, Boolean>());
            excluded.addAll(knownDrops);
        }
        return duplicateDropsWithChance(world, box, maxAgeTicks, chance, random, excluded);
    }

    public static int duplicateRecentDropsWithChance(
            World world,
            AxisAlignedBB box,
            int maxAgeTicks,
            float chance,
            Random random
    ) {
        return duplicateDropsWithChance(world, box, maxAgeTicks, chance, random, null);
    }

    private static int duplicateDropsWithChance(
            World world,
            AxisAlignedBB box,
            int maxAgeTicks,
            float chance,
            Random random,
            Set<EntityItem> excluded
    ) {
        if (world == null || world.isRemote || box == null) {
            return 0;
        }
        if (chance <= 0.0f) {
            return 0;
        }

        float clampedChance = Math.max(0.0f, Math.min(1.0f, chance));
        Random rng = random == null ? world.rand : random;

        List<EntityItem> sourceDrops = collectRecentDrops(world, box, maxAgeTicks, excluded);
        if (sourceDrops.isEmpty()) {
            return 0;
        }

        int cloned = 0;
        for (EntityItem dropped : sourceDrops) {
            ItemStack stack = dropped.getEntityItem();
            if (stack == null || stack.stackSize <= 0) {
                continue;
            }
            if (rng.nextFloat() >= clampedChance) {
                continue;
            }

            EntityItem extra = new EntityItem(
                    world,
                    dropped.posX,
                    dropped.posY,
                    dropped.posZ,
                    stack.copy()
            );
            extra.delayBeforeCanPickup = dropped.delayBeforeCanPickup;
            extra.motionX = dropped.motionX;
            extra.motionY = dropped.motionY;
            extra.motionZ = dropped.motionZ;
            world.spawnEntityInWorld(extra);
            cloned++;
        }
        return cloned;
    }

    @SuppressWarnings("unchecked")
    private static List<EntityItem> collectRecentDrops(World world, AxisAlignedBB box, int maxAgeTicks, Set<EntityItem> excluded) {
        List<EntityItem> nearby = world.getEntitiesWithinAABB(EntityItem.class, box);
        List<EntityItem> sourceDrops = new ArrayList<>();
        if (nearby == null || nearby.isEmpty()) {
            return sourceDrops;
        }

        for (EntityItem dropped : nearby) {
            if (dropped == null || dropped.isDead) {
                continue;
            }
            if (excluded != null && excluded.contains(dropped)) {
                continue;
            }
            if (maxAgeTicks >= 0 && dropped.age > maxAgeTicks) {
                continue;
            }
            ItemStack stack = dropped.getEntityItem();
            if (stack == null || stack.stackSize <= 0) {
                continue;
            }
            sourceDrops.add(dropped);
        }
        return sourceDrops;
    }
}
