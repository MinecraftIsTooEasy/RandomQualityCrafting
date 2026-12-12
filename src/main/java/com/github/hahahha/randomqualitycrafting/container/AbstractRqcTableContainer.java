package com.github.hahahha.randomqualitycrafting.container;

import com.github.hahahha.randomqualitycrafting.FeatureGate;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.InventoryCraftResult;
import net.minecraft.InventoryPlayer;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Packet103SetSlot;
import net.minecraft.ServerPlayer;
import net.minecraft.Slot;
import net.minecraft.World;

public abstract class AbstractRqcTableContainer extends Container {
    protected static final int SLOT_TOOL = 0;
    protected static final int SLOT_MATERIAL = 1;
    protected static final int SLOT_RESULT = 2;
    protected static final int PLAYER_INV_START = 3;
    protected static final int PLAYER_INV_END = 39;
    protected static final int MATERIAL_COST = 1;

    private final String tagPreview;
    private final String tagPreviewId;
    private final String tagLegacyPreview;

    private final IInventory inputSlots;
    private final IInventory outputSlot;
    protected final World worldObj;
    private final int posX;
    private final int posY;
    private final int posZ;

    private int nextPreviewId = 1;
    private int activePreviewId = 0;
    private boolean suppressCraftMatrixUpdates = false;

