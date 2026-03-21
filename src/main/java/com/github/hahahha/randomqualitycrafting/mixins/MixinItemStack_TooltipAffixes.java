package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.Affix;
import com.github.hahahha.randomqualitycrafting.affix.AffixHelper;
import com.github.hahahha.randomqualitycrafting.affix.AffixInstance;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.FateHelmUtil;
import net.minecraft.*;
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
    private static final DecimalFormat INTEGER_FORMAT = new DecimalFormat("+#0;-#0");
    private static final DecimalFormat SECOND_FORMAT = new DecimalFormat("#0");
    private static final String FORMAT_RESET = "\u00A7r";
    private static final String DETAIL_HINT_KEY = "tooltip.randomqualitycrafting.affixDetails.holdShift";
    private static final String DETAIL_PREFIX = "\u00A78- \u00A77";
    private static final String FATE_HELM_MODE_ATTACK_KEY = "affix.fate_helm.mode.attack";
    private static final String FATE_HELM_MODE_PROTECTION_KEY = "affix.fate_helm.mode.protection";
    private static final String FATE_HELM_MODE_SWIFTNESS_KEY = "affix.fate_helm.mode.swiftness";
    private static final String FATE_HELM_MODE_ATTACK_COLOR = "\u00A7c";
    private static final String FATE_HELM_MODE_PROTECTION_COLOR = "\u00A7b";
    private static final String FATE_HELM_MODE_SWIFTNESS_COLOR = "\u00A7a";

    @Inject(method = "getTooltip", at = @At("RETURN"))
    private void addAffixTooltip(EntityPlayer player, boolean advanced, Slot slot, CallbackInfoReturnable<List> cir) {
        if (!QualityCombinedConfig.isEnableAffixes()) return;
        List<String> tooltip = cir.getReturnValue();
        ItemStack stack = (ItemStack)(Object)this;
        List<AffixInstance> affixes = AffixHelper.getAffixes(stack);
        if (affixes.isEmpty()) return;
        boolean shiftDown = GuiScreen.isShiftKeyDown();

        tooltip.add("");
        for (AffixInstance inst : affixes) {
            Affix affix = inst.getAffix();
            if (affix == null) continue;

            float bonus = affix.getBase() * inst.getLevel();
            String bonusStr;
            boolean hideBonusValue = false;
            boolean hideLevel = false;
            boolean fateHelm = "fate_helm".equals(affix.getId()) || affix.getEffect().equals(EffectTypes.FATE_HELM);
            boolean environmentImmunity = affix.getEffect().equals(EffectTypes.ENVIRONMENT_IMMUNITY);

            if (fateHelm) {
                bonusStr = "";
                hideBonusValue = true;
                hideLevel = true;
            } else if (environmentImmunity) {
                bonusStr = "";
                hideBonusValue = true;
                hideLevel = true;
            } else if (affix.getEffect().equals(EffectTypes.VITALITY)) {
                float seconds = Math.max(1.0f, 150.0f - bonus);
                bonusStr = SECOND_FORMAT.format(seconds) + "s/1HP";
            } else if (affix.getEffect().equals(EffectTypes.AREA_MINING_LEVEL)) {
                bonusStr = INTEGER_FORMAT.format(bonus);
            } else if (affix.getEffect().equals(EffectTypes.ARMOR)
                    || affix.getEffect().equals(EffectTypes.BERSERK_DAMAGE)
                    || affix.getEffect().equals(EffectTypes.SWEEP_DAMAGE)
                    || affix.getEffect().equals(EffectTypes.CROWSTRIKE_DAMAGE)
                    || affix.getEffect().equals(EffectTypes.HIGH_JUMP)) {
                bonusStr = NUMBER_FORMAT.format(bonus);
            } else {
                bonusStr = PERCENT_FORMAT.format(bonus);
            }

            String name = StatCollector.translateToLocal(affix.getNameKey());
            String roman = intToRoman(inst.getLevel());

            if (fateHelm) {
                String modeTag = buildFateHelmModeTag(stack, player);
                String display = "  " + affix.getColor() + name + FORMAT_RESET + " " + modeTag;
                tooltip.add(display);
            } else {
                String display = "  " + affix.getColor() + name;
                if (!hideLevel) {
                    display += " " + roman;
                }
                display += FORMAT_RESET;
                if (!hideBonusValue) {
                    display += " (" + bonusStr + ")";
                }
                tooltip.add(display);
            }

            if (shiftDown) {
                String detail = getAffixDetailText(affix);
                if (detail != null && !detail.isEmpty()) {
                    tooltip.add("   " + DETAIL_PREFIX + detail + FORMAT_RESET);
                }
            }
        }

        if (!shiftDown) {
            tooltip.add("  " + DETAIL_PREFIX + StatCollector.translateToLocal(DETAIL_HINT_KEY) + FORMAT_RESET);
        }
    }

    private static String intToRoman(int num) {
        String[] roman = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        if (num <= 10) return roman[num];
        return String.valueOf(num);
    }

    private static String getAffixDetailText(Affix affix) {
        if (affix == null) {
            return "";
        }

        String byIdKey = "affix." + affix.getId() + ".desc";
        String byId = StatCollector.translateToLocal(byIdKey);
        if (!byIdKey.equals(byId)) {
            return byId;
        }

        String effect = affix.getEffect();
        if (effect == null || effect.isEmpty()) {
            return "";
        }
        String byEffectKey = "affix.effect." + effect + ".desc";
        String byEffect = StatCollector.translateToLocal(byEffectKey);
        if (!byEffectKey.equals(byEffect)) {
            return byEffect;
        }

        return "";
    }

    private static String buildFateHelmModeTag(ItemStack stack, EntityPlayer player) {
        int mode = resolveFateHelmMode(stack, player);
        String label = getFateHelmModeLabelSafe(mode);
        String color = getFateHelmModeColor(mode);
        return "\u00A78[" + color + label + "\u00A78]" + FORMAT_RESET;
    }

    private static int resolveFateHelmMode(ItemStack stack, EntityPlayer player) {
        int mode = FateHelmUtil.getActiveMode(stack);
        if (mode == FateHelmUtil.MODE_NONE && player != null) {
            mode = FateHelmUtil.getActiveMode(player);
        }
        return mode;
    }

    private static String getFateHelmModeLabel(int mode) {
        String key;
        if (mode == FateHelmUtil.MODE_PROTECTION) {
            key = FATE_HELM_MODE_PROTECTION_KEY;
        } else if (mode == FateHelmUtil.MODE_SWIFTNESS) {
            key = FATE_HELM_MODE_SWIFTNESS_KEY;
        } else {
            key = FATE_HELM_MODE_ATTACK_KEY;
        }
        String text = StatCollector.translateToLocal(key);
        if (!key.equals(text)) {
            return text;
        }
        if (mode == FateHelmUtil.MODE_PROTECTION) {
            return "保护";
        } else if (mode == FateHelmUtil.MODE_SWIFTNESS) {
            return "速度";
        }
        return "力量";
    }

    private static String getFateHelmModeColor(int mode) {
        if (mode == FateHelmUtil.MODE_PROTECTION) {
            return FATE_HELM_MODE_PROTECTION_COLOR;
        }
        if (mode == FateHelmUtil.MODE_SWIFTNESS) {
            return FATE_HELM_MODE_SWIFTNESS_COLOR;
        }
        return FATE_HELM_MODE_ATTACK_COLOR;
    }

    private static String getFateHelmModeLabelSafe(int mode) {
        String key;
        if (mode == FateHelmUtil.MODE_PROTECTION) {
            key = FATE_HELM_MODE_PROTECTION_KEY;
        } else if (mode == FateHelmUtil.MODE_SWIFTNESS) {
            key = FATE_HELM_MODE_SWIFTNESS_KEY;
        } else {
            key = FATE_HELM_MODE_ATTACK_KEY;
        }

        String label = StatCollector.translateToLocal(key);
        if (label == null || label.trim().isEmpty()) {
            return fallbackModeNameSafe(mode);
        }
        if (key.equals(label) || containsGarbledChar(label)) {
            return fallbackModeNameSafe(mode);
        }
        return label;
    }

    private static String fallbackModeNameSafe(int mode) {
        if (mode == FateHelmUtil.MODE_PROTECTION) {
            return "\u4fdd\u62a4";
        }
        if (mode == FateHelmUtil.MODE_SWIFTNESS) {
            return "\u901f\u5ea6";
        }
        return "\u529b\u91cf";
    }

    private static String fallbackModeName(int mode) {
        if (mode == FateHelmUtil.MODE_PROTECTION) {
            return "保护";
        }
        if (mode == FateHelmUtil.MODE_SWIFTNESS) {
            return "速度";
        }
        return "力量";
    }

    private static boolean containsGarbledChar(String text) {
        return text.indexOf('\uFFFD') >= 0;
    }
}
