package com.github.hahahha.randomqualitycrafting.container;

import com.github.hahahha.randomqualitycrafting.affix.AffixHelper;
import com.github.hahahha.randomqualitycrafting.affix.AffixInstance;
import com.github.hahahha.randomqualitycrafting.block.Blocks;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.QualityHelper;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumQuality;
import net.minecraft.Item;
import net.minecraft.ItemStack;

import java.util.List;

public class ContainerRefineTable extends AbstractRqcTableContainer {

    public ContainerRefineTable(EntityPlayer player, int x, int y, int z) {
        super(player, x, y, z,
                "refineInput",
                "rqc_refine_preview",
                "rqc_refine_id",
                "rqc_refine");
    }

    @Override
    protected boolean isValidTool(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        return item.isDamageable() && item.hasQuality() && stack.getItemDamage() == 0 && AffixHelper.getTotalAffixLevel(stack) > 0;
    }

    @Override
    protected boolean isValidMaterialForTool(ItemStack tool, ItemStack material) {
        if (tool == null || material == null) {
            return false;
        }
        return QualityHelper.isMatchingMetalBlock(tool.getItem(), material);
    }

    @Override
    protected boolean hasValidRecipe(ItemStack tool, ItemStack material) {
        if (tool == null || material == null) {
            return false;
        }

        Item toolItem = tool.getItem();
        return toolItem.isDamageable()
                && toolItem.hasQuality()
                && tool.getItemDamage() == 0
                && AffixHelper.getTotalAffixLevel(tool) > 0
                && QualityHelper.isMatchingMetalBlock(toolItem, material);
    }

    @Override
    protected ItemStack createPreviewResult(ItemStack tool) {
        ItemStack result = tool.copy();
        if (tool.getQuality() != null) {
            result.setQuality(tool.getQuality());
        } else {
            result.setQuality(EnumQuality.average);
        }
        return result;
    }

    @Override
    protected void applyFinalRoll(ItemStack stack, EntityPlayer player) {
        if (stack == null) {
            return;
        }

        int totalLevel = AffixHelper.getTotalAffixLevel(stack);
        if (!QualityCombinedConfig.isEnableAffixes() || totalLevel <= 0) {
            AffixHelper.setAffixes(stack, null);
            return;
        }

        List<AffixInstance> affixes = AffixHelper.generateRandomAffixesWithTotalLevel(stack, player.getRNG(), totalLevel);
        AffixHelper.setAffixes(stack, affixes);
    }

    @Override
    protected int getTableBlockId() {
        return Blocks.REFINE_TABLE.blockID;
    }
}
