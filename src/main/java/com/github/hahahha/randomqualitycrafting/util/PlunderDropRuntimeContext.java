package com.github.hahahha.randomqualitycrafting.util;

import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import java.util.Random;

public final class PlunderDropRuntimeContext {

    private PlunderDropRuntimeContext() {}

    private static final int MAX_CONTEXT_VICTIM_TICK_AGE = 2;

    private static final ThreadLocal<PlunderContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> DUPLICATING = new ThreadLocal<>();
    private static final ThreadLocal<Entity> CURRENT_DROPPER = new ThreadLocal<>();
    private static final String PLAYER_DROPPED_TAG = "rqc_player_dropped";

    public static void set(EntityLivingBase victim, float chance, Random random) {
        if (victim == null || chance <= 0.0f) {
            CONTEXT.remove();
            return;
        }

        float clamped = Math.max(0.0f, Math.min(1.0f, chance));
        if (clamped <= 0.0f) {
            CONTEXT.remove();
            return;
        }

        CONTEXT.set(new PlunderContext(victim, clamped, random, victim.ticksExisted));
    }

    public static PlunderContext get() {
        PlunderContext context = CONTEXT.get();
        if (context == null) {
            return null;
        }
        if (isExpired(context)) {
            clear();
            return null;
        }
        return context;
    }

    public static void clear() {
        CONTEXT.remove();
        DUPLICATING.remove();
        CURRENT_DROPPER.remove();
    }

    public static boolean isDuplicating() {
        return Boolean.TRUE.equals(DUPLICATING.get());
    }

    public static void beginDuplicating() {
        DUPLICATING.set(Boolean.TRUE);
    }

    public static void endDuplicating() {
        DUPLICATING.remove();
    }

    public static void setCurrentDropper(Entity entity) {
        if (entity == null) {
            CURRENT_DROPPER.remove();
            return;
        }
        CURRENT_DROPPER.set(entity);
    }

    public static Entity getCurrentDropper() {
        return CURRENT_DROPPER.get();
    }

    public static void clearCurrentDropper() {
        CURRENT_DROPPER.remove();
    }

    public static void markPlayerDropped(ItemStack stack) {
        if (stack == null) {
            return;
        }
        if (stack.stackTagCompound == null) {
            stack.setTagCompound(new NBTTagCompound());
        }
        stack.stackTagCompound.setBoolean(PLAYER_DROPPED_TAG, true);
    }

    public static boolean isPlayerDropped(ItemStack stack) {
        return stack != null
                && stack.stackTagCompound != null
                && stack.stackTagCompound.getBoolean(PLAYER_DROPPED_TAG);
    }

    private static boolean isExpired(PlunderContext context) {
        EntityLivingBase victim = context.victim;
        if (victim == null || victim.worldObj == null) {
            return true;
        }
        return victim.ticksExisted - context.createdVictimTick > MAX_CONTEXT_VICTIM_TICK_AGE;
    }

    public static final class PlunderContext {
        public final EntityLivingBase victim;
        public final float chance;
        public final Random random;
        public final int createdVictimTick;

        public PlunderContext(EntityLivingBase victim, float chance, Random random, int createdVictimTick) {
            this.victim = victim;
            this.chance = chance;
            this.random = random;
            this.createdVictimTick = createdVictimTick;
        }
    }
}
