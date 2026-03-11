package com.github.hahahha.randomqualitycrafting;

import com.github.hahahha.randomqualitycrafting.block.Blocks;
import com.github.hahahha.randomqualitycrafting.item.Items;
import com.google.common.eventbus.Subscribe;
import net.minecraft.*;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;

public class EventListen {

    @Subscribe
    public void onItemRegister(ItemRegistryEvent event) {
        Items.registerItems(event);      // 注册物品
        Blocks.registerItemBlocks(event);
    }

    @Subscribe
    public void onRecipeRegister(RecipeRegistryEvent event) {
        Items.registerRecipes(event);  // 物品配方
        Blocks.registerRecipes(event);
    }
}