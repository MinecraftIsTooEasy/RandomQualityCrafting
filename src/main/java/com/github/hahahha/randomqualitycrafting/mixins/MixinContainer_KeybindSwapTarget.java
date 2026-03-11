package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.container.ContainerRecastTable;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Container.class)
public abstract class MixinContainer_KeybindSwapTarget {

    @Inject(method = "slotClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/InventoryPlayer;setInventorySlotContents(ILnet/minecraft/ItemStack;)V", ordinal = 0, shift = At.Shift.AFTER))
    private void onKeybindSwapAfterSet(int slotNum, int button, int modifier, boolean holdingShift, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
        // 检测是否为快捷键交换 (modifier == 2) 且源槽是输出槽 (slotNum == 2)
        if (modifier == 2 && slotNum == 2) {
            // 获取目标槽中的物品（副本）
            ItemStack targetStack = player.inventory.getStackInSlot(button);
            if (targetStack != null && targetStack.stackTagCompound != null && targetStack.stackTagCompound.getBoolean("rqc_recast")) {
                // 处理这个副本
                Container self = (Container)(Object)this;
                if (self instanceof ContainerRecastTable) {
                    ((ContainerRecastTable)self).handleKeybindSwap(player, button, targetStack);
                }
            }
        }
    }
}