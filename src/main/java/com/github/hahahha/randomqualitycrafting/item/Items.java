package com.github.hahahha.randomqualitycrafting.item;

import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public class Items {
    // 工具方法：获取下一个可用的物品ID
    private static int getNextItemID() {
        return IdUtil.getNextItemID();
    }

    /**
     * 在物品注册事件中注册所有物品
     */
    public static void registerItems(ItemRegistryEvent event) {

    }

    /**
     * 注册物品配方
     */
    public static void registerRecipes(RecipeRegistryEvent event) {

    }
}
