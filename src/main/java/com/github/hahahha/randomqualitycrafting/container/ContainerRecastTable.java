package com.github.hahahha.randomqualitycrafting.container;

import com.github.hahahha.randomqualitycrafting.affix.AffixHelper;
import com.github.hahahha.randomqualitycrafting.affix.AffixInstance;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.QualityHelper;
import net.minecraft.*;

import java.util.List;

public class ContainerRecastTable extends Container {
    private class InventoryRecastInput implements IInventory {
        private ItemStack[] stacks = new ItemStack[2];

        @Override public int getSizeInventory() { return 2; }
        @Override public ItemStack getStackInSlot(int i) { return stacks[i]; }
        @Override public ItemStack decrStackSize(int i, int j) {
            if (stacks[i] != null) {
                if (stacks[i].stackSize <= j) {
                    ItemStack stack = stacks[i];
                    stacks[i] = null;
                    onInventoryChanged();
                    return stack;
                } else {
                    ItemStack split = stacks[i].splitStack(j);
                    onInventoryChanged();
                    return split;
                }
            }
            return null;
        }
        @Override public ItemStack getStackInSlotOnClosing(int i) {
            if (stacks[i] != null) {
                ItemStack stack = stacks[i];
                stacks[i] = null;
                return stack;
            }
            return null;
        }
        @Override public void setInventorySlotContents(int i, ItemStack stack) {
            stacks[i] = stack;
            onInventoryChanged();
        }
        @Override public String getCustomNameOrUnlocalized() { return "recastInput"; }
        @Override public boolean hasCustomName() { return false; }
        @Override public int getInventoryStackLimit() { return 64; }
        @Override public void onInventoryChanged() {
            ContainerRecastTable.this.onCraftMatrixChanged(this);
        }
        @Override public boolean isUseableByPlayer(EntityPlayer player) { return true; }
        @Override public void openChest() {}
        @Override public void closeChest() {}
        @Override public boolean isItemValidForSlot(int i, ItemStack stack) { return true; }
        @Override public void destroyInventory() {}
    }

    private IInventory inputSlots = new InventoryRecastInput();
    private IInventory outputSlot = new InventoryCraftResult();
    private World worldObj;
    private int posX, posY, posZ;
    private int materialConsumed = 0;
    private boolean isPreviewUpdating = false;

    public ContainerRecastTable(EntityPlayer player, int x, int y, int z) {
        super(player);
        this.worldObj = player.worldObj;
        this.posX = x;
        this.posY = y;
        this.posZ = z;

        this.addSlotToContainer(new Slot(inputSlots, 0, 27, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isValidTool(stack);
            }
        });

