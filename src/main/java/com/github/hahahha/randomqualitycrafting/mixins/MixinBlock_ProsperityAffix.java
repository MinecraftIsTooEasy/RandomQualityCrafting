package com.github.hahahha.randomqualitycrafting.mixins;

import com.github.hahahha.randomqualitycrafting.affix.AffixEffects;
import com.github.hahahha.randomqualitycrafting.affix.EffectTypes;
import com.github.hahahha.randomqualitycrafting.config.QualityCombinedConfig;
import com.github.hahahha.randomqualitycrafting.util.DropCloneUtil;
import com.github.hahahha.randomqualitycrafting.util.PlacedBlockTracker;
import net.minecraft.AxisAlignedBB;
import net.minecraft.BitHelper;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockCrops;
import net.minecraft.BlockGrass;
import net.minecraft.BlockGravel;
import net.minecraft.BlockLeaves;
import net.minecraft.BlockNetherStalk;
import net.minecraft.BlockOre;
import net.minecraft.BlockRedstoneOre;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumDirection;
import net.minecraft.Item;
import net.minecraft.ItemAxe;
import net.minecraft.ItemPickaxe;
import net.minecraft.ItemShovel;
import net.minecraft.ItemStack;
import net.minecraft.ITileEntityProvider;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Locale;
import java.util.Random;

@Mixin(Block.class)
public class MixinBlock_ProsperityAffix {

    @Unique
    private static final ThreadLocal<Boolean> AREA_MINING_GUARD = new ThreadLocal<Boolean>();

    @Inject(method = "dropBlockAsEntityItem(Lnet/minecraft/BlockBreakInfo;IIIF)I", at = @At("RETURN"))
    private void applyMiningAffixes(
            BlockBreakInfo info,
            int idDropped,
            int subtype,
            int quantity,
            float chance,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (info == null) {
            return;
        }

        World world = info.world;
        if (cir.getReturnValue() <= 0) {
            if (world != null && !world.isRemote) {
                PlacedBlockTracker.unmarkPlaced(world, info.x, info.y, info.z);
            }
            return;
        }
        if (world == null || world.isRemote) {
            return;
        }
        if (!QualityCombinedConfig.isEnableAffixes()) {
            return;
        }
        if (!info.wasHarvestedByPlayer()) {
            return;
        }

        EntityPlayer player = info.getResponsiblePlayer();
        if (player == null) {
            return;
        }

        ItemStack held = info.getHarvesterItemStack();
        if (!isAffixTool(held)) {
            return;
        }

        Block self = (Block) (Object) this;
        boolean playerPlaced = isPlayerPlacedBlock(self, info);
        // Clear runtime placement marker after this block's drop flow is handled.
        PlacedBlockTracker.unmarkPlaced(world, info.x, info.y, info.z);

        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                (double) info.x - 0.6d,
                (double) info.y - 0.6d,
                (double) info.z - 0.6d,
                (double) info.x + 1.6d,
                (double) info.y + 1.6d,
                (double) info.z + 1.6d
        );

