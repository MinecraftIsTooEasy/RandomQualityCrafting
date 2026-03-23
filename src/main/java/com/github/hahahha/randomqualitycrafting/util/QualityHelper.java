package com.github.hahahha.randomqualitycrafting.util;

import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import net.minecraft.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class QualityHelper {
    private static final Random RANDOM = new Random();

    private static final Map<Material, Item> INGOT_CACHE = new HashMap<>();
    private static boolean ingotCacheBuilt = false;

    private static void ensureIngotCacheBuilt() {
        if (ingotCacheBuilt) return;
        ingotCacheBuilt = true;
        for (int i = 0; i < Item.itemsList.length; i++) {
            Item item = Item.itemsList[i];
            if (item == null) continue;
            if (item instanceof ItemIngot) {
                Material mat = item.getMaterialForRepairs();
                if (mat != null && !INGOT_CACHE.containsKey(mat)) {
                    INGOT_CACHE.put(mat, item);
                }
            }
        }
    }

    public static Item getIngotForMaterial(Material material) {
        if (material == null) return null;
        ensureIngotCacheBuilt();
        return INGOT_CACHE.get(material);
    }

    public static void applyRandomQuality(ItemStack stack) {
        if (stack == null) return;
        Item item = stack.getItem();
        if (!item.hasQuality()) return;

        int[] weights = QualityCombinedConfig.getQualityWeights();
        long totalWeight = 0L;
        for (int weight : weights) {
            totalWeight += Math.max(0, weight);
        }

        if (totalWeight <= 0L) {
            stack.setQuality(EnumQuality.average);
            return;
        }

        long r = (long) (RANDOM.nextDouble() * totalWeight);
        long cumulative = 0L;
        int selectedOrdinal = 0;
        for (int i = 0; i < weights.length; i++) {
            cumulative += Math.max(0, weights[i]);
            if (r < cumulative) {
                selectedOrdinal = i;
                break;
            }
        }

        EnumQuality max = item.getMaxQuality();
        if (selectedOrdinal > max.ordinal()) {
            selectedOrdinal = max.ordinal();
        }
        EnumQuality selected = EnumQuality.values()[selectedOrdinal];
        stack.setQuality(selected);
    }

    public static Material getItemMaterial(Item item) {
        if (item instanceof ItemTool) {
            return ((ItemTool) item).getToolMaterial();
        } else if (item instanceof ItemArmor) {
            return ((ItemArmor) item).getArmorMaterial();
        } else {
            return item.getMaterialForRepairs();
        }
    }

    public static boolean isMatchingIngot(Item toolItem, ItemStack ingotStack) {
        if (toolItem == null || ingotStack == null) return false;
        if (!(ingotStack.getItem() instanceof ItemIngot)) return false;
        Material toolMaterial = getItemMaterial(toolItem);
        if (toolMaterial == null) return false;
        Material ingotMaterial = ingotStack.getItem().getMaterialForRepairs();
        return ingotMaterial != null && toolMaterial == ingotMaterial;
    }

    public static boolean isMatchingMetalBlock(Item toolItem, ItemStack blockStack) {
        if (toolItem == null || blockStack == null) return false;
        Item blockItem = blockStack.getItem();
        if (!(blockItem instanceof ItemBlock)) return false;

        Material toolMaterial = getItemMaterial(toolItem);
        if (toolMaterial == null) return false;

        Material blockMaterial = blockItem.getMaterialForRepairs();
        if (blockMaterial == null && blockItem.itemID >= 0 && blockItem.itemID < Block.blocksList.length) {
            Block block = Block.blocksList[blockItem.itemID];
            if (block != null) {
                blockMaterial = block.blockMaterial;
            }
        }

        return blockMaterial != null && blockMaterial == toolMaterial;
    }

    // 注：以下方法已删除（铁砧重铸相关）
    // public static boolean canRepairOnAnvil(Material anvilMaterial, Material toolMaterial) { ... }
    // public static Material getAnvilMaterial(World world, int x, int y, int z) { ... }
}