        this.addSlotToContainer(new Slot(inputSlots, 1, 76, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                ItemStack tool = inputSlots.getStackInSlot(0);
                if (tool == null) return false;
                return QualityHelper.isMatchingIngot(tool.getItem(), stack);
            }
        });

        this.addSlotToContainer(new Slot(outputSlot, 2, 134, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public boolean canTakeStack(EntityPlayer player) {
                return getHasStack();
            }

            @Override
            public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
                if (stack == null) return;
                if (stack.stackTagCompound != null && stack.stackTagCompound.getBoolean("rqc_recast")) {
                    QualityHelper.applyRandomQuality(stack);
                    if (QualityCombinedConfig.isEnableAffixes()) {
                        List<AffixInstance> affixes = AffixHelper.generateRandomAffixes(stack, player.getRNG());
                        if (!affixes.isEmpty()) {
                            AffixHelper.setAffixes(stack, affixes);
                        }
                    }
                    stack.stackTagCompound.removeTag("rqc_recast");
                    if (stack.stackTagCompound.hasNoTags()) {
                        stack.setTagCompound(null);
                    }
                    ItemStack material = inputSlots.getStackInSlot(1);
                    if (material != null) {
                        material.stackSize -= materialConsumed;
                        if (material.stackSize <= 0) {
                            inputSlots.setInventorySlotContents(1, null);
                        }
                    }
                    inputSlots.setInventorySlotContents(0, null);
                    worldObj.playSoundEffect(player.posX, player.posY, player.posZ, "random.anvil_use", 1.0f, 1.0f);
                    outputSlot.setInventorySlotContents(0, null);
                    materialConsumed = 0;
                    detectAndSendChanges();
                }
            }
        });

        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlotToContainer(new Slot(player.inventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (int i = 0; i < 9; ++i) {
            this.addSlotToContainer(new Slot(player.inventory, i, 8 + i * 18, 142));
        }
    }

    private boolean isValidTool(ItemStack stack) {
        if (stack == null) return false;
        Item item = stack.getItem();
        return item.isDamageable() && item.hasQuality() && stack.getItemDamage() == 0;
    }

    @Override
    public void onCraftMatrixChanged(IInventory inv) {
        super.onCraftMatrixChanged(inv);
        updateRecastOutput();
    }

    private void updateRecastOutput() {
        ItemStack tool = inputSlots.getStackInSlot(0);
        ItemStack material = inputSlots.getStackInSlot(1);
        if (tool == null || material == null) {
            if (outputSlot.getStackInSlot(0) != null) {
                outputSlot.setInventorySlotContents(0, null);
                detectAndSendChanges();
            }
            return;
        }

        Item toolItem = tool.getItem();
        if (!toolItem.isDamageable() || !toolItem.hasQuality()) return;
        if (tool.getItemDamage() != 0) return;
        if (!QualityHelper.isMatchingIngot(toolItem, material)) return;

        ItemStack result = tool.copy();
        result.setItemDamage(0);
        if (result.stackTagCompound == null) {
            result.setTagCompound(new NBTTagCompound());
        }
        result.stackTagCompound.setBoolean("rqc_recast", true);
        result.setQuality(EnumQuality.average);
        materialConsumed = 1;

        isPreviewUpdating = true;
        outputSlot.setInventorySlotContents(0, result);
        isPreviewUpdating = false;
        detectAndSendChanges();
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return player.getDistanceSq(posX + 0.5, posY + 0.5, posZ + 0.5) <= 64.0;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!worldObj.isRemote) {
            for (int i = 0; i < inputSlots.getSizeInventory(); ++i) {
                ItemStack stack = inputSlots.getStackInSlotOnClosing(i);
                if (stack != null) {
                    player.dropPlayerItem(stack);
                }
            }
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        ItemStack itemstack = null;
        Slot slot = (Slot) this.inventorySlots.get(slotIndex);

        if (slot != null && slot.getHasStack()) {
            ItemStack stackInSlot = slot.getStack();
            itemstack = stackInSlot.copy();

            if (slotIndex == 2) {
                if (stackInSlot.stackTagCompound != null && stackInSlot.stackTagCompound.getBoolean("rqc_recast")) {
                    QualityHelper.applyRandomQuality(stackInSlot);
                    if (QualityCombinedConfig.isEnableAffixes()) {
                        List<AffixInstance> affixes = AffixHelper.generateRandomAffixes(stackInSlot, player.getRNG());
                        if (!affixes.isEmpty()) {
                            AffixHelper.setAffixes(stackInSlot, affixes);
                        }
                    }
                    stackInSlot.stackTagCompound.removeTag("rqc_recast");
                    if (stackInSlot.stackTagCompound.hasNoTags()) {
                        stackInSlot.setTagCompound(null);
                    }
                    ItemStack material = inputSlots.getStackInSlot(1);
                    if (material != null) {
                        material.stackSize -= materialConsumed;
                        if (material.stackSize <= 0) {
                            inputSlots.setInventorySlotContents(1, null);
                        }
                    }
                    inputSlots.setInventorySlotContents(0, null);
                    worldObj.playSoundEffect(player.posX, player.posY, player.posZ, "random.anvil_use", 1.0f, 1.0f);
                    outputSlot.setInventorySlotContents(0, null);
                    materialConsumed = 0;
                }
                if (!this.mergeItemStack(stackInSlot, 3, 39, true)) {
                    return null;
                }
                slot.onSlotChange(stackInSlot, itemstack);
            } else if (slotIndex != 0 && slotIndex != 1) {
                if (isValidTool(stackInSlot)) {
                    if (!this.mergeItemStack(stackInSlot, 0, 1, false)) {
                        return null;
                    }
                } else if (isValidMaterialForCurrentTool(stackInSlot)) {
                    if (!this.mergeItemStack(stackInSlot, 1, 2, false)) {
                        return null;
                    }
                } else {
                    return null;
                }
            } else {
                if (!this.mergeItemStack(stackInSlot, 3, 39, false)) {
                    return null;
                }
            }

            if (stackInSlot.stackSize == 0) {
                slot.putStack(null);
            } else {
                slot.onSlotChanged();
            }

            if (stackInSlot.stackSize == itemstack.stackSize) {
                return null;
            }

            slot.onPickupFromSlot(player, stackInSlot);
        }

        return itemstack;
    }

    public void handleKeybindSwap(EntityPlayer player, int targetSlot, ItemStack stack) {
        if (stack == null || stack.stackTagCompound == null || !stack.stackTagCompound.getBoolean("rqc_recast")) {
            return;
        }
        ItemStack newStack = stack.copy();

        QualityHelper.applyRandomQuality(newStack);

        if (QualityCombinedConfig.isEnableAffixes()) {
            List<AffixInstance> affixes = AffixHelper.generateRandomAffixes(newStack, player.getRNG());
            if (!affixes.isEmpty()) {
                AffixHelper.setAffixes(newStack, affixes);
            }
        }

        newStack.stackTagCompound.removeTag("rqc_recast");
        if (newStack.stackTagCompound.hasNoTags()) {
            newStack.setTagCompound(null);
        }

        ItemStack material = inputSlots.getStackInSlot(1);
        if (material != null) {
            material.stackSize -= materialConsumed;
            if (material.stackSize <= 0) {
                inputSlots.setInventorySlotContents(1, null);
            }
        }
        inputSlots.setInventorySlotContents(0, null);
        worldObj.playSoundEffect(posX + 0.5, posY + 0.5, posZ + 0.5, "random.anvil_use", 1.0f, 1.0f);
        materialConsumed = 0;
        outputSlot.setInventorySlotContents(0, null);

        player.inventory.setInventorySlotContents(targetSlot, newStack);
        this.detectAndSendChanges();
    }

    private boolean isValidMaterialForCurrentTool(ItemStack material) {
        ItemStack tool = inputSlots.getStackInSlot(0);
        if (tool == null) return false;
        return QualityHelper.isMatchingIngot(tool.getItem(), material);
    }

    public IInventory getInputSlots() { return inputSlots; }
    public IInventory getOutputSlot() { return outputSlot; }
}