package com.github.hahahha.randomqualitycrafting.block;

import com.github.hahahha.randomqualitycrafting.FeatureGate;
import com.github.hahahha.randomqualitycrafting.RandomQualityCrafting;
import net.minecraft.Block;
import net.minecraft.CreativeTabs;
import net.minecraft.Item;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public final class Blocks {
    private static final String RECAST_TABLE_ID = "recastTable";
    private static final String REFINE_TABLE_ID = "refineTable";

    public static final Block RECAST_TABLE = new BlockRecastTable(getNextBlockID(), Material.iron);
    public static final Block REFINE_TABLE = new BlockRefineTable(getNextBlockID(), Material.iron);

    private static final RegistryEntry[] REGISTRY_ENTRIES = new RegistryEntry[]{
            new RegistryEntry(RECAST_TABLE_ID, RECAST_TABLE),
            new RegistryEntry(REFINE_TABLE_ID, REFINE_TABLE)
    };

    private Blocks() {}

    public static void registerItemBlocks(ItemRegistryEvent event) {
        if (event == null) {
            return;
        }
        for (RegistryEntry entry : REGISTRY_ENTRIES) {
            Item itemBlock = new ItemBlock(entry.block)
                    .setUnlocalizedName(entry.id)
                    .setCreativeTab(CreativeTabs.tabDecorations);
            event.register(RandomQualityCrafting.MOD_ID, entry.id, itemBlock, CreativeTabs.tabDecorations);
        }
    }

    public static void registerRecipes(RecipeRegistryEvent event) {
        if (event == null || !FeatureGate.isRecastEnabled()) {
            return;
        }

        event.registerShapedRecipe(new ItemStack(RECAST_TABLE), true,
                "III", " I ", "III",
                'I', Item.ingotIron);

        event.registerShapedRecipe(new ItemStack(REFINE_TABLE), true,
                "III", "IRI", "III",
                'I', Item.ingotIron,
                'R', RECAST_TABLE);
    }

    private static int getNextBlockID() {
        return IdUtil.getNextBlockID();
    }

    private static final class RegistryEntry {
        private final String id;
        private final Block block;

        private RegistryEntry(String id, Block block) {
            this.id = id;
            this.block = block;
        }
    }
}