        applyProsperity(self, playerPlaced, held, player, world, box);
        applyMidasTouch(self, playerPlaced, held, player, world, box);
        applyAreaMining(self, held, player, info, world);
    }

    @Unique
    private void applyProsperity(
            Block self,
            boolean playerPlaced,
            ItemStack held,
            EntityPlayer player,
            World world,
            AxisAlignedBB box
    ) {
        if (!isProsperityTool(held)) {
            return;
        }
        if (isFortuneAffectedBlock(self) || self instanceof ITileEntityProvider || playerPlaced) {
            return;
        }
        float bonusChance = AffixEffects.getEffectBonus(held, EffectTypes.PROSPERITY_DROP_CHANCE);
        if (bonusChance <= 0.0f) {
            return;
        }
        bonusChance = Math.max(0.0f, Math.min(1.0f, bonusChance));
        if (player.getRNG().nextFloat() >= bonusChance) {
            return;
        }
        DropCloneUtil.duplicateRecentDrops(world, box, 1);
    }

    @Unique
    private void applyMidasTouch(
            Block self,
            boolean playerPlaced,
            ItemStack held,
            EntityPlayer player,
            World world,
            AxisAlignedBB box
    ) {
        if (!isPickaxe(held)) {
            return;
        }
        if (self != Block.stone || playerPlaced) {
            return;
        }

        float chance = AffixEffects.getEffectBonus(held, EffectTypes.STONE_TO_GOLD_CHANCE);
        if (chance <= 0.0f) {
            return;
        }
        chance = Math.max(0.0f, Math.min(1.0f, chance));
        transmuteStoneDropsToGoldOre(world, box, 1, chance, player.getRNG());
    }

    @Unique
    private void applyAreaMining(
            Block brokenBlock,
            ItemStack held,
            EntityPlayer player,
            BlockBreakInfo info,
            World world
    ) {
        if (!isPickaxe(held)) {
            return;
        }
        if (Boolean.TRUE.equals(AREA_MINING_GUARD.get())) {
            return;
        }

        int level = Math.min(8, Math.max(0, Math.round(AffixEffects.getEffectBonus(held, EffectTypes.AREA_MINING_LEVEL))));
        if (level <= 0) {
            return;
        }

        int meta = info.getMetadata();

        EnumDirection facing = normalizeHorizontalFacing(player.getDirectionFromYaw());
        EnumDirection left = getLeftDirection(facing);
        EnumDirection right = getRightDirection(facing);

        if (level >= 1 && !breakExtraAndConsumeDurability(world, player, brokenBlock, meta, info.x, info.y + 1, info.z)) {
            return;
        }
        if (level >= 2 && !breakExtraAndConsumeDurability(world, player, brokenBlock, meta, info.x, info.y - 1, info.z)) {
            return;
        }
        if (level >= 3 && !breakExtraAndConsumeDurability(
                world,
                player,
                brokenBlock,
                meta,
                left.getNeighborX(info.x),
                left.getNeighborY(info.y),
                left.getNeighborZ(info.z)
        )) {
            return;
        }
        if (level >= 4 && !breakExtraAndConsumeDurability(
                world,
                player,
                brokenBlock,
                meta,
                right.getNeighborX(info.x),
                right.getNeighborY(info.y),
                right.getNeighborZ(info.z)
        )) {
            return;
        }
        if (level >= 5 && !breakExtraAndConsumeDurability(
                world,
                player,
                brokenBlock,
                meta,
                left.getNeighborX(info.x),
                left.getNeighborY(info.y) - 1,
                left.getNeighborZ(info.z)
        )) {
            return;
        }
        if (level >= 6 && !breakExtraAndConsumeDurability(
                world,
                player,
                brokenBlock,
                meta,
                right.getNeighborX(info.x),
                right.getNeighborY(info.y) - 1,
                right.getNeighborZ(info.z)
        )) {
            return;
        }
        if (level >= 7 && !breakExtraAndConsumeDurability(
                world,
                player,
                brokenBlock,
                meta,
                left.getNeighborX(info.x),
                left.getNeighborY(info.y) + 1,
                left.getNeighborZ(info.z)
        )) {
            return;
        }
        if (level >= 8 && !breakExtraAndConsumeDurability(
                world,
                player,
                brokenBlock,
                meta,
                right.getNeighborX(info.x),
                right.getNeighborY(info.y) + 1,
                right.getNeighborZ(info.z)
        )) {
            return;
        }
    }

    @Unique
    private boolean breakExtraAndConsumeDurability(
            World world,
            EntityPlayer player,
            Block targetBlock,
            int targetMeta,
            int x,
            int y,
            int z
    ) {
        if (!world.blockExists(x, y, z)) {
            return true;
        }
        if (!world.canMineBlock(player, x, y, z)) {
            return true;
        }

        Block current = world.getBlock(x, y, z);
        if (current != targetBlock) {
            return true;
        }
        if (world.getBlockMetadata(x, y, z) != targetMeta) {
            return true;
        }

        BlockBreakInfo extra = new BlockBreakInfo(world, x, y, z).setHarvestedBy(player);
        AREA_MINING_GUARD.set(Boolean.TRUE);
        boolean broken;
        try {
            broken = world.destroyBlock(extra, true);
        } finally {
            AREA_MINING_GUARD.remove();
        }

        if (!broken) {
            return true;
        }
        return consumeAreaMiningDurability(player, extra);
    }

    @Unique
    private boolean consumeAreaMiningDurability(EntityPlayer player, BlockBreakInfo info) {
        if (player == null || info == null || info.world == null || info.world.isRemote) {
            return true;
        }
        ItemStack current = player.getHeldItemStack();
        if (current == null) {
            return false;
        }
        Item item = current.getItem();
        if (item == null) {
            return false;
        }

        // Use vanilla MITE durability path so decay matches per-block cost.
        item.onBlockDestroyed(info);
        ItemStack heldAfter = player.getHeldItemStack();
        return heldAfter != null && isPickaxe(heldAfter);
    }

    @Unique
    private void transmuteStoneDropsToGoldOre(
            World world,
            AxisAlignedBB box,
            int maxAgeTicks,
            float chance,
            Random random
    ) {
        @SuppressWarnings("unchecked")
        List<EntityItem> nearby = world.getEntitiesWithinAABB(EntityItem.class, box);
        if (nearby == null || nearby.isEmpty()) {
            return;
        }

        for (EntityItem dropped : nearby) {
            if (dropped == null || dropped.isDead) {
                continue;
            }
            if (maxAgeTicks >= 0 && dropped.age > maxAgeTicks) {
                continue;
            }

            ItemStack stack = dropped.getEntityItem();
            if (!isStoneDrop(stack)) {
                continue;
            }

            int convertCount = rollConvertCount(stack.stackSize, chance, random);
            if (convertCount <= 0) {
                continue;
            }

            int remain = stack.stackSize - convertCount;
            if (remain <= 0) {
                dropped.setDead();
            } else {
                stack.stackSize = remain;
                dropped.setEntityItemStack(stack);
            }
            spawnGoldOreDrops(world, dropped, convertCount);
        }
    }

    @Unique
    private int rollConvertCount(int total, float chance, Random random) {
        int converted = 0;
        for (int i = 0; i < total; i++) {
            if (random.nextFloat() < chance) {
                converted++;
            }
        }
        return converted;
    }

    @Unique
    private void spawnGoldOreDrops(World world, EntityItem source, int count) {
        int left = count;
        while (left > 0) {
            int batch = Math.min(64, left);
            ItemStack ore = new ItemStack(Block.oreGold, batch, 0);
            EntityItem extra = new EntityItem(world, source.posX, source.posY, source.posZ, ore);
            extra.delayBeforeCanPickup = source.delayBeforeCanPickup;
            extra.motionX = source.motionX;
            extra.motionY = source.motionY;
            extra.motionZ = source.motionZ;
            world.spawnEntityInWorld(extra);
            left -= batch;
        }
    }

    @Unique
    private boolean isStoneDrop(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) {
            return false;
        }
        return stack.itemID == Block.cobblestone.blockID || stack.itemID == Block.stone.blockID;
    }

    @Unique
    private EnumDirection normalizeHorizontalFacing(EnumDirection facing) {
        if (facing == null || facing == EnumDirection.UP || facing == EnumDirection.DOWN) {
            return EnumDirection.NORTH;
        }
        return facing;
    }

    @Unique
    private EnumDirection getLeftDirection(EnumDirection facing) {
        if (facing == EnumDirection.NORTH) {
            return EnumDirection.WEST;
        }
        if (facing == EnumDirection.SOUTH) {
            return EnumDirection.EAST;
        }
        if (facing == EnumDirection.EAST) {
            return EnumDirection.NORTH;
        }
        return EnumDirection.SOUTH;
    }

    @Unique
    private EnumDirection getRightDirection(EnumDirection facing) {
        if (facing == EnumDirection.NORTH) {
            return EnumDirection.EAST;
        }
        if (facing == EnumDirection.SOUTH) {
            return EnumDirection.WEST;
        }
        if (facing == EnumDirection.EAST) {
            return EnumDirection.SOUTH;
        }
        return EnumDirection.NORTH;
    }

    @Unique
    private boolean isAffixTool(ItemStack stack) {
        if (stack == null) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof ItemPickaxe || item instanceof ItemAxe || item instanceof ItemShovel;
    }

    @Unique
    private boolean isPickaxe(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemPickaxe;
    }

    @Unique
    private boolean isProsperityTool(ItemStack stack) {
        return isAffixTool(stack);
    }

    @Unique
    private boolean isFortuneAffectedBlock(Block block) {
        return block instanceof BlockOre
                || block instanceof BlockRedstoneOre
                || block instanceof BlockGravel
                || block instanceof BlockNetherStalk
                || block instanceof BlockGrass
                || block instanceof BlockCrops;
    }

    @Inject(method = "onBlockPlacedMITE(Lnet/minecraft/World;IIIILnet/minecraft/Entity;Z)Z", at = @At("RETURN"))
    private void trackPlayerPlacedBlocks(
            World world,
            int x,
            int y,
            int z,
            int metadata,
            Entity placer,
            boolean isTestOnly,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValueZ() || isTestOnly || world == null || world.isRemote) {
            return;
        }
        if (placer instanceof EntityPlayer) {
            PlacedBlockTracker.markPlaced(world, x, y, z);
        }
    }

    @Unique
    private boolean isPlayerPlacedBlock(Block block, BlockBreakInfo info) {
        if (block instanceof BlockLeaves) {
            return BlockLeaves.wasPlaced(info.getMetadata());
        }

        int metadata = info.getMetadata();
        String notes = block.getMetadataNotes();
        if (notes != null && !notes.isEmpty()) {
            String lower = notes.toLowerCase(Locale.ROOT);
            String compact = lower.replaceAll("\\s+", "");

            boolean mentionsPlaced = lower.contains("placed") || lower.contains("\u653e\u7f6e");
            boolean mentionsNatural = lower.contains("natural") || lower.contains("\u5929\u7136");

            if (mentionsPlaced) {
                if (compact.contains("bit4")) {
                    return BitHelper.isBitSet(metadata, 4);
                }
                if (compact.contains("bit1")) {
                    return BitHelper.isBitSet(metadata, 1);
                }
            }

            if (mentionsNatural && mentionsPlaced) {
                // Original ore-style convention: 0=Natural, 1=Placed
                return BitHelper.isBitSet(metadata, 1);
            }

            if (compact.contains("1=placed") || compact.contains("1=playerplaced")) {
                return BitHelper.isBitSet(metadata, 1);
            }
            if (compact.contains("4=placed")) {
                return BitHelper.isBitSet(metadata, 4);
            }
        }
        // Fallback for blocks without metadata placed flags (eg. cobblestone):
        // rely on runtime player-placement tracking.
        return PlacedBlockTracker.isPlayerPlaced(info.world, info.x, info.y, info.z);
    }

}
