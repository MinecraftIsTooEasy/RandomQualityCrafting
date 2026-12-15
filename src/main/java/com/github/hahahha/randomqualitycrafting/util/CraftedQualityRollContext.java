package com.github.hahahha.randomqualitycrafting.util;

import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;

/** One-shot marker connecting a crafting result to its inventory insertion. */
public final class CraftedQualityRollContext {
    private static final ThreadLocal<Context> CONTEXT = new ThreadLocal<>();

    private CraftedQualityRollContext() {
    }

    public static void arm(EntityPlayer player, ItemStack resultStack) {
        if (player == null || resultStack == null) {
            CONTEXT.remove();
            return;
        }
        CONTEXT.set(new Context(player, resultStack.itemID, resultStack.getItemSubtype()));
    }

    public static boolean consume(EntityPlayer player, ItemStack candidate) {
        Context context = CONTEXT.get();
        CONTEXT.remove();
        return context != null
                && player == context.player
                && candidate != null
                && candidate.itemID == context.itemId
                && candidate.getItemSubtype() == context.subtype;
    }

    private static final class Context {
        private final EntityPlayer player;
        private final int itemId;
        private final int subtype;

        private Context(EntityPlayer player, int itemId, int subtype) {
            this.player = player;
            this.itemId = itemId;
            this.subtype = subtype;
        }
    }
}
