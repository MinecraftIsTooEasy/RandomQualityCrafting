package com.github.hahahha.randomqualitycrafting.block;

import com.github.hahahha.randomqualitycrafting.RandomQualityCrafting;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public class Blocks {
    private static int getNextBlockID() {
        return IdUtil.getNextBlockID();
    }

    // 重铸台方块实例
    public static final Block RECAST_TABLE = new BlockRecastTable(getNextBlockID(), Material.anvil);

    public static void registerItemBlocks(ItemRegistryEvent event) {
        event.registerItemBlock(RandomQualityCrafting.MOD_ID,"recastTable","recastTable",RECAST_TABLE);
    }

    public static void registerRecipes(RecipeRegistryEvent event){
        event.registerShapedRecipe(new ItemStack(Blocks.RECAST_TABLE,1),true,
                "III", " I ", "III",
                'I', Item.ingotIron);
    }
}