    protected AbstractRqcTableContainer(
            EntityPlayer player,
            int x,
            int y,
            int z,
            String inputInventoryName,
            String tagPreview,
            String tagPreviewId,
            String tagLegacyPreview
    ) {
        super(player);
        this.worldObj = player.worldObj;
        this.posX = x;
        this.posY = y;
        this.posZ = z;
        this.tagPreview = tagPreview;
        this.tagPreviewId = tagPreviewId;
        this.tagLegacyPreview = tagLegacyPreview;
        this.inputSlots = new InventoryInput(inputInventoryName);
        this.outputSlot = new InventoryCraftResult();

        this.addSlotToContainer(new Slot(this.inputSlots, SLOT_TOOL, 27, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isValidTool(stack);
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        this.addSlotToContainer(new Slot(this.inputSlots, SLOT_MATERIAL, 76, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                ItemStack tool = inputSlots.getStackInSlot(SLOT_TOOL);
                if (tool == null) return false;
                return isValidMaterialForTool(tool, stack);
            }
        });

        this.addSlotToContainer(new Slot(this.outputSlot, SLOT_RESULT, 134, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public boolean canTakeStack(EntityPlayer player) {
                return getHasStack() && FeatureGate.isRecastEnabled();
            }

            @Override
            public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
                super.onPickupFromSlot(player, stack);
                if (worldObj.isRemote || stack == null || !FeatureGate.isRecastEnabled()) {
                    return;
                }
                if (!matchesCurrentPreview(stack)) {
                    return;
                }

                int previewId = getPreviewId(stack);
                if (!finalizePreviewInPlayerState(player, previewId)) {
                    applyFinalRoll(stack, player);
                }
                finishTakeResult(player);
                syncCarriedStack(player);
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

    private boolean hasPreviewTag(ItemStack stack) {
        return stack != null
                && stack.stackTagCompound != null
                && (stack.stackTagCompound.getBoolean(this.tagPreview)
                || stack.stackTagCompound.getBoolean(this.tagLegacyPreview));
    }

    private int getPreviewId(ItemStack stack) {
        if (stack == null || stack.stackTagCompound == null) {
            return 0;
        }
        return stack.stackTagCompound.getInteger(this.tagPreviewId);
    }

    private void markAsPreview(ItemStack stack) {
        if (stack.stackTagCompound == null) {
            stack.setTagCompound(new NBTTagCompound());
        }

        int previewId = this.nextPreviewId++;
        if (this.nextPreviewId <= 0) {
            this.nextPreviewId = 1;
        }
        this.activePreviewId = previewId;

        stack.stackTagCompound.setBoolean(this.tagPreview, true);
        stack.stackTagCompound.setBoolean(this.tagLegacyPreview, true);
        stack.stackTagCompound.setInteger(this.tagPreviewId, previewId);
    }

    private void clearPreviewTag(ItemStack stack) {
        if (stack == null || stack.stackTagCompound == null) {
            return;
        }

        stack.stackTagCompound.removeTag(this.tagPreview);
        stack.stackTagCompound.removeTag(this.tagPreviewId);
        stack.stackTagCompound.removeTag(this.tagLegacyPreview);

        if (stack.stackTagCompound.hasNoTags()) {
            stack.setTagCompound(null);
        }
    }

    private boolean matchesCurrentPreview(ItemStack takenStack) {
        if (!hasPreviewTag(takenStack)) {
            return false;
        }

        int takenPreviewId = getPreviewId(takenStack);
        return this.activePreviewId > 0 && takenPreviewId == this.activePreviewId;
    }

    private boolean hasPreviewId(ItemStack stack, int previewId) {
        return previewId > 0 && hasPreviewTag(stack) && getPreviewId(stack) == previewId;
    }

    private ItemStack findPreviewStackInPlayerState(EntityPlayer player, int previewId) {
        if (player == null || previewId <= 0) {
            return null;
        }

        InventoryPlayer inv = player.inventory;
        ItemStack carried = inv.getItemStack();
        if (hasPreviewId(carried, previewId)) {
            return carried;
        }

        for (int i = 0; i < inv.mainInventory.length; ++i) {
            ItemStack stack = inv.mainInventory[i];
            if (hasPreviewId(stack, previewId)) {
                return stack;
            }
        }

        return null;
    }

    private boolean finalizePreviewInPlayerState(EntityPlayer player, int previewId) {
        ItemStack target = findPreviewStackInPlayerState(player, previewId);
        if (target == null) {
            return false;
        }

        clearPreviewTag(target);
        applyFinalRoll(target, player);
        return true;
    }

    private void syncCarriedStack(EntityPlayer player) {
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) player;
            serverPlayer.playerNetServerHandler.sendPacketToPlayer(
                    new Packet103SetSlot(-1, -1, player.inventory.getItemStack())
            );
        }
    }

    private void consumeInputsAfterSuccess() {
        this.suppressCraftMatrixUpdates = true;
        ItemStack material = this.inputSlots.getStackInSlot(SLOT_MATERIAL);
        if (material != null) {
            material.stackSize -= MATERIAL_COST;
            if (material.stackSize <= 0) {
                this.inputSlots.setInventorySlotContents(SLOT_MATERIAL, null);
            }
        }

        this.inputSlots.setInventorySlotContents(SLOT_TOOL, null);
        this.outputSlot.setInventorySlotContents(0, null);
        this.activePreviewId = 0;
        this.suppressCraftMatrixUpdates = false;
    }

    private void finishTakeResult(EntityPlayer player) {
        consumeInputsAfterSuccess();
        updateOutput();
        this.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, "random.click", 1.0f, 1.0f);
        detectAndSendChanges();
    }

    @Override
    public void onCraftMatrixChanged(IInventory inv) {
        if (this.suppressCraftMatrixUpdates) {
            return;
        }

        super.onCraftMatrixChanged(inv);
        if (!this.worldObj.isRemote) {
            updateOutput();
        }
    }

    private void updateOutput() {
        if (this.worldObj.isRemote) {
            return;
        }

        ItemStack newResult = null;
        if (FeatureGate.isRecastEnabled()) {
            ItemStack tool = this.inputSlots.getStackInSlot(SLOT_TOOL);
            ItemStack material = this.inputSlots.getStackInSlot(SLOT_MATERIAL);
            if (hasValidRecipe(tool, material)) {
                newResult = createPreviewResult(tool);
                if (newResult != null) {
                    newResult.stackSize = 1;
                    newResult.setItemDamage(0);
                    markAsPreview(newResult);
                }
            }
        }

        if (newResult == null) {
            this.activePreviewId = 0;
        }

        ItemStack oldResult = this.outputSlot.getStackInSlot(0);
        if (ItemStack.areItemStacksEqual(oldResult, newResult)) {
            return;
        }

        this.outputSlot.setInventorySlotContents(0, newResult);
        detectAndSendChanges();
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.worldObj.getBlockId(this.posX, this.posY, this.posZ) == getTableBlockId()
                && player.getDistanceSq(this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5) <= 64.0;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!this.worldObj.isRemote) {
            for (int i = 0; i < this.inputSlots.getSizeInventory(); ++i) {
                ItemStack stack = this.inputSlots.getStackInSlotOnClosing(i);
                if (stack != null) {
                    player.dropPlayerItem(stack);
                }
            }
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        Slot slot = (Slot) this.inventorySlots.get(slotIndex);
        if (slot == null || !slot.getHasStack()) {
            return null;
        }

        ItemStack stackInSlot = slot.getStack();
        ItemStack original = stackInSlot.copy();

        if (slotIndex == SLOT_RESULT) {
            if (!FeatureGate.isRecastEnabled() || !hasPreviewTag(stackInSlot)) {
                return null;
            }

            int previewId = getPreviewId(stackInSlot);
            if (!this.mergeItemStack(stackInSlot, PLAYER_INV_START, PLAYER_INV_END, true)) {
                return null;
            }

            if (!this.worldObj.isRemote) {
                if (!hasPreviewId(original, previewId) || !matchesCurrentPreview(original)) {
                    return null;
                }
                if (!finalizePreviewInPlayerState(player, previewId)) {
                    return null;
                }
                finishTakeResult(player);
                syncCarriedStack(player);
            }

            slot.onSlotChange(stackInSlot, original);

            if (stackInSlot.stackSize <= 0) {
                slot.putStack(null);
            } else {
                slot.onSlotChanged();
            }

            if (this.worldObj.isRemote) {
                slot.onPickupFromSlot(player, stackInSlot);
            }

            return original;
        }

        boolean moved;
        if (slotIndex == SLOT_TOOL || slotIndex == SLOT_MATERIAL) {
            moved = this.mergeItemStack(stackInSlot, PLAYER_INV_START, PLAYER_INV_END, false);
        } else {
            if (isValidTool(stackInSlot)) {
                moved = this.mergeItemStack(stackInSlot, SLOT_TOOL, SLOT_TOOL + 1, false);
            } else if (isValidMaterialForCurrentTool(stackInSlot)) {
                moved = this.mergeItemStack(stackInSlot, SLOT_MATERIAL, SLOT_MATERIAL + 1, false);
            } else {
                return null;
            }
        }

        if (!moved) {
            return null;
        }

        if (stackInSlot.stackSize <= 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }

        if (stackInSlot.stackSize == original.stackSize) {
            return null;
        }

        slot.onPickupFromSlot(player, stackInSlot);
        return original;
    }

    private boolean isValidMaterialForCurrentTool(ItemStack material) {
        ItemStack tool = this.inputSlots.getStackInSlot(SLOT_TOOL);
        if (tool == null) return false;
        return isValidMaterialForTool(tool, material);
    }

    public IInventory getInputSlots() {
        return this.inputSlots;
    }

    public IInventory getOutputSlot() {
        return this.outputSlot;
    }

    protected abstract boolean isValidTool(ItemStack stack);

    protected abstract boolean isValidMaterialForTool(ItemStack tool, ItemStack material);

    protected abstract boolean hasValidRecipe(ItemStack tool, ItemStack material);

    protected abstract ItemStack createPreviewResult(ItemStack tool);

    protected abstract void applyFinalRoll(ItemStack stack, EntityPlayer player);

    protected abstract int getTableBlockId();

    private class InventoryInput implements IInventory {
        private final ItemStack[] stacks = new ItemStack[2];
        private final String inventoryName;

        private InventoryInput(String inventoryName) {
            this.inventoryName = inventoryName;
        }

        @Override public int getSizeInventory() { return 2; }
        @Override public ItemStack getStackInSlot(int i) { return this.stacks[i]; }
        @Override public ItemStack decrStackSize(int i, int j) {
            if (this.stacks[i] != null) {
                if (this.stacks[i].stackSize <= j) {
                    ItemStack stack = this.stacks[i];
                    this.stacks[i] = null;
                    onInventoryChanged();
                    return stack;
                } else {
                    ItemStack split = this.stacks[i].splitStack(j);
                    onInventoryChanged();
                    return split;
                }
            }
            return null;
        }
        @Override public ItemStack getStackInSlotOnClosing(int i) {
            if (this.stacks[i] != null) {
                ItemStack stack = this.stacks[i];
                this.stacks[i] = null;
                return stack;
            }
            return null;
        }
        @Override public void setInventorySlotContents(int i, ItemStack stack) {
            this.stacks[i] = stack;
            onInventoryChanged();
        }
        @Override public String getCustomNameOrUnlocalized() { return this.inventoryName; }
        @Override public boolean hasCustomName() { return false; }
        @Override public int getInventoryStackLimit() { return 64; }
        @Override
        public void onInventoryChanged() {
            if (!AbstractRqcTableContainer.this.suppressCraftMatrixUpdates) {
                AbstractRqcTableContainer.this.onCraftMatrixChanged(this);
            }
        }
        @Override public boolean isUseableByPlayer(EntityPlayer player) { return true; }
        @Override public void openChest() {}
        @Override public void closeChest() {}
        @Override public boolean isItemValidForSlot(int i, ItemStack stack) { return true; }
        @Override public void destroyInventory() {}
    }
}
