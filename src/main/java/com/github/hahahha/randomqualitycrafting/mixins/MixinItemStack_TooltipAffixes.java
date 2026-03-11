package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.Affix;
import com.github.hahahha.randomqualitycrafting.affix.AffixHelper;
import com.github.hahahha.randomqualitycrafting.affix.AffixInstance;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import net.minecraft.StatCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.text.DecimalFormat;
import java.util.List;

@Mixin(ItemStack.class)
public class MixinItemStack_TooltipAffixes {

    private static final DecimalFormat PERCENT_FORMAT = new DecimalFormat("#%");
    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("+#0.0#;-#0.0#");

    @Inject(method = "getTooltip", at = @At("RETURN"))
    private void addAffixTooltip(EntityPlayer player, boolean advanced, Slot slot, CallbackInfoReturnable<List> cir) {
        List<String> tooltip = cir.getReturnValue();
        ItemStack stack = (ItemStack)(Object)this;
        List<AffixInstance> affixes = AffixHelper.getAffixes(stack);
        if (affixes.isEmpty()) return;

        tooltip.add("");
        for (AffixInstance inst : affixes) {
            Affix affix = inst.getAffix();
            if (affix == null) continue;

            float bonus = affix.getBase() * inst.getLevel();
            String bonusStr;

            if (affix.getEffect().equals(EffectTypes.ARMOR)) {
                bonusStr = NUMBER_FORMAT.format(bonus);
            } else {
                bonusStr = PERCENT_FORMAT.format(bonus);
            }

            String name = StatCollector.translateToLocal(affix.getNameKey());
            String roman = intToRoman(inst.getLevel());

            String display = name + " " + roman + " (" + bonusStr + ")";
            tooltip.add(display);
        }
    }

    private static String intToRoman(int num) {
        String[] roman = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        if (num <= 10) return roman[num];
        return String.valueOf(num);
    }
}